package com.wasac.billing.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Mail delivery settings. When mode is {@code auto} and no SMTP password is set,
 * emails are printed to the application log instead of sent (local development).
 */
@ConfigurationProperties(prefix = "app.mail")
public record MailProperties(
        String from,
        String appName,
        /** {@code auto} | {@code smtp} | {@code console} */
        String mode
) {
    public boolean useConsoleDelivery(String smtpPassword) {
        if ("console".equalsIgnoreCase(mode)) {
            return true;
        }
        if ("smtp".equalsIgnoreCase(mode)) {
            return false;
        }
        // auto: console when SMTP is not configured
        return smtpPassword == null || smtpPassword.isBlank();
    }
}
