package com.kundan.music_app.security;

import com.kundan.music_app.repository.UserRepository;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.Jws;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;


@Component
@RequiredArgsConstructor
public class JwtValidator extends OncePerRequestFilter {

    private final JwtService jwtService;
    private final UserRepository userRepository;

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain)

            throws ServletException, IOException {

        String header = request.getHeader("Authorization");

        if (header != null && header.startsWith("Bearer ")) {

            String token = header.substring(7);
            try {

                if (!jwtService.isAccessToken(token)) {
                    //message pass kar hai---
                    filterChain.doFilter(request, response);
                    return;
                }


                Jws<Claims> parse = jwtService.parse(token);

                Claims payload = parse.getPayload();


                String userId = payload.getSubject();

                userRepository.findById(userId).ifPresent(user -> {

                    //check for user enable or not
                    if (user.isEnabled()) {


                        List<SimpleGrantedAuthority> authorities=user.getRoles()==null ? List.of():
                                user.getRoles().stream()
                                        .map(role->new SimpleGrantedAuthority(role.getName()))
                                        .toList();

                        UsernamePasswordAuthenticationToken authentication =
                                new UsernamePasswordAuthenticationToken
                                        (user.getEmail(), null, authorities);


                        authentication.setDetails(
                                new WebAuthenticationDetailsSource()
                                        .buildDetails(request));


                        //final line : to set the authentication to security context
                        if (SecurityContextHolder.getContext().getAuthentication() == null)
                            SecurityContextHolder
                                    .getContext()
                                    .setAuthentication(authentication);
                    }


                });


            } catch (ExpiredJwtException e) {
                request.setAttribute("error", "Token Expired");
                // e.printStackTrace();

            } catch (Exception e) {
                request.setAttribute("error", "Invalid Token");
//                e.printStackTrace();

            }


        }

        filterChain.doFilter(request, response);


    }

}


