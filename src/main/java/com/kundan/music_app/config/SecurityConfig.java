package com.kundan.music_app.config;

import com.kundan.music_app.response.ApiError;
import com.kundan.music_app.security.JwtValidator;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import tools.jackson.databind.ObjectMapper;

import java.util.List;


@Configuration
@EnableWebSecurity
@EnableMethodSecurity(prePostEnabled = true)
@RequiredArgsConstructor
public class SecurityConfig {

    private final JwtValidator jwtValidator;

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {

        http.csrf(AbstractHttpConfigurer::disable)
                .sessionManagement(sm -> sm.
                        sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .cors(cors ->
                        cors.configurationSource(corsConfigurationSource()))

                .authorizeHttpRequests(authReq ->
                        authReq.
                                requestMatchers("/api/v1/user/**").permitAll()

                                .requestMatchers("/error").permitAll()
                                .requestMatchers("/api/v1/songs").permitAll()

                                .requestMatchers("/api/v1/admin/**")
                                .hasAnyAuthority("ROLE_ADMIN")

                                .anyRequest().authenticated()

                )
                .exceptionHandling(ex ->

                        ex.authenticationEntryPoint((request,
                                                     response,
                                                     e) ->{
                            response.setStatus(401);
                            response.setContentType("application/json");
                            String message = e.getMessage();
                            String error = (String) request.getAttribute("error");
                            if (error != null) {
                                message = error;
                            }

                            ApiError apiError= new ApiError();
                            apiError.setMessage(message);
                            apiError.setStatus(HttpStatus.UNAUTHORIZED);
                            apiError.setError("Unauthorized Access");
                            apiError.setPath(request.getRequestURI());

                            ObjectMapper mapper=new ObjectMapper();

                            response.getWriter().write(mapper.writeValueAsString(apiError));

                        }).accessDeniedHandler((request,
                                                response,e)->{
                            response.setStatus(403);
                            response.setContentType("application/json");
                            String message = e.getMessage();
                            String error = (String) request.getAttribute("error");

                            if (error != null) {
                                message = error;
                            }

                            ApiError apiError=new ApiError();
                            apiError.setMessage(message);
                            apiError.setStatus(HttpStatus.FORBIDDEN);
                            apiError.setError("Forbidden Access");
                            apiError.setPath(request.getRequestURI());

                            ObjectMapper mapper= new ObjectMapper();
                            response.getWriter().write(mapper.writeValueAsString(apiError));
                        })

                )

                .addFilterBefore(jwtValidator, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }


    @Bean
    public CorsConfigurationSource corsConfigurationSource() {

        CorsConfiguration config = new CorsConfiguration();

        // Hardcode allowed frontend URLs
        config.setAllowedOriginPatterns(List.of(
                "http://localhost:3000",
                "http://localhost:5173",    // React dev server
                // React dev server
                "http://127.0.0.1:5173"    // Vite dev server
        ));

        config.setAllowedMethods(List.of(
                "GET", "POST", "PUT", "DELETE", "OPTIONS", "PATCH", "HEAD"
        ));

        config.setAllowedHeaders(List.of("*")); // Allow all headers
        config.setAllowCredentials(true);       // Allow cookies / JWT

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);

        return source;
    }

}


