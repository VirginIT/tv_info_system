package com.stefas.kr_infochanel.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.security.Key;
import java.util.Date;
import java.util.Map;
import java.util.function.Function;

/**
 * Сервис для работы с JWT токенами.
 * Предоставляет методы для генерации, валидации и извлечения данных из JWT токенов.
 *
 * @author stefas
 */
@Component
public class JwtService {

    private final Key signingKey;
    private final long expirationMs;

    /**
     * Конструктор сервиса JWT.
     *
     * @param secret секретный ключ для подписи токенов (в Base64)
     * @param expirationMs время жизни токена в миллисекундах
     */
    public JwtService(@Value("${app.jwt.secret}") String secret,
                      @Value("${app.jwt.expiration}") long expirationMs) {
        byte[] keyBytes = Decoders.BASE64.decode(secret);
        this.signingKey = Keys.hmacShaKeyFor(keyBytes);
        this.expirationMs = expirationMs;
    }

    /**
     * Генерирует JWT токен для пользователя.
     *
     * @param username имя пользователя
     * @param claims дополнительные claims (например, роль)
     * @return JWT токен в виде строки
     */
    public String generateToken(String username, Map<String, Object> claims) {
        Date now = new Date();
        Date expiry = new Date(now.getTime() + expirationMs);
        return Jwts.builder()
                .setClaims(claims)
                .setSubject(username)
                .setIssuedAt(now)
                .setExpiration(expiry)
                .signWith(signingKey, SignatureAlgorithm.HS256)
                .compact();
    }

    /**
     * Извлекает имя пользователя из JWT токена.
     *
     * @param token JWT токен
     * @return имя пользователя
     */
    public String extractUsername(String token) {
        return extractClaim(token, Claims::getSubject);
    }

    /**
     * Проверяет валидность JWT токена для указанного пользователя.
     *
     * @param token JWT токен
     * @param username имя пользователя для проверки
     * @return true, если токен валиден и принадлежит указанному пользователю
     */
    public boolean isTokenValid(String token, String username) {
        String extractedUsername = extractUsername(token);
        return extractedUsername.equalsIgnoreCase(username) && !isTokenExpired(token);
    }

    /**
     * Извлекает claim из JWT токена с помощью функции-резолвера.
     *
     * @param token JWT токен
     * @param resolver функция для извлечения конкретного claim
     * @param <T> тип возвращаемого значения
     * @return значение claim
     */
    public <T> T extractClaim(String token, Function<Claims, T> resolver) {
        Claims claims = parseToken(token);
        return resolver.apply(claims);
    }

    /**
     * Проверяет, истек ли срок действия токена.
     *
     * @param token JWT токен
     * @return true, если токен истек
     */
    private boolean isTokenExpired(String token) {
        Date expiration = extractClaim(token, Claims::getExpiration);
        return expiration.before(new Date());
    }

    /**
     * Парсит JWT токен и извлекает claims.
     *
     * @param token JWT токен
     * @return объект Claims с данными из токена
     */
    private Claims parseToken(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(signingKey)
                .build()
                .parseClaimsJws(token)
                .getBody();
    }
}


