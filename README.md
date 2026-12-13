# URL Shortener

A simple demo of URL shortening service built with Spring Boot and Angular. 
It creates short links (random or custom), redirects to the original URL and counts clicks.

## Running locally

Requires JDK 17+, Node.js and npm.

```bash
# backend: http://localhost:8080
cd backend
./mvnw spring-boot:run

# frontend: http://localhost:4200
cd frontend
npm install
ng serve
```

Short links are built from `SHORT_DOMAIN` (locally `http://localhost:8080`).

## Endpoints

Base URL: `http://localhost:8080`

| Method | Endpoint | Description |
|---|---|---|
| `POST` | `/api/links` | Create a short link |
| `GET` | `/{shortCode}` | Redirect to the original URL and count the click (`302`) |
| `GET` | `/api/links/{shortCode}/stats` | Get click count, creation and expiration dates |
| `GET` | `/api/links` | List links |

`POST /api/links` body (`customCode` is optional):

```json
{
  "url": "https://www.google.com/",
  "customCode": "randomCC"
}
```

`GET /api/links` query parameters: `page` (default 0), `size` (default 20, max 100), `sort` (`clickCount` or `createdAt`).

## Limitations

- Only HTTP and HTTPS URLs, up to 2048 characters.
- Custom codes must be 6–20 characters, `a-z`, `A-Z`, `0-9`, and unique.
- Generated codes are 6 characters long.
- Expired links return `410 Gone`; unknown codes return `404 Not Found`.
- A page can contain at most 100 links.
