package com.example.demo.controller;

import com.example.demo.dto.GuestTokenResponse;
import com.example.demo.service.SupersetService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/superset")
@RequiredArgsConstructor
public class SupersetController {

    private final SupersetService supersetService;

    @GetMapping("/guest-token")
    public ResponseEntity<GuestTokenResponse> getGuestToken() {
        String token = supersetService.fetchGuestToken();

        GuestTokenResponse response = new GuestTokenResponse();
        response.setToken(token);

        return ResponseEntity.ok(response);
    }
}

