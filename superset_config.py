# Superset Configuration File for Embedded Dashboards
# This file enables the EMBEDDED_SUPERSET feature and configures CORS

# Enable embedding features - THIS IS CRITICAL
FEATURE_FLAGS = {
    "EMBEDDED_SUPERSET": True,
    "DASHBOARD_CROSS_FILTERS": True,
    "DASHBOARD_NATIVE_FILTERS": True,
}

# Configure CORS to allow your Spring Boot application to access Superset APIs
ENABLE_CORS = True
CORS_OPTIONS = {
    'supports_credentials': True,
    'allow_headers': ['*'],
    'resources': ['*'],
    'origins': [
        'http://localhost:8080',
        'http://127.0.0.1:8080',
    ]
}

# Disable X-Frame-Options to allow embedding in iframes
# This is the simplest approach for development
X_FRAME_OPTIONS = 'ALLOWALL'

# Alternative: Use Talisman for more control (comment out X_FRAME_OPTIONS above if using this)
# TALISMAN_ENABLED = True
# TALISMAN_CONFIG = {
#     "content_security_policy": None,
#     "force_https": False,
# }

# Session cookie configuration for embedding
SESSION_COOKIE_SAMESITE = "None"
SESSION_COOKIE_SECURE = False  # Set to True if using HTTPS
SESSION_COOKIE_HTTPONLY = True

# Guest token configuration - required for embedded dashboards
GUEST_TOKEN_JWT_SECRET = "test-guest-secret-change-in-production"
GUEST_TOKEN_JWT_ALGO = "HS256"
GUEST_TOKEN_JWT_EXP_SECONDS = 300  # 5 minutes

# Public role permissions - ensure guest users can view dashboards
PUBLIC_ROLE_LIKE = "Gamma"

