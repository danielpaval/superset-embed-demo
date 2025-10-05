package com.example.demo.service;

import com.example.demo.config.SupersetProperties;
import com.example.demo.dto.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.Collections;

@Service
@RequiredArgsConstructor
@Slf4j
public class SupersetService {

    private final SupersetProperties supersetProperties;

    private final RestTemplate restTemplate = new RestTemplate();

    /**
     * Authenticates with Superset and returns an access token
     */
    private String authenticate() {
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
            ResponseEntity<LoginResponse> response = restTemplate.postForEntity(
                loginUrl,
                request,
                LoginResponse.class
            );

            if (response.getBody() != null) {
                log.info("Successfully authenticated with Superset");
                return response.getBody().getAccessToken();
            }
        } catch (Exception e) {
            log.error("Failed to authenticate with Superset", e);
            throw new RuntimeException("Authentication failed: " + e.getMessage());
        }

        throw new RuntimeException("Authentication failed: No access token received");
    }

    /**
     * Fetches a guest token from Superset for embedding dashboards
     */
    public String fetchGuestToken() {
        // Step 1: Authenticate and get access token
        String accessToken = authenticate();

        // Step 2: Request guest token
        String guestTokenUrl = supersetProperties.getDomain() + "/api/v1/security/guest_token/";

        GuestTokenRequest guestTokenRequest = GuestTokenRequest.builder()
            .user(GuestTokenRequest.User.builder()
                .username("guest")
                .firstName("Guest")
                .lastName("User")
                .build())
            .resources(GuestTokenRequest.Resources.builder()
                .dashboards(Collections.singletonList(
                    GuestTokenRequest.Resource.builder()
                        .id(supersetProperties.getDashboardId())
                        .build()
                ))
                .build())
            .rls(Collections.emptyList())
            .build();

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(accessToken);

        HttpEntity<GuestTokenRequest> request = new HttpEntity<>(guestTokenRequest, headers);

        try {
            ResponseEntity<GuestTokenResponse> response = restTemplate.postForEntity(
                guestTokenUrl,
                request,
                GuestTokenResponse.class
            );

            if (response.getBody() != null && response.getBody().getToken() != null) {
                log.info("Successfully fetched guest token");
                return response.getBody().getToken();
            }
        } catch (Exception e) {
            log.error("Failed to fetch guest token", e);
            throw new RuntimeException("Failed to fetch guest token: " + e.getMessage());
        }

        throw new RuntimeException("Failed to fetch guest token: No token received");
    }
}
