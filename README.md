Docker setup for this project was based on https://github.com/apache/superset/blob/master/docker-compose-image-tag.yml
with the following updates:

**docker/.env**:

SUPERSET_FEATURE_EMBEDDED_SUPERSET=true

How to run Superset:

```shell
docker compose -f .\docker-compose-image-tag.yml up -d
```

See also:

- https://superset.apache.org/docs/6.0.0/configuration/networking-settings/#enabling-embedding-via-the-sdk

TODO:

- WTF_CSRF_EXEMPT_LIST