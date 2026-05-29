# Manual Completo: Construcción del Proyecto Base Spring Boot Reactive

## Índice
1. [¿Qué es este proyecto?](#qué-es-este-proyecto)
2. [Arquitectura Hexagonal](#arquitectura-hexagonal)
3. [Estructura de Carpetas](#estructura-de-carpetas)
4. [Configuración Paso a Paso](#configuración-paso-a-paso)
5. [Creación de Módulos](#creación-de-módulos)
6. [Configuración de Gradle por Módulo](#configuración-de-gradle-por-módulo)
7. [Flujo de una Solicitud](#flujo-de-una-solicitud)
8. [Pruebas (Tests)](#pruebas-tests)
9. [Glosario](#glosario)

---

## ¿Qué es este proyecto?

Este es un **proyecto plantilla** (o "esqueleto") que ya tiene todo configurado para crear servicios web (APIs) que:
- Se comunican por internet usando HTTP
- Guardan información en MongoDB (una base de datos)
- Manejan múltiples solicitudes simultáneas eficientemente (programación reactiva)
- Mantienen el código organizado y limpio

**Analogía:** Es como un kit de construcción de casas que ya trae los cimientos, las paredes y el techo armados. Tú solo tienes que decorar y agregar las habitaciones que necesitas.

---

## Arquitectura Hexagonal

La arquitectura hexagonal (también llamada "Puertos y Adaptadores") organiza el código en capas concéntricas:

```
                    ┌─────────────────────────────────┐
                    │      CAPA DE ENTRADA (API)      │
                    │  Recibe solicitudes de internet │
                    │  (HTTP/REST)                    │
                    └──────────────┬──────────────────┘
                                   │
                    ┌──────────────▼──────────────────┐
                    │    CAPA DE LÓGICA DE NEGOCIO    │
                    │  Aquí están las reglas del      │
                    │  negocio (validaciones, etc.)   │
                    └──────────────┬──────────────────┘
                                   │
                    ┌──────────────▼──────────────────┐
                    │       CAPA DE DOMINIO           │
                    │  Las "entidades" o "cosas" que  │
                    │  maneja el sistema              │
                    └──────────────┬──────────────────┘
                                   │
                    ┌──────────────▼──────────────────┐
                    │    CAPA DE INFRAESTRUCTURA       │
                    │  Conexión con bases de datos,   │
                    │  servicios externos, etc.        │
                    └─────────────────────────────────┘
```

**Beneficio:** Si mañana quieres cambiar la base de datos de MongoDB a MySQL, solo cambias la capa de abajo sin tocar las demás capas.

---

## Estructura de Carpetas

```
proyecto-base/
│
├── build.gradle                    ← Configuración GENERAL de Gradle
├── main.gradle                     ← Configuración común para TODOS los módulos
├── settings.gradle                 ← Declara qué módulos existen
├── gradle.properties               ← Propiedades del proyecto
├── gradlew / gradlew.bat           ← Scripts para ejecutar Gradle
│
├── domain/                         ← "El núcleo" del negocio
│   ├── model/                      ← Las entidades (cosas del sistema)
│   │   ├── build.gradle            ← Configuración del módulo model
│   │   └── src/
│   │       └── main/java/co/com/base/model/
│   │           ├── Product.java
│   │           └── gateways/       ← Interfaces (contratos)
│   │
│   └── usecase/                    ← Lógica de negocio
│       ├── build.gradle            ← Configuración del módulo usecase
│       └── src/
│           └── main/java/co/com/base/usecase/
│               └── CreateProductUseCase.java
│
├── infrastructure/                 ← "Herramientas técnicas"
│   ├── driven-adapters/
│   │   └── mongo-repository/       ← Conexión con MongoDB
│   │       ├── build.gradle        ← Configuración del módulo mongo
│   │       └── src/
│   │           └── main/java/co/com/base/mongo/
│   │
│   └── entry-points/
│       └── reactive-web/           ← Entrada HTTP (API REST)
│           ├── build.gradle        ← Configuración del módulo web
│           └── src/
│               └── main/java/co/com/base/api/
│
└── applications/
    └── app-service/               ← La aplicación principal (arranca todo)
        ├── build.gradle           ← Configuración del módulo app
        └── src/
            └── main/java/co/com/base/appservice/
```

---

## Creación de la Estructura de Directorios

Para que Gradle funcione correctamente, cada módulo debe tener la estructura estándar de directorios. Ejecuta estos comandos:

```bash
# Módulo: domain/model
mkdir -p /home/nian/Downloads/soflond/api/base_api/domain/model/src/{main,test}/{java,resources}

# Módulo: domain/usecase
mkdir -p /home/nian/Downloads/soflond/api/base_api/domain/usecase/src/{main,test}/{java,resources}

# Módulo: applications/app-service
mkdir -p /home/nian/Downloads/soflond/api/base_api/applications/app-service/src/{main,test}/{java,resources}

# Módulo: infrastructure/driven-adapters/mongo-repository
mkdir -p /home/nian/Downloads/soflond/api/base_api/infrastructure/driven-adapters/mongo-repository/src/{main,test}/{java,resources}

# Módulo: infrastructure/entry-points/reactive-web
mkdir -p /home/nian/Downloads/soflond/api/base_api/infrastructure/entry-points/reactive-web/src/{main,test}/{java,resources}
```

**Explicación:**
- `src/main/java`: Código fuente principal
- `src/main/resources`: Archivos de configuración (application.yml, etc.)
- `src/test/java`: Código de pruebas
- `src/test/resources`: Archivos de configuración para pruebas

---

## Configuración Paso a Paso

### PASO 1: Configurar `gradle.properties`

Este archivo define las **propiedades globales** del proyecto.

**Archivo:** `gradle.properties`
```properties
analytics=false                    # Desactiva análisis de uso
systemProp.version=3.15.1          # Versión del sistema
package=co.com.base                # Paquete base (cámbialo según tu empresa)
reactive=true                       # Habilita programación reactiva
language=java                      # Lenguaje de programación
org.gradle.parallel=true           # Compila módulos en paralelo (más rápido)
metrics=false                      # Desactiva métricas
lombok=true                        # Usa Lombok (reduce código repetitivo)
```

**Explicación:**
- `package`: Es como el "apellido" de todas tus clases. Todo código que escribas debe estar dentro de `co.com.base`.
- `reactive=true`: Significa que el sistema puede manejar muchas solicitudes a la vez sin bloquearse.
- `lombok=true`: Lombok es una herramienta que te ahorra escribir código repetitivo (getters, setters, constructores).

---

### PASO 2: Configurar `settings.gradle`

Este archivo le dice a Gradle **qué módulos existen** y **dónde están ubicados**.

**Archivo:** `settings.gradle`
```groovy
pluginManagement {
    repositories {
        gradlePluginPortal()    // Busca plugins en el portal oficial de Gradle
    }
}

rootProject.name = 'proyecto-base'    // Nombre del proyecto

// Declarar los módulos (como "registrarlos" en el sistema)
include 'app-service'
include 'model'
include 'usecase'
include 'mongo-repository'
include 'reactive-web'

// Donde están físicamente ubicados (ruta de carpetas)
project(':app-service').projectDir = file('applications/app-service')
project(':model').projectDir = file('domain/model')
project(':usecase').projectDir = file('domain/usecase')
project(':mongo-repository').projectDir = file('infrastructure/driven-adapters/mongo-repository')
project(':reactive-web').projectDir = file('infrastructure/entry-points/reactive-web')
```

**Explicación:**
- `include 'model'`: Registra un módulo llamado "model".
- `project(':model').projectDir = file('domain/model')`: Le dice a Gradle que el código del módulo "model" está en la carpeta `domain/model`.
- Los dos puntos `:` indican que es un subproyecto (módulo).

---

### PASO 3: Configurar `build.gradle` (Raíz)

Este archivo define **versiones de herramientas** y configuraciones que se aplican a TODO el proyecto.

**Archivo:** `build.gradle` (raíz)
```groovy
// Definir versiones de herramientas (como "números de versión" de software)
buildscript {
    ext {
        springBootVersion = '3.2.3'      // Versión de Spring Boot
        jacocoVersion = '0.8.10'         // Versión de JaCoCo (reporte de pruebas)
        lombokVersion = '1.18.32'        // Versión de Lombok
        log4jVersion = '2.21.1'          // Versión de Log4j (logs)
    }
}

// Plugins que se usan en el proyecto
plugins {
    // Plugin de Spring Boot (no se aplica aquí, se aplica en módulos específicos)
    id 'org.springframework.boot' version "${springBootVersion}" apply false
    id 'jacoco'    // Para medir cuánto código está cubierto por pruebas
}

// Aplicar configuración común (ver archivo main.gradle)
apply from: './main.gradle'
```

---

### PASO 4: Configurar `main.gradle`

Este archivo tiene **configuraciones que se aplican a TODOS los módulos** (subproyectos).

**Archivo:** `main.gradle`
```groovy
// Configuración para TODOS los proyectos (incluye la raíz)
allprojects {
    repositories {
        mavenCentral()                                          // Repositorio principal de Java
        maven { url "https://repo.spring.io/snapshot" }        // Proyectos en desarrollo de Spring
        maven { url "https://repo.spring.io/milestone" }       // Versiones RC de Spring
    }
}

// Configuración para los MÓDULOS (subproyectos)
subprojects {
    // Aplicar plugins necesarios
    apply plugin: 'java'                        // Permite compilar código Java
    apply plugin: 'jacoco'                      // Mide cobertura de pruebas
    apply plugin: 'io.spring.dependency-management'  // Gestiona versiones de Spring

    // Configurar versión de Java (Java 17)
    java {
        toolchain {
            languageVersion = JavaLanguageVersion.of(17)
        }
    }

    // Configurar pruebas (tests)
    tasks.named('test').configure {
        useJUnitPlatform()              // Usa JUnit 5 (framework de pruebas)
        finalizedBy(tasks.jacocoTestReport)  // Genera reporte después de probar
    }

    // Excluir ciertas librerías conflictivas
    configurations {
        all*.exclude group: 'org.apache.logging.log4j', module: 'log4j-slf4j2-impl'
    }

    // DEPENDENCIAS (librerías) que TODOS los módulos necesitan
    dependencies {
        // Programación reactiva (manejo de múltiples solicitudes)
        implementation 'io.projectreactor:reactor-core'
        implementation 'io.projectreactor.addons:reactor-extra'

        // Herramientas para pruebas
        testImplementation 'io.projectreactor.tools:blockhound-junit-platform:1.0.8.RELEASE'
        testRuntimeOnly 'org.junit.platform:junit-platform-launcher'
        testImplementation 'io.projectreactor:reactor-test'
        testImplementation "org.springframework.boot:spring-boot-starter-test"

        // Lombok (reduce código repetitivo)
        compileOnly "org.projectlombok:lombok:${lombokVersion}"
        annotationProcessor "org.projectlombok:lombok:${lombokVersion}"
        testCompileOnly "org.projectlombok:lombok:${lombokVersion}"
        testAnnotationProcessor "org.projectlombok:lombok:${lombokVersion}"

        // Plataforma de dependencias de Spring Boot (asegura versiones compatibles)
        implementation platform("org.springframework.boot:spring-boot-dependencies:${springBootVersion}")
    }

    // Configuración adicional para pruebas en Java 13+
    tasks.withType(Test).configureEach {
        if (JavaVersion.current().isCompatibleWith(JavaVersion.VERSION_13)) {
            jvmArgs += ["-XX:+AllowRedefinitionToAddDeleteMethods"]
        }
    }

    // Configurar reporte de cobertura de pruebas (JaCoCo)
    jacocoTestReport {
        dependsOn test
        reports {
            xml.setRequired true
            xml.setOutputLocation file("${buildDir}/reports/jacoco.xml")
            csv.setRequired false
            html.setOutputLocation file("${buildDir}/reports/jacocoHtml")
        }
    }
}

// Configuración global de JaCoCo
jacoco {
    toolVersion = "${jacocoVersion}"
    reportsDirectory.set(file("$buildDir/reports"))
}

// Tarea para generar un reporte UNIFICADO de todos los módulos
tasks.register('jacocoMergedReport', JacocoReport) {
    dependsOn subprojects.collect { it.tasks.named('test') }
    dependsOn subprojects.collect { it.tasks.named('jacocoTestReport') }
    additionalSourceDirs.setFrom files(subprojects*.sourceSets.main.allSource.srcDirs)
    sourceDirectories.setFrom files(subprojects*.sourceSets.main.allSource.srcDirs)
    classDirectories.setFrom files(subprojects*.sourceSets.main.output)
    executionData.setFrom files(subprojects.collect { it.layout.buildDirectory.file('jacoco/test.exec') })
    reports {
        xml.required.set(true)
        csv.required.set(false)
        html.required.set(true)
    }
}

// Configuración para MapStruct (generación de mappers)
tasks.withType(JavaCompile).configureEach {
    options.compilerArgs = ['-Amapstruct.suppressGeneratorTimestamp=true']
}

// Configurar versión de Gradle Wrapper
tasks.named('wrapper') {
    gradleVersion = '8.2.1'
}
```

---

## Configuración de Gradle por Módulo

### MÓDULO 1: `domain/model` (El Núcleo)

Este es el módulo "puro" - no depende de nada más. Es la base sobre la cual se construye todo.

**Archivo:** `domain/model/build.gradle`
```groovy
// ¡Está VACÍO intencionalmente!
// No necesita dependencias porque es el núcleo del sistema.
// Aquí solo definimos entidades puras (clases de datos) e interfaces.
```

**¿Por qué está vacío?**
- Es el centro de la arquitectura hexagonal
- No debe depender de librerías externas
- Solo define "qué es" el negocio, no "cómo se implementa"

---

### MÓDULO 2: `domain/usecase` (Lógica de Negocio)

Este módulo SÍ depende de `model` porque necesita conocer las entidades.

**Archivo:** `domain/usecase/build.gradle`
```groovy
dependencies {
    // Dependencia hacia el módulo 'model' (necesita conocer las entidades)
    implementation project(':model')

    // Spring Context (para inyección de dependencias y anotaciones)
    implementation group: 'org.springframework', name: 'spring-context', version: '6.1.6'
}
```

**Explicación:**
- `implementation project(':model')`: "Oye Gradle, este módulo necesita al módulo 'model' para compilar".
- `spring-context`: Proporciona anotaciones como `@Service`, `@Component`, etc.

---

### MÓDULO 3: `infrastructure/driven-adapters/mongo-repository` (Base de Datos)

Este módulo implementa la interfaz definida en `model` para MongoDB.

**Archivo:** `infrastructure/driven-adapters/mongo-repository/build.gradle`
```groovy
dependencies {
    // Necesita el modelo (para conocer las entidades)
    implementation project(':model')

    // Utilidades de mapeo (convertir entre formatos)
    implementation 'org.reactivecommons.utils:object-mapper-api:0.1.0'
    implementation group: 'org.reactivecommons.utils', name: 'object-mapper', version: '0.1.0'

    // Spring Data MongoDB Reactive (para conectar con MongoDB reactivamente)
    implementation 'org.springframework.boot:spring-boot-starter-data-mongodb-reactive'

    // Para pruebas
    testImplementation 'org.reactivecommons.utils:object-mapper:0.1.0'
}
```

**Explicación:**
- `object-mapper`: Herramienta para convertir objetos de un tipo a otro.
- `spring-boot-starter-data-mongodb-reactive`: La librería que permite guardar datos en MongoDB de forma reactiva.

---

### MÓDULO 4: `infrastructure/entry-points/reactive-web` (API REST)

Este módulo expone la API HTTP y usa los casos de uso.

**Archivo:** `infrastructure/entry-points/reactive-web/build.gradle`
```groovy
dependencies {
    // Necesita los casos de uso (lógica de negocio)
    implementation project(':usecase')

    // También necesita el modelo (para conocer las entidades)
    implementation project(':model')

    // Spring WebFlux (para crear APIs reactivas)
    implementation "org.springframework.boot:spring-boot-starter-webflux"

    // Actuator (para monitoreo y salud del servicio)
    implementation "org.springframework.boot:spring-boot-starter-actuator"
}

// Configuración especial para conservar nombres de parámetros en tiempo de ejecución
tasks.withType(JavaCompile) {
    options.compilerArgs.add('-parameters')
}
```

**Explicación:**
- `spring-boot-starter-webflux`: Permite crear APIs web que manejan solicitudes de forma reactiva.
- `-parameters`: Permite que Spring sepa los nombres de los parámetros en las funciones (útil para inyección de dependencias).

---

### MÓDULO 5: `applications/app-service` (La Aplicación Principal)

Este es el módulo que **arranca** todo. Es un módulo de tipo Spring Boot.

**Archivo:** `applications/app-service/build.gradle`
```groovy
// Plugins específicos de Spring Boot
apply plugin: 'org.springframework.boot'        // Hace que sea una aplicación Spring Boot
apply plugin: 'io.spring.dependency-management' // Gestiona versiones automáticamente
apply plugin: 'java'                           // Compilación Java

dependencies {
    // Pruebas con JSON
    testImplementation 'com.fasterxml.jackson.core:jackson-databind'

    // Dependencias hacia los módulos de infraestructura
    implementation project(':mongo-repository')  // Conexión con MongoDB
    implementation project(':reactive-web')     // API REST

    // Utilidades de mapeo
    implementation 'org.reactivecommons.utils:object-mapper:0.1.0'

    // Núcleo de Spring Boot
    implementation "org.springframework.boot:spring-boot-starter:${springBootVersion}"
    implementation 'org.springframework.boot:spring-boot-starter-json'

    // Pruebas de arquitectura (verifica que el código siga las reglas)
    testImplementation 'com.tngtech.archunit:archunit:1.2.1'

    // Herramientas de desarrollo (reinicio automático, etc.)
    runtimeOnly("org.springframework.boot:spring-boot-devtools:${springBootVersion}")
}

// Tarea personalizada: crear un JAR "explosionado" (descomprimido)
tasks.register('explodedJar', Copy) {
    with jar
    into "${buildDir}/exploded"
}

// Desactivar JAR plano (solo usar Spring Boot JAR)
jar {
    enabled = false
}

// Configurar nombre del JAR final
bootJar {
    archiveFileName = "${project.getParent().getName()}.${archiveExtension.get()}"
}
```

**Explicación:**
- `org.springframework.boot`: Este plugin permite que el módulo sea ejecutable (`java -jar`).
- `archunit`: Herramienta para verificar que la arquitectura se respete (ej: que la capa web no acceda directamente a la base de datos).
- `spring-boot-devtools`: Herramienta que reinicia la aplicación automáticamente cuando detecta cambios en el código.

---

## Creación de Módulos Paso a Paso

### Ejemplo: Crear un Módulo de "Productos"

Vamos a crear un módulo completo desde cero, siguiendo el flujo correcto.

#### PASO 1: Crear la Entidad (Modelo)

**Dónde:** `domain/model/src/main/java/co/com/base/model/Producto.java`

```java
package co.com.base.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Value;

@Value              // Hace la clase inmutable (no se puede cambiar después de creada)
@Builder            // Permite crear objetos con patrón Builder
@AllArgsConstructor // Genera constructor con todos los argumentos
public class Producto {
    String id;
    String nombre;
    Double precio;
    String descripcion;
}
```

**¿Qué hace Lombok?**
- `@Value`: Genera getters, equals(), hashCode(), toString() automáticamente.
- `@Builder`: Te permite hacer `Producto.builder().nombre("Laptop").precio(1000).build()`.
- `@AllArgsConstructor`: Genera el constructor.

---

#### PASO 2: Crear el Gateway (Interfaz/Contrato)

**Dónde:** `domain/model/src/main/java/co/com/base/model/gateways/ProductoGateway.java`

```java
package co.com.base.model.gateways;

import co.com.base.model.Producto;
import reactor.core.publisher.Mono;

// "Extiende" la interfaz base para heredar métodos CRUD básicos
public interface ProductoGateway extends BaseGateway<Producto, String> {
    // Aquí puedes agregar métodos específicos para productos
    // Ejemplo: buscarPorNombre, buscarPorPrecioMayorA, etc.
}
```

**¿Qué es `BaseGateway`?**
Es una interfaz que ya tiene métodos básicos: `save()`, `findById()`, `update()`, `deleteById()`.

---

#### PASO 3: Crear el Use Case (Lógica de Negocio)

**Dónde:** `domain/usecase/src/main/java/co/com/base/usecase/ProductoUseCase.java`

```java
package co.com.base.usecase;
public abstract class BaseUseCase {

    public BaseUseCase() {
    }
    
    protected void validateNotNull(Object object, String message) {
        if (object == null) {
            throw new IllegalArgumentException(message);
        }
    }

    protected void validateNotEmpty(String string, String message) {
        if (string == null || string.trim().isEmpty()) {
            throw new IllegalArgumentException(message);
        }
    }

    protected void validate(boolean condition, String message) {
        if (!condition) {
            throw new IllegalArgumentException(message);
        }
    }


}
```

```java
package co.com.base.usecase;

import co.com.base.model.Producto;
import co.com.base.model.gateways.ProductoGateway;
import lombok.AllArgsConstructor;
import reactor.core.publisher.Mono;

@AllArgsConstructor
public class ProductoUseCase extends BaseUseCase {

    private final ProductoGateway gateway;  // El "contrato" para guardar datos

    public Mono<Producto> crearProducto(Producto producto) {
        // VALIDACIONES (reglas de negocio)
        validateNotNull(producto, "El producto no puede ser null");
        validateNotEmpty(producto.getNombre(), "El nombre es obligatorio");
        validate(
            producto.getPrecio() != null && producto.getPrecio() > 0,
            "El precio debe ser mayor a 0"
        );

        // Guardar usando el gateway
        return gateway.save(producto);
    }

    public Mono<Producto> buscarProducto(String id) {
        validateNotEmpty(id, "El ID es obligatorio");
        return gateway.findById(id);
    }
}
```

---

#### PASO 4: Configurar MongoDB (Infraestructura)

##### 4.1: Documento MongoDB

**Dónde:** `infrastructure/driven-adapters/mongo-repository/src/main/java/co/com/base/mongo/collections/ProductoDocument.java`

```java
package co.com.base.mongo.collections;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Data       // Genera getters, setters, equals, hashCode, toString
@Builder
@AllArgsConstructor
@Document(collection = "productos")  // Nombre de la colección en MongoDB
public class ProductoDocument {
    @Id  // MongoDB usará esto como clave primaria (_id)
    private String id;
    private String nombre;
    private Double precio;
    private String descripcion;
}
```

##### 4.2: Repositorio (Conexión Directa)

**Dónde:** `infrastructure/driven-adapters/mongo-repository/src/main/java/co/com/base/mongo/repositories/ProductoRepository.java`

```java
package co.com.base.mongo.repositories;

import co.com.base.mongo.collections.ProductoDocument;
import org.springframework.data.mongodb.repository.ReactiveMongoRepository;

// "Extiende" ReactiveMongoRepository para tener métodos CRUD automáticos
public interface ProductoRepository extends ReactiveMongoRepository<ProductoDocument, String> {
    // Puedes agregar consultas personalizadas aquí
    // Ejemplo: Flux<ProductoDocument> findByPrecioGreaterThan(Double precio);
}
```

##### 4.3: Mapper (Traductor)

**Dónde:** `infrastructure/driven-adapters/mongo-repository/src/main/java/co/com/base/mongo/mappers/ProductoMapper.java`

```java
package co.com.base.mongo.mappers;

import co.com.base.model.Producto;
import co.com.base.mongo.collections.ProductoDocument;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")  // Lo registra como un bean de Spring
public interface ProductoMapper {
    ProductoDocument toDocument(Producto producto);  // Entidad → Documento
    Producto toDomain(ProductoDocument document);   // Documento → Entidad
}
```

##### 4.4: Implementación del Gateway

**Dónde:** `infrastructure/driven-adapters/mongo-repository/src/main/java/co/com/base/mongo/implementations/ProductoGatewayImpl.java`

```java
package co.com.base.mongo.implementations;

import co.com.base.model.Producto;
import co.com.base.model.gateways.ProductoGateway;
import co.com.base.mongo.ProductoMongoGateway;
import co.com.base.mongo.collections.ProductoDocument;
import co.com.base.mongo.mappers.ProductoMapper;
import co.com.base.mongo.repositories.ProductoRepository;
import lombok.AllArgsConstructor;
import reactor.core.publisher.Mono;

@AllArgsConstructor
public class ProductoGatewayImpl extends ProductoMongoGateway implements ProductoGateway {

    private final ProductoRepository repository;
    private final ProductoMapper mapper;

    @Override
    public Mono<Producto> save(Producto producto) {
        ProductoDocument document = mapper.toDocument(producto);
        return repository.save(document)
                .map(mapper::toDomain);
    }

    @Override
    public Mono<Producto> findById(String id) {
        return repository.findById(id)
                .map(mapper::toDomain);
    }

    // ... implementar otros métodos (update, deleteById)
}
```

---

#### PASO 5: Crear la API HTTP (Entry Point)

##### 5.1: Handler (Manejador de Solicitudes)

**Dónde:** `infrastructure/entry-points/reactive-web/src/main/java/co/com/base/api/ProductoHandler.java`

```java
package co.com.base.api;

import co.com.base.model.Producto;
import co.com.base.usecase.ProductoUseCase;
import lombok.AllArgsConstructor;
import org.springframework.web.reactive.function.server.ServerRequest;
import org.springframework.web.reactive.function.server.ServerResponse;
import reactor.core.publisher.Mono;

import static org.springframework.web.reactive.function.server.ServerResponse.created;
import static org.springframework.web.reactive.function.server.ServerResponse.ok;

@AllArgsConstructor
public class ProductoHandler extends BaseHandler {

    private final ProductoUseCase useCase;

    // Maneja POST /api/productos
    public Mono<ServerResponse> crear(ServerRequest request) {
        return request.bodyToMono(Producto.class)  // Extrae el JSON del body
                .flatMap(producto -> useCase.crearProducto(producto))
                .flatMap(producto -> created(null).bodyValue(producto));
    }

    // Maneja GET /api/productos/{id}
    public Mono<ServerResponse> buscar(ServerRequest request) {
        String id = request.pathVariable("id");
        return useCase.buscarProducto(id)
                .flatMap(producto -> ok().bodyValue(producto))
                .switchIfEmpty(ServerResponse.notFound().build());
    }
}
```

##### 5.2: Configurar Rutas (Router)

**Dónde:** `infrastructure/entry-points/reactive-web/src/main/java/co/com/base/api/ApiRouterConfig.java`

```java
package co.com.base.api;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.server.RouterFunction;
import org.springframework.web.reactive.function.server.ServerResponse;

import static org.springframework.web.reactive.function.server.RequestPredicates.POST;
import static org.springframework.web.reactive.function.server.RequestPredicates.GET;
import static org.springframework.web.reactive.function.server.RouterFunctions.route;

@Configuration
public class ApiRouterConfig {

    @Bean
    public RouterFunction<ServerResponse> productoRoutes(ProductoHandler handler) {
        return route(POST("/api/productos"), handler::crear)
                .andRoute(GET("/api/productos/{id}"), handler::buscar);
    }
}
```

---

## Flujo de una Solicitud (Completo)

```
┌──────────────────────────────────────────────────────────────────┐
│ 1. Usuario envía: POST /api/productos                          │
│    Body: {"nombre": "Laptop", "precio": 1000}                  │
└────────────────────────────┬─────────────────────────────────────┘
                             ↓
┌──────────────────────────────────────────────────────────────────┐
│ 2. ApiRouterConfig recibe la solicitud                         │
│    "Ah, es POST /api/productos, lo maneja ProductoHandler"     │
└────────────────────────────┬─────────────────────────────────────┘
                             ↓
┌──────────────────────────────────────────────────────────────────┐
│ 3. ProductoHandler.crear()                                     │
│    - Extrae el JSON del body                                   │
│    - Lo convierte a objeto Producto                            │
│    - Llama a: useCase.crearProducto(producto)                  │
└────────────────────────────┬─────────────────────────────────────┘
                             ↓
┌──────────────────────────────────────────────────────────────────┐
│ 4. ProductoUseCase.crearProducto()                             │
│    - VALIDA: ¿El producto no es null?                          │
│    - VALIDA: ¿El nombre no está vacío?                         │
│    - VALIDA: ¿El precio es mayor a 0?                          │
│    - Si todo está bien, llama a: gateway.save(producto)         │
└────────────────────────────┬─────────────────────────────────────┘
                             ↓
┌──────────────────────────────────────────────────────────────────┐
│ 5. ProductoGatewayImpl.save()                                  │
│    - CONVIERTE: Producto → ProductoDocument (usando Mapper)    │
│    - LLAMA A: repository.save(documento)                        │
└────────────────────────────┬─────────────────────────────────────┘
                             ↓
┌──────────────────────────────────────────────────────────────────┐
│ 6. ProductoRepository.save()                                   │
│    - Spring Data guarda en MongoDB automáticamente              │
└────────────────────────────┬─────────────────────────────────────┘
                             ↓
┌──────────────────────────────────────────────────────────────────┐
│ 7. MongoDB confirma: "Guardado exitosamente"                   │
└────────────────────────────┬─────────────────────────────────────┘
                             ↓
                    (La respuesta viaja de regreso)
                             ↓
┌──────────────────────────────────────────────────────────────────┐
│ 8. ProductoGatewayImpl recibe el documento guardado            │
│    - CONVIERTE: ProductoDocument → Producto (usando Mapper)    │
└────────────────────────────┬─────────────────────────────────────┘
                             ↓
┌──────────────────────────────────────────────────────────────────┐
│ 9. ProductoUseCase recibe el producto                           │
└────────────────────────────┬─────────────────────────────────────┘
                             ↓
┌──────────────────────────────────────────────────────────────────┐
│ 10. ProductoHandler recibe el producto                          │
│     - Responde: 201 Created + JSON del producto                 │
└────────────────────────────┬─────────────────────────────────────┘
                             ↓
┌──────────────────────────────────────────────────────────────────┐
│ 11. Usuario recibe:                                             │
│     Código: 201 (Creado)                                        │
│     Body: {"id": "123", "nombre": "Laptop", "precio": 1000}    │
└──────────────────────────────────────────────────────────────────┘
```

---

## Pruebas (Tests) por Módulo

### ¿Cómo ejecutar las pruebas?

```bash
# Ejecutar TODAS las pruebas
./gradlew test

# Ejecutar pruebas de un módulo específico
./gradlew :model:test
./gradlew :usecase:test
./gradlew :mongo-repository:test
./gradlew :reactive-web:test
./gradlew :app-service:test

# Ver reporte de cobertura (qué tanto código está probado)
./gradlew jacocoMergedReport
# El reporte se genera en: build/reports/jacocoMergedReport/html/index.html
```

---

### Ejemplo 1: Probar Use Case (Lógica de Negocio)

**Archivo:** `domain/usecase/src/test/java/co/com/base/usecase/ProductoUseCaseTest.java`

```java
package co.com.base.usecase;

import co.com.base.model.Producto;
import co.com.base.model.gateways.ProductoGateway;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)  // Habilita Mockito (simulaciones)
class ProductoUseCaseTest {

    @Mock  // Crea una "simulación" del Gateway
    private ProductoGateway gateway;

    @Test
    void crearProducto_DeberiaGuardar_ConDatosValidos() {
        // PREPARAR
        Producto producto = Producto.builder()
                .nombre("Laptop")
                .precio(1000.0)
                .build();

        // Cuando alguien llame a gateway.save(), devuelve el mismo producto
        when(gateway.save(producto)).thenReturn(Mono.just(producto));

        ProductoUseCase useCase = new ProductoUseCase(gateway);

        // EJECUTAR Y VERIFICAR
        StepVerifier.create(useCase.crearProducto(producto))
                .expectNextMatches(p ->
                    "Laptop".equals(p.getNombre()) &&
                    p.getPrecio() == 1000.0
                )
                .verifyComplete();
    }

    @Test
    void crearProducto_DeberiaFallar_SiNombreVacio() {
        Producto producto = Producto.builder()
                .nombre("")  // Nombre vacío (inválido)
                .precio(1000.0)
                .build();

        ProductoUseCase useCase = new ProductoUseCase(gateway);

        StepVerifier.create(useCase.crearProducto(producto))
                .expectError(IllegalArgumentException.class)
                .verify();
    }
}
```

---

### Ejemplo 2: Probar Handler (HTTP)

**Archivo:** `infrastructure/entry-points/reactive-web/src/test/java/co/com/base/api/ProductoHandlerTest.java`

```java
package co.com.base.api;

import org.junit.jupiter.api.Test;
import org.springframework.test.web.reactive.server.WebTestClient;

class ProductoHandlerTest {

    @Test
    void crear_DeberiaRetornar201() {
        // Crear cliente de prueba para simular solicitudes HTTP
        WebTestClient client = WebTestClient.bindToRouterFunction(
                route(POST("/api/productos"),
                    request -> new ProductoHandler(null).crear(request))
        ).build();

        // Simular POST con JSON
        client.post().uri("/api/productos")
                .bodyValue("{\"nombre\":\"Laptop\",\"precio\":1000}")
                .exchange()
                .expectStatus().isCreated()  // Espera código 201
                .expectBody()
                .jsonPath("$.nombre").isEqualTo("Laptop");
    }
}
```

---

### Ejemplo 3: Probar MongoDB Gateway

**Archivo:** `infrastructure/driven-adapters/mongo-repository/src/test/java/co/com/base/mongo/ProductoGatewayImplTest.java`

```java
package co.com.base.mongo;

import co.com.base.mongo.collections.ProductoDocument;
import co.com.base.mongo.repositories.ProductoRepository;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import static org.mockito.Mockito.*;

class ProductoGatewayImplTest {

    @Mock
    private ProductoRepository repository;

    @Test
    void save_DeberiaGuardarYRetornarProducto() {
        // Preparar
        ProductoDocument document = ProductoDocument.builder()
                .id("123")
                .nombre("Laptop")
                .precio(1000.0)
                .build();

        when(repository.save(document)).thenReturn(Mono.just(document));

        ProductoMongoGateway gateway = new ProductoMongoGateway() {
            // Implementación anónima para prueba
        };

        // Verificar (aquí faltaría el mapper real, es solo ilustrativo)
    }
}
```

---

## Comandos Útiles de Gradle

```bash
# Compilar todo el proyecto
./gradlew build

# Compilar sin pruebas
./gradlew build -x test

# Limpiar archivos compilados
./gradlew clean

# Ejecutar la aplicación
./gradlew :app-service:bootRun

# Ver qué tareas están disponibles
./gradlew tasks --all

# Ver dependencias de un módulo
./gradlew :usecase:dependencies

# Generar reporte de cobertura
./gradlew jacocoMergedReport
```

---

## Glosario para No Programadores

| Término | Explicación Simple |
|---------|-------------------|
| **Gradle** | Es como un "constructor automático" que compila, prueba y empaqueta el proyecto |
| **build.gradle** | Archivo de "receta" que le dice a Gradle qué hacer y qué librerías usar |
| **Plugin** | Una extensión que agrega funcionalidades a Gradle (como un "complemento") |
| **Dependency** | Una librería externa que el proyecto necesita para funcionar |
| **Repository** | Lugar de donde se descargan las librerías (como un "almacén") |
| **API** | Interfaz que permite a otros sistemas comunicarse con el nuestro |
| **REST** | Estilo de arquitectura para APIs web (usa HTTP: GET, POST, PUT, DELETE) |
| **Reactive** | Forma de programar que maneja múltiples solicitudes sin bloquearse |
| **Mono** | "Caja" que contiene 0 o 1 elemento (programación reactiva) |
| **Flux** | "Caja" que contiene 0 a N elementos (programación reactiva) |
| **Gateway** | Interfaz que define "qué puede hacer" el sistema (puerto) |
| **Handler** | Maneja solicitudes HTTP (el "recepcionista" de la API) |
| **Mapper** | Traduce entre diferentes formatos de datos |
| **Document** | Cómo se guarda la información en MongoDB (similar a una fila en SQL) |
| **JUnit** | Framework para escribir y ejecutar pruebas |
| **Mockito** | Herramienta para crear "simulaciones" en pruebas |
| **JaCoCo** | Herramienta que mide cuánto código está cubierto por pruebas |
| **ArchUnit** | Verifica que la arquitectura se respete (reglas de capas) |
| **Lombok** | Genera código repetitivo automáticamente (getters, setters, etc.) |
| **Spring Boot** | Framework que facilita crear aplicaciones Java empresariales |
| **Inyección de Dependencias** | Spring "inyecta" automáticamente las piezas que necesita una clase |
| **Bean** | Un objeto que es gestionado por Spring |
| **Component Model** | Define cómo se registra un componente (ej: "spring" para Spring) |

---

## Resumen de la Jerarquía de Dependencias

```
app-service (aplicación Spring Boot)
    ├── reactive-web (API HTTP)
    │   ├── usecase (lógica de negocio)
    │   │   └── model (entidades e interfaces) ← El núcleo
    │   └── model
    └── mongo-repository (base de datos)
        └── model
```

**Regla de oro:** Las dependencias fluyen **hacia adentro**, hacia el modelo. El modelo no depende de nadie.

---

## Consejos Finales

1. **Siempre empieza por el Modelo**: Define primero las entidades.
2. **Usa Lombok**: Te ahorra mucho código repetitivo.
3. **Prueba cada capa**: No esperes al final para probar.
4. **Respeta la arquitectura**: No "saltes" capas (ej: no accedas a MongoDB desde el Handler).
5. **Usa nombres descriptivos**: `CrearProductoUseCase` es mejor que `Producto1`.
6. **Mantén actualizado Gradle**: Usa `./gradlew wrapper --gradle-version 8.x` para actualizar.

---

*Este manual fue creado para explicar paso a paso la construcción y configuración del proyecto base. Para dudas específicas, revisa los archivos de ejemplo en el código fuente.*
