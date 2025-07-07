package com.sip.xsupply.email;

import com.sip.xsupply.email.enums.EmailTemplateName;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.ClassPathResource;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.thymeleaf.spring6.SpringTemplateEngine;
import org.thymeleaf.context.Context;

import java.io.UnsupportedEncodingException;
import java.util.List;
import java.util.Map;

import static org.springframework.mail.javamail.MimeMessageHelper.MULTIPART_MODE_MIXED;
import static java.nio.charset.StandardCharsets.UTF_8;

@Service
@Slf4j
@RequiredArgsConstructor

public class EmailService {
    private final JavaMailSender mailSender;
    private final SpringTemplateEngine templateEngine;



@Async
public void sendEmail(
        String to,
        EmailTemplateName emailTemplate,
        String subject,
        Map<String, Object> properties // Ajout d'un paramètre pour les propriétés dynamiques
) throws MessagingException, UnsupportedEncodingException {
    String templateName;
    if (emailTemplate == null) {
        templateName = "confirm-email";
    } else {
        templateName = emailTemplate.getName();
    }
    MimeMessage mimeMessage = mailSender.createMimeMessage();
    MimeMessageHelper helper = new MimeMessageHelper(
            mimeMessage,
            MULTIPART_MODE_MIXED,
            UTF_8.name()
    );

    Context context = new Context();
    context.setVariables(properties); // Utilisation des propriétés dynamiques

    helper.setFrom(new InternetAddress("support2@smart-it-partner.com", "XSupplY", "UTF-8"));
    helper.setTo(to);
    helper.setSubject(subject);

    String template = templateEngine.process(templateName, context);

    helper.setText(template, true);
   // helper.addInline("xsupplyLogo", Paths.get("src/main/resources/static/xsupply.png").toFile());
    helper.addInline("xsupplyLogo", new ClassPathResource("static/xsupply.png"));


    mailSender.send(mimeMessage);
}








}
