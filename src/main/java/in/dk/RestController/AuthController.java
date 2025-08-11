package in.dk.RestController;

import org.springframework.beans.factory.annotation.*;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import in.dk.DTO.AuthDtos;
import in.dk.DTO.AuthDtos.*;
import in.dk.Entity.User;
import in.dk.Repository.UserRepo;
import in.dk.util.JwtUtil;
import jakarta.validation.Valid;

import java.util.Map;

@RestController
@RequestMapping("/auth")
public class AuthController {

    @Autowired private UserRepo userRepo;
    @Autowired private AuthenticationManager authManager;
    @Autowired private JwtUtil jwtUtil;
    @Autowired private PasswordEncoder encoder;

    @PostMapping("/register")
    public ResponseEntity<?> register(@Valid @RequestBody AuthDtos.RegisterRequest req, BindingResult result) {
        if (result.hasErrors()) {
            return ResponseEntity.badRequest().body(result.getAllErrors());
        }

        if (userRepo.findByEmail(req.email()) != null) {
            return ResponseEntity.badRequest().body("Email already registered");
        }

        User user = new User(
            req.name(),
            encoder.encode(req.pass()),
            req.contact(),
            req.email(),
            req.role()
        );

        userRepo.save(user);
        return ResponseEntity.ok("Registration successful");
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@RequestBody AuthRequest req) {
        authManager.authenticate(
            new UsernamePasswordAuthenticationToken(req.email(), req.pass())
        );

        String accessToken = jwtUtil.generateAccessToken(req.email());
        String refreshToken = jwtUtil.generateRefreshToken(req.email());

        return ResponseEntity.ok(new AuthResponse(accessToken, refreshToken));
    }

    @PostMapping("/refresh")
    public ResponseEntity<?> refreshToken(@RequestBody Map<String, String> request) {
        String refreshToken = request.get("refreshToken");
        if (refreshToken == null) {
            return ResponseEntity.badRequest().body("Refresh token is required");
        }
        try {
            String email = jwtUtil.extractEmailFromRefreshToken(refreshToken);
            boolean valid = jwtUtil.validateRefreshToken(refreshToken, email);
            if (!valid) {
                return ResponseEntity.status(401).body("Invalid or expired refresh token");
            }
            String newAccessToken = jwtUtil.generateAccessToken(email);
            return ResponseEntity.ok(Map.of("accessToken", newAccessToken));
        } catch (Exception e) {
            return ResponseEntity.status(401).body("Invalid refresh token");
        }
    }

    @GetMapping("/me")
    public ResponseEntity<User> getCurrentUser(@RequestHeader("Authorization") String authHeader) {
        String token = authHeader.substring(7);
        String email = jwtUtil.extractEmail(token);
        User user = userRepo.findByEmail(email);

        User profile = new User(
            user.getName(),
            user.getPass(),
            user.getContact(),
            user.getEmail(),
            user.getRole()
        );

        return ResponseEntity.ok(profile);
    }
}
