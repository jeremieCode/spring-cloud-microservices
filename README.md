# Spring Cloud Microservices: Products and Invoices

Distributed REST system with service discovery, automatic load balancing, and a monitoring dashboard. Horizontal scaling validated with Apache JMeter (up to 5000 concurrent users).

Built with Spring Boot 3.x, Spring Cloud (Eureka, LoadBalancer), Spring Data JPA, Maven.

---

## Project structure

```
projet-microservices/
├── services/
│   ├── eureka-server/          # Service registry (port 8761)
│   ├── produits-service/       # Products CRUD (ports 8081, 8086, 8087)
│   ├── produits-lb-service/    # Products load balancer (port 8082)
│   ├── facture-service/        # Invoice service (ports 8084, 8088, 8089)
│   ├── facture-lb-service/     # Invoice load balancer (port 8085)
│   └── monitor-service/        # Monitoring dashboard (port 9090)
├── tests/
│   ├── scenario_load_test.jmx  # JMeter test plan (scenarios S1/S2/S3)
│   ├── summary_S1.csv
│   ├── summary_S2.csv
│   ├── summary_S3.csv
│   └── *.png                   # Response time and throughput charts
├── docs/
│   └── report.pdf              # Full project report (French)
├── start-services.sh           # Start all services (supports --scenario 1|2|3)
└── test-api.sh                 # Manual smoke tests
```

## Running

Requires Java 17+ and Maven 3.8+.

```sh
chmod +x start-services.sh
./start-services.sh --scenario 3   # 1, 2, or 3 instances per service
```

| Endpoint          | URL                            |
|-------------------|--------------------------------|
| Eureka dashboard  | http://localhost:8761          |
| Products API      | http://localhost:8082/produits |
| Invoices API      | http://localhost:8085/factures |
| Monitor dashboard | http://localhost:9090          |

Stop everything with `Ctrl+C`.

## API

**Products** (via LB at `:8082`)

| Method | Endpoint                | Status    |
|--------|-------------------------|-----------|
| GET    | /produits               | 200       |
| GET    | /produits/{id}          | 200 / 404 |
| POST   | /produits               | 201       |
| PUT    | /produits/{id}          | 200 / 404 |
| PUT    | /produits/{id}/quantite | 200 / 404 |
| DELETE | /produits/{id}          | 204 / 404 |

**Invoices** (via LB at `:8085`)

| Method | Endpoint                 | Status    |
|--------|--------------------------|-----------|
| POST   | /factures                | 200       |
| GET    | /factures                | 200       |
| GET    | /factures/{id}           | 200 / 404 |
| GET    | /factures/client/{nom}   | 200       |
| GET    | /factures/statistiques/* | 200       |

## Performance

5000+ concurrent users, 27 400 requests per scenario. 0% error rate throughout.

| Scenario         | Mean latency | Throughput | Std deviation |
|------------------|-------------|------------|---------------|
| S1 - 1 instance  | 1410 ms     | 1631 req/s | 1529 ms       |
| S2 - 2 instances | 621 ms      | 1953 req/s | 753 ms        |
| S3 - 3 instances | 408 ms      | 2141 req/s | 454 ms        |

-71% mean latency and +31% throughput from S1 to S3. The gain is sub-linear: load balancing and Eureka coordination overhead only becomes negligible above ~2000 concurrent users.

See `docs/rapport.pdf` for the full analysis (French).
