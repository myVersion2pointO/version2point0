package com.apiGateWay.config;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.annotation.web.reactive.EnableWebFluxSecurity;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.security.web.server.SecurityWebFilterChain;

@Configuration
@EnableWebFluxSecurity
public class SecurityConfig {

    @Bean
    public SecurityWebFilterChain securityWebFilterChain(ServerHttpSecurity http) {

        return http
                //  Disable CSRF (must for APIs)
                .csrf(csrf -> csrf.disable())

                //  Disable default login mechanisms
                .formLogin(form -> form.disable())
                .httpBasic(basic -> basic.disable())

                //  Handle unauthorized & forbidden properly
                .exceptionHandling(ex -> ex
                        .authenticationEntryPoint((exchange, e) -> {
                            exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
                            return exchange.getResponse().setComplete();
                        })
                        .accessDeniedHandler((exchange, e) -> {
                            exchange.getResponse().setStatusCode(HttpStatus.FORBIDDEN);
                            return exchange.getResponse().setComplete();
                        })
                )

                //  Authorization rules
                .authorizeExchange(exchange -> exchange

                        //  Public APIs (login, register etc.)
                        .pathMatchers("/auth/**").permitAll()

                        //  Eureka access
                        .pathMatchers("/eureka/**").permitAll()
                        //  Add product-service endpoints here
                        /*.pathMatchers("/api/product/**").permitAll()*/
                        //  Allow preflight requests
                        .pathMatchers(HttpMethod.OPTIONS).permitAll()

                        //  All other APIs require authentication
                        .anyExchange().authenticated()
                )

                .build();
    }
}