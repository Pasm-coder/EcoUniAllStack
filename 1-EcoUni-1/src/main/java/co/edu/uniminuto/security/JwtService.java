
package co.edu.uniminuto.security;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;

import javax.crypto.SecretKey;
import javax.crypto.Mac;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Base64;
import java.util.Date;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class JwtService {

    private final SecretKey key;
    private final long expiration;

    public JwtService(
            @Value("${app.jwt.secret}") String secret,
            @Value("${app.jwt.expiration}") long expiration) {

        this.key = Keys.hmacShaKeyFor(
            Decoders.BASE64.decode(secret));

        this.expiration = expiration;
    }

    public String generateToken(
            Long userId, String passwordHash) {

        long now = System.currentTimeMillis();

        return Jwts.builder()
            .subject(userId.toString())
            .claim("pv", passwordVersion(passwordHash))
            .issuedAt(new Date(now))
            .expiration(new Date(now + expiration))
            .signWith(key)
            .compact();
    }

    private Claims claims(String token) {

        return Jwts.parser()
            .verifyWith(key)
            .build()
            .parseSignedClaims(token)
            .getPayload();
    }

    public Long extractUserId(String token) {

        return Long.valueOf(claims(token).getSubject());
    }

    public boolean matchesPassword(
            String token, String passwordHash) {

        String version = claims(token)
            .get("pv", String.class);

        if (version == null) {
            return false;
        }

        return MessageDigest.isEqual(
            version.getBytes(StandardCharsets.UTF_8),
            passwordVersion(passwordHash)
                .getBytes(StandardCharsets.UTF_8)
        );
    }

    private String passwordVersion(String passwordHash) {

        try {
            Mac mac = Mac.getInstance("HmacSHA256");

            mac.init(new javax.crypto.spec.SecretKeySpec(
                key.getEncoded(), "HmacSHA256"));

            byte[] result = mac.doFinal(
                ("password-version:" + passwordHash)
                    .getBytes(StandardCharsets.UTF_8));

            return Base64.getUrlEncoder()
                .withoutPadding()
                .encodeToString(result);

        } catch (Exception ex) {
            throw new IllegalStateException(
                "Error al validar la sesión", ex);
        }
    }
}
