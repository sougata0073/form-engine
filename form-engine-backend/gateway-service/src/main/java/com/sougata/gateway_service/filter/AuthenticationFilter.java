package com.sougata.gateway_service.filter;

import com.sougata.form_engine.constant.AuthConstant;
import com.sougata.form_engine.constant.HttpHeaderConstant;
import com.sougata.form_engine.util.JwtUtil;
import com.sougata.gateway_service.configuration.AppConfiguration;
import io.jsonwebtoken.Claims;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.server.PathContainer;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.ReactiveSecurityContextHolder;
import org.springframework.web.server.ServerWebExchange;
import org.springframework.web.server.WebFilter;
import org.springframework.web.server.WebFilterChain;
import org.springframework.web.util.pattern.PathPatternParser;
import reactor.core.publisher.Mono;

import java.util.Collections;

@RequiredArgsConstructor
@Slf4j
public class AuthenticationFilter implements WebFilter {

    private final AppConfiguration appConfiguration;
    private final PathPatternParser pathPatternParser = new PathPatternParser();

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, WebFilterChain chain) {

        log.info("Starting authentication filter for request path: {}", exchange.getRequest().getPath().value());

        var path = exchange.getRequest().getPath().value();
        var authHeader = exchange.getRequest().getHeaders().getFirst(HttpHeaders.AUTHORIZATION);

        if (exchange.getRequest().getMethod() == HttpMethod.OPTIONS || authHeader == null || isPublicUrl(path)) {

            log.info("Request is either an OPTIONS request, has no Authorization header, or is a public URL. Skipping authentication for path: {}", path);

            return chain.filter(exchange);
        }

        if (!authHeader.startsWith(AuthConstant.AUTH_HEADER_PREFIX) || authHeader.length() == AuthConstant.AUTH_HEADER_PREFIX.length()) {

            log.warn("Authorization header is invalid or missing token. Rejecting request for path: {}", path);

            exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
            return exchange.getResponse().setComplete();
        }

        log.info("Authorization header is valid. Proceeding with JWT extraction and validation for path: {}", path);

        var jwt = authHeader.substring(AuthConstant.AUTH_HEADER_PREFIX.length());

        String userId;

        try {

            log.info("Extracting user ID from JWT for path: {}", path);

            userId = JwtUtil.extractData(
                    appConfiguration.getJwt().getSecretString(),
                    jwt,
                    Claims::getSubject
            );
        } catch (Exception e) {

            log.warn("Failed to extract user ID from JWT. Rejecting request for path: {}. Error: {}", path, e.getMessage());

            exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
            return exchange.getResponse().setComplete();
        }

        log.info("Adding user ID to request headers and setting up security context for userId: {} on path: {}", userId, path);

        var newRequest = exchange
                .getRequest()
                .mutate()
                .header(HttpHeaderConstant.X_USER_ID, userId)
                .build();

        var newExchange = exchange.mutate().request(newRequest).build();

        var usernamePassAuthToken = UsernamePasswordAuthenticationToken.authenticated(
                userId, null, Collections.emptyList()
        );

        var contextHolder = ReactiveSecurityContextHolder.withAuthentication(usernamePassAuthToken);

        log.info("Authentication filter completed for userId: {} on path: {}", userId, path);
        
        return chain.filter(newExchange).contextWrite(contextHolder);
    }

    private boolean isPublicUrl(String path) {
        return appConfiguration.getSecurity()
                .getPublicUrls()
                .stream()
                .map(pathPatternParser::parse)
                .anyMatch(pattern -> pattern.matches(PathContainer.parsePath(path)));
    }
}
