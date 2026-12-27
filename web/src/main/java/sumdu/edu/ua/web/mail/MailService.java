package sumdu.edu.ua.web.mail;

import jakarta.mail.internet.MimeMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import sumdu.edu.ua.core.domain.Book;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;

@Service
public class MailService {

    private static final Logger log = LoggerFactory.getLogger(MailService.class);

    private final JavaMailSender mailSender;
    private final EmailTemplateProcessor templateProcessor;

    @Value("${spring.mail.host:}")
    private String mailHost;

    @Value("${app.base-url}")
    private String baseUrl;

    @Value("${app.mail.admin:}")
    private String adminEmail;

    @Value("${app.mail.from:noreply@bookapp.local}")
    private String fromAddress;

    public MailService(JavaMailSender mailSender,
                       EmailTemplateProcessor templateProcessor) {
        this.mailSender = mailSender;
        this.templateProcessor = templateProcessor;
    }

    public void sendNewBookEmail(Book book) {
        if (mailHost.isBlank() || adminEmail.isBlank()) {
            log.info("Email is not configured, notification about book {} skipped", book.getId());
            return;
        }
        Map<String, Object> model = new HashMap<>();
        model.put("id", book.getId());
        model.put("baseUrl", baseUrl);
        model.put("title", book.getTitle());
        model.put("author", book.getAuthor());
        model.put("year", book.getPubYear());
        model.put("added", new Date());

        String html = templateProcessor.processTemplate("new_book.ftl", model);

        sendHtml(adminEmail, "Нова книга в каталозі: " + book.getTitle(), html);
    }

    public void sendHtml(String to, String subject, String html) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper =
                    new MimeMessageHelper(message, true, "UTF-8");
            helper.setTo(to);
            helper.setSubject(subject);
            helper.setText(html, true);
            helper.setFrom(fromAddress);

            mailSender.send(message);
            log.info("Email sent to {} with subject '{}'", to, subject);
        } catch (Exception e) {
            log.error("Failed to send email to {}", to, e);
            throw new RuntimeException("Cannot send email", e);
        }
    }
}