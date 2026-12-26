package com.opencart.automation.exceptions;

import org.testng.SkipException;

/**
 * Thrown when the target host presents a bot/human-verification gate (e.g., Cloudflare Turnstile or CAPTCHA).
 * Extends {@link SkipException} so automated suites skip cleanly rather than attempting to bypass protections.
 */
public class BotChallengeDetectedException extends SkipException {

    public BotChallengeDetectedException(String message) {
        super(message);
    }
}
