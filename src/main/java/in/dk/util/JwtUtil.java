package in.dk.util;

import java.util.Date;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;

@Component
public class JwtUtil {

	@Value("${jwt.access.secret}")
	private String accessTokenSecret;

	@Value("${jwt.refresh.secret}")
	private String refreshTokenSecret;

	@Value("${jwt.access.expiration}")
	private long accessTokenExpirationMs;

	@Value("${jwt.refresh.expiration}")
	private long refreshTokenExpirationMs;

	public String generateAccessToken(String email) {
		return Jwts.builder()
				.setSubject(email)
				.setIssuedAt(new Date())
				.setExpiration(new Date(System.currentTimeMillis() + accessTokenExpirationMs))
				.signWith(SignatureAlgorithm.HS256, accessTokenSecret)
				.compact();
	}

	public String generateRefreshToken(String email) {
		return Jwts.builder()
				.setSubject(email)
				.setIssuedAt(new Date())
				.setExpiration(new Date(System.currentTimeMillis() + refreshTokenExpirationMs))
				.signWith(SignatureAlgorithm.HS256, refreshTokenSecret)
				.compact();
	}

	public String extractEmail(String token) {
		return Jwts.parser()
				.setSigningKey(accessTokenSecret)
				.parseClaimsJws(token)
				.getBody()
				.getSubject();
	}

	public String extractEmailFromRefreshToken(String token) {
		return Jwts.parser()
				.setSigningKey(refreshTokenSecret)
				.parseClaimsJws(token)
				.getBody()
				.getSubject();
	}

	public boolean validateToken(String token, UserDetails ud) {
		String email = extractEmail(token);
		return email.equals(ud.getUsername()) && !isTokenExpired(token, accessTokenSecret);
	}

	public boolean validateRefreshToken(String token, String email) {
		String tokenEmail = extractEmailFromRefreshToken(token);
		return tokenEmail.equals(email) && !isTokenExpired(token, refreshTokenSecret);
	}

	private boolean isTokenExpired(String token, String secret) {
		Date expiry = Jwts.parser()
				.setSigningKey(secret)
				.parseClaimsJws(token)
				.getBody()
				.getExpiration();
		return expiry.before(new Date());
	}
}
