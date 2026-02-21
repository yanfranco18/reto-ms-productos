# Microservicio de Productos (MS-Producto)

## 📋 Descripción General

**MS-Producto** es un microservicio reactivo desarrollado con **Spring Boot 3.2.3** que proporciona una API REST para la gestión de productos. Utiliza programación reactiva con **WebFlux** y **R2DBC** para ofrecer operaciones asincrónicas y no bloqueantes de alta performance.

Este proyecto implementa un sistema de gestión de productos con capacidades de creación, consulta y validación de datos, siguiendo patrones de arquitectura limpia y mejores prácticas en desarrollo de microservicios.

---

## 🏗️ Arquitectura del Proyecto

### Estructura de Directorios

```
producto/
├── src/
│   ├── main/
│   │   ├── java/ms/reto/producto/
│   │   │   ├── ProductoApplication.java          # Clase principal de Spring Boot
│   │   │   ├── controller/
│   │   │   │   ├── ProductoController.java       # Controlador REST
│   │   │   │   └── dto/
│   │   │   │       ├── ProductoRequest.java      # DTO para solicitudes
│   │   │   │       └── ProductoResponse.java     # DTO para respuestas
│   │   │   ├── service/
│   │   │   │   ├── ProductoService.java          # Interfaz del servicio
│   │   │   │   └── impl/
│   │   │   │       └── ProductoServiceImpl.java   # Implementación del servicio
│   │   │   ├── repositorio/
│   │   │   │   ├── ProductoRepositorio.java      # Repositorio reactivo
│   │   │   │   └── model/
│   │   │   │       └── Producto.java             # Modelo de entidad
│   │   │   ├── mapper/
│   │   │   │   └── ProductoMapper.java           # Mapper DTO ↔ Entity
│   │   │   └── excepciones/
│   │   │       ├── GlobalExceptionHandler.java   # Manejador global de excepciones
│   │   │       ├── ErrorResponse.java            # DTO de respuesta de error
│   │   │       └── ProductoNotFoundException.java # Excepción personalizada
│   │   └── resources/
│   │       ├── application.yaml                  # Configuración de la aplicación
│   │       └── schema.sql                        # Esquema de base de datos
│   └── test/
│       └── java/ms/reto/producto/
│           └── ProductoApplicationTests.java     # Tests unitarios
├── pom.xml                                        # Configuración Maven
├── mvnw / mvnw.cmd                               # Maven Wrapper
└── README.md                                      # Este archivo
```

---

## 🛠️ Tecnologías Utilizadas

| Tecnología | Versión | Propósito |
|---|---|---|
| **Java** | 17 | Lenguaje de programación |
| **Spring Boot** | 3.2.3 | Framework web |
| **Spring WebFlux** | 3.2.3 | Programación reactiva |
| **Spring Data R2DBC** | 3.2.3 | Acceso a datos reactivo |
| **R2DBC H2** | Latest | Driver de base de datos |
| **Lombok** | Latest | Generación de código boilerplate |
| **MapStruct** | 1.5.5.Final | Mapeo de DTOs a entidades |
| **Jakarta Validation** | 3.2.3 | Validación de datos |
| **Reactor Test** | Latest | Testing reactivo |
| **H2 Database** | In-Memory | Base de datos embebida |

---

## 📦 Dependencias Principales

### Spring Boot Starters
- `spring-boot-starter-webflux`: Soporte para aplicaciones web reactivas
- `spring-boot-starter-data-r2dbc`: Acceso a datos reactivo
- `spring-boot-starter-validation`: Validación con Jakarta Validation
- `spring-boot-starter-test`: Testing con JUnit 5

### Librerías Adicionales
- **MapStruct 1.5.5.Final**: Mapeo automático entre DTOs y entidades
- **Lombok**: Anotaciones para reducir código boilerplate
- **H2 Database**: Base de datos embebida para desarrollo y testing

---

## 📊 Modelo de Datos

### Tabla: `producto`

```sql
CREATE TABLE producto (
    producto_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    descripcion VARCHAR(255),
    cantidad INT,
    precio DOUBLE,
    fecha_ingreso TIMESTAMP
);
```

### Campos de la Entidad `Producto`

| Campo | Tipo | Descripción |
|---|---|---|
| `productoId` | `Long` | Identificador único (PK) |
| `descripcion` | `String` | Descripción del producto (requerido) |
| `cantidad` | `Integer` | Cantidad en stock (≥ 0) |
| `precio` | `Double` | Precio unitario (> 0) |
| `fechaIngreso` | `LocalDateTime` | Fecha de ingreso del producto |

---

## 🎯 Endpoints de la API

### 1. Crear Producto
```http
POST /api/productos
Content-Type: application/json

{
  "descripcion": "Laptop Dell XPS 13",
  "cantidad": 10,
  "precio": 1299.99,
  "fechaIngreso": "2024-01-15T10:30:00"
}
```

**Respuesta (201 Created):**
```json
{
  "productoId": 1,
  "descripcion": "Laptop Dell XPS 13",
  "cantidad": 10,
  "precio": 1299.99,
  "fechaIngreso": "2024-01-15T10:30:00"
}
```

**Códigos de Error:**
- `400 Bad Request`: Datos inválidos o validación fallida
- `500 Internal Server Error`: Error del servidor

---

### 2. Obtener Producto por ID
```http
GET /api/productos/{id}
```

**Respuesta (200 OK):**
```json
{
  "productoId": 1,
  "descripcion": "Laptop Dell XPS 13",
  "cantidad": 10,
  "precio": 1299.99,
  "fechaIngreso": "2024-01-15T10:30:00"
}
```

**Códigos de Error:**
- `404 Not Found`: Producto no encontrado
- `500 Internal Server Error`: Error del servidor

---

## ✅ Validaciones

### ProductoRequest

Las siguientes validaciones se aplican al crear un producto:

| Campo | Regla | Mensaje |
|---|---|---|
| `descripcion` | No puede estar vacío | "La descripción no puede estar vacía" |
| `cantidad` | Debe ser ≥ 0 | "La cantidad debe ser mayor o igual a 0" |
| `precio` | Debe ser > 0.01 | "El precio debe ser mayor a 0" |
| `fechaIngreso` | Opcional | - |

---

## 🏷️ Componentes Principales

### 1. **ProductoController**
Controlador REST que maneja las solicitudes HTTP.

**Métodos:**
- `POST /api/productos`: Crear un nuevo producto
- `GET /api/productos/{id}`: Obtener un producto por ID

**Características:**
- Validación automática con `@Valid`
- Respuestas reactivas con `Mono`
- Manejo de estado HTTP correcto

---

### 2. **ProductoService** (Interfaz)
Define el contrato para las operaciones de productos.

**Métodos:**
- `save(ProductoRequest request)`: Guardar un nuevo producto
- `findById(Long id)`: Buscar un producto por ID

---

### 3. **ProductoServiceImpl**
Implementación del servicio que contiene la lógica de negocio.

**Características:**
- Operaciones reactivas no-bloqueantes
- Mapeo automático de DTOs a entidades
- Logging de operaciones exitosas
- Manejo de errores con `switchIfEmpty`

---

### 4. **ProductoRepositorio**
Repositorio reactivo que extiende `ReactiveCrudRepository`.

**Métodos Heredados:**
- `save(T entity)`: Guardar una entidad
- `findById(ID id)`: Buscar por ID
- `findAll()`: Obtener todos
- `deleteById(ID id)`: Eliminar por ID

---

### 5. **ProductoMapper**
Mapper para convertir entre entidades y DTOs.

**Características:**
- Usa MapStruct para generación automática de código
- Métodos de conversión:
  - `ProductoRequest → Producto`
  - `Producto → ProductoResponse`

---

### 6. **GlobalExceptionHandler**
Manejador centralizado de excepciones REST.

**Excepciones Manejadas:**
- `ProductoNotFoundException`: Producto no encontrado (404)
- `WebExchangeBindException`: Errores de validación (400)
- `RuntimeException`: Errores de negocio (400)
- `Exception`: Errores genéricos (500)

**ErrorResponse:**
```json
{
  "mensaje": "Descripción del error",
  "codigo": "CODIGO_ERROR",
  "timestamp": "2024-01-15T10:30:00",
  "detalles": ["campo1: mensaje1", "campo2: mensaje2"]
}
```

---

## 🚀 Cómo Ejecutar

### Requisitos Previos
- Java 17 o superior
- Maven 3.6+
- Git

### Paso 1: Clonar/Descargar el Repositorio
```bash
cd C:\Users\usuario\Downloads\producto
```

### Paso 2: Compilar el Proyecto
```bash
mvn clean compile
```

O usando Maven Wrapper:
```bash
mvnw.cmd clean compile
```

### Paso 3: Ejecutar la Aplicación
```bash
mvn spring-boot:run
```

O:
```bash
mvnw.cmd spring-boot:run
```

### Paso 4: Verificar que está en ejecución
La aplicación debería iniciarse en `http://localhost:8080`

```bash
curl http://localhost:8080/api/productos/1
```

---

## 📝 Ejemplos de Uso

### Usando cURL

**Crear un producto:**
```bash
curl -X POST http://localhost:8080/api/productos \
  -H "Content-Type: application/json" \
  -d '{
    "descripcion": "Monitor Samsung 27\"",
    "cantidad": 5,
    "precio": 299.99,
    "fechaIngreso": "2024-01-15T10:30:00"
  }'
```

**Obtener un producto:**
```bash
curl http://localhost:8080/api/productos/1
```

---

### Usando Postman
Se incluye la colección `ms-producto.postman_collection.json` que contiene los endpoints configurados para hacer pruebas fácilmente.

---

## 🧪 Testing

### Ejecutar Tests
```bash
mvn test
```

O:
```bash
mvnw.cmd test
```

### Clase de Test
- `ProductoApplicationTests`: Tests de integración de la aplicación

---

## ⚙️ Configuración

### application.yaml
```yaml
spring:
  r2dbc:
    url: r2dbc:h2:mem:///prod_db;DB_CLOSE_DELAY=-1
    username: sa
    password:
  sql:
    init:
      mode: always # Ejecuta schema.sql al iniciar

logging:
  level:
    org.springframework.data.r2dbc: DEBUG
```

**Explicación:**
- **r2dbc.url**: Conexión a BD H2 en memoria
- **sql.init.mode**: Ejecuta `schema.sql` automáticamente al iniciar
- **Logging**: DEBUG para operaciones R2DBC

---

## 📋 Ciclo de Vida de una Solicitud

```
1. Cliente → POST /api/productos
         ↓
2. ProductoController.crearProducto()
         ↓
3. ProductoService.save(ProductoRequest)
         ↓
4. Mapper: ProductoRequest → Producto
         ↓
5. ProductoRepositorio.save(Producto)
         ↓
6. R2DBC → INSERT en BD H2
         ↓
7. Mapper: Producto → ProductoResponse
         ↓
8. Retorna Mono<ProductoResponse> (201 Created)
         ↓
9. Cliente recibe JSON
```

---

## 🔍 Flujo de Manejo de Errores

```
1. Cliente envía solicitud inválida
         ↓
2. @Valid valida ProductoRequest
         ↓
3. Validación falla
         ↓
4. GlobalExceptionHandler.handleValidationErrors()
         ↓
5. Retorna Mono<ResponseEntity<ErrorResponse>> (400)
         ↓
6. Cliente recibe detalles del error
```

---

## 📌 Características Clave

✅ **Programación Reactiva**: Utiliza Project Reactor para operaciones no-bloqueantes  
✅ **Validación Robusta**: Integración con Jakarta Validation  
✅ **Manejo de Errores**: Manejador global de excepciones centralizado  
✅ **Mapeo Automático**: MapStruct para conversión entre DTOs y entidades  
✅ **Base de Datos Embebida**: H2 para desarrollo y testing  
✅ **Logging**: SLF4J con Slf4j para trazabilidad  
✅ **Code Generation**: Lombok para reducir boilerplate  
✅ **Testing**: Reactor Test para tests reactivos  

---

## 🐛 Manejo de Excepciones

### ProductoNotFoundException
```java
throw new ProductoNotFoundException("Producto no encontrado con ID: " + id)
```
- **Status HTTP**: 404 Not Found
- **Código de Error**: PRODUCTO_NOT_FOUND

### Validación (WebExchangeBindException)
- **Status HTTP**: 400 Bad Request
- **Código de Error**: VALIDATION_ERROR
- **Detalles**: Lista de campos inválidos con mensajes

### RuntimeException
- **Status HTTP**: 400 Bad Request
- **Código de Error**: BUSINESS_ERROR

### Exception (Genérica)
- **Status HTTP**: 500 Internal Server Error
- **Código de Error**: INTERNAL_SERVER_ERROR

---

## 📚 Referencias Útiles

- [Spring Boot Documentation](https://docs.spring.io/spring-boot/docs/current/reference/html/)
- [Spring WebFlux Guide](https://docs.spring.io/spring-framework/docs/current/reference/html/web-reactive.html)
- [R2DBC Documentation](https://r2dbc.io/)
- [MapStruct User Guide](https://mapstruct.org/documentation/stable/reference/html/)
- [Project Reactor Documentation](https://projectreactor.io/docs)
- [Jakarta Validation](https://jakarta.ee/specifications/validation/)

---

## 📄 Información del Proyecto

| Propiedad | Valor |
|---|---|
| **GroupId** | ms.reto |
| **ArtifactId** | producto |
| **Versión** | 0.0.1-SNAPSHOT |
| **Nombre** | producto |
| **Descripción** | Microservicio Reactivo de Productos |
| **Java Version** | 17 |
| **Spring Boot Version** | 3.2.3 |

---

## 🤝 Contribuciones

Para contribuir a este proyecto:

1. Crear una rama feature (`git checkout -b feature/AmazingFeature`)
2. Hacer commit de los cambios (`git commit -m 'Add some AmazingFeature'`)
3. Push a la rama (`git push origin feature/AmazingFeature`)
4. Abrir un Pull Request

---

## 📝 Licencia

Este proyecto es de código abierto. Consulta el archivo LICENSE para más detalles.

---

## 👤 Autor

Microservicio desarrollado como parte de un reto técnico.

---

## 📞 Soporte

Para reportar bugs o solicitar features, por favor abre un issue en el repositorio.

---

**Última actualización:** Febrero 2024  
**Versión del README:** 1.0

