package com.orderflow.api_gateway.filter;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;   // NOT lombok.Value
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.HttpCookie;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;

@Component
public class JwtAuthenticationFilter implements GlobalFilter, Ordered {

    private final SecretKey key;
    private final String cookieName;

    public JwtAuthenticationFilter(@Value("${jwt.secret}") String secret,
                                   @Value("${auth.cookie-name:access_token}") String cookieName) {
        this.key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        this.cookieName = cookieName;
    }

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        ServerHttpRequest request = exchange.getRequest();

        // let CORS preflight through
        if (request.getMethod() == HttpMethod.OPTIONS) {
            return chain.filter(exchange);
        }

        // public endpoints: login/register/logout, and browsing products
        if (isPublic(request)) {
            return chain.filter(stripIdentityHeaders(exchange));
        }

        String token = extractToken(request);
        if (token == null) {
            return error(exchange, HttpStatus.UNAUTHORIZED, "Not authenticated");
        }

        Claims claims;
        try {
            claims = Jwts.parser().verifyWith(key).build()
                    .parseSignedClaims(token)
                    .getPayload();
        } catch (JwtException | IllegalArgumentException e) {
            return error(exchange, HttpStatus.UNAUTHORIZED, "Invalid or expired token");
        }

        String userId = claims.getSubject();
        String role = claims.get("role", String.class);

        if (requiresAdmin(request) && !"ADMIN".equals(role)) {
            return error(exchange, HttpStatus.FORBIDDEN, "Admin access required");
        }

        // overwrite any identity headers the client sent with the verified values
        ServerHttpRequest mutated = request.mutate()
                .headers(h -> {
                    h.remove("X-User-Id");
                    h.remove("X-User-Role");
                    h.add("X-User-Id", userId);
                    h.add("X-User-Role", role);
                })
                .build();
        return chain.filter(exchange.mutate().request(mutated).build());
    }

    // the Authorization header first (Postman, scripts), then the HttpOnly cookie (browser)
    private String extractToken(ServerHttpRequest request) {
        String authHeader = request.getHeaders().getFirst("Authorization");
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            return authHeader.substring(7);
        }
        HttpCookie cookie = request.getCookies().getFirst(cookieName);
        return cookie != null ? cookie.getValue() : null;
    }

    private boolean isPublic(ServerHttpRequest request) {
        String path = request.getURI().getPath();
        if (path.equals("/api/auth/me")) {
            return false;                       // needs a logged-in user
        }
        if (path.startsWith("/api/auth/")) {
            return true;
        }
        return request.getMethod() == HttpMethod.GET && path.startsWith("/api/products");
    }

    private boolean requiresAdmin(ServerHttpRequest request) {
        String path = request.getURI().getPath();
        return path.startsWith("/api/products") && request.getMethod() != HttpMethod.GET;
    }

    // public requests must not be able to smuggle in a fake identity either
    private ServerWebExchange stripIdentityHeaders(ServerWebExchange exchange) {
        ServerHttpRequest cleaned = exchange.getRequest().mutate()
                .headers(h -> {
                    h.remove("X-User-Id");
                    h.remove("X-User-Role");
                })
                .build();
        return exchange.mutate().request(cleaned).build();
    }

    private Mono<Void> error(ServerWebExchange exchange, HttpStatus status, String message) {
        ServerHttpResponse response = exchange.getResponse();
        response.setStatusCode(status);
        response.getHeaders().setContentType(MediaType.APPLICATION_JSON);
        byte[] body = ("{\"status\":" + status.value() + ",\"message\":\"" + message + "\"}")
                .getBytes(StandardCharsets.UTF_8);
        return response.writeWith(Mono.just(response.bufferFactory().wrap(body)));
    }

    @Override
    public int getOrder() {
        return -1;   // run before the routing filters
    }
}