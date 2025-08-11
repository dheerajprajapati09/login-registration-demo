package in.dk.Service;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

import org.springframework.beans.factory.annotation.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import in.dk.Entity.*;
import in.dk.Entity.User;
import in.dk.Repository.*;
import in.dk.Repository.UserRepo;

@Service
public class PasswordResetService {

    @Autowired
    private UserRepo userRepository;

    @Autowired
    private PasswordResetRepo tokenRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private EmailService emailService;  

    @Value("${app.reset.token.expiration-minutes:30}")
    private int expirationMinutes;

    public String createPasswordResetToken(String email) {
        User user = userRepository.findByEmail(email);
        if (user == null) {
            throw new IllegalArgumentException("User with email not found");
        }

        String token = UUID.randomUUID().toString();
        LocalDateTime expiryDate = LocalDateTime.now().plusMinutes(expirationMinutes);

        PasswordReset resetToken = new PasswordReset(token, user, expiryDate);
        tokenRepository.save(resetToken);

     
        String resetLink = "http://localhost:9090/auth/reset-password?token=" + token;
        emailService.sendEmail(user.getEmail(), "Password Reset Request", "Click here to reset: " + resetLink);

        return token;
    }


    public void resetPassword(String token, String newPassword) {
        Optional<PasswordReset> optToken = tokenRepository.findByToken(token);
        if (!optToken.isPresent()) {
            throw new IllegalArgumentException("Invalid token");
        }
        PasswordReset resetToken = optToken.get();

        if (resetToken.isExpired()) {
            throw new IllegalArgumentException("Token expired");
        }
        if (resetToken.isUsed()) {
            throw new IllegalArgumentException("Token already used");
        }

        User user = resetToken.getUser();
        user.setPass(passwordEncoder.encode(newPassword));
        userRepository.save(user);

        resetToken.setUsed(true);
        tokenRepository.save(resetToken);
    }

    public boolean isTokenValid(String token) {
        Optional<PasswordReset> optToken = tokenRepository.findByToken(token);
        return optToken.isPresent() && !optToken.get().isExpired() && !optToken.get().isUsed();
    }
}
