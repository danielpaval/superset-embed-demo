# Superset Embedding Setup Guide

## Problem
When trying to embed Superset dashboards in an iframe, you encounter the error:
```
Refused to display 'http://localhost:8088/' in a frame because it set 'X-Frame-Options' to 'sameorigin'.
```

## Solution

### Option 1: Using Docker Compose (Recommended for Development)

1. **Use the provided docker-compose.yml file:**
   ```cmd
   docker-compose up -d
   ```

2. **The configuration is automatically loaded from `superset_config.py`**

3. **Wait for Superset to initialize (first time takes a few minutes)**

4. **Access Superset at http://localhost:8088 (admin/admin)**

### Option 2: Manual Configuration (If you already have Superset running)

1. **Locate your Superset configuration directory:**
   - For Docker: Usually `/app/pythonpath/` inside the container
   - For local installation: Usually in `~/.superset/` or your PYTHONPATH

2. **Copy the `superset_config.py` file to your Superset configuration directory**

3. **For Docker, mount the config file:**
   ```yaml
   volumes:
     - ./superset_config.py:/app/pythonpath/superset_config.py
   ```

4. **Restart Superset:**
   ```cmd
   docker restart superset
   ```
   Or if running locally:
   ```cmd
   superset run -p 8088
   ```

### Option 3: Quick Fix (Development Only - Less Secure)

If you just need to test quickly, you can use environment variables:

```cmd
docker run -d ^
  -p 8088:8088 ^
  -e "SUPERSET_SECRET_KEY=your-secret-key" ^
  -e "SUPERSET_CONFIG_PATH=/app/pythonpath/superset_config.py" ^
  -v %cd%/superset_config.py:/app/pythonpath/superset_config.py ^
  apache/superset:latest
```

## Key Configuration Settings

The `superset_config.py` file includes these critical settings:

1. **Enable Embedded Superset Feature:**
   ```python
   FEATURE_FLAGS = {"EMBEDDED_SUPERSET": True}
   ```

2. **Configure CORS:**
   ```python
   CORS_OPTIONS = {
       'origins': ['http://localhost:8080']
   }
   ```

3. **Allow iframe embedding:**
   ```python
   TALISMAN_CONFIG = {
       "frame_options": "ALLOWFROM",
       "frame_options_allow_from": "http://localhost:8080"
   }
   ```
   
   Or for development:
   ```python
   X_FRAME_OPTIONS = 'ALLOWALL'
   ```

## Testing the Setup

1. **Start your Spring Boot application:**
   ```cmd
   .\gradlew bootRun
   ```

2. **Open http://localhost:8080 in your browser**

3. **The embedded dashboard should now load without the X-Frame-Options error**

## Troubleshooting

### Still seeing X-Frame-Options error?

1. **Check if the config file is loaded:**
   - Check Superset logs for any config errors
   - Verify the file is mounted correctly in Docker

2. **Try the simpler approach:**
   - In `superset_config.py`, uncomment the line:
     ```python
     X_FRAME_OPTIONS = 'ALLOWALL'
     ```
   - Restart Superset

3. **Clear browser cache and cookies**

4. **Check CORS errors in browser console:**
   - Make sure your Spring Boot app is running on http://localhost:8080
   - Verify the origin matches in superset_config.py

### Guest Token Issues?

Make sure you have:
```python
GUEST_TOKEN_JWT_SECRET = "your-secret-key"
```

This must be set for guest tokens to work.

## Security Notes

⚠️ **For Production:**
- Never use `X_FRAME_OPTIONS = 'ALLOWALL'` in production
- Use specific origins in CORS_OPTIONS
- Enable HTTPS and set `SESSION_COOKIE_SECURE = True`
- Use strong secrets for GUEST_TOKEN_JWT_SECRET
- Consider using environment variables for sensitive values
# Superset Configuration File
# This file should be placed in your Superset instance directory
# For Docker: mount this file to /app/pythonpath/superset_config.py

# Enable embedding features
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
        'http://localhost:8080',  # Your Spring Boot app
        'http://127.0.0.1:8080',
    ]
}

# Configure Content Security Policy and Frame Options
# This is the key setting to allow embedding in iframes
TALISMAN_ENABLED = True
TALISMAN_CONFIG = {
    "content_security_policy": None,
    "force_https": False,
    "frame_options": "ALLOWFROM",
    "frame_options_allow_from": "http://localhost:8080"
}

# Alternative: Completely disable X-Frame-Options (ONLY for development)
# Uncomment the line below if the above doesn't work
# This is less secure but simpler for testing
# X_FRAME_OPTIONS = 'ALLOWALL'

# Session cookie configuration for embedding
SESSION_COOKIE_SAMESITE = "None"
SESSION_COOKIE_SECURE = False  # Set to True if using HTTPS
SESSION_COOKIE_HTTPONLY = True

# Guest token configuration
GUEST_TOKEN_JWT_SECRET = "your-secret-key-change-this-in-production"
GUEST_TOKEN_JWT_ALGO = "HS256"
GUEST_TOKEN_JWT_EXP_SECONDS = 300  # 5 minutes

# If you need to configure specific headers for embedding
HTTP_HEADERS = {
    'X-Frame-Options': 'ALLOWALL'
}

