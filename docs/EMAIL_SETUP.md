# Email delivery for account OTPs

Customer signup verification and customer password recovery use the backend's SMTP mail sender. DigiCart does not provide or host a mailbox. Choose a support mailbox with SMTP access through your email provider.

## Local configuration

Set these properties in the ignored `Backend/.env.local.properties` file. DigiCart's support sender is `digicart.helpdesk@gmail.com`; for Gmail, use the Gmail SMTP host and an app password for the mailbox. Do not put SMTP credentials in React/Vite settings, source files, screenshots, or chat.

```properties
MAIL_HOST=smtp.gmail.com
MAIL_PORT=587
MAIL_USERNAME=digicart.helpdesk@gmail.com
MAIL_PASSWORD=enter_the_mailbox_app_password_here
MAIL_FROM=digicart.helpdesk@gmail.com
MAIL_SMTP_AUTH=true
MAIL_SMTP_STARTTLS=true
```

Use the SMTP host, port, username, and app-specific SMTP credential supplied by your email provider. For Gmail, remove spaces from the displayed app-password groups before placing the 16 characters after `MAIL_PASSWORD=`. Port 587 with STARTTLS is the default example; adjust it if your provider specifies a different secure SMTP configuration. The `MAIL_FROM` address must be authorized by that provider. Never use a personal account's ordinary sign-in password when the provider requires an app password or SMTP token.

Restart the backend after saving settings. Flyway V16 is applied on startup. Registration sends a six-digit code that expires after 10 minutes; it permits five guesses and has a 60-second resend delay. The code is stored as an HMAC hash, not plaintext. Successful verification creates a CUSTOMER account but does not sign the user in; the UI shows an animated success state, then redirects to sign in.

Password recovery returns the same response whether a customer email exists or not. A code is delivered only for an enabled customer account, expires after 10 minutes, and is limited to five guesses. A successful reset changes the password and revokes all existing sessions for that account. Admin accounts cannot use the customer password-reset flow.

If mail settings are missing or rejected, the backend returns a safe email-delivery error and does not create the new customer account. SMTP credentials and OTP values are never returned to the browser or written to application logs.
