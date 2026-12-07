
package co.edu.uniminuto.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailService {

    private final JavaMailSender mailSender;

    @Value("${app.mail.from}")
    private String sender;

    @Value("${app.password-reset.url}")
    private String resetUrl;

    public EmailService(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    public void sendPasswordReset(
            String email,
            String token) {

        String link = resetUrl + "?token=" + token;

        SimpleMailMessage message =
            new SimpleMailMessage();

        message.setFrom(sender);
        message.setTo(email);

        message.setSubject(
            "EcoUni - Recuperación de contraseña");

        message.setText(
            "Hola,\n\n"
            + "Recibimos una solicitud para recuperar "
            + "tu contraseña.\n\n"
            + "Utiliza el siguiente enlace:\n"
            + link
            + "\n\n"
            + "El enlace tiene una vigencia de 15 minutos.\n"
            + "Si no solicitaste este cambio, "
            + "ignora este mensaje.\n\n"
            + "Equipo EcoUni-Conexión"
        );

        mailSender.send(message);
    }
}
