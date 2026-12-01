# Seguridad de la API

## Implementación

Se implementó seguridad básica mediante Spring Security,
utilizando autenticación HTTP Basic, contraseñas con BCrypt
y autorización por roles.

## Usuarios de prueba

| Usuario | Rol |
|---|---|
| comunidad | USUARIO |
| seguridad | ADMIN |

Los usuarios se administran en memoria mediante
InMemoryUserDetailsManager.

## Configuración

Antes de iniciar la aplicación, configurar las siguientes
variables de entorno desde PowerShell:

```powershell
$env:DB_PASSWORD = Read-Host "Contraseña de PostgreSQL"
$env:DEMO_COMUNIDAD_PASSWORD = Read-Host "Clave de comunidad"
$env:DEMO_SEGURIDAD_PASSWORD = Read-Host "Clave de seguridad"
.\mvnw.cmd spring-boot:run
```

Las contraseñas no se almacenan en el código fuente.
Se utiliza BCryptPasswordEncoder para generar sus hashes.

## Reglas de acceso

| Método | Ruta | Permiso |
|---|---|---|
| GET | /api/estado | Público |
| GET | /api/objetos | Público |
| GET | /api/objetos/{id} | Público |
| GET | /api/reclamaciones/{id} | Autenticado |
| POST | /api/reclamaciones | USUARIO |
| DELETE | /api/reclamaciones/{id} | USUARIO |
| PUT | /api/hallazgos/{id} | ADMIN |
| PATCH | /api/reclamaciones/{id}/decision | ADMIN |
| PATCH | /api/hallazgos/{id}/entregar | ADMIN |

Las demás rutas no autorizadas se bloquean por defecto,
excepto /error, necesario para manejar las respuestas de error.

## Pruebas realizadas

| Caso | Esperado | Obtenido |
|---|---|---|
| GET público | 200 | 200 |
| POST sin credenciales | 401 | 401 |
| POST con comunidad | 201 | 201 |
| PATCH decisión con comunidad | 403 | 403 |
| PATCH decisión con seguridad | 200 | 200 |
| POST con contraseña incorrecta | 401 | 401 |
| DELETE sin credenciales | 401 | 401 |
| DELETE con comunidad | 204 | 204 |

Las ocho pruebas se ejecutaron mediante Postman.

## Consideraciones

El método DELETE realiza un retiro lógico de la reclamación.
Las operaciones administrativas se restringen al rol ADMIN.

La configuración utiliza sesiones sin estado y está orientada
a las pruebas locales de la API mediante Postman.

La identidad autenticada todavía no está vinculada directamente
con los identificadores de usuarios de PostgreSQL. Esta
vinculación deberá implementarse para garantizar el control
de propiedad de los registros.

En producción se requiere HTTPS y una revisión de la
protección CSRF según el tipo de cliente utilizado.
