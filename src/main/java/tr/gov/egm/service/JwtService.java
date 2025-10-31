package tr.gov.egm.service;

import java.time.Duration;
import java.time.Instant;
import java.util.Date;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jws;
import io.jsonwebtoken.Jwts;
import tr.gov.egm.util.OtelUser;

@Service
public class JwtService {
	@Autowired
	private SecurityService securityService;
	private Duration ttl;

	public JwtService(@Value("${security.jwt.ttl}") int ttlDuration) throws Exception {
		ttl = Duration.ofMinutes(ttlDuration);
		// ttl = Duration.ofSeconds(2);
	}

	public String generateAccessToken(UserDetails user) throws Exception {
		Instant now = Instant.now();
		return Jwts.builder().id(UUID.randomUUID().toString()) // jti (setId -> id)
				.issuer("login") // setIssuer -> issuer
				.subject(user.getUsername()) // setSubject -> subject
				.claim("roller", user.getAuthorities().stream().map(GrantedAuthority::getAuthority).toList())
				.claim("otel", ((OtelUser) user).getOtelId()) // oteller
				.issuedAt(Date.from(now)) // setIssuedAt -> issuedAt
				.expiration(Date.from(now.plus(ttl))) // setExpiration -> expiration
				.signWith(securityService.getPrivateKey(), Jwts.SIG.RS256) // SignatureAlgorithm.RS256 yerine
				.compact();
	}

	public Jws<Claims> parse(String token) throws Exception {
		return Jwts.parser().verifyWith(securityService.getPublicKey()).build().parseSignedClaims(token);
	}

}
