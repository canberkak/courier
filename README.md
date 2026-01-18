# Courier Tracking API

A RESTful API for tracking courier locations and logging store entrances.

## Tech Stack

- Java 25
- Spring Boot 4.0.1
- PostgreSQL 18
- Liquibase
- Caffeine Cache
- MapStruct
- Docker

## Design Patterns

- **Strategy Pattern**: Distance calculation with multiple implementations (Haversine, Spherical Law, Equirectangular)
- **Observer Pattern**: Spring Events for async store entrance detection

## Running the Application

### With Docker (recommended)

```bash
docker compose up -d
```

App runs on `http://localhost:8080`

### Local Development

1. Start PostgreSQL:
```bash
docker compose up postgres -d
```

2. Run the app:
```bash
./gradlew bootRun
```

## API Endpoints

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/v1/couriers/{courierId}/locations` | Save courier location |
| GET | `/api/v1/couriers/{courierId}/total-distance` | Get total traveled distance (meters) |
| GET | `/api/v1/couriers/{courierId}/store-entrances` | List store entrances |
| GET | `/api/v1/stores` | List all stores |

### Example Request

```bash
curl -X POST http://localhost:8080/api/v1/couriers/1/locations \
  -H "Content-Type: application/json" \
  -d '{"lat": 40.9923, "lng": 29.1244, "time": "2024-01-18T10:00:00Z"}'
```

## Configuration

Distance calculator can be changed in `application.yml`:

```yaml
distance:
  calculator: haversine  # haversine, spherical, equirectangular
```

## Links

- Swagger UI: http://localhost:8080/swagger-ui.html
- Health Check: http://localhost:8080/actuator/health
