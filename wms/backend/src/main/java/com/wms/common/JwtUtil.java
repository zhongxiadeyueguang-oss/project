package com.wms.common;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

@Component
public class JwtUtil {

    @Value("${wms.jwt.secret}")
    private String secret;

    @Value("${wms.jwt.expire}")
    private long expire;

    private SecretKey key() {
        return Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
    }

    public String create(Long userId, String username, String realName, String role, Long warehouseId,
                         int tokenVersion) {
        Date now = new Date();
        return Jwts.builder()
                .subject(username)
                .claim("uid", userId)
                .claim("name", realName)
                .claim("role", role)
                .claim("wid", warehouseId)
                .claim("tv", tokenVersion)
                .issuedAt(now)
                .expiration(new Date(now.getTime() + expire))
                .signWith(key())
                .compact();
    }

    public AuthContext.LoginUser parse(String token) {
        Claims claims = Jwts.parser().verifyWith(key()).build()
                .parseSignedClaims(token).getPayload();
        Number uid = claims.get("uid", Number.class);
        Number wid = claims.get("wid", Number.class);
        Number tv = claims.get("tv", Number.class);
        return new AuthContext.LoginUser(
                uid == null ? null : uid.longValue(),
                claims.getSubject(),
                claims.get("name", String.class),
                claims.get("role", String.class),
                wid == null ? null : wid.longValue(),
                false,
                tv == null ? 0 : tv.intValue());
    }
}
