# EQUILIBRIUM

Java + Spring Boot backend for portfolio rebalancing and tax-loss harvesting.

## Structure
- `backend`: Spring Boot application
- `docker-compose.yml`: local PostgreSQL, Redis, RabbitMQ
- `.github/workflows/ci.yml`: CI test workflow

## Local setup
1. Start infra:
   - `docker-compose up -d`
2. Run backend:
   - `cd backend`
   - `mvn spring-boot:run`

## Implemented domains
- Auth (`/api/v1/auth/*`)
- Portfolio + holdings CRUD
- Allocation drift endpoint
- Rebalancing recommendation and execution
- Tax harvesting opportunities
- Risk analytics
- Async backtest submit and status retrieval