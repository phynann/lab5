# task-1

## Explicit SecurityFilterChain transcripts

```text
$ curl -i http://localhost:8080/api/products
HTTP/1.1 200
Content-Type: application/json

[{"name":"USB-C cable","price":7.90,"stock":25,"id":1},{"name":"Wireless mouse","price":19.90,"stock":12,"id":2},{"name":"Mechanical keyboard","price":69.00,"stock":8,"id":3}]
```

```text
$ curl -i -X POST http://localhost:8080/api/products -H 'Content-Type: application/json' -d '{"name":"Mouse","price":19.9,"stock":5}'
HTTP/1.1 401
WWW-Authenticate: Basic realm="Realm"
Content-Type: application/problem+json

{"detail":"Authentication required","instance":"/api/products","status":401,"title":"Unauthorized"}
```

```text
$ curl -i -u alice:alice -X DELETE http://localhost:8080/api/products/1
HTTP/1.1 403
Content-Type: application/problem+json

{"detail":"Access denied","instance":"/api/products/1","status":403,"title":"Forbidden"}
```

```text
$ curl -i -u admin:admin -X DELETE http://localhost:8080/api/products/1
HTTP/1.1 204
```

# task-2

## Registration and persisted password hash

The registration flow stores a DelegatingPasswordEncoder bcrypt value in the
`users` table. The password itself is never returned or logged.

```text
ID  USERNAME  PASSWORD_HASH                                                     ENABLED
3   bob       {bcrypt}$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy  TRUE
```

# task-3

## Order ownership and method-security transcripts

```text
$ curl -i -u alice:Alice-pass-123 -X POST localhost:8080/api/orders \
       -H 'Content-Type: application/json' -d '{"productId":2,"quantity":1}'
HTTP/1.1 201
Location: /api/orders/1
Content-Type: application/json

{"customer":"alice","productId":2,"quantity":1,"id":1,"status":"NEW"}
```

```text
$ curl -i -u bob:Correct-Horse-9 localhost:8080/api/orders/1
HTTP/1.1 403
Content-Type: application/problem+json

{"detail":"Access denied","instance":"/api/orders/1","status":403,"title":"Forbidden"}
```

```text
$ curl -i -u admin:Admin-pass-123 localhost:8080/api/orders/1
HTTP/1.1 200
Content-Type: application/json

{"customer":"alice","productId":2,"quantity":1,"id":1,"status":"NEW"}
```
