package civicai.backend.com.util;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

@Component
public class NotificationService {

    private static final Logger log = LoggerFactory.getLogger(NotificationService.class);

    private final ObjectProvider<JavaMailSender> mailSender;
    private final boolean enabled;
    private final String from;

    public NotificationService(ObjectProvider<JavaMailSender> mailSender,
                               @Value("${app.mail.enabled:false}") boolean enabled,
                               @Value("${app.mail.from:no-reply@civicai.com}") String from) {
        this.mailSender = mailSender;
        this.enabled = enabled;
        this.from = from;
    }

    @Async
    public void statusChanged(String to, Long complaintId, String title,
                              String oldStatus, String newStatus, String note) {
        log.info("statusChanged called: to={}, enabled={}", to, enabled);
        if (to == null || !to.contains("@")) return;

        String body = "Hello,\n\nYour complaint #" + complaintId + " (\"" + title + "\") "
                + "changed from " + oldStatus + " to " + newStatus + "."
                + (note != null && !note.isBlank() ? "\n\nNote from the team: " + note : "")
                + "\n\nCivicAI";

        if (!enabled) {
            log.info("[mail disabled] would send to {}: {} -> {}", to, oldStatus, newStatus);
            return;
        }
        try {
            SimpleMailMessage msg = new SimpleMailMessage();
            msg.setFrom(from);
            msg.setTo(to);
            msg.setSubject("Complaint #" + complaintId + " is now " + newStatus);
            msg.setText(body);
            JavaMailSender sender = mailSender.getIfAvailable();
            if (sender == null) {
                log.warn("No JavaMailSender configured; email not sent");
                return;
            }
            sender.send(msg);
            log.info("Email sent to {}", to);
        } catch (Exception e) {
            log.warn("Could not send email to {}: {}", to, e.getMessage());
        }
    }
}