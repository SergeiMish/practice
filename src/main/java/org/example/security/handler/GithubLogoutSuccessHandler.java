package org.example.security.handler;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClient;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClientService;
import org.springframework.security.web.authentication.logout.LogoutSuccessHandler;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.Map;

@Slf4j
@Component
@RequiredArgsConstructor
public class GithubLogoutSuccessHandler implements LogoutSuccessHandler {

    private static final String REVOKE_URL = "https://api.github.com/applications/{client_id}/token";

    @Value("${spring.security.oauth2.client.registration.github.client-id}")
    private String clientId;

    @Value("${spring.security.oauth2.client.registration.github.client-secret}")
    private String clientSecret;

    private final OAuth2AuthorizedClientService clientService;
    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;

    @Override
    public void onLogoutSuccess(
            HttpServletRequest request,
            HttpServletResponse response,
            Authentication authentication
    ) throws IOException {

        String username = authentication.getName();
        log.info("🚪 Пользователь '{}' начал процесс выхода из системы", username);

        OAuth2AuthorizedClient client = clientService.loadAuthorizedClient("github", username);

        if (client != null && client.getAccessToken() != null) {
            String accessToken = client.getAccessToken().getTokenValue();
            log.info("🔁 Попытка отзыва GitHub-токена для пользователя '{}'", username);

            try {
                Map<String, String> body = Collections.singletonMap("access_token", accessToken);

                HttpHeaders headers = new HttpHeaders();
                String credentials = clientId + ":" + clientSecret;
                String encoded = java.util.Base64.getEncoder()
                        .encodeToString(credentials.getBytes(StandardCharsets.UTF_8));
                headers.set("Authorization", "Basic " + encoded);
                headers.setContentType(MediaType.APPLICATION_JSON);
                headers.set("User-Agent", "YourApp/1.0");

                HttpEntity<String> entity = new HttpEntity<>(objectMapper.writeValueAsString(body), headers);

                ResponseEntity<Void> result = restTemplate.exchange(
                        REVOKE_URL,
                        HttpMethod.DELETE,
                        entity,
                        Void.class,
                        clientId
                );

                if (result.getStatusCode() == HttpStatus.NO_CONTENT || result.getStatusCode() == HttpStatus.ACCEPTED) {
                    log.info("✅ Токен успешно отозван для пользователя '{}'", username);
                } else {
                    log.warn("⚠️ GitHub вернул статус: {}", result.getStatusCode());
                }

            } catch (Exception e) {
                log.error("❌ Ошибка отзыва токена GitHub для пользователя '{}': {}", username, e.getMessage());
            }
        } else {
            log.warn("⚠️ Не найден OAuth2-токен для отзыва у пользователя '{}'", username);
        }

        request.getSession().invalidate();
        SecurityContextHolder.clearContext();

        log.info("👋 Пользователь '{}' успешно вышел из системы", username);

        response.sendRedirect("/login");
    }
}