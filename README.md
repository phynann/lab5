# Shop API security

## Spring Security defaults

Before adding the explicit `SecurityFilterChain`, Spring Boot's
`UserDetailsServiceAutoConfiguration` created the default in-memory `user`
account. The default security auto-configuration protected every request with
HTTP Basic and generated the password below:

```text
Using generated security password: 4bb1eac3-f5d1-4c18-b50f-764b322db60e
```

The `--debug` condition report showed `UserDetailsServiceAutoConfiguration`
matched. The OAuth2 resource-server starter was removed for this task because
its presence prevents this default user auto-configuration from matching; this
task currently uses HTTP Basic only.

Anonymous request:

```text
$ curl -i http://localhost:8080/api/products
HTTP/1.1 401
WWW-Authenticate: Basic realm="Realm", charset="UTF-8"
Content-Length: 0
```

Authenticated request:

```text
$ curl -i -u user:4bb1eac3-f5d1-4c18-b50f-764b322db60e http://localhost:8080/api/products
HTTP/1.1 200
Content-Type: application/json

[{"name":"USB-C cable","price":7.90,"stock":25,"id":1},{"name":"Wireless mouse","price":19.90,"stock":12,"id":2},{"name":"Mechanical keyboard","price":69.00,"stock":8,"id":3}]
```

## Explicit API security

`SecurityConfig` exposes the product catalogue publicly, requires `ADMIN` to
delete products, authenticates other `/api/**` requests, and denies all
remaining requests. The chain is stateless and uses consistent Problem Details
responses for authentication and authorization failures. Temporary in-memory
users (`admin`, `alice`, and `bob`) are for these exercises only.
