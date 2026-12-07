# Docker y Docker Compose - Objetos Perdidos y Encontrados

Universidad Autonoma de Manizales
Ingenieria de Sistemas - Programacion Backend

## Implementacion

Se contenerizo la API existente utilizando Java 21,
Spring Boot 4.1.1, Docker Compose y PostgreSQL 16.
No se modificaron las funcionalidades Java existentes.

## Archivos

- Dockerfile: construccion de la imagen.
- docker-compose.yml: servicios api y db.
- .env.example: plantilla de configuracion.
- .gitignore: proteccion de credenciales.
- .dockerignore: exclusion de archivos innecesarios.
- docker/init/01-esquema.sql: esquema compatible con PostgreSQL 16.
- docker/init/02-datos-demo.sql: datos de demostracion.
- docs/DOCKER.md: documentacion.

## Dockerfile

- FROM: imagen base Eclipse Temurin Java 21 JRE.
- WORKDIR: directorio de trabajo.
- COPY: copia el JAR compilado.
- EXPOSE: documenta el puerto interno 8080.
- ENTRYPOINT: ejecuta la aplicacion.

Se utiliza JRE porque el JAR ya esta compilado.

## Ejecucion

Requisitos: Java 21, Git, Docker y Docker Compose.

Generar previamente el JAR:

    .\mvnw.cmd clean package -DskipTests

1. Copiar .env.example como .env.
2. Configurar DB_PASSWORD, DEMO_COMUNIDAD_PASSWORD y DEMO_SEGURIDAD_PASSWORD.
3. Ejecutar docker compose up --build -d.

API: http://localhost:8081
PostgreSQL: localhost:5433

## Arquitectura

El servicio api utiliza Java 21 JRE.
El servicio db utiliza PostgreSQL 16.

Conexion interna:

    jdbc:postgresql://db:5432/objetos_perdidos

El healthcheck comprueba la disponibilidad de PostgreSQL.
La API espera a que la base este saludable.
El volumen datos conserva la informacion.

## Resultados de pruebas

| Prueba | Esperado | Obtenido |
|---|---|---|
| Pruebas unitarias | 7 exitosas | 7 exitosas |
| Maven | BUILD SUCCESS | BUILD SUCCESS |
| JAR local | Started | Started |
| Docker build | Imagen creada | Imagen creada |
| API sin PostgreSQL | Error de conexion | Confirmado |
| PostgreSQL | Healthy | Healthy |
| API Docker | Started | Started |
| GET objetos | 200 | 200 |
| POST reclamacion | 201 | 201 |
| DELETE sin autenticacion | 401 | 401 |
| PATCH sin permisos | 403 | 403 |
| GET reclamacion autenticada | 200 | 200 |
| Persistencia down/up | Conservada | Conservada |

Las pruebas HTTP se realizaron mediante PowerShell
contra la API ejecutada dentro de Docker.

## Persistencia

Se verifico la reclamacion con ID 2 antes y despues
de ejecutar docker compose down y docker compose up -d.

La informacion permanecio sin cambios.

docker compose down conserva los volumenes.
docker compose down -v elimina los volumenes.

## Preguntas de reflexion

### 1. Por que localhost no encontraba PostgreSQL?

Porque localhost dentro de un contenedor representa
ese mismo contenedor. Se soluciono utilizando el nombre
del servicio db y el puerto interno 5432.

### 2. Que ventajas tienen las variables de entorno?

Permiten modificar la configuracion sin cambiar el codigo
ni recompilar. Las contrasenas se mantienen fuera del repositorio.

### 3. Como desplegaria la API en Linux?

Instalaria Git, Java 21, Docker Engine y Docker Compose.
Clonaria el repositorio, configuraria el archivo .env,
daria permisos al Maven Wrapper con chmod +x mvnw,
generaria el JAR y ejecutaria docker compose up --build -d.

Finalmente verificaria los contenedores y las respuestas HTTP.

## Predicciones

- El JRE es suficiente para ejecutar el JAR.
- La API sola no encuentra PostgreSQL en localhost.
- spring.jpa.show-sql equivale a SPRING_JPA_SHOWSQL.
- Started ObjetosperdidosapiApplication confirma el arranque.
- Los datos sobreviven gracias al volumen persistente.

## Decisiones tecnicas

Se conservo el SQL original y se adapto una copia.
Se utilizaron los puertos 8081 y 5433 para evitar conflictos.
Los datos de demostracion se crean al inicializar el volumen.
La configuracion esta destinada al desarrollo local.
No se publican las contrasenas del archivo .env.
