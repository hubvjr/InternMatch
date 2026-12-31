package com.internmatch.util;

import com.internmatch.dao.PasswordResetDAO;
import java.security.SecureRandom;
import java.sql.SQLException;
import javax.mail.MessagingException;
import javax.servlet.ServletContext;
import org.mindrot.jbcrypt.BCrypt;

public class OtpService {

    public static final int EXPIRY_MINUTES = 10;
    public static final int MAX_ATTEMPTS = 5;
    public static final int RESEND_SECONDS = 60;

    private static final SecureRandom RNG = new SecureRandom();

    /** Creates a new 6-digit OTP, stores its hash and emails it to the user. */
    public static void createAndSend(int userId, String email, ServletContext ctx) throws SQLException {
        String otp = String.format("%06d", RNG.nextInt(1_000_000));
        PasswordResetDAO dao = new PasswordResetDAO();
        dao.invalidateAll(userId);
        dao.create(userId, BCrypt.hashpw(otp, BCrypt.gensalt(10)), EXPIRY_MINUTES);

        String body = "Hello,\n\n"
                + "Your InternMatch password reset code is: " + otp + "\n\n"
                + "This code expires in " + EXPIRY_MINUTES + " minutes. "
                + "If you did not request a password reset, you can ignore this email.\n\n"
                + "InternMatch";
        try {
            EmailUtil.send(email, "InternMatch password reset code", body);
        } catch (MessagingException e) {
            // Logged on the server only, so the page message stays the same for every email.
            ctx.log("Failed to send OTP email to user " + userId, e);
        }
    }
}