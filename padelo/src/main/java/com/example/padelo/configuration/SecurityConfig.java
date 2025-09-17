package com.example.padelo.configuration;

import java.util.Arrays;

import javax.crypto.spec.SecretKeySpec;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import jakarta.servlet.http.HttpServletResponse;
import lombok.experimental.NonFinal;

@Configuration

public class SecurityConfig {

  @NonFinal
  @Value("${jwt.secert-key}")
  protected String SECRET_KEY;

  protected static final String[] PUBLIC_PATHS = {
      "/data/user/login",
      "/data/user/register",
      "/data/user/introspect",
      "/data/user/reset-password",
      "/data/user/confirm",
      "/data/user/forgot-password",
      "/api/chat/**"
  };
  protected static final String[] PUBLIC_GET_PATHS = {
      "/data/behaviors/races",
      "/data/behaviors/hobbies",
      "/data/behaviors/countries" };

  @Bean
  public SecurityFilterChain filterChain(HttpSecurity httpSecurity) throws Exception {
    httpSecurity
        .cors(cors -> cors.configurationSource(corsConfigurationSource()))
        .authorizeHttpRequests(
            requests -> requests
                .requestMatchers(HttpMethod.POST, PUBLIC_PATHS).permitAll()
                .requestMatchers(HttpMethod.GET, PUBLIC_GET_PATHS).permitAll()
                .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                .requestMatchers("/chat/**").permitAll()
                .requestMatchers("/api/chat/**").permitAll() // Bỏ qua xác thực cho WebSocket
                .anyRequest().authenticated())
        .oauth2ResourceServer(oauth2 -> oauth2
            .jwt(jwtConfigurer -> jwtConfigurer.decoder(jwtDecoder()))
            // Bỏ qua xác thực JWT cho WebSocket
            .authenticationEntryPoint((request, response, authException) -> {
              if (request.getRequestURI().startsWith("/api/chat")) {
                response.setStatus(HttpServletResponse.SC_OK); // Cho phép handshake WebSocket
              } else {
                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
              }
            }));

    httpSecurity.csrf(AbstractHttpConfigurer::disable);
    return httpSecurity.build();
  }

  @Bean
  public JwtDecoder jwtDecoder() {
    SecretKeySpec secretKeySpec = new SecretKeySpec(SECRET_KEY.getBytes(), "HS512");
    return NimbusJwtDecoder.withSecretKey(secretKeySpec)
        .macAlgorithm(MacAlgorithm.HS512)
        .build();
  }

  @Bean
  public CorsConfigurationSource corsConfigurationSource() {
    CorsConfiguration configuration = new CorsConfiguration();
    configuration.setAllowedOrigins(Arrays.asList("http://localhost:3000", "http://localhost:5500",
        "https://44e2a7c24adf.ngrok-free.app"));
    configuration.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "DELETE", "OPTIONS"));
    configuration.setAllowedHeaders(Arrays.asList("*"));
    configuration.setAllowCredentials(true);
    UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
    source.registerCorsConfiguration("/**", configuration);
    return source;
  }

}
