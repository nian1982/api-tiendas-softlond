## Tecnologías

| Tecnología | Versión | Propósito |
|---|---|---|
| Java | 21 | Lenguaje base |
| Spring Boot | 3.2.3 | Framework principal |
| Spring WebFlux | - | API reactiva (RouterFunctions + HandlerFunctions) |
| Spring Data R2DBC | - | Acceso reactivo a base de datos |
| PostgreSQL | 16 | Base de datos relacional |
| Project Reactor | - | Tipos reactivos Mono/Flux |
| Lombok | 1.18.32 | Reducción de boilerplate |
| Gradle | 8.2.1 | Build tool |
| JUnit 5 | - | Tests unitarios |
| Mockito | - | Mocks en tests |
| JaCoCo | 0.8.10 | Cobertura de código |

## Arquitectura

Capas (Hexagonal):
```
Handler (Controller) → UseCase (Service) → Gateway (Repository interface) → Impl (R2DBC)
```

## Requisitos

- JDK 21+
- PostgreSQL 16+ (puerto 5435, schema `softlond`, usuario `nian:8203`)
- Docker (opcional, para PostgreSQL)

## Ejecución

```bash
./gradlew bootRun
```

La API corre en `http://localhost:8081`

---

## Autenticación

La API usa **HTTP Basic Auth** con dos roles:

| Usuario | Contraseña | Rol | Acceso |
|---|---|---|---|
| `user` | `user` | `USER` | Solo lectura (`GET`) |
| `admin` | `admin` | `ADMIN` | Lectura y escritura (`GET`, `POST`, `PUT`, `DELETE`) |

Endpoints públicos: ninguno (todo requiere autenticación).

```bash
# Ejemplos rápidos
curl -u user:user  http://localhost:8081/products              # ✅ lectura
curl -u user:user -X POST http://localhost:8081/products ...   # ❌ 403 Forbidden
curl -u admin:admin -X POST http://localhost:8081/stores ...   # ✅ escritura
```

## Compilar

```bash
./gradlew build
```

### Módulos individuales

```bash
./gradlew :model:compileJava
./gradlew :usecase:compileJava
./gradlew :postgres-repository:compileJava
./gradlew :reactive-web:compileJava
```

## Tests

```bash
# Todos los tests
./gradlew test

# Por módulo
./gradlew :model:test
./gradlew :usecase:test
```

### Reporte de cobertura

```bash
./gradlew jacocoMergedReport
# Abrir: build/reports/jacocoMergedReport/html/index.html
```

## Endpoints

### Tiendas (Stores)

| Método | Ruta | Descripción |
|---|---|---|---|
| GET | `/stores` | Listar tiendas |
| GET | `/stores/{id}` | Obtener tienda por ID |
| POST | `/stores` | Crear tienda |
| PUT | `/stores/{id}` | Actualizar tienda |
| DELETE | `/stores/{id}` | Eliminar tienda |
| GET | `/stores/{id}/products` | Productos de una tienda |

### Productos

| Método | Ruta | Descripción |
|---|---|---|---|
| GET | `/products` | Listar productos |
| GET | `/products/{id}` | Obtener producto por ID |
| POST | `/products` | Crear producto |
| PUT | `/products/{id}` | Actualizar producto |
| DELETE | `/products/{id}` | Eliminar producto |
| GET | `/products/search?name=xxx` | Buscar por nombre de producto |
| GET | `/products/search?store=xxx` | Buscar por nombre de tienda |

## Ejemplos con curl

> Todos los ejemplos usan `admin:admin` (acceso total).  
> Para solo lectura, reemplaza `-u admin:admin` por `-u user:user`.

### Tiendas

```bash
# Crear tienda (admin)
curl -s -u admin:admin -X POST http://localhost:8081/stores \
  -H "Content-Type: application/json" \
  -d '{"name":"Tienda Central","description":"Tienda principal"}' | jq

# Listar tiendas
curl -s -u admin:admin http://localhost:8081/stores | jq

# Obtener tienda por ID
curl -s -u admin:admin http://localhost:8081/stores/1 | jq

# Actualizar tienda (admin)
curl -s -u admin:admin -X PUT http://localhost:8081/stores/1 \
  -H "Content-Type: application/json" \
  -d '{"name":"Tienda Central VIP","description":"Actualizada"}' | jq

# Eliminar tienda (admin)
curl -s -u admin:admin -o /dev/null -w "HTTP %{http_code}" -X DELETE http://localhost:8081/stores/1

# Productos de una tienda
curl -s -u admin:admin http://localhost:8081/stores/1/products | jq
```

### Productos

```bash
# Crear producto (admin)
curl -s -u admin:admin -X POST http://localhost:8081/products \
  -H "Content-Type: application/json" \
  -d '{"name":"Laptop","presentation":"Unidad","description":"Laptop gaming","price":1500.00,"stock":10,"storeId":"1"}' | jq

# Listar productos
curl -s -u admin:admin http://localhost:8081/products | jq

# Obtener producto por ID
curl -s -u admin:admin http://localhost:8081/products/1 | jq

# Actualizar producto (admin)
curl -s -u admin:admin -X PUT http://localhost:8081/products/1 \
  -H "Content-Type: application/json" \
  -d '{"name":"Laptop Pro","presentation":"Unidad","description":"Mejorada","price":1800.00,"stock":5,"storeId":"1"}' | jq

# Eliminar producto (admin)
curl -s -u admin:admin -o /dev/null -w "HTTP %{http_code}" -X DELETE http://localhost:8081/products/1

# Buscar producto por nombre (búsqueda parcial)
curl -s -u admin:admin "http://localhost:8081/products/search?name=Laptop" | jq

# Buscar productos por nombre de tienda (búsqueda parcial)
curl -s -u admin:admin "http://localhost:8081/products/search?store=Central" | jq
```

### Demostración de roles

```bash
# user:user puede leer
curl -s -u user:user http://localhost:8081/products | jq '. | length'

# user:user NO puede crear (devuelve 403)
curl -s -u user:user -X POST http://localhost:8081/stores \
  -H "Content-Type: application/json" \
  -d '{"name":"Hack","description":"Intento"}' | jq

# admin:admin puede crear (devuelve 201)
curl -s -u admin:admin -X POST http://localhost:8081/stores \
  -H "Content-Type: application/json" \
  -d '{"name":"Nueva Tienda","description":"Creada por admin"}' | jq

# Sin autenticación → 401
curl -s -o /dev/null -w "HTTP %{http_code}" http://localhost:8081/products
```

### Respuestas esperadas

Todas las respuestas siguen el formato genérico `ApiResponse`:

| Campo     | Tipo    | Descripción                            |
|-----------|---------|----------------------------------------|
| `success` | boolean | `true` para éxito, `false` para error  |
| `url`     | string  | Ruta del request (ej. `/products/1`)   |
| `status`  | string  | Código de estado HTTP (ej. `"OK"`)     |
| `code`    | int     | Código numérico HTTP (ej. `200`)       |
| `data`    | object  | Datos de la respuesta (o `null` en error) |
| `message` | string  | Mensaje de error (solo en error)        |
| `timestamp` | string | Fecha/hora ISO 8601                    |

#### Autenticado correctamente
```json
// GET /products/1 con -u admin:admin
{
  "success": true,
  "url": "/products/1",
  "status": "OK",
  "code": 200,
  "data": {
    "id": "1",
    "name": "Laptop",
    "presentation": "Unidad",
    "description": "Laptop gaming",
    "price": 1500.00,
    "stock": 10,
    "storeId": "1"
  },
  "message": null,
  "timestamp": "2026-05-28T12:00:00"
}
```

#### Sin autenticación (401)
```json
// GET /products (sin -u)
{
  "success": false,
  "url": "/products",
  "status": "UNAUTHORIZED",
  "code": 401,
  "data": null,
  "message": "Authentication required",
  "timestamp": "2026-05-28T12:00:00"
}
```

#### Credenciales inválidas (401)
```json
// GET /products con -u foo:bar
{
  "success": false,
  "url": "/products",
  "status": "UNAUTHORIZED",
  "code": 401,
  "data": null,
  "message": "Authentication required",
  "timestamp": "2026-05-28T12:00:00"
}
```

#### Usuario sin permisos de escritura (403)
```json
// POST /stores con -u user:user
{
  "success": false,
  "url": "/stores",
  "status": "FORBIDDEN",
  "code": 403,
  "data": null,
  "message": "Access denied",
  "timestamp": "2026-05-28T12:00:00"
}
```

#### Recurso no encontrado (404)
```json
// GET /products/999 con -u admin:admin
{
  "success": false,
  "url": "/products/999",
  "status": "NOT_FOUND",
  "code": 404,
  "data": null,
  "message": "Producto no encontrado con id: 999",
  "timestamp": "2026-05-28T12:00:00"
}
```

## Flujo completo de prueba

```bash
AUTH="-u admin:admin"

# 1. Crear tienda
STORE_ID=$(curl -s $AUTH -X POST http://localhost:8081/stores \
  -H "Content-Type: application/json" \
  -d '{"name":"Mi Tienda","description":"Test"}' | jq -r '.id')

# 2. Crear productos asociados
curl -s $AUTH -X POST http://localhost:8081/products \
  -H "Content-Type: application/json" \
  -d "{\"name\":\"Producto 1\",\"presentation\":\"Unidad\",\"description\":\"Desc\",\"price\":100.00,\"stock\":10,\"storeId\":\"$STORE_ID\"}" | jq

curl -s $AUTH -X POST http://localhost:8081/products \
  -H "Content-Type: application/json" \
  -d "{\"name\":\"Producto 2\",\"presentation\":\"Caja\",\"description\":\"Desc 2\",\"price\":200.00,\"stock\":5,\"storeId\":\"$STORE_ID\"}" | jq

# 3. Listar productos de la tienda
curl -s $AUTH "http://localhost:8081/stores/$STORE_ID/products" | jq

# 4. Buscar producto por nombre
curl -s $AUTH "http://localhost:8081/products/search?name=Producto" | jq

# 5. Buscar por nombre de tienda
curl -s $AUTH "http://localhost:8081/products/search?store=Mi%20Tienda" | jq
```

## Autenticación

### Obtener usuario autenticado

```bash
curl -u user:pass http://localhost:8081/auth/me | jq
```

Respuesta:
```json
{
  "success": true,
  "url": "/auth/me",
  "status": "OK",
  "code": 200,
  "data": {
    "username": "admin",
    "roles": ["ROLE_ADMIN"]
  },
  "message": null,
  "timestamp": "2026-05-28T12:00:00"
}
```


