package com.kundan.music_app.security;

import jakarta.servlet.http.HttpServletResponse;
import lombok.Data;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.stereotype.Service;


@Service
@Data
public class CookieService {

    private final String CookieName;
    private final boolean CookieSecure;
    private final boolean CookieHttpOnly;
    private final String CookieSameSite;
    private final String CookieDomain;

    public CookieService(
            @Value("${security.jwt.refresh-token-cookie-name}") String CookieName,
            @Value("${security.jwt.cookie-secure}") boolean CookieSecure,
            @Value("${security.jwt.cookie-http-only}") boolean CookieHttpOnly,
            @Value("${security.jwt.cookie-same-site}") String CookieSameSite,
            @Value("${security.jwt.cookie-domain}") String CookieDomain) {
        this.CookieName = CookieName;
        this.CookieSecure = CookieSecure;
        this.CookieHttpOnly = CookieHttpOnly;
        this.CookieSameSite = CookieSameSite;
        this.CookieDomain = CookieDomain;
    }

    public void attachRefreshCookie(HttpServletResponse response
            , String refreshToken
            , int maxAge){

        var responseCookieBuilder = ResponseCookie.from(CookieName,refreshToken)
                .httpOnly(CookieHttpOnly)
                .maxAge(maxAge)
                .sameSite(CookieSameSite)
                .secure(CookieSecure)
                .path("/");

        if(CookieDomain!=null && !CookieDomain.isBlank()){
            responseCookieBuilder.domain(CookieDomain);
        }

        ResponseCookie responseCookie = responseCookieBuilder.build();
        response.addHeader(HttpHeaders.SET_COOKIE, responseCookie.toString());

    }

    public void clearRefreshCookie(HttpServletResponse response){

        var builder = ResponseCookie.from(CookieName,"")
                .httpOnly(CookieHttpOnly)
                .maxAge(0)
                .sameSite(CookieSameSite)
                .secure(CookieSecure)
                .path("/");

        if(CookieDomain!=null && !CookieDomain.isBlank()){
            builder.domain(CookieDomain);
        }

        ResponseCookie responseCookie = builder.build();
        response.addHeader(HttpHeaders.SET_COOKIE, responseCookie.toString());

    }
    public void addNoStoreHeaders(HttpServletResponse response) {
        response.setHeader(HttpHeaders.CACHE_CONTROL, "no-store, no-cache, must-revalidate");
        response.setHeader(HttpHeaders.PRAGMA, "no-cache");
        response.setDateHeader(HttpHeaders.EXPIRES, 0);
    }


}

