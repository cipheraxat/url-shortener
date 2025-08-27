# URL Shortener System

A production-ready URL shortener service built with Spring Boot, MySQL, and Redis.

## System Architecture

![URL Shortener Architecture](https://mermaid.ink/img/pako:eNp1kktPwzAMx7-KlcOQxr3BYRLPiRPHIYHYpVNDG0jTKHF40Ol7O1s35IGlSxz_8_Mn-ZCWsIKM0sD1GnmhcD0mG-QuQCmM0vV5xLadX2wvlxvrWjjsT2dRIVYEn4DFOovSxwgvA-cMsXSt4yDBuWnvvwvM5Q-JtVrVBnJa8KVdHmOO0WFLUWlsDPFAWDo0wSOqGM9P_XD9Jdre-2TL17aL1Wh0HKWKN1pskZt09G8P9sUxePpxQ3Uh-C0RFNIyvDOGwRe1ESsF0l0eBDunWYEXhOukdVVwzVjmQrY3FXAJTnNuWqGWmAH4O3Tt5h3zJKX9HYM87WUYrHJQsGKfK0zKqkHZt80kC00bKKJvTMGQRHxZLSFj1PXZUStY3bQLNMroV5Uu_KiYLJOUcZzRE-3kBnr2V_ABSUfTiw)

This URL shortener system is designed to be scalable, maintainable, and high-performance. The architecture consists of several key components:

1. **Frontend**: Serves the web UI for users to interact with the system
2. **API Layer**: Spring Boot REST controllers that expose endpoints for URL shortening and redirection
3. **Service Layer**: Contains the business logic for URL operations
4. **Cache Layer**: Redis for fast access to frequently requested URLs
5. **Database**: MySQL for persistent storage of URLs and analytics data

## Core Features

### URL Shortening
- Create short URLs from long ones
- Support for custom aliases
- Configurable expiration dates

### Redirection
- Fast and efficient redirection to original URLs
- Handles non-existent URLs gracefully

### Analytics
- Tracks clicks on short URLs
- Collects browser and geographic data
- Provides visualization of traffic patterns

## API Endpoints

| Endpoint | Method | Description |
|----------|--------|-------------|
| `/api/shorten` | POST | Create a new short URL |
| `/{shortCode}` | GET | Redirect to the original URL |
| `/api/analytics/{shortCode}` | GET | Get analytics for a short URL |

### API Examples

#### Create a Short URL
```http
POST /api/shorten
Content-Type: application/json

{
  "url": "https://example.com/very/long/url/that/needs/shortening",
  "customCode": "myCustomCode",  // Optional
  "expiration": "2025-12-31T23:59:59" // Optional
}
```

Response:
```json
{
  "originalUrl": "https://example.com/very/long/url/that/needs/shortening",
  "shortCode": "myCustomCode",
  "shortUrl": "http://localhost:8080/myCustomCode",
  "createdAt": "2025-08-27T19:45:30",
  "expirationDate": "2025-12-31T23:59:59"
}
```

#### Get Analytics
```http
GET /api/analytics/myCustomCode
```

Response:
```json
{
  "shortCode": "myCustomCode",
  "originalUrl": "https://example.com/very/long/url/that/needs/shortening",
  "totalClicks": 42,
  "createdAt": "2025-08-27T19:45:30",
  "clicksByDay": {
    "2025-08-27": 12,
    "2025-08-28": 30
  },
  "browsers": {
    "Chrome": 30,
    "Firefox": 10,
    "Safari": 2
  },
  "geoDistribution": {
    "United States": 20,
    "India": 15,
    "Germany": 7
  }
}
```

## Technical Details

### Short Code Generation

The system uses a Base62 encoding algorithm to generate short codes. This provides a good balance between code length and the number of possible combinations.

```
Characters: a-z, A-Z, 0-9 (62 characters)
Code length: 7 characters
Possible combinations: 62^7 = ~3.5 trillion
```

### Collision Handling

The system handles collisions by:
1. First attempting to use a deterministic encoding based on the database ID
2. If a collision occurs, generating a random code
3. Retrying up to 5 times before failing

### Caching Strategy

Redis is used as a caching layer with the following configuration:
- URLs are cached for 24 hours by default
- Cache is invalidated when URLs expire
- Cache entries use the short code as the key

### Database Schema

The system uses two main tables:

**URL Table**
- `id`: Primary key
- `original_url`: The original long URL
- `short_code`: The generated short code
- `created_at`: Timestamp of creation
- `expiration_date`: Optional expiration date
- `created_by`: User who created the URL
- `is_custom`: Flag for custom short codes

**URL Stats Table**
- `id`: Primary key
- `url_id`: Foreign key to URL table
- `access_time`: Timestamp of access
- `ip_address`: Client IP address
- `user_agent`: Client browser info
- `referrer`: Referring page
- `geo_location`: Geographic location

## Scalability Considerations

The system is designed to be horizontally scalable:

1. **Stateless Application**: The Spring Boot application is stateless and can be scaled horizontally
2. **Database Sharding**: The database can be sharded based on short code prefixes
3. **Redis Clustering**: Redis can be configured in cluster mode for high availability
4. **Rate Limiting**: Implemented at the API level to prevent abuse

## Security Features

1. **Input Validation**: All user inputs are validated
2. **Rate Limiting**: Prevents abuse of the API
3. **SQL Injection Protection**: Using parameterized queries and JPA
4. **XSS Protection**: Proper encoding of user-generated content

## Installation and Setup

### Prerequisites
- Java 8 or higher
- Maven
- Docker and Docker Compose (optional)

### Local Setup

1. Clone the repository
```bash
git clone https://github.com/cipheraxat/url-shortener.git
cd url-shortener
```

2. Build the application
```bash
mvn clean package
```

3. Run with Docker Compose
```bash
docker-compose up -d
```

4. Access the application at http://localhost:8080

### Configuration Options

The application can be configured through the `application.properties` file or environment variables:

- `spring.datasource.url`: Database connection URL
- `spring.redis.host`: Redis host
- `app.base.url`: Base URL for generated short links
- `rate.limit.enabled`: Enable/disable rate limiting
- `rate.limit.requests-per-second`: Rate limit threshold