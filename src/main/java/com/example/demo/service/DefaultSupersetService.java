package com.example.demo.service;

import com.example.demo.config.SupersetProperties;
import com.example.demo.dto.*;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.Collections;

@Service
@RequiredArgsConstructor
@Slf4j
public class DefaultSupersetService implements SupersetService {

    private final SupersetProperties supersetProperties;

    private final RestTemplate restTemplate;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public String getAccessToken() {
        String loginUrl = supersetProperties.getDomain() + "/api/v1/security/login";

        LoginRequest loginRequest = new LoginRequest(
                supersetProperties.getUsername(),
                supersetProperties.getPassword(),
                "db",
                "true"
        );

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        HttpEntity<LoginRequest> request = new HttpEntity<>(loginRequest, headers);

        try {
            log.debug("Login Request URL: {}", loginUrl);
            log.debug("Login Request Body: {}", objectMapper.writeValueAsString(loginRequest));

            ResponseEntity<LoginResponse> response = restTemplate.postForEntity(
                    loginUrl,
                    request,
                    LoginResponse.class
            );

            if (response.getBody() != null) {
                log.info("Successfully authenticated with Superset");
                log.debug("Login Response Body: {}", objectMapper.writeValueAsString(response.getBody()));
                return response.getBody().getAccessToken();
            }
        } catch (Exception e) {
            log.error("Failed to authenticate with Superset", e);
            throw new RuntimeException("Authentication failed: " + e.getMessage());
        }

        throw new RuntimeException("Authentication failed: No access token received");
    }

    @Override
    public String getCsrfToken(String accessToken) {
        String csrfUrl = supersetProperties.getDomain() + "/api/v1/security/csrf_token/";

        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(accessToken);

        HttpEntity<Void> request = new HttpEntity<>(headers);

        try {
            log.debug("CSRF Token Request URL: {}", csrfUrl);

            ResponseEntity<CsrfTokenResponse> response = restTemplate.exchange(
                    csrfUrl,
                    HttpMethod.GET,
                    request,
                    CsrfTokenResponse.class
            );

            if (response.getBody() != null && response.getBody().getResult() != null) {
                log.info("Successfully fetched CSRF token");
                log.debug("CSRF Token Response Body: {}", objectMapper.writeValueAsString(response.getBody()));
                return response.getBody().getResult();
            }
        } catch (Exception e) {
            log.error("Failed to fetch CSRF token", e);
            throw new RuntimeException("Failed to fetch CSRF token: " + e.getMessage());
        }

        throw new RuntimeException("Failed to fetch CSRF token: No token received");
    }

    @Override
    public String getGuestToken() {
        // Step 1: Authenticate and get access token
        String accessToken = getAccessToken();

        // Step 2: Get CSRF token
        String csrfToken = getCsrfToken(accessToken);

        // Step 3: Request guest token
        String guestTokenUrl = supersetProperties.getDomain() + "/api/v1/security/guest_token/";

        GuestTokenRequest guestTokenRequest = GuestTokenRequest.builder()
                .user(GuestTokenRequest.User.builder()
                        .username("guest")
                        .firstName("Guest")
                        .lastName("User")
                        .build())
                .resources(Collections.singletonList(
                        GuestTokenRequest.Resource.builder()
                                .type("dashboard")
                                .id(supersetProperties.getDashboardId())
                                .build())
                )
                .rls(Collections.emptyList())
                .build();

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(accessToken);
        headers.set("X-CSRFToken", csrfToken);
        headers.set("Referer", supersetProperties.getDomain());

        HttpEntity<GuestTokenRequest> request = new HttpEntity<>(guestTokenRequest, headers);

        try {
            log.debug("Guest Token Request URL: {}", guestTokenUrl);
            log.debug("Guest Token Request Body: {}", objectMapper.writeValueAsString(guestTokenRequest));
            log.debug("Guest Token Request Headers: {}", headers);

            ResponseEntity<GuestTokenResponse> response = restTemplate.postForEntity(
                    guestTokenUrl,
                    request,
                    GuestTokenResponse.class
            );

            if (response.getBody() != null && response.getBody().getToken() != null) {
                log.info("Successfully fetched guest token");
                log.debug("Guest Token Response Body: {}", objectMapper.writeValueAsString(response.getBody()));
                return response.getBody().getToken();
            }
        } catch (Exception e) {
            log.error("Failed to fetch guest token", e);
            throw new RuntimeException("Failed to fetch guest token: " + e.getMessage());
        }

        throw new RuntimeException("Failed to fetch guest token: No token received");
    }
}
