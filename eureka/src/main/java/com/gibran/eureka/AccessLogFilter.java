package com.gibran.eureka;

import java.io.IOException;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

@Component
public class AccessLogFilter extends OncePerRequestFilter {

    private static final Logger logger =
            LoggerFactory.getLogger(AccessLogFilter.class);

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain)
            throws ServletException, IOException {

        long startTime = System.nanoTime();

        try {
            filterChain.doFilter(request, response);
        } finally {
            long duration =
                    (System.nanoTime() - startTime) / 1_000_000;

            int status = response.getStatus();

            String logMessage = String.format(
                    "[ACCESS] method=%s uri=%s status=%d duration=%dms",
                    request.getMethod(),
                    request.getRequestURI(),
                    status,
                    duration
            );

            if (status >= 500) {
                logger.error(logMessage);
            } else if (status >= 400) {
                logger.warn(logMessage);
            } else {
                logger.info(logMessage);
            }
        }
    }
}