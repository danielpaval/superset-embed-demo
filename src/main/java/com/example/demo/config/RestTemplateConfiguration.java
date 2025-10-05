package com.example.demo.config;

import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.ClientHttpRequestInterceptor;
import org.springframework.web.client.RestTemplate;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Configuration
public class RestTemplateConfiguration {

    @Bean
    public RestTemplate restTemplate(RestTemplateBuilder builder) {
        RestTemplate restTemplate = builder.build();

        // Add an interceptor to handle cookies manually
        List<ClientHttpRequestInterceptor> interceptors = new ArrayList<>();
        interceptors.add(new CookieInterceptor());
        restTemplate.setInterceptors(interceptors);

        return restTemplate;
    }

    /**
     * Simple cookie interceptor to maintain session cookies across requests
     */
    private static class CookieInterceptor implements ClientHttpRequestInterceptor {
        private final Map<String, String> cookies = new HashMap<>();

        @Override
        public org.springframework.http.client.ClientHttpResponse intercept(
                org.springframework.http.HttpRequest request,
                byte[] body,
                org.springframework.http.client.ClientHttpRequestExecution execution) throws java.io.IOException {

            // Add stored cookies to the request
            if (!cookies.isEmpty()) {
                List<String> cookieList = new ArrayList<>();
                cookies.forEach((key, value) -> cookieList.add(key + "=" + value));
                request.getHeaders().add("Cookie", String.join("; ", cookieList));
            }

            // Execute the request
            org.springframework.http.client.ClientHttpResponse response = execution.execute(request, body);

            // Store cookies from the response
            List<String> setCookieHeaders = response.getHeaders().get("Set-Cookie");
            if (setCookieHeaders != null) {
                for (String setCookie : setCookieHeaders) {
                    String[] parts = setCookie.split(";")[0].split("=", 2);
                    if (parts.length == 2) {
                        cookies.put(parts[0], parts[1]);
                    }
                }
            }

            return response;
        }
    }
}
