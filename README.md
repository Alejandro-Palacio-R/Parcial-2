# Sistema de entradas para piscina publica

Aplicacion web con microservicios Java Spring Boot para autenticacion JWT y compra/listado de entradas por horario.

## Arquitectura

- `gateway-service`: sirve la interfaz web hecha en React y reenvia las rutas `/api` a los servicios internos.
- `auth-service`: gestiona registro, login, roles y JWT. Persiste usuarios en PostgreSQL.
- `ticket-service`: gestiona compra y consulta de entradas. Persiste entradas en MySQL.
- `pool-service`: publica horarios y cupos disponibles de la piscina.

Cada microservicio usa capas separadas: `controller`, `service`, `repository`, `domain`, `dto` y `config`.

## Roles

- `USER`: puede comprar entradas y ver solamente sus propias entradas.
- `ADMIN`: puede ver todas las entradas y ordenarlas por `id`, `userEmail`, `entryTime`, `price` o `status`.

Usuarios iniciales:

- Admin: `admin@pool.com` / `admin123`
- Usuario: `user@pool.com` / `user123`

## Ejecutar con Docker

```bash
docker compose up --build
```

Luego abre:

```text
http://localhost:8080
```

## Endpoints principales

```http
POST /api/auth/register
POST /api/auth/login
POST /api/tickets
GET  /api/tickets/mine?sortBy=entryTime&direction=asc
GET  /api/tickets/admin/all?sortBy=entryTime&direction=asc
GET  /api/pool/slots
```

Los endpoints de entradas requieren header:

```http
Authorization: Bearer <token>
```

## Bases de datos

- PostgreSQL expuesto en `localhost:5433`, base `pool_auth`.
- MySQL expuesto en `localhost:3307`, base `pool_tickets`.

Spring crea y actualiza las tablas automaticamente con `ddl-auto: update`.
