package com.work.project.util;

import com.work.project.bean.User;
import io.jsonwebtoken.Jws;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Component;
import java.security.Key;
import java.util.Date;
import io.jsonwebtoken.Claims;

@Component
public class JwtUtil {


    private static final String SECRET_KEY_VALUE = "dijdsoajdalskdjqlwiue9o1284r81045ndjksaka12890edhasxmalse-01239-12aosxjalsjxlqs9172e9hxiuashdiqwj";
    private static final Key SECRET_KEY = Keys.hmacShaKeyFor(SECRET_KEY_VALUE.getBytes());
    private static final long EXPIRATION_TIME = 24 * 60 * 60 * 1000; // 24 hours

    public String generateToken(User user) {
        return Jwts.builder()
                .setSubject(user.getId().toString())
                .claim("user_id", user.getId())
                .claim("user_name", user.getUser_name())
                .claim("role_id", user.getRole_id())
                .claim("avatar", user.getAvatar())
                .claim("is_super", user.getIs_super())
                .claim("email", user.getEmail())
                .claim("phone", user.getPhone())
                .setExpiration(new Date(System.currentTimeMillis() + EXPIRATION_TIME))
                .signWith(SECRET_KEY)
                .compact();
    }

    public Claims parseToken(String token) {
        System.out.println(SECRET_KEY);
        try {
            Jws<Claims> claimsJws = Jwts.parser()
                    .setSigningKey(SECRET_KEY)
                    .setAllowedClockSkewSeconds(30) // 允许的时钟偏移秒数
                    .parseClaimsJws(token);
            return claimsJws.getBody();
        } catch (Exception e) {
            // The token is invalid or has expired
            return null;
        }
    }
}
