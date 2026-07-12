package com.example.final_project.config;

import com.example.final_project.handler.SocialSuccessHandler;
import com.example.final_project.service.SocialMemberService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.csrf.CookieCsrfTokenRepository;
import org.springframework.security.web.csrf.CsrfTokenRequestAttributeHandler;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.io.IOException;
import java.util.List;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
@RequiredArgsConstructor
public class SecurityConfig {

  private final SocialMemberService socialMemberService;
  private final SocialSuccessHandler socialSuccessHandler;

  @Value("${frontend.url.user}")
  private String userUrl;

  @Value("${security.cors.allowed-origins:http://localhost:5173,http://localhost:5174}")
  private List<String> allowedOrigins;

  @Value("${security.csrf.cookie-secure:false}")
  private boolean csrfCookieSecure;

  @Bean
  public BCryptPasswordEncoder passwordEncoder() {
    return new BCryptPasswordEncoder();
  }

  @Bean
  public CookieCsrfTokenRepository csrfTokenRepository() {
    CookieCsrfTokenRepository repository = CookieCsrfTokenRepository.withHttpOnlyFalse();
    repository.setCookiePath("/");
    repository.setCookieCustomizer(cookie -> cookie
        .sameSite("Lax")
        .secure(csrfCookieSecure));
    return repository;
  }

  @Bean
  public CorsConfigurationSource corsConfigurationSource() {
    CorsConfiguration configuration = new CorsConfiguration();
    configuration.setAllowedOrigins(allowedOrigins);
    configuration.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
    configuration.setAllowedHeaders(List.of(
        HttpHeaders.ACCEPT,
        HttpHeaders.AUTHORIZATION,
        HttpHeaders.CONTENT_TYPE,
        "X-Requested-With",
        "X-XSRF-TOKEN"
    ));
    configuration.setAllowCredentials(true);
    configuration.setMaxAge(3600L);

    UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
    source.registerCorsConfiguration("/**", configuration);
    return source;
  }

  @Bean
  public SecurityFilterChain filterChain(
      HttpSecurity http,
      CookieCsrfTokenRepository csrfTokenRepository
  ) throws Exception {
    CsrfTokenRequestAttributeHandler csrfRequestHandler = new CsrfTokenRequestAttributeHandler();

    http
        .csrf(csrf -> csrf
            .csrfTokenRepository(csrfTokenRepository)
            .csrfTokenRequestHandler(csrfRequestHandler)
            .ignoringRequestMatchers("/api/payments/portone/webhook")
        )
        .cors(Customizer.withDefaults())
        .securityContext(context -> context.requireExplicitSave(false))
        .authorizeHttpRequests(auth -> auth
            .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
            .requestMatchers("/error", "/oauth2/**", "/login/oauth2/**").permitAll()
            .requestMatchers(HttpMethod.GET,
                "/auth/csrf",
                "/auth/check-username",
                "/auth/docs/**",
                "/api/categories",
                "/api/genders",
                "/api/items",
                "/api/items/**",
                "/uploads/**",
                "/sale/active",
                "/sale/item/**",
                "/notice/popup"
            ).permitAll()
            .requestMatchers(HttpMethod.POST,
                "/auth/login",
                "/auth/signup",
                "/auth/send-email",
                "/auth/verify-code",
                "/api/payments/portone/webhook"
            ).permitAll()
            .requestMatchers(
                "/api/admin/**",
                "/auth/members",
                "/dashboard/**",
                "/statistics/**",
                "/orders/**",
                "/item/**",
                "/color/**",
                "/size/**"
            ).hasRole("ADMIN")
            .requestMatchers(HttpMethod.GET, "/sale", "/notice", "/qna/**").hasRole("ADMIN")
            .requestMatchers(HttpMethod.POST, "/sale/**", "/notice/**").hasRole("ADMIN")
            .requestMatchers(HttpMethod.PUT, "/sale/**", "/notice/**", "/qna/**").hasRole("ADMIN")
            .requestMatchers(HttpMethod.PATCH, "/sale/**").hasRole("ADMIN")
            .requestMatchers(HttpMethod.DELETE, "/sale/**", "/notice/**", "/qna/**").hasRole("ADMIN")
            .requestMatchers(HttpMethod.POST, "/qna").hasAnyRole("USER", "ADMIN")
            .requestMatchers(
                "/auth/load",
                "/auth/logout",
                "/auth/update",
                "/auth/withdraw",
                "/auth/address/**",
                "/api/wishlist/**",
                "/api/orders/**",
                "/api/payment/**"
            ).hasAnyRole("USER", "ADMIN")
            .anyRequest().denyAll()
        )
        .exceptionHandling(exceptions -> exceptions
            .authenticationEntryPoint((request, response, exception) ->
                writeError(response, 401, "Unauthorized"))
            .accessDeniedHandler((request, response, exception) ->
                writeError(response, 403, "Forbidden"))
        )
        .oauth2Login(oauth2 -> oauth2
            .userInfoEndpoint(userInfo -> userInfo.userService(socialMemberService))
            .successHandler(socialSuccessHandler)
            .failureUrl(userUrl + "/login?error")
        )
        .formLogin(AbstractHttpConfigurer::disable)
        .httpBasic(AbstractHttpConfigurer::disable);

    return http.build();
  }

  private static void writeError(
      jakarta.servlet.http.HttpServletResponse response,
      int status,
      String error
  ) throws IOException {
    response.setStatus(status);
    response.setContentType(MediaType.APPLICATION_JSON_VALUE);
    response.getWriter().write("{\"error\":\"%s\"}".formatted(error));
  }
}
