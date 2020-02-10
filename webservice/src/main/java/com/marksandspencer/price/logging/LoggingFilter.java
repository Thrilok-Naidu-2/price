package com.marksandspencer.price.logging;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import javax.servlet.Filter;
import javax.servlet.FilterConfig;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.FilterChain;
import javax.servlet.http.HttpServletRequest;
import java.io.IOException;
import java.util.UUID;
import org.springframework.stereotype.Component;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

@Component
public class LoggingFilter implements Filter {

    Logger logger = LoggerFactory.getLogger(LoggingFilter.class);

    LocalDateTime startTime;

    public void init(final FilterConfig filterConfig) throws ServletException {
        startTime = LocalDateTime.now();
    }

    public void doFilter(final ServletRequest servletRequest, final ServletResponse servletResponse,
                         final FilterChain filterChain) throws IOException, ServletException {
        try {
            LocalDateTime currentTime = LocalDateTime.now();
            long timeGap = startTime.until(currentTime, ChronoUnit.MINUTES);
            logger.info("The time difference is " + timeGap);
            String url = ((HttpServletRequest) servletRequest).getRequestURL().toString();
            logger.info("URL is " + url);
            if (timeGap > 2 && url != null && url.contains("/health")) {
                logger.info("Going to throw the issue");
                throw  new ServletException("Time allotted is over");
            } else {
                logger.info("Not throwing, The time difference is->  " + timeGap);
            }
            final HttpServletRequest httpServletRequest = (HttpServletRequest) servletRequest;
            MDC.put("transactionId", UUID.randomUUID().toString());
            logger.info("request Uri: " + httpServletRequest.getRequestURI()
                    + (httpServletRequest.getQueryString() != null ? "?" + httpServletRequest.getQueryString() : ""));
            filterChain.doFilter(servletRequest, servletResponse);
        } finally {
            MDC.clear();
        }
    }

    public void destroy() { }

}