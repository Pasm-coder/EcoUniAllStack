# EcoUni-Conexión | Backend

## Descripción

EcoUni-Conexión es un sistema de gestión de residuos
aprovechables que facilita la conexión entre usuarios
y empresas recicladoras mediante una plataforma digital.

El sistema permite localizar puntos de recolección,
solicitar servicios de reciclaje, registrar entregas
de materiales y obtener puntos canjeables por recompensas.

## Objetivo

Facilitar la gestión de residuos aprovechables mediante
una plataforma tecnológica que promueva la participación
ciudadana y la comunicación con empresas recicladoras.

## Materiales aprovechables

- Plástico.
- Papel.
- Cartón.
- Vidrio.
- Metales.

## Tecnologías

| Tecnología | Versión o implementación |
|---|---|
| Java | 21 |
| Spring Boot | 3.3.6 |
| Spring Security | JWT |
| JJWT | 0.12.6 |
| Spring Data JPA | Hibernate |
| MySQL | Base de datos relacional |
| Maven | Gestión de dependencias |
| Swagger | Documentación API |
| Postman | Pruebas funcionales |
| JUnit 5 | Pruebas unitarias |
| Mockito | Simulación de dependencias |
| Mailtrap | Pruebas de correo electrónico |
| Git y GitHub | Control de versiones |
| Angular | Frontend previsto |

## Arquitectura

El backend implementa una arquitectura por capas,
orientada a servicios y basada en una API REST.

```mermaid
flowchart TD
    A[Angular Frontend] --> B[REST API]
    B --> C[JWT Security]
    C --> D[Controllers]
    D --> E[Services]
    E --> F[DAO / Repositories]
    F --> G[MySQL Database]
    E --> H[Email Service]
    H --> I[Mailtrap]
```

## Estructura del proyecto

```text
src/
├── main/
│   ├── java/co/edu/uniminuto/
│   │   ├── config/
│   │   ├── controller/
│   │   ├── dao/
│   │   ├── dto/
│   │   ├── entity/
│   │   ├── exception/
│   │   ├── security/
│   │   └── service/
│   └── resources/
│       └── application.properties
└── test/
    └── java/co/edu/uniminuto/
```

### Responsabilidades de las capas

- Controller: exposición de endpoints REST.
- Service: reglas y lógica de negocio.
- DAO: acceso y persistencia de datos.
- Entity: representación del modelo relacional.
- DTO: transferencia y validación de información.
- Security: autenticación y autorización.
- Exception: manejo centralizado de errores.
- Config: configuración general del sistema.

## Módulos CRUD

| Módulo | Crear | Consultar | Actualizar | Desactivar |
|---|---|---|---|---|
| Usuarios | Sí | Sí | Sí | Sí |
| Empresas recicladoras | Sí | Sí | Sí | Sí |
| Puntos de recolección | Sí | Sí | Sí | Sí |
| Tipos de materiales | Sí | Sí | Sí | Sí |
| Recompensas | Sí | Sí | Sí | Sí |
| Contenido educativo | Sí | Sí | Sí | Sí |

Los seis módulos implementan eliminación lógica,
conservando los registros y modificando su estado
de actividad.

## Roles del sistema

### USER

- Registro e inicio de sesión.
- Recuperación de contraseña.
- Administración del perfil personal.
- Consulta de empresas recicladoras.
- Búsqueda de puntos de recolección.
- Creación de solicitudes.
- Consulta de historial.
- Consulta de saldo de puntos.
- Canje de recompensas.
- Consulta de contenido educativo.

### COMPANY

- Registro de empresa recicladora.
- Administración de información empresarial.
- Gestión de puntos de recolección.
- Gestión de solicitudes recibidas.
- Aceptación o rechazo de solicitudes.
- Registro de entregas.
- Asignación de puntos por materiales.

### ADMIN

- Administración de usuarios.
- Validación de empresas recicladoras.
- Aprobación y rechazo de empresas.
- Administración de materiales.
- Administración de recompensas.
- Administración de contenido educativo.

## Seguridad

El sistema implementa:

- Autenticación mediante JSON Web Token (JWT).
- Autorización basada en roles.
- Cifrado unidireccional de contraseñas mediante BCrypt.
- Validación de propiedad de recursos.
- Restricción de acceso a usuarios inactivos.
- Recuperación de contraseña mediante tokens temporales.
- Almacenamiento de tokens de recuperación mediante hash.
- Invalidación de JWT anteriores al cambiar la contraseña.
- Validaciones del lado del servidor.
- Configuración CORS para el frontend Angular.

## Lógica de negocio

### Validación de empresas

Las empresas se registran inicialmente con estado PENDING.

Un administrador puede cambiar su estado a APPROVED
o REJECTED.

Únicamente las empresas aprobadas y activas se muestran
en las consultas públicas correspondientes.

### Solicitudes de recolección

Estados disponibles:

- PENDING
- ACCEPTED
- REJECTED
- COMPLETED
- CANCELLED

La aceptación requiere una fecha futura de recolección.
El rechazo requiere un motivo.
La entrega confirmada completa la solicitud.

### Localización de puntos de recolección

El sistema utiliza coordenadas geográficas y la fórmula
de Haversine para calcular la distancia entre el usuario
y los puntos de recolección disponibles.

### Cálculo de puntos

Los puntos obtenidos se calculan mediante:

Puntos obtenidos = Peso en kilogramos × Puntos por kilogramo

El total de una entrega corresponde a la suma de los
puntos obtenidos por cada material registrado.

### Saldo de puntos

Saldo disponible = Puntos obtenidos - Puntos canjeados

El saldo se calcula a partir del historial de entregas
y canjes del usuario.

### Canje de recompensas

Para realizar un canje se verifica:

- Usuario activo.
- Recompensa activa.
- Existencias disponibles.
- Saldo suficiente.

Al confirmar el canje, se registra la operación y se
reduce el inventario de la recompensa.

## Endpoints principales

URL base:

http://localhost:8081/unimin

### Autenticación

| Método | Endpoint |
|---|---|
| POST | /api/auth/register |
| POST | /api/auth/login |
| POST | /api/auth/forgot-password |
| POST | /api/auth/reset-password |

### Usuarios

| Método | Endpoint |
|---|---|
| GET | /api/users/me |
| GET | /api/users/{id} |
| PUT | /api/users/{id} |
| DELETE | /api/users/{id} |

### Empresas recicladoras

| Método | Endpoint |
|---|---|
| POST | /api/companies |
| GET | /api/companies |
| GET | /api/companies/{id} |
| GET | /api/companies/me |
| GET | /api/companies/pending |
| GET | /api/companies/{id}/materials |
| GET | /api/companies/material/{materialId} |
| PATCH | /api/companies/{id}/validation |
| PUT | /api/companies/{id} |
| DELETE | /api/companies/{id} |

### Puntos de recolección

| Método | Endpoint |
|---|---|
| POST | /api/collection-points |
| GET | /api/collection-points |
| GET | /api/collection-points/{id} |
| GET | /api/collection-points/nearby |
| GET | /api/collection-points/company/{companyId} |
| PUT | /api/collection-points/{id} |
| DELETE | /api/collection-points/{id} |

### Solicitudes

| Método | Endpoint |
|---|---|
| POST | /api/collection-requests |
| GET | /api/collection-requests/mine |
| GET | /api/collection-requests/received |
| GET | /api/collection-requests/{id} |
| PATCH | /api/collection-requests/{id}/status |

### Entregas

| Método | Endpoint |
|---|---|
| POST | /api/deliveries/preview |
| POST | /api/deliveries |
| GET | /api/deliveries/{id}/details |

### Materiales

| Método | Endpoint |
|---|---|
| POST | /api/materials |
| GET | /api/materials |
| PUT | /api/materials/{id} |
| DELETE | /api/materials/{id} |

### Recompensas

| Método | Endpoint |
|---|---|
| POST | /api/rewards |
| GET | /api/rewards |
| PUT | /api/rewards/{id} |
| DELETE | /api/rewards/{id} |

### Canjes e historial

| Método | Endpoint |
|---|---|
| POST | /api/redemptions |
| GET | /api/redemptions/balance |
| GET | /api/history/mine |

### Contenido educativo

| Método | Endpoint |
|---|---|
| POST | /api/educational-content |
| GET | /api/educational-content |
| GET | /api/educational-content/material/{materialId} |
| PUT | /api/educational-content/{id} |
| DELETE | /api/educational-content/{id} |

## Manejo de errores HTTP

| Código | Descripción |
|---|---|
| 200 | Operación exitosa |
| 201 | Recurso creado |
| 204 | Operación exitosa sin contenido |
| 400 | Solicitud incorrecta |
| 401 | Usuario no autenticado |
| 403 | Acceso prohibido |
| 404 | Recurso no encontrado |
| 405 | Método HTTP no permitido |
| 409 | Conflicto de información |
| 415 | Formato de contenido no soportado |
| 500 | Error interno del servidor |

## Requisitos de ejecución

- Java JDK 21.
- MySQL.
- Maven Wrapper.
- Base de datos ecouni con su estructura instalada.
- Variables de entorno de seguridad y correo.

## Variables de entorno

| Variable | Descripción |
|---|---|
| DB_USERNAME | Usuario de MySQL |
| DB_PASSWORD | Contraseña de MySQL |
| JWT_SECRET | Clave JWT codificada en Base64 |
| MAIL_USERNAME | Usuario SMTP |
| MAIL_PASSWORD | Contraseña SMTP |
| ADMIN_EMAIL | Correo del administrador inicial |
| ADMIN_PASSWORD | Contraseña del administrador inicial |

Las credenciales deben configurarse localmente.
No deben almacenarse en el repositorio.

## Ejecución

En macOS o Linux:

```bash
./mvnw spring-boot:run
```

En Windows:

```powershell
.\mvnw.cmd spring-boot:run
```

## Documentación Swagger

http://localhost:8081/unimin/swagger-ui.html

## Pruebas

El proyecto cuenta con pruebas funcionales mediante
Postman y pruebas unitarias mediante JUnit 5 y Mockito.

Para ejecutar las pruebas unitarias de servicios:

```bash
./mvnw clean test '-Dtest=*ServiceTest'
```

Las pruebas cubren funcionalidades relacionadas con:

- Registro y autenticación.
- Validación de empresas.
- Eliminación lógica.
- Gestión de solicitudes.
- Cálculo de puntos.
- Gestión de recompensas.
- Validación de saldo e inventario.
- Generación y validación de JWT.

## Metodología de desarrollo

Scrum, organizado en cuatro sprints para el desarrollo
incremental de las funcionalidades del sistema.

## Equipo de desarrollo

- Paola.
- Felipe.
- Yojan.

## Institución

Corporación Universitaria Minuto de Dios - UNIMINUTO.

Programa de Ingeniería de Sistemas.

## Estado del proyecto

Backend desarrollado y sometido a pruebas funcionales
y unitarias en el entorno local de desarrollo.

La integración con el frontend Angular se encuentra
pendiente.

Los scripts de instalación de la base de datos no se
incluyen actualmente en el repositorio.
