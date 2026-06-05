package com.wasac.billing.service.mail;

import com.wasac.billing.config.MailProperties;
import com.wasac.billing.enums.OtpPurpose;
import jakarta.annotation.PostConstruct;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import java.math.BigDecimal;
import java.time.Year;
import java.util.HashMap;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

/** Sends HTML transactional emails using Thymeleaf templates. */
@Service
@RequiredArgsConstructor
@Slf4j
public class MailService {

    private final JavaMailSender mailSender;
    private final TemplateEngine templateEngine;
    private final MailProperties mailProperties;

    @Value("${app.base-url}")
    private String baseUrl;

    @Value("${spring.mail.password:}")
    private String smtpPassword;

    private boolean consoleDelivery;

    @PostConstruct
    void initDeliveryMode() {
        consoleDelivery = mailProperties.useConsoleDelivery(smtpPassword);
        if (consoleDelivery) {
            log.warn(
                    "Mail delivery: CONSOLE mode — emails are logged, not sent via SMTP. "
                            + "Set MAIL_USERNAME + MAIL_PASSWORD and app.mail.mode=smtp for production.");
        } else {
            log.info("Mail delivery: SMTP mode ({})", mailProperties.mode());
        }
    }

    public void sendWelcomeEmail(String to, String firstName) {
        sendHtml(
                to,
                "Welcome to " + mailProperties.appName(),
                "mail/welcome",
                baseVars(firstName, 0, Map.of(
                        "email", to,
                        "loginUrl", baseUrl + "/swagger-ui.html")));
        log.info("Welcome email dispatched to {}", to);
    }

    public void sendOtpEmail(
            String to, String firstName, String otpCode, OtpPurpose purpose, long expirationMinutes) {
        String template = switch (purpose) {
            case EMAIL_VERIFICATION -> "mail/verify-email-otp";
            case LOGIN -> "mail/otp-login";
            case PASSWORD_RESET -> "mail/otp-password-reset";
        };
        String subject = switch (purpose) {
            case EMAIL_VERIFICATION -> "Verify your email — " + mailProperties.appName();
            case LOGIN -> "Your login code — " + mailProperties.appName();
            case PASSWORD_RESET -> "Password reset code — " + mailProperties.appName();
        };

        sendHtml(
                to,
                subject,
                template,
                baseVars(firstName, expirationMinutes, Map.of("otpCode", otpCode)));
        log.info("OTP email dispatched to {} for purpose {}", to, purpose);
    }

    public void sendPasswordResetEmail(String to, String firstName, String resetUrl, long expirationMinutes) {
        sendHtml(
                to,
                "Reset your password — " + mailProperties.appName(),
                "mail/password-reset",
                baseVars(firstName, expirationMinutes, Map.of("actionUrl", resetUrl)));
        log.info("Password reset email dispatched to {}", to);
    }

    public void sendBillGeneratedEmail(
            String to,
            String customerName,
            String billingPeriod,
            BigDecimal totalAmount,
            BigDecimal outstandingBalance) {
        sendBillingEmail(
                to,
                "Your utility bill — " + billingPeriod,
                "mail/bill-generated",
                customerName,
                billingPeriod,
                Map.of(
                        "totalAmount", formatAmount(totalAmount),
                        "outstandingBalance", formatAmount(outstandingBalance)));
    }

    public void sendPaymentCompleteEmail(
            String to,
            String customerName,
            String billingPeriod,
            BigDecimal totalAmount,
            BigDecimal amountPaid) {
        sendBillingEmail(
                to,
                "Payment received — " + billingPeriod,
                "mail/payment-complete",
                customerName,
                billingPeriod,
                Map.of(
                        "totalAmount", formatAmount(totalAmount),
                        "amountPaid", formatAmount(amountPaid)));
    }

    private void sendBillingEmail(
            String to,
            String subject,
            String template,
            String customerName,
            String billingPeriod,
            Map<String, Object> extra) {
        try {
            Map<String, Object> vars = baseVars(customerName, 0, extra);
            vars.put("customerName", customerName);
            vars.put("billingPeriod", billingPeriod);
            sendHtml(to, subject, template, vars);
            log.info("Billing email dispatched to {} ({})", to, subject);
        } catch (RuntimeException ex) {
            log.error("Failed to send billing email to {} ({}): {}", to, subject, ex.getMessage());
        }
    }

    private static String formatAmount(BigDecimal amount) {
        return amount.setScale(2, java.math.RoundingMode.HALF_UP) + " FRW";
    }

    private Map<String, Object> baseVars(String firstName, long expirationMinutes, Map<String, Object> extra) {
        Map<String, Object> vars = new HashMap<>();
        vars.put("firstName", firstName);
        vars.put("appName", mailProperties.appName());
        vars.put("year", Year.now().getValue());
        if (expirationMinutes > 0) {
            vars.put("expirationMinutes", expirationMinutes);
        }
        vars.putAll(extra);
        return vars;
    }

    private void sendHtml(String to, String subject, String template, Map<String, Object> variables) {
        Context context = new Context();
        context.setVariables(variables);
        String html = templateEngine.process(template, context);

        if (consoleDelivery) {
            logConsoleEmail(to, subject, variables, html);
            return;
        }

        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
            helper.setFrom(mailProperties.from());
            helper.setTo(to);
            helper.setSubject(subject);
            helper.setText(html, true);
            mailSender.send(message);
        } catch (MessagingException e) {
            throw new IllegalStateException("Failed to send email to " + to, e);
        }
    }

    private void logConsoleEmail(String to, String subject, Map<String, Object> variables, String html) {
        StringBuilder sb = new StringBuilder();
        sb.append("\n========== EMAIL (console mode — not sent via SMTP) ==========\n");
        sb.append("To      : ").append(to).append('\n');
        sb.append("From    : ").append(mailProperties.from()).append('\n');
        sb.append("Subject : ").append(subject).append('\n');
        if (variables.containsKey("otpCode")) {
            sb.append("OTP     : ").append(variables.get("otpCode")).append('\n');
        }
        if (variables.containsKey("actionUrl")) {
            sb.append("Link    : ").append(variables.get("actionUrl")).append('\n');
        }
        sb.append("--- HTML preview (first 400 chars) ---\n");
        sb.append(html.length() > 400 ? html.substring(0, 400) + "..." : html);
        sb.append("\n===============================================================\n");
        log.info(sb.toString());
    }
}
