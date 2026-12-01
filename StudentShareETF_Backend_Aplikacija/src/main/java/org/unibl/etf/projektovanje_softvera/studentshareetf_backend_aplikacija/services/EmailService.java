package org.unibl.etf.projektovanje_softvera.studentshareetf_backend_aplikacija.services;

import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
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

    private static final Logger log = LoggerFactory.getLogger(EmailService.class);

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
            return;
        }
        JavaMailSender mailSender = mailSenderProvider.getIfAvailable();
        if (mailSender != null) {
            sendViaSmtp(mailSender, toEmail, subject, text);
            return;
        }
        log.warn("Slanje emaila nije podešeno, email nije poslan. Primalac: {}, naslov: {}\n{}", toEmail, subject, text);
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

    private void sendViaSmtp(JavaMailSender mailSender, String toEmail, String subject, String text) {
        SimpleMailMessage mailMessage = new SimpleMailMessage();
        mailMessage.setTo(toEmail);
        mailMessage.setSubject(subject);
        mailMessage.setText(text);

        mailSender.send(mailMessage);
    }
}
