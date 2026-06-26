package com.epam.rd.autocode.assessment.appliances.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Locale;

@Component
public class LocaleFilter extends OncePerRequestFilter {

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {

        String lang = request.getParameter("lang");

        if (lang != null && (!lang.isEmpty())) {
            Cookie langCookie = new Cookie("lang", lang);
            langCookie.setPath("/");
            langCookie.setMaxAge(3600); // 1 година
            response.addCookie(langCookie);

            LocaleContextHolder.setLocale(Locale.forLanguageTag(lang));
        } else {
            Cookie[] cookies = request.getCookies();
            if (cookies != null) {
                for (Cookie cookie : cookies) {
                    if ("lang".equals(cookie.getName())) {
                        LocaleContextHolder.setLocale(Locale.forLanguageTag(cookie.getValue()));
                        break;
                    }
                }
            }
        }

        try {
            filterChain.doFilter(request, response);
        } finally {
            LocaleContextHolder.resetLocaleContext();
        }
    }
}
