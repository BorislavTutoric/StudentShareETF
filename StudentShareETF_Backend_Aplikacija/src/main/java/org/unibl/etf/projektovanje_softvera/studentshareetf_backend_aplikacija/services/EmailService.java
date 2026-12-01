package org.unibl.etf.projektovanje_softvera.studentshareetf_backend_aplikacija.services;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class EmailService {

    private final ObjectProvider<JavaMailSender> mailSenderProvider;
    private final RestClient restClient = RestClient.create();

    @Value("${app.frontend-url:http://localhost:5173}")
    private String frontendUrl;

    @Value("${brevo.api-url:https://api.brevo.com/v3/smtp/email}")
    private String brevoApiUrl;

    @Value("${brevo.api-key:}")
    private String brevoApiKey;

    @Value("${brevo.sender-email:}")
    private String brevoSenderEmail;

    @Value("${brevo.sender-name:StudentShareETF}")
    private String brevoSenderName;

    public void sendVerificationEmail(String toEmail, String token) {
        String subject = "Potvrda registracije";
        String verificationUrl = frontendUrl + "/verify?token=" + token;
        String message = "Hvala što ste se registrovali. Kliknite na link da potvrdite vaš email:\n" + verificationUrl;

        send(toEmail, subject, message);
    }

    public void sendChangeEmail(String toEmail, String token) {
        String subject = "Potvrda Email-a";
        String verificationUrl = frontendUrl + "/verify?token=" + token;
        String message = "Kliknite na link da potvrdite vaš email:\n" + verificationUrl;

        send(toEmail, subject, message);
    }

    public void sendPasswordChangeEmail(String toEmail, String token) {
        String subject = "Izmjena lozinke";
        String changePasswordUrl = frontendUrl + "/password-change?token=" + token;
        String message = "Za izmjenu lozinke kliknite na link:\n" + changePasswordUrl;

        send(toEmail, subject, message);
    }

    private void send(String toEmail, String subject, String text) {
        if (brevoApiKey != null && !brevoApiKey.isBlank()) {
            sendViaBrevo(toEmail, subject, text);
        } else {
            sendViaSmtp(toEmail, subject, text);
        }
    }

    private void sendViaBrevo(String toEmail, String subject, String text) {
        Map<String, Object> body = Map.of(
                "sender", Map.of("email", brevoSenderEmail, "name", brevoSenderName),
                "to", List.of(Map.of("email", toEmail)),
                "subject", subject,
                "textContent", text
        );

        restClient.post()
                .uri(brevoApiUrl)
                .header("api-key", brevoApiKey)
                .contentType(MediaType.APPLICATION_JSON)
                .accept(MediaType.APPLICATION_JSON)
                .body(body)
                .retrieve()
                .toBodilessEntity();
    }

    private void sendViaSmtp(String toEmail, String subject, String text) {
        SimpleMailMessage mailMessage = new SimpleMailMessage();
        mailMessage.setTo(toEmail);
        mailMessage.setSubject(subject);
        mailMessage.setText(text);

        mailSenderProvider.getObject().send(mailMessage);
    }
}
