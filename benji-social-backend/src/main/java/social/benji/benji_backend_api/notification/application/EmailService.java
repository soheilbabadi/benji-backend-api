package social.benji.benji_backend_api.notification.application;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

/**
 * Delivers transactional mail through the configured {@link JavaMailSender}.
 *
 * <p>Delivery is synchronous: callers rely on a relay failure surfacing to them
 * rather than silently queueing a message that never arrives.
 */
@Service
public class EmailService {

    private static final Logger log = LoggerFactory.getLogger(EmailService.class);

    private final JavaMailSender mailSender;
    private final String from;

    public EmailService(JavaMailSender mailSender,
                        @Value("${spring.mail.username:}") String from) {
        this.mailSender = mailSender;
        this.from = from;
    }

    /** Sends a one-time passcode to the given address. */
    public void sendOtpMail(String to, String code) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(from);
        message.setTo(to);
        message.setSubject("کد تأیید بنجی");
        message.setText("""
                کد تأیید شما: %s

                این کد مدت‌دار است و تنها یک بار قابل استفاده است.
                در صورتی که شما درخواست این کد را نکرده‌اید، آن را نادیده بگیرید.
                """.formatted(code));

        mailSender.send(message);
        log.debug("OTP mail dispatched to={}", to);
    }
}