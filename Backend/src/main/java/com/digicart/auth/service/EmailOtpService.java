package com.digicart.auth.service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.Base64;
import java.util.Locale;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.digicart.auth.dto.OtpRequests.OtpAcceptedResponse;
import com.digicart.auth.dto.RegistrationRequest;
import com.digicart.auth.dto.UserResponse;
import com.digicart.auth.model.EmailOtpChallenge;
import com.digicart.auth.model.OtpPurpose;
import com.digicart.auth.model.UserAccount;
import com.digicart.auth.model.UserRole;
import com.digicart.auth.repository.EmailOtpChallengeRepository;
import com.digicart.auth.repository.StoredJwtTokenRepository;
import com.digicart.auth.repository.UserAccountRepository;

@Service
public class EmailOtpService {
    private static final int OTP_TTL_MINUTES=10;
    private static final Duration RESEND_DELAY=Duration.ofSeconds(60);
    private static final int MAX_FAILED_ATTEMPTS=5;
    private static final SecureRandom RANDOM=new SecureRandom();

    private final EmailOtpChallengeRepository challenges;
    private final UserAccountRepository users;
    private final StoredJwtTokenRepository tokens;
    private final PasswordEncoder passwords;
    private final AuthenticationService authentication;
    private final OtpMailService mail;
    private final byte[] otpHashKey;

    public EmailOtpService(EmailOtpChallengeRepository challenges, UserAccountRepository users,
            StoredJwtTokenRepository tokens, PasswordEncoder passwords, AuthenticationService authentication,
            OtpMailService mail, @Value("${JWT_SECRET:}") String jwtSecret) {
        this.challenges=challenges; this.users=users; this.tokens=tokens; this.passwords=passwords;
        this.authentication=authentication; this.mail=mail;
        try { this.otpHashKey=Base64.getDecoder().decode(jwtSecret); }
        catch (IllegalArgumentException exception) { throw new IllegalStateException("JWT_SECRET is not valid Base64",exception); }
        if (otpHashKey.length<32) throw new IllegalStateException("JWT_SECRET must contain at least 32 random bytes");
    }

    @Transactional
    public OtpAcceptedResponse requestRegistration(RegistrationRequest request) {
        LocalDateTime now=now(); cleanup(now);
        String email=normalizeEmail(request.email());
        if(users.existsByEmailIgnoreCase(email)) throw new AuthenticationService.DuplicateAccountException();
        if(request.password().getBytes(StandardCharsets.UTF_8).length>72)
            throw new IllegalArgumentException("Password must be no longer than 72 UTF-8 bytes");
        String phone=authentication.normalizePhone(request.phoneNumber());
        String otp=newOtp(); String hash=hashOtp(email,OtpPurpose.REGISTRATION,otp);
        var existing=challenges.findForUpdate(email,OtpPurpose.REGISTRATION);
        if(existing.isPresent()) {
            EmailOtpChallenge challenge=existing.get(); enforceResendDelay(challenge,now);
            challenge.replaceRegistration(request.firstName().trim(),request.lastName().trim(),passwords.encode(request.password()),phone,
                    hash,now.plusMinutes(OTP_TTL_MINUTES),now);
            sendOrDiscard(challenge,otp);
        } else {
            EmailOtpChallenge challenge=new EmailOtpChallenge(email,OtpPurpose.REGISTRATION,request.firstName().trim(),
                    request.lastName().trim(),passwords.encode(request.password()),phone,hash,now.plusMinutes(OTP_TTL_MINUTES),now);
            challenges.saveAndFlush(challenge); sendOrDiscard(challenge,otp);
        }
        return new OtpAcceptedResponse("We sent a verification code to your email address.",OTP_TTL_MINUTES*60);
    }

    @Transactional
    public OtpAcceptedResponse resendRegistration(String inputEmail) {
        LocalDateTime now=now(); cleanup(now);
        String email=normalizeEmail(inputEmail);
        EmailOtpChallenge challenge=challenges.findForUpdate(email,OtpPurpose.REGISTRATION)
                .orElseThrow(()->new OtpProblem(HttpStatus.BAD_REQUEST,"VERIFICATION_NOT_FOUND","Start registration again to request a new code."));
        enforceResendDelay(challenge,now);
        String otp=newOtp(); challenge.replaceCode(hashOtp(email,OtpPurpose.REGISTRATION,otp),now.plusMinutes(OTP_TTL_MINUTES),now);
        sendOrDiscard(challenge,otp);
        return new OtpAcceptedResponse("We sent a new verification code to your email address.",OTP_TTL_MINUTES*60);
    }

    @Transactional(noRollbackFor=OtpProblem.class)
    public UserResponse verifyRegistration(String inputEmail,String otp) {
        LocalDateTime now=now(); String email=normalizeEmail(inputEmail);
        EmailOtpChallenge challenge=requireValidChallenge(email,OtpPurpose.REGISTRATION,otp,now);
        if(users.existsByEmailIgnoreCase(email)) throw new AuthenticationService.DuplicateAccountException();
        UserAccount user;
        try {
            user=users.saveAndFlush(new UserAccount(challenge.getFirstName(),challenge.getLastName(),email,
                    challenge.getPasswordHash(),challenge.getPhoneNumber(),UserRole.CUSTOMER));
        } catch(DataIntegrityViolationException exception) { throw new AuthenticationService.DuplicateAccountException(); }
        challenges.delete(challenge);
        return UserResponse.from(user);
    }

    @Transactional(noRollbackFor=OtpProblem.class)
    public OtpAcceptedResponse requestPasswordReset(String inputEmail) {
        LocalDateTime now=now(); cleanup(now);
        String email=normalizeEmail(inputEmail);
        var user=users.findByEmailIgnoreCase(email).filter(account->account.isEnabled()&&account.getRole()==UserRole.CUSTOMER);
        if(user.isEmpty()) return resetAccepted();
        var existing=challenges.findForUpdate(email,OtpPurpose.PASSWORD_RESET);
        if(existing.isPresent() && now.isBefore(existing.get().getLastSentAt().plus(RESEND_DELAY))) return resetAccepted();
        String otp=newOtp(), hash=hashOtp(email,OtpPurpose.PASSWORD_RESET,otp);
        EmailOtpChallenge challenge;
        if(existing.isPresent()) {
            challenge=existing.get(); challenge.replaceCode(hash,now.plusMinutes(OTP_TTL_MINUTES),now);
        } else {
            challenge=new EmailOtpChallenge(email,OtpPurpose.PASSWORD_RESET,null,null,null,null,hash,
                    now.plusMinutes(OTP_TTL_MINUTES),now);
            challenges.saveAndFlush(challenge);
        }
        sendOrDiscard(challenge,otp);
        return resetAccepted();
    }

    @Transactional(noRollbackFor=OtpProblem.class)
    public void resetPassword(String inputEmail,String otp,String newPassword) {
        if(newPassword.getBytes(StandardCharsets.UTF_8).length>72)
            throw new IllegalArgumentException("Password must be no longer than 72 UTF-8 bytes");
        LocalDateTime now=now(); String email=normalizeEmail(inputEmail);
        EmailOtpChallenge challenge=requireValidChallenge(email,OtpPurpose.PASSWORD_RESET,otp,now);
        UserAccount account=users.findByEmailIgnoreCase(email)
                .filter(user->user.isEnabled()&&user.getRole()==UserRole.CUSTOMER)
                .orElseThrow(()->invalidOtp());
        account.changePasswordHash(passwords.encode(newPassword));
        tokens.revokeAllByUserId(account.getId(),now);
        challenges.delete(challenge);
    }

    private EmailOtpChallenge requireValidChallenge(String email,OtpPurpose purpose,String otp,LocalDateTime now) {
        EmailOtpChallenge challenge=challenges.findForUpdate(email,purpose).orElseThrow(this::invalidOtp);
        if(!now.isBefore(challenge.getExpiresAt())||challenge.getFailedAttempts()>=MAX_FAILED_ATTEMPTS) throw invalidOtp();
        if(!MessageDigest.isEqual(hashOtp(email,purpose,otp).getBytes(StandardCharsets.US_ASCII),
                challenge.getOtpHash().getBytes(StandardCharsets.US_ASCII))) {
            challenge.recordFailure(); challenges.save(challenge); throw invalidOtp();
        }
        return challenge;
    }

    private void sendOrDiscard(EmailOtpChallenge challenge,String otp) {
        try { mail.send(challenge.getEmail(),otp,challenge.getPurpose(),OTP_TTL_MINUTES); }
        catch(OtpProblem exception) { challenges.delete(challenge); throw exception; }
    }
    private void enforceResendDelay(EmailOtpChallenge challenge,LocalDateTime now) {
        if(now.isBefore(challenge.getLastSentAt().plus(RESEND_DELAY)))
            throw new OtpProblem(HttpStatus.TOO_MANY_REQUESTS,"OTP_RESEND_WAIT","Wait a minute before requesting another code.");
    }
    private OtpAcceptedResponse resetAccepted() {
        return new OtpAcceptedResponse("If a customer account exists for that email, a verification code has been sent.",OTP_TTL_MINUTES*60);
    }
    private void cleanup(LocalDateTime now) { challenges.deleteExpired(now); }
    private static LocalDateTime now() { return LocalDateTime.now(ZoneOffset.UTC); }
    private static String normalizeEmail(String email) { return email.trim().toLowerCase(Locale.ROOT); }
    private static String newOtp() { return String.format(Locale.ROOT,"%06d",RANDOM.nextInt(1_000_000)); }
    private OtpProblem invalidOtp() {
        return new OtpProblem(HttpStatus.BAD_REQUEST,"OTP_INVALID_OR_EXPIRED","That code is invalid or expired. Request a new code and try again.");
    }
    private String hashOtp(String email,OtpPurpose purpose,String otp) {
        try {
            Mac mac=Mac.getInstance("HmacSHA256"); mac.init(new SecretKeySpec(otpHashKey,"HmacSHA256"));
            byte[] digest=mac.doFinal((email+":"+purpose.name()+":"+otp).getBytes(StandardCharsets.UTF_8));
            return java.util.HexFormat.of().formatHex(digest);
        } catch(java.security.GeneralSecurityException exception) { throw new IllegalStateException("OTP hashing is unavailable",exception); }
    }
}
