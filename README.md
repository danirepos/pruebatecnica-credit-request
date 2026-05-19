# Credit Request Service

Backend REST para registrar y operar solicitudes de credito. El servicio calcula la cuota mensual, enriquece montos con tipo de cambio MXN -> USD/EUR, persiste en PostgreSQL y publica eventos de negocio.

## Stack

- Java 17 y Spring Boot 3.5
- Spring Web, Validation, Data JPA, Actuator y Cache
- PostgreSQL 15 con Flyway
- RabbitMQ para eventos
- Frankfurter API con cache Caffeine y Resilience4j
- JUnit 5, Mockito, WireMock, Testcontainers y JaCoCo
- Docker Compose y GitHub Actions

## Levantar Local

```bash
docker compose up --build
```

Servicios disponibles:

- API: `http://localhost:8080`
- Swagger UI: `http://localhost:8080/swagger-ui.html`
- Health: `http://localhost:8080/actuator/health`
- PostgreSQL: `localhost:5432`, database `credit_request_db`, user/password `credit`
- RabbitMQ Management: `http://localhost:15672`, user/password `credit`

Apagar:

```bash
docker compose down
```

Borrar datos locales:

```bash
docker compose down -v
```

## Configuracion

| Variable | Default local |
| --- | --- |
| `SPRING_DATASOURCE_URL` | `jdbc:postgresql://localhost:5432/credit_request_db` |
| `SPRING_DATASOURCE_USERNAME` | `credit` |
| `SPRING_DATASOURCE_PASSWORD` | `credit` |
| `SPRING_RABBITMQ_HOST` | `localhost` |
| `SPRING_RABBITMQ_PORT` | `5672` |
| `SPRING_RABBITMQ_USERNAME` | `credit` |
| `SPRING_RABBITMQ_PASSWORD` | `credit` |
| `EXTERNAL_FRANKFURTER_URL` | `https://api.frankfurter.dev/v1` |

## Arquitectura

```mermaid
flowchart LR
    Client["HTTP client"] --> Web["web adapter<br/>controller, dto, errors"]
    Web --> InPort["input ports"]
    InPort --> Services["application services"]
    Services --> Domain["domain model<br/>pure Java"]
    Services --> RepoPort["repository ports"]
    Services --> FxPort["exchange rate port"]
    Services --> EventPort["event port"]
    RepoPort --> Jpa["JPA adapters"]
    FxPort --> Frankfurter["Frankfurter adapter"]
    EventPort --> Rabbit["RabbitMQ adapter"]
    Jpa --> Postgres["PostgreSQL + Flyway"]
```

El paquete `domain` no depende de Spring, JPA, Jackson ni HTTP. Los casos de uso hablan con puertos, y los adapters implementan los detalles de persistencia, mensajeria e integracion externa.

## API

Ruta principal: `/api/v1/credit-requests`.

Tambien se acepta `/api/v1/credit-applications` como alias compatible con el contrato original de la prueba.

### Crear Solicitud

```bash
curl -i -X POST http://localhost:8080/api/v1/credit-requests \
  -H "Content-Type: application/json" \
  -H "Idempotency-Key: demo-key-001" \
  -d '{
    "customerName": "Juan Perez Ramirez",
    "customerEmail": "juan.perez@example.com",
    "customerRfc": "PERJ850101ABC",
    "requestedAmount": 250000.00,
    "currency": "MXN",
    "termMonths": 24,
    "annualInterestRate": 0.18
  }'
```

La respuesta incluye `monthlyPayment`, `totalToPay`, equivalentes `amountUsd`/`amountEur`, estado y timestamps. Si Frankfurter falla, la solicitud se guarda y los campos FX quedan en `null`.

### Consultar

```bash
curl http://localhost:8080/api/v1/credit-requests/{id}
```

### Listar

```bash
curl "http://localhost:8080/api/v1/credit-requests?status=CREATED&page=0&size=10"
curl "http://localhost:8080/api/v1/credit-requests?customerRfc=PERJ850101ABC&minAmount=100000&maxAmount=500000"
```

### Cambiar Estado

```bash
curl -i -X PATCH http://localhost:8080/api/v1/credit-requests/{id}/status \
  -H "Content-Type: application/json" \
  -d '{
    "status": "UNDER_REVIEW",
    "reason": "Ready for analyst review"
  }'
```

Transiciones validas:

- `CREATED -> UNDER_REVIEW`
- `CREATED -> CANCELLED`
- `UNDER_REVIEW -> APPROVED`
- `UNDER_REVIEW -> REJECTED`
- `UNDER_REVIEW -> CANCELLED`

Estados `APPROVED`, `REJECTED` y `CANCELLED` son terminales.

### Auditoria y Cuotas

```bash
curl http://localhost:8080/api/v1/credit-requests/{id}/events
curl http://localhost:8080/api/v1/credit-requests/{id}/installments
```

El plan de pagos se genera automaticamente cuando una solicitud pasa a `APPROVED`.

## Errores

Formato unico:

```json
{
  "timestamp": "2026-05-19T12:00:00Z",
  "status": 400,
  "error": "Bad Request",
  "code": "VALIDATION_ERROR",
  "message": "annualInterestRate must be between 0.05 and 0.60",
  "path": "/api/v1/credit-requests"
}
```

## Pruebas

Windows:

```powershell
.\mvnw.cmd test
.\mvnw.cmd verify
```

Linux/macOS:

```bash
sh ./mvnw test
sh ./mvnw verify
```

`verify` ejecuta JaCoCo y valida minimo 70% de cobertura en dominio y capa de aplicacion.

Cobertura de pruebas:

- Calculo de cuota y reglas de transicion en dominio puro
- Servicio de registro con Frankfurter exitoso y fallido
- Idempotencia y conflicto por payload distinto
- Cambio de estado y generacion de cuotas
- Validaciones de DTO
- WireMock para Frankfurter
- Testcontainers para PostgreSQL/Flyway y RabbitMQ

## Base de Datos

Flyway corre al iniciar la aplicacion:

- `V1__init.sql`: tabla `credit_requests` con constraints e indices
- `V2__bonus_tables.sql`: `customers`, `credit_request_events`, `installments`, `idempotency_records`

Consultas utiles:

```bash
docker exec credit-request-postgres psql -U credit -d credit_request_db -c "select status, count(*) from credit_requests group by status;"
docker exec credit-request-rabbitmq rabbitmqctl list_queues name messages
```

## Postman

La carpeta `postman/` incluye:

- `Credit Request Service.postman_collection.json`
- `local.postman_environment.json`

Importa ambos archivos, selecciona `Credit Request Service - Local` y ejecuta las carpetas en orden.

## Decisiones

- Los montos usan `BigDecimal`; no se usa `double`/`float`.
- JPA corre con `ddl-auto=none`; el esquema vive en Flyway.
- Frankfurter esta detras de `ExchangeRateProvider`, por lo que el dominio no conoce HTTP ni el proveedor externo.
- La cache de tasas dura 1 hora para reducir llamadas repetidas.
- El header `Idempotency-Key` es opcional. Mismo header y payload devuelve la misma solicitud; mismo header con payload distinto devuelve `409`.
- Los eventos RabbitMQ usan `credit.request.registered` y `credit.request.status_changed`.

## Bonus Incluidos

- Cache de tipos de cambio
- Retry y circuit breaker
- Auditoria de eventos
- Tabla de clientes reutilizable por RFC
- Tabla de cuotas y generacion automatica al aprobar
- RabbitMQ en Compose
- Idempotencia
- Swagger UI
- JaCoCo
- Testcontainers y WireMock
- GitHub Actions

## Azure

Una ruta simple de despliegue seria publicar la imagen en Azure Container Registry, usar Azure Database for PostgreSQL Flexible Server y ejecutar el contenedor en Azure App Service for Containers. Para un entorno mas robusto: AKS, secretos desde Key Vault, probes de Actuator y RabbitMQ/Service Bus como infraestructura de mensajeria.
