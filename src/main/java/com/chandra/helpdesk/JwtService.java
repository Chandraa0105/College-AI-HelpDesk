package com.chandra.helpdesk;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

@Service
public class JwtService {
    private final SecretKey key;

    public JwtService(@Value("${jwt.secret}") String secret) {
        key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
    }

    public String create(String username) {
        return Jwts.builder().subject(username)
                .expiration(new Date(System.currentTimeMillis() + 3_600_000))
                .signWith(key).compact();
    }

    public String username(String header) {
        try {
            return Jwts.parser().verifyWith(key).build()
                    .parseSignedClaims(header.substring(7)).getPayload().getSubject();
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Please log in");
        }
    }
}
