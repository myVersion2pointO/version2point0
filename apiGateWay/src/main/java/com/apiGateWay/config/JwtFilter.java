package com.apiGateWay.config;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import reactor.core.publisher.Mono;

import java.util.List;

@Component
public class JwtFilter implements GlobalFilter, Ordered {

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private RedisTemplate<String, String> redisTemplate;

    //  PUBLIC APIs (NO AUTH REQUIRED)
    private static final List<String> PUBLIC_URLS = List.of(
            "/auth/login",
            "/auth/register",
            "/eureka"
    );

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        String path = exchange.getRequest().getURI().getPath();
        //  Allow public endpoints
        if (isPublicEndpoint(path)) {
            return chain.filter(exchange);
        }
        //  Get Authorization Header
        String header = exchange.getRequest().getHeaders().getFirst("Authorization");
        if (header == null || !header.startsWith("Bearer ")) {
            return unauthorized(exchange);
        }
        String token = header.substring(7);
        try {
            //  Extract username
            String username = jwtUtil.extractUsername(token);
            // Check Redis (token exists or not)
            String storedUser = redisTemplate.opsForValue().get(token);

            if (storedUser == null) {
                return unauthorized(exchange); // token expired / logout
            }

            //  Validate token
            if (!jwtUtil.validateToken(token, username)) {
                return unauthorized(exchange);
            }

        } catch (Exception e) {
            return unauthorized(exchange);
        }

        return chain.filter(exchange);
    }

    // Check public endpoints
    private boolean isPublicEndpoint(String path) {
        return PUBLIC_URLS.stream().anyMatch(path::startsWith);
    }

    private Mono<Void> unauthorized(ServerWebExchange exchange) {
        exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
        return exchange.getResponse().setComplete();
    }

    @Override
    public int getOrder() {
        return -1;
    }
}