# Digital Asset Rights & Marketplace Delivery Engine
## Requirements Specification

### 1. Project Overview
A Service-Oriented Architecture (SOA) system that allows creators to upload digital
assets, define licensing rights, and buyers to purchase licenses and securely download
assets through a delivery engine.

---

### 2. Microservices

| Service | Port | Database | Responsibility |
|---------|------|----------|----------------|
| eureka-server | 9000 | — | Service registry (Eureka) |
| api-gateway | 8000 | — | Single entry-point, JWT filter, rate limiter, circuit breaker |
| auth-service | 8001 | authdb | Register/Login/Refresh, JWT issuance, RBAC |
| asset-catalog-service | 8002 | assetdb | Asset CRUD, owner enforcement |
| rights-licensing-service | 8003 | rightsdb | Define license terms, issue & validate licenses |
| order-service | 8004 | orderdb | Place & confirm orders, trigger license issuance |
| delivery-service | 8005 | deliverydb | Signed download links, download audit log |

---

### 3. Roles

| Role | Capabilities |
|------|-------------|
| CREATOR | Upload assets, define rights terms |
| BUYER | Browse assets, place/confirm orders, download assets |
| ADMIN | View all users/assets/orders, delete any asset |

---

### 4. API Endpoints

#### auth-service
| Method | Path | Auth | Description |
|--------|------|------|-------------|
| POST | /api/auth/register | Public | Register CREATOR or BUYER |
| POST | /api/auth/login | Public | Returns access + refresh token |
| POST | /api/auth/refresh | Public | Rotate refresh token |
| GET | /api/auth/me | Any role | Returns own profile |

#### asset-catalog-service
| Method | Path | Auth | Description |
|--------|------|------|-------------|
| POST | /api/assets | CREATOR | Upload asset |
| GET | /api/assets | Any role | List all assets |
| GET | /api/assets/{id} | Any role | Get asset by ID |
| PUT | /api/assets/{id} | Owner only | Update asset |
| DELETE | /api/assets/{id} | Owner or ADMIN | Delete asset |
| GET | /internal/assets/{id} | X-Internal-Key | Used by rights-service (Feign) |

#### rights-licensing-service
| Method | Path | Auth | Description |
|--------|------|------|-------------|
| POST | /api/rights | CREATOR | Define license terms (Feign verifies ownership) |
| GET | /api/rights/asset/{assetId} | Any role | List rights for an asset |
| GET | /api/rights/{id} | Any role | Get rights terms by ID |
| GET | /api/licenses/my | BUYER | List own licenses |
| POST | /internal/licenses/issue | X-Internal-Key | Issue license (called by order-service) |
| GET | /internal/licenses/{id}/validate | X-Internal-Key | Validate license (called by delivery-service) |
| POST | /internal/licenses/{id}/increment-download | X-Internal-Key | Count download (called by delivery-service) |

#### order-service
| Method | Path | Auth | Description |
|--------|------|------|-------------|
| POST | /api/orders | BUYER | Place order (PENDING) |
| GET | /api/orders/my | BUYER | List own orders |
| GET | /api/orders | ADMIN | List all orders |
| POST | /api/orders/{id}/confirm | BUYER/Owner | Confirm → Feign issues license |
| DELETE | /api/orders/{id} | BUYER/Owner | Cancel PENDING order |

#### delivery-service
| Method | Path | Auth | Description |
|--------|------|------|-------------|
| GET | /api/delivery/{licenseId}/link | BUYER | Validate license, return signed token |
| GET | /api/delivery/download?token=... | BUYER | Verify token, count download, serve asset |

---

### 5. Security Design

- **JWT**: HS256, claims = {sub, userId, roles, iat, exp}
- **Access token TTL**: 15 minutes | **Refresh token TTL**: 7 days
- **Refresh rotation**: old token revoked in DB on each refresh
- **Gateway**: JwtGlobalFilter validates token → forwards X-User-Id + X-User-Roles
- **Each service**: re-validates JWT independently (defense in depth)
- **Internal calls**: X-Internal-Key header (from INTERNAL_API_KEY env var)
- **Signed download token**: HMAC-SHA256(licenseId|userId|expiry, jwt.secret), 15-min TTL

---

### 6. Inter-Service Communication (Feign)

```
rights-licensing-service ──Feign──► asset-catalog-service   /internal/assets/{id}
order-service            ──Feign──► rights-licensing-service /internal/licenses/issue
delivery-service         ──Feign──► rights-licensing-service /internal/licenses/{id}/validate
delivery-service         ──Feign──► rights-licensing-service /internal/licenses/{id}/increment-download
```

---

### 7. Non-Functional Requirements

- **Resilience**: Resilience4j circuit breakers on all gateway routes; fallback returns 503
- **Rate limiting**: 60 requests/minute per IP at gateway
- **Audit**: Every download creates an immutable row in download_audit_log
- **Virtual threads**: All MVC services use spring.threads.virtual.enabled=true
- **CORS**: CorsWebFilter on gateway allows all origins (demo configuration)
