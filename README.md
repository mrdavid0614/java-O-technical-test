# OrionTek – API de Clientes

API REST para gestionar los clientes de la empresa **OrionTek**, donde **cada cliente puede tener N direcciones**.

Hecha con **Java 21**, **Spring Boot 4** y **PostgreSQL**.

## Tecnologías

| Tecnología | Para qué se usa |
|---|---|
| Java 21 | Lenguaje |
| Spring Boot 4 (Web MVC) | API REST |
| Spring Data JPA / Hibernate | Acceso a la base de datos |
| PostgreSQL 17 | Base de datos (corre en Docker) |
| Bean Validation | Validar los datos de entrada |
| springdoc-openapi (Swagger UI) | Documentar y probar la API desde el navegador |
| JUnit 5 + MockMvc + H2 | Tests de integración (no necesitan Docker) |

## Requisitos

- **Java 21** o superior
- **Docker** (solo para levantar PostgreSQL)
- No hace falta instalar Maven: el proyecto trae el *Maven Wrapper* (`./mvnw`).

## Cómo ejecutarlo

```bash
# 1. Levantar PostgreSQL
docker compose up -d

# 2. Arrancar la aplicación
./mvnw spring-boot:run
```

La API queda disponible en `http://localhost:8080`.

👉 **Swagger UI:** http://localhost:8080/swagger-ui.html (ahí se pueden probar todos los endpoints).

👉 **`requests.http`:** peticiones de ejemplo de todos los endpoints (incluidos los errores 400, 404 y 409), listas para ejecutar con un clic desde IntelliJ IDEA o VS Code (extensión *REST Client*).

Las tablas (`clients` y `addresses`) se crean automáticamente al arrancar.

Para apagar la base de datos: `docker compose down` (los datos se guardan en un volumen de Docker).

## Ejecutar los tests

```bash
./mvnw test
```

Los tests levantan la aplicación completa con una base de datos en memoria (H2) y prueban todos los endpoints.

## Modelo de datos

```
┌──────────────┐ 1        N ┌──────────────────┐
│   clients    │────────────│    addresses     │
├──────────────┤            ├──────────────────┤
│ id           │            │ id               │
│ first_name   │            │ street           │
│ last_name    │            │ city             │
│ email (único)│            │ province         │
│ phone        │            │ postal_code      │
└──────────────┘            │ country          │
                            │ client_id  (FK)  │
                            └──────────────────┘
```

Al borrar un cliente se borran también todas sus direcciones.

## Endpoints

### Clientes

| Método | URL | Descripción |
|---|---|---|
| GET | `/api/clients` | Listar clientes (con sus direcciones) |
| GET | `/api/clients?search=perez` | Buscar por nombre o apellido |
| GET | `/api/clients/{id}` | Obtener un cliente |
| POST | `/api/clients` | Crear un cliente (puede incluir direcciones) |
| PUT | `/api/clients/{id}` | Actualizar los datos de un cliente |
| DELETE | `/api/clients/{id}` | Eliminar un cliente y sus direcciones |

### Direcciones de un cliente

| Método | URL | Descripción |
|---|---|---|
| GET | `/api/clients/{clientId}/addresses` | Listar las direcciones del cliente |
| GET | `/api/clients/{clientId}/addresses/{addressId}` | Obtener una dirección |
| POST | `/api/clients/{clientId}/addresses` | Agregar una dirección |
| PUT | `/api/clients/{clientId}/addresses/{addressId}` | Actualizar una dirección |
| DELETE | `/api/clients/{clientId}/addresses/{addressId}` | Eliminar una dirección |

### Ejemplos

Crear un cliente con dos direcciones:

```bash
curl -X POST http://localhost:8080/api/clients \
  -H "Content-Type: application/json" \
  -d '{
    "firstName": "Juan",
    "lastName": "Pérez",
    "email": "juan@example.com",
    "phone": "809-555-1234",
    "addresses": [
      { "street": "Calle 1 #10", "city": "Santo Domingo", "country": "República Dominicana" },
      { "street": "Av. Duarte #25", "city": "Santiago", "province": "Santiago", "postalCode": "51000", "country": "República Dominicana" }
    ]
  }'
```

Agregar otra dirección al cliente 1:

```bash
curl -X POST http://localhost:8080/api/clients/1/addresses \
  -H "Content-Type: application/json" \
  -d '{ "street": "Calle 5", "city": "La Vega", "country": "República Dominicana" }'
```

### Errores

| Código | Cuándo |
|---|---|
| 400 | Datos inválidos (campo obligatorio vacío, email mal escrito, JSON mal formado) |
| 404 | El cliente o la dirección no existe |
| 409 | Ya existe otro cliente con ese email |

Ejemplo de respuesta 400:

```json
{
  "status": 400,
  "message": "Datos inválidos",
  "errors": {
    "firstName": "El nombre es obligatorio",
    "email": "El email no es válido"
  },
  "timestamp": "2026-12-16T20:47:14"
}
```

## Estructura del proyecto

```
src/main/java/com/oriontek/clients
├── ClientsApiApplication.java   → punto de entrada
├── model/        → entidades JPA (Client, Address) = tablas de la base de datos
├── repository/   → acceso a datos (Spring Data JPA)
├── service/      → lógica de negocio
├── controller/   → endpoints REST
└── exception/    → errores y su conversión a respuestas JSON
```
