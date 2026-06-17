package com.user_service.config;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.security.Key;
import java.util.*;

@Component
public class JwtConfig {

    @Value("${jwt.secret}")
    private String secret;

    @Value("${jwt.expiration}")
    private long expiration;

    private Key getSigninKey(){
        byte[] kwyBytes = Base64.getDecoder().decode(secret);

        return Keys.hmacShaKeyFor(kwyBytes);
    }


    private Claims extractAllClaims(String token){
        return Jwts.parserBuilder()
                .setSigningKey(getSigninKey())
                .build()
                .parseClaimsJws(token)
                .getBody();
    }

    public String generateToken(String email , String role){
        Map<String, Object> claims = new HashMap<>();
        claims.put("role" , role);

        return Jwts.builder()
                .setClaims(claims)
                .setSubject(email)
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis()+expiration))
                .signWith(getSigninKey(), SignatureAlgorithm.HS256)
                .compact();

    }

    public String extractRole(String token){
        return (String) extractAllClaims(token).get("role");
    }

    public String extractEmail(String token){
        return extractAllClaims(token).getSubject();
    }

    public boolean isValidToken(String token){
        try{
            Claims claim = extractAllClaims(token);
            return !claim.getExpiration()
                    .before(new Date());
        }catch (Exception e){
            return false;
        }
    }


}
