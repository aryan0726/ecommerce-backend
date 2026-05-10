# AI-Powered E-Commerce Backend

Production-grade Spring Boot 3 backend with AI search using Google Gemini.

## Tech Stack
- Java 21, Spring Boot 3, PostgreSQL, Redis, Kafka
- JWT Authentication, Flyway, Docker, Swagger

## Features
- User authentication (JWT, roles USER/ADMIN)
- Product CRUD (admin only)
- Shopping cart
- Order placement with Kafka event
- AI natural‑language product search (Gemini API)
- Redis caching for products
- Global exception handling

## Running locally
1. Start infrastructure: `docker-compose up -d`
2. Set environment variables in `.env` (copy from `.env.example`)
3. Run: `./mvnw spring-boot:run`

## API Documentation
Swagger UI: http://localhost:8080/swagger-ui.html

## AI Search Example
POST /api/ai/search
{
  "query": "gaming laptop under 60000"
}
→ Returns filtered product list.
