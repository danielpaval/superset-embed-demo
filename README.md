Docker setup for this project was based on https://github.com/apache/superset/blob/master/docker-compose-image-tag.yml
with the following updates:

**`docker/.env`**:

SUPERSET_FEATURE_EMBEDDED_SUPERSET=true

**superset_config.py**:

PYTHONPATH = /app/pythonpath:/app/docker/pythonpath_dev

- `superset_config_docker.py` in `/app/docker/pythonpath_dev` (superset\docker\pythonpath_dev\superset_config.py)
- `superset_config.py` in `/app/pythonpath` or

```python
TALISMAN_ENABLED = False
OVERRIDE_HTTP_HEADERS = {'X-Frame-Options': 'ALLOWALL'}
ENABLE_CORS = True
CORS_OPTIONS = {
    'supports_credentials': True,
    'allow_headers': ['Content-Type', 'Authorization'],
    'resources': ['*'],
    'origins': ['*']
}
GUEST_ROLE_NAME = "Gamma"
```

How to run Superset:

```shell
docker compose -f .\docker-compose-image-tag.yml up -d
```

See also:

- https://superset.apache.org/docs/6.0.0/configuration/networking-settings/#enabling-embedding-via-the-sdk
- https://blog.coffeeinc.in/embedding-apache-superset-dashboards-with-dynamic-row-level-filters-cc377b50f7ea

TODO:

- WTF_CSRF_EXEMPT_LIST