package tr.gov.egm.service;

import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Base64;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.transaction.Transactional;
import tr.gov.egm.entity.RefreshToken;
import tr.gov.egm.repository.PersonelRepository;
import tr.gov.egm.repository.RefreshTokenRepository;
import tr.gov.egm.util.OtelUser;
import tr.gov.egm.util.TokenHasher;

@Service
public class LoginService {

	public record LoginResponse(String accessToken, String username, List<String> roles) {
	}

	@Autowired
	private PersonelRepository personelRepository;
	@Autowired
	private RefreshTokenRepository refreshTokenRepository;
	@Autowired
	private PasswordEncoder encoder;
	@Autowired
	private JwtService jwtService;
	@Autowired
	private TokenHasher tokenHasher;

	@Transactional
	public LoginResponse login(String adi, String rawPassword, HttpServletResponse res, String ip, String ua)
			throws Exception {
		var personel = personelRepository.findByAdi(adi)
				.orElseThrow(() -> new BadCredentialsException("Bad credentials"));
		if (!encoder.matches(rawPassword, personel.getSifre()))
			throw new BadCredentialsException("Bad credentials");

		var access = jwtService.generateAccessToken(new OtelUser(personel.getAdi(), personel.getSifre(),
				personel.getPersonelRols().stream().map(r -> new SimpleGrantedAuthority(r.getRol().getAdi())).toList(),
				personel.getOteller().stream().map(o -> o.getId()).toList()));

		// create opaque refresh token and store hashed
		var rawRefresh = newTokenValue();
		var rt = new RefreshToken();
		rt.setPersonel(personel);
		rt.setTokenHash(tokenHasher.hash(rawRefresh));
		rt.setFamilyId(UUID.randomUUID().toString());
		rt.setExpiresAt(Instant.now().plus(30, ChronoUnit.DAYS));
		rt.setCreatedByIp(ip);
		rt.setUserAgent(ua);
		refreshTokenRepository.save(rt);

		setRefreshCookie(res, rawRefresh);

		return new LoginResponse(access, personel.getAdi(),
				personel.getPersonelRols().stream().map(r -> r.getRol().getAdi()).toList());
	}

	public LoginResponse refresh(String rawTokenFromCookie, HttpServletRequest req, HttpServletResponse res)
			throws Exception {
		List<RefreshToken> rtoken = refreshTokenRepository.findValidByNotExpired(Instant.now());
		Optional<RefreshToken> x = rtoken.stream()
				.filter(rt -> !rt.isRevoked() && tokenHasher.matches(rawTokenFromCookie, rt.getTokenHash()))
				.findFirst();
		var match = x.orElseThrow(() -> new BadCredentialsException("Invalid refresh"));

		// reuse detection
		if (match.isRevoked()) {
			revokeFamily(match.getFamilyId()); // possible theft
			throw new BadCredentialsException("Token reuse detected");
		}
		if (match.getExpiresAt().isBefore(Instant.now()))
			throw new BadCredentialsException("Expired");

		// rotate
		match.setRevoked(true);
		refreshTokenRepository.save(match);

		var personel = match.getPersonel();
		var access = jwtService.generateAccessToken(new OtelUser(personel.getAdi(), personel.getSifre(),
				personel.getPersonelRols().stream().map(r -> new SimpleGrantedAuthority(r.getRol().getAdi())).toList(),
				personel.getOteller().stream().map(o -> o.getId()).toList()));

		var rawNew = newTokenValue();
		var newRt = new RefreshToken();
		newRt.setPersonel(personel);
		newRt.setTokenHash(tokenHasher.hash(rawNew));
		newRt.setFamilyId(match.getFamilyId());
		newRt.setExpiresAt(Instant.now().plus(30, ChronoUnit.DAYS));
		newRt.setCreatedByIp(req.getRemoteAddr());
		newRt.setUserAgent(req.getHeader("User-Agent"));
		refreshTokenRepository.save(newRt);

		match.setReplacedByTokenId(newRt.getId());
		refreshTokenRepository.save(match);

		setRefreshCookie(res, rawNew);

		return new LoginResponse(access, personel.getAdi(),
				personel.getPersonelRols().stream().map(r -> r.getRol().getAdi()).toList());
	}

	public void logout(String rawTokenFromCookie, HttpServletResponse res) {
		// revoke just this family (or all families for user, your choice)
		refreshTokenRepository.findAll().forEach(rt -> {
			if (encoder.matches(rawTokenFromCookie, rt.getTokenHash())) {
				revokeFamily(rt.getFamilyId());
			}
		});
		clearRefreshCookie(res);
	}

	private void revokeFamily(String familyId) {
		refreshTokenRepository.revokeFamily(familyId); // implement update query to mark revoked=true
	}

	private static String newTokenValue() {
		byte[] b = new byte[64];
		new SecureRandom().nextBytes(b);
		return Base64.getUrlEncoder().withoutPadding().encodeToString(b);
	}

	private void setRefreshCookie(HttpServletResponse res, String rawValue) {
		ResponseCookie cookie = ResponseCookie.from("refresh_token", rawValue).httpOnly(true).secure(true)
				.sameSite("None").path("/api/v1/auth/") // only refresh endpoint reads it
				.maxAge(Duration.ofDays(30)).build();
		res.addHeader(HttpHeaders.SET_COOKIE, cookie.toString());
	}

	private void clearRefreshCookie(HttpServletResponse res) {
		ResponseCookie cookie = ResponseCookie.from("refresh_token", "").httpOnly(true).secure(true).sameSite("None")
				.path("/api/auth/").maxAge(0).build();
		res.addHeader(HttpHeaders.SET_COOKIE, cookie.toString());
	}
}
