## Ejecución 
* `./gradlew :reactive-web:bootRun`

## Compilar
* `./gradlew :app-service:compileJava --console=plain 2>&1 | tail -30`

## Errores
## Evitar errores en package e imports (Sincronizar)
+ `Ctrl+Shift+P → "Java: Clean Java Language Server Workspace"`
* `./gradlew clean build --refresh-dependencies --no-daemon`

## Compilar cada implementacion
* `./gradlew :model:compileJava`
* `./gradlew :usecase:compileJava`
* `./gradlew :model:compileJava :usecase:compileJava :postgres-repository:compileJava`

## Ejecutar test
* `./gradlew test`
* `./gradlew :model:test`
* `./gradlew :usecase:test`

## Generar reporte
### Muestra detalle de tests
* `./gradlew :usecase:test :model:test --console=plain 2>&1 | tail -50`
* `./gradlew :model:test --console=plain 2>&1 | tail -40`
### El reporte se genera en:
> build/reports/jacocoMergedReport/html/index.html
* `./gradlew jacocoMergedReport`

## Crear regsitros
```
curl -X POST http://localhost:8080/products \
  -H "Content-Type: application/json" \
  -d '{
    "id": "3",
    "name": "Nuevo Producto",
    "presentation": "Caja",
    "desciption": "Descripción del producto",
    "price": 150.75,
    "brandId": "1",
    "categoryId": "2"
  }'
```
```
curl -X POST http://localhost:8080/products \
  -H "Content-Type: application/json" \
  -d @resources/products.json \
  | jq
```
## Listar
* `curl http://localhost:8080/products | jq '.[].name'`

curl -X POST http://localhost:8080/products \
  -H "Content-Type: application/json" \
  -d '{"id": "6", "name": "Producto Auditado", "presentation": "Caja", "desciption": "Con auditoría", "price": 300.00, "brandId": "1", "categoryId": "2"}'

curl -s http://localhost:8080/products | jq '.[] | select(.id == "6")'
