package com.example.demo.service;

public interface SupersetService {

    /**
     * Fetches a guest token from Superset for embedding dashboards
     */
    String getGuestToken();

    /**
     * Authenticates with Superset and returns an access token
     */
    String getAccessToken();

    /**
     * Fetches CSRF token from Superset
     */
    String getCsrfToken(String accessToken);
}

