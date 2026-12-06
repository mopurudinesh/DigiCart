package com.digicart.auth;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.mockito.Mockito.verify;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.request.RequestPostProcessor;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.mockito.ArgumentCaptor;
import jakarta.servlet.http.Cookie;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;
import org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers;
import org.junit.jupiter.api.BeforeEach;

@SpringBootTest
@ActiveProfiles("test")
class AuthenticationFlowTest {
    @Autowired WebApplicationContext context;
    @MockitoBean JavaMailSender mailSender;
    MockMvc mvc;

    @BeforeEach void setUp() { mvc=MockMvcBuilders.webAppContextSetup(context).apply(SecurityMockMvcConfigurers.springSecurity()).build(); }

    @Test void registrationLoginCurrentUserAndLogoutRevocationWork() throws Exception {
        String csrf=csrfToken();
        mvc.perform(post("/api/users/register").with(csrfHeader(csrf))
                .contentType(MediaType.APPLICATION_JSON).content("""
                        {"firstName":"Auth","lastName":"Test One","email":"auth-test-1@example.com","password":"CorrectHorse1!"}
                        """))
                .andExpect(status().isAccepted());
        String otp=latestOtp();
        mvc.perform(post("/api/auth/register/verify").with(csrfHeader(csrf)).contentType(MediaType.APPLICATION_JSON)
                .content("{\"email\":\"auth-test-1@example.com\",\"otp\":\""+otp+"\"}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.message").value("Email verified. Your customer account is ready; please sign in."));
        MvcResult login=mvc.perform(post("/api/auth/login").with(csrfHeader(csrf)).contentType(MediaType.APPLICATION_JSON)
                .content("{\"email\":\"auth-test-1@example.com\",\"password\":\"CorrectHorse1!\"}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.role").value("CUSTOMER"))
                .andExpect(jsonPath("$.password").doesNotExist()).andReturn();
        String cookieValue=login.getResponse().getHeaders("Set-Cookie").stream().filter(h->h.startsWith("authToken="))
                .findFirst().orElseThrow().substring("authToken=".length()).split(";",2)[0];
        String cookieHeader=login.getResponse().getHeaders("Set-Cookie").stream().filter(h->h.startsWith("authToken="))
                .findFirst().orElseThrow();
        org.junit.jupiter.api.Assertions.assertTrue(cookieHeader.contains("HttpOnly"));
        org.junit.jupiter.api.Assertions.assertTrue(cookieHeader.contains("SameSite=Lax"));
        org.junit.jupiter.api.Assertions.assertTrue(cookieHeader.contains("Path=/"));
        Cookie authCookie=new Cookie("authToken",cookieValue);
        mvc.perform(get("/api/users/me").cookie(authCookie))
                .andExpect(status().isOk()).andExpect(jsonPath("$.firstName").value("Auth"))
                .andExpect(jsonPath("$.lastName").value("Test One"));
        mvc.perform(get("/api/admin/test").cookie(authCookie)).andExpect(status().isForbidden());
        mvc.perform(post("/api/auth/logout").with(csrfHeader(csrfToken())).cookie(authCookie))
                .andExpect(status().isOk());
        mvc.perform(get("/api/users/me").cookie(authCookie))
                .andExpect(status().isUnauthorized());
        org.junit.jupiter.api.Assertions.assertNotNull(cookieValue);
    }

    @Test void registrationRejectsDuplicateAndLoginUsesGenericFailure() throws Exception {
        String csrf=csrfToken();
        String body="{\"firstName\":\"Auth\",\"lastName\":\"Test Two\",\"email\":\"auth-test-2@example.com\",\"password\":\"CorrectHorse1!\"}";
        mvc.perform(post("/api/users/register").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isForbidden());
        mvc.perform(post("/api/users/register").with(csrfHeader(csrf)).contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isAccepted());
        mvc.perform(post("/api/auth/register/verify").with(csrfHeader(csrf)).contentType(MediaType.APPLICATION_JSON)
                .content("{\"email\":\"auth-test-2@example.com\",\"otp\":\""+latestOtp()+"\"}"))
                .andExpect(status().isOk());
        mvc.perform(post("/api/users/register").with(csrfHeader(csrf)).contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isConflict()).andExpect(jsonPath("$.code").value("ACCOUNT_ALREADY_EXISTS"));
        mvc.perform(post("/api/auth/login").with(csrfHeader(csrf)).contentType(MediaType.APPLICATION_JSON)
                .content("{\"email\":\"unknown@example.com\",\"password\":\"WrongPassword1!\"}"))
                .andExpect(status().isUnauthorized()).andExpect(jsonPath("$.code").value("INVALID_CREDENTIALS"));
    }

    private String csrfToken() throws Exception {
        MvcResult result=mvc.perform(get("/api/auth/csrf")).andExpect(status().isOk()).andReturn();
        String content=result.getResponse().getContentAsString();
        return content.replaceAll(".*\\\"token\\\":\\\"([^\\\"]+)\\\".*", "$1");
    }
    private String latestOtp() {
        ArgumentCaptor<SimpleMailMessage> messages=ArgumentCaptor.forClass(SimpleMailMessage.class);
        verify(mailSender).send(messages.capture());
        java.util.regex.Matcher matcher=java.util.regex.Pattern.compile("verification code is ([0-9]{6})")
                .matcher(messages.getValue().getText());
        org.junit.jupiter.api.Assertions.assertTrue(matcher.find(),"Verification email should contain a six-digit code");
        return matcher.group(1);
    }
    private RequestPostProcessor csrfHeader(String token) { return request -> {
        request.addHeader("X-XSRF-TOKEN",token);
        Cookie xsrf=new Cookie("XSRF-TOKEN",token);
        Cookie[] existing=request.getCookies();
        Cookie[] combined=existing == null ? new Cookie[]{xsrf} : java.util.Arrays.copyOf(existing,existing.length+1);
        if(existing != null) combined[existing.length]=xsrf;
        request.setCookies(combined);
        return request;
    }; }
}
