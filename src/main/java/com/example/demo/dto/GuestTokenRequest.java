package com.example.demo.dto;

import lombok.Builder;
import lombok.Data;
import java.util.List;

@Data
@Builder
public class GuestTokenRequest {

    private User user;

    private Resources resources;

    private List<RlsRule> rls;

    @Data
    @Builder
    public static class User {

        private String username;

        private String firstName;
        private String lastName;

    }

    @Data
    @Builder
    public static class Resources {
        private List<Resource> dashboards;
    }

    @Data
    @Builder
    public static class Resource {
        private String id;
    }

    @Data
    @Builder
    public static class RlsRule {
        // Row Level Security rule structure
        // Example: clause for filtering data
        private String clause;
    }

}
