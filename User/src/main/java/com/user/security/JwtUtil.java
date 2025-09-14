package com.user.security;

import java.nio.charset.StandardCharsets;
import java.util.Collection;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

import javax.crypto.SecretKey;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.stereotype.Component;

import com.user.Model.User;

import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;

@Component
public class JwtUtil {
	private final String jwtSecret = "ThisIsASecretKeyThatIsAtLeast32CharsLong";
		private final long jwtExpirationMs = 86400000; // 1 day
		private SecretKey getSigningKey() {
			byte[] keyBytes = jwtSecret.getBytes(StandardCharsets.UTF_8);
			return Keys.hmacShaKeyFor(keyBytes);
		}
		
	public String generateToken(String username, Collection<? extends GrantedAuthority> authorities, User user) {
		List<String> roles = authorities.stream()
										.map(GrantedAuthority::getAuthority)
										.collect(Collectors.toList());
		return Jwts.builder()
					.setSubject(username)					
					.claim("roles",roles)
					.claim("userId", user.getUserId())
					.claim("email", user.getEmail())
					.setIssuedAt(new Date())
					.setExpiration(new Date(System.currentTimeMillis() + jwtExpirationMs))
					.signWith(getSigningKey(), SignatureAlgorithm.HS256)
					.compact();
	}
	
	public String extractUsername(String token) {
		return Jwts.parserBuilder()
					.setSigningKey(getSigningKey())
					.build()
					.parseClaimsJws (token)
					.getBody()
					.getSubject();

	}
	
	public List<String> extractRoles(String token) {
		return Jwts.parserBuilder()
					.setSigningKey(getSigningKey())
					.build()
					.parseClaimsJws (token)
					.getBody()
					.get("roles",List.class);

	}
	
	public boolean validateToken(String token) {
		try {
			Jwts.parserBuilder()
				.setSigningKey(getSigningKey())
				.build()
				.parseClaimsJws(token);
			return true;
		} catch (JwtException | IllegalArgumentException e) {
			return false;
		}
	}
}