//package com.fernirx.music_service.configuration;
//
//import com.fernirx.music_service.enums.Role;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.context.annotation.Bean;
//import org.springframework.context.annotation.Configuration;
//import org.springframework.http.HttpMethod;
//import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
//import org.springframework.security.config.annotation.web.builders.HttpSecurity;
//import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
//import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
//import org.springframework.security.core.authority.SimpleGrantedAuthority;
//import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
//import org.springframework.security.crypto.password.PasswordEncoder;
//import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
//import org.springframework.security.web.SecurityFilterChain;
//import org.springframework.web.cors.CorsConfiguration;
//import org.springframework.web.cors.CorsConfigurationSource;
//import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
//
//import java.util.Arrays;
//import java.util.Collections;
//import java.util.stream.Collectors;
//
//@Configuration
//@EnableWebSecurity
//@EnableMethodSecurity(prePostEnabled = true)
//public class SecurityConfig {
//    private final String[] PUBLIC_ENDPOINTS = {"/users","/artistsongs", "/auth/token", "/auth/introspect", "/auth/logout", "/auth/refresh"};  // Lưu ý: Không có /music ở đây vì context-path áp dụng global
//
//    @Autowired
//    private CustomJwtDecoder customJwtDecoder;
//
//    // Bean CORS mới: Cho phép origin frontend (localhost:5173)
//    @Bean
//    CorsConfigurationSource corsConfigurationSource() {
//        CorsConfiguration configuration = new CorsConfiguration();
//        configuration.setAllowedOriginPatterns(Arrays.asList("http://localhost:5173", "http://localhost:5174"));  // Frontend Vite port
//        configuration.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "DELETE", "OPTIONS"));  // Bao gồm OPTIONS cho preflight
//        configuration.setAllowedHeaders(Arrays.asList("*"));
//        configuration.setAllowCredentials(true);  // Nếu dùng cookie/auth
//
//        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
//        source.registerCorsConfiguration("/**", configuration);  // Áp dụng cho tất cả path (bao gồm /music/**)
//        return source;
//    }
//
//    @Bean
//    public SecurityFilterChain filterChain(HttpSecurity httpSecurity) throws Exception {
//        httpSecurity
//                // BẮT BUỘC: Thêm CORS vào chain (trước authorize)
//                .cors(cors -> cors.configurationSource(corsConfigurationSource()))
//
//                // Authorize: PUBLIC_ENDPOINTS không có /music vì context-path tự add
//                .authorizeHttpRequests(request ->
//                        request.requestMatchers(HttpMethod.POST, PUBLIC_ENDPOINTS).permitAll()
//                                .requestMatchers(HttpMethod.GET, "/users/**", "/songs/**").permitAll()
//                                .requestMatchers(HttpMethod.GET, "/users").hasRole(Role.ADMIN.name())
//                                .anyRequest().authenticated())
//
//                // OAuth2 giữ nguyên
//                .oauth2ResourceServer(oauth2 ->
//                        oauth2.jwt(jwt ->
//                                        jwt.decoder(customJwtDecoder)
//                                                .jwtAuthenticationConverter(jwtAuthenticationConverter()))
//                                .authenticationEntryPoint(new JwtAuthenticationEntryPoint())
//                )
//
//                // CSRF disable
//                .csrf(AbstractHttpConfigurer::disable);
//
//        return httpSecurity.build();
//    }
//
//    @Bean
//    JwtAuthenticationConverter jwtAuthenticationConverter() {
//        JwtAuthenticationConverter converter = new JwtAuthenticationConverter();
//        converter.setJwtGrantedAuthoritiesConverter(jwt -> {
//            String scope = jwt.getClaimAsString("scope");
//            if (scope == null || scope.isBlank()) {
//                return Collections.emptyList();
//            }
//            return Arrays.stream(scope.split(" "))
//                    .map(role -> role.startsWith("ROLE_") ?
//                            new SimpleGrantedAuthority(role) :
//                            new SimpleGrantedAuthority("ROLE_" + role))
//                    .collect(Collectors.toList());
//        });
//        return converter;
//    }
//
//    @Bean
//    PasswordEncoder passwordEncoder() {
//        return new BCryptPasswordEncoder(10);
//    }
//}

package com.fernirx.music_service.configuration;

import com.fernirx.music_service.enums.Role;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.Arrays;
import java.util.Collections;
import java.util.stream.Collectors;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity(prePostEnabled = true)
public class SecurityConfig {
    // Update: Thêm /music/** và /users/myInfo vào public
    private final String[] PUBLIC_ENDPOINTS = {
            "/users", "/users/myInfo",  // Thêm myInfo
            "/music/**",
            "/artistsongs",
            "/auth/token", "/auth/introspect", "/auth/logout", "/auth/refresh"
    };

    @Autowired
    private CustomJwtDecoder customJwtDecoder;

    // CORS giữ nguyên, nhưng thêm log để debug (optional)
    @Bean
    CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        configuration.setAllowedOriginPatterns(Arrays.asList("http://localhost:5173", "http://localhost:5174"));
        configuration.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        configuration.setAllowedHeaders(Arrays.asList("*"));
        configuration.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity httpSecurity) throws Exception {
        httpSecurity
                .cors(cors -> cors.configurationSource(corsConfigurationSource()))

                .authorizeHttpRequests(request ->
                        request.requestMatchers(HttpMethod.POST, PUBLIC_ENDPOINTS).permitAll()
                                .requestMatchers(HttpMethod.GET, PUBLIC_ENDPOINTS).permitAll()  // Thêm GET cho public
                                .requestMatchers(HttpMethod.GET, "/users/**", "/songs/**").permitAll()
                                .requestMatchers(HttpMethod.GET, "/users").hasRole(Role.ADMIN.name())
                                .anyRequest().authenticated())

                .oauth2ResourceServer(oauth2 ->
                        oauth2.jwt(jwt ->
                                        jwt.decoder(customJwtDecoder)
                                                .jwtAuthenticationConverter(jwtAuthenticationConverter()))
                                .authenticationEntryPoint(new JwtAuthenticationEntryPoint())
                )

                .csrf(AbstractHttpConfigurer::disable);

        return httpSecurity.build();
    }

    @Bean
    JwtAuthenticationConverter jwtAuthenticationConverter() {
        JwtAuthenticationConverter converter = new JwtAuthenticationConverter();
        converter.setJwtGrantedAuthoritiesConverter(jwt -> {
            String scope = jwt.getClaimAsString("scope");
            if (scope == null || scope.isBlank()) {
                return Collections.emptyList();
            }
            return Arrays.stream(scope.split(" "))
                    .map(role -> role.startsWith("ROLE_") ?
                            new SimpleGrantedAuthority(role) :
                            new SimpleGrantedAuthority("ROLE_" + role))
                    .collect(Collectors.toList());
        });
        return converter;
    }

    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder(10);
    }
}