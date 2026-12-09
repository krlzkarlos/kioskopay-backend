# KioscoPay Backend

API REST del kiosco escolar con saldo prepago y control parental.
Trabajo final del curso **IS303 Open Source Software** (UPC, sección 2625).

| Elemento | Tecnología |
|---|---|
| Lenguaje | Java 21 |
| Framework | Spring Boot 3.5 (Web, Data JPA, Validation, Security, HATEOAS, Actuator) |
| Base de datos | PostgreSQL 17 (H2 en memoria solo para pruebas) |
| Seguridad | JWT (JJWT 0.12) sin estado |
| Pruebas | JUnit 5, Mockito, JaCoCo |
| Calidad | SonarQube |
| Documentación API | Swagger UI (springdoc-openapi) |
| Despliegue | Docker, Docker Hub y Railway |

## 1. Arquitectura por capas

```
Angular (Tier 1)  ->  Controller  ->  Service (negocio)  ->  Repository (Spring Data JPA)  ->  PostgreSQL
                         (Tier 2: .jar de Spring Boot)
```

| Paquete | Responsabilidad |
|---|---|
| `controller` | Endpoints REST, validación de DTO con `@Valid`, códigos HTTP, enlaces HATEOAS |
| `service` | Reglas de negocio y transacciones (`@Transactional`). Aquí se mide la cobertura del 95 % |
| `repository` | Interfaces `JpaRepository` con consultas derivadas y `@Query` |
| `entity` | Entidades JPA (10 tablas) |
| `dto` | Objetos de entrada y salida (records); las entidades no se exponen en la API |
| `exception` | Excepciones de negocio y `GlobalExceptionHandler` (`@RestControllerAdvice`) |
| `security` | `JwtService`, filtro JWT y carga de usuarios |
| `config` | Seguridad, CORS, ETag, reloj, Swagger y datos iniciales |

## 2. Historias de usuario y endpoints

| HU | Método y ruta | Rol |
|---|---|---|
| HU01 | `POST /api/auth/login` | Público |
| HU02 | `POST /api/auth/registro` | Público |
| HU03 | `POST /api/alumnos`, `GET /api/alumnos`, `GET /api/alumnos/{id}` | PADRE |
| HU04 | `GET/POST /api/categorias`, `PUT/DELETE /api/categorias/{id}` | GET todos; escritura CAJERO/ADMIN |
| HU05 | `GET/POST /api/productos`, `GET/PUT/DELETE /api/productos/{id}` | GET todos; escritura CAJERO/ADMIN |
| HU06 | `GET/POST /api/alumnos/{id}/restricciones`, `DELETE .../{idRestriccion}` | PADRE |
| HU07 | `POST /api/billeteras/{id}/recargas` | PADRE |
| HU08 | `GET /api/billeteras/{id}`, `GET /api/billeteras/{id}/movimientos` | PADRE |
| HU09 | `PUT /api/billeteras/{id}/limite` | PADRE |
| HU10 | `POST /api/ventas` | CAJERO |
| HU11 | `PATCH /api/ventas/{id}/anular` | CAJERO |
| HU12 | `GET /api/reportes/consumos`, `GET /api/reportes/ventas-dia` | PADRE / ADMIN |

La base de datos arranca vacía: Hibernate crea las tablas y los datos iniciales (roles, usuarios, catálogo)
se cargan manualmente con un script SQL que no forma parte del repositorio. Sin los roles cargados,
el registro de padres no funciona.

## 3. Ejecutar en tu computadora

### Requisitos
- JDK 21, Maven 3.9 (o IntelliJ IDEA, que trae Maven), Docker Desktop.

### Opción A: IntelliJ + PostgreSQL en Docker
```bash
docker run -d --name kioscopay-postgres -e POSTGRES_PASSWORD=postgres -e POSTGRES_DB=kioscopay -p 5432:5432 postgres:17
```
Abrir la carpeta en IntelliJ (File > Open > `pom.xml` > Open as Project), esperar que descargue las dependencias y ejecutar `KioscopayApplication`.

### Opción B: todo con Docker Compose (como la clase de Containers)
```bash
docker compose up --build
```

### Verificar
- Salud: http://localhost:8080/actuator/health
- Swagger: http://localhost:8080/swagger-ui.html (botón **Authorize** para pegar el token)

### Frontend Angular
El frontend vive en [`frontend/`](frontend) y consume esta API.
```bash
cd frontend
npm install
npm start                    # http://localhost:4200
npm test -- --watch=false    # pruebas unitarias con Vitest
npm run build                # build de producción
```
La URL del backend se configura en `frontend/src/environments/environment.ts`.

## 4. Pruebas, cobertura y SonarQube

```bash
mvn test                 # ejecuta JUnit + Mockito y genera target/site/jacoco/index.html
mvn verify               # además revisa la regla de cobertura (95 % en com.kioscopay.service)
```

SonarQube local con Docker:
```bash
docker run -d --name sonarqube -p 9000:9000 sonarqube:community
# entrar a http://localhost:9000 (admin/admin), crear el proyecto "kioscopay-backend" y generar un token
mvn clean verify sonar:sonar -Dsonar.host.url=http://localhost:9000 -Dsonar.token=TU_TOKEN
```

| Prueba | Nivel | Doble de prueba |
|---|---|---|
| `*ServiceTest` | Unitaria | `@Mock` de repositorios, stub de `PasarelaPago`, objetos dummy en `TestData` |
| `ProductoControllerTest` | Integración (capa web) | `@MockitoBean` (sucesor de `@MockBean`) |
| `VentaRepositoryTest` | Integración (persistencia) | Fake: H2 en memoria |

## 5. Subir a GitHub

```bash
git init
git add .
git commit -m "Backend KioscoPay: estructura por capas, JWT, HU01 a HU12"
git branch -M main
git remote add origin https://github.com/ORGANIZACION/kioscopay-backend.git
git push -u origin main
```
Cada integrante trabaja en una rama por HU (`feature/HU10-registrar-venta`) y abre un Pull Request hacia `main`.

## 6. Publicar la imagen en Docker Hub (opcional, como en la clase)

```bash
docker login
docker build -t USUARIO_DOCKERHUB/kioscopay-backend:1.0 .
docker push USUARIO_DOCKERHUB/kioscopay-backend:1.0
```

## 7. Desplegar en Railway

1. En Railway: **New Project > Deploy from GitHub repo** y elegir `kioscopay-backend`. Railway detecta el `Dockerfile` y compila la imagen.
   (Alternativa: **New > Docker Image** con `USUARIO_DOCKERHUB/kioscopay-backend:1.0`.)
2. En el mismo proyecto: **New > Database > PostgreSQL**.
3. En el servicio del backend, pestaña **Variables**, agregar:

| Variable | Valor |
|---|---|
| `DB_URL` | `jdbc:postgresql://${{Postgres.PGHOST}}:${{Postgres.PGPORT}}/${{Postgres.PGDATABASE}}` |
| `DB_USER` | `${{Postgres.PGUSER}}` |
| `DB_PASSWORD` | `${{Postgres.PGPASSWORD}}` |
| `JWT_SECRET` | Un secreto nuevo en Base64 (ver abajo) |
| `CORS_ORIGINS` | URL pública del frontend, por ejemplo `https://kioscopay-frontend.up.railway.app` |

   Si el servicio de PostgreSQL tiene otro nombre, cambiar `Postgres` en `${{Postgres.…}}` por ese nombre.
4. **Settings > Networking > Generate Domain** para obtener la URL pública.
5. Probar `https://TU-DOMINIO.up.railway.app/actuator/health` y `/swagger-ui.html`.
6. Cargar los datos iniciales: en el servicio PostgreSQL, pestaña **Connect**, copiar la URL pública y ejecutar el script SQL de datos con `psql` o DBeaver.

Generar un `JWT_SECRET` nuevo:
```bash
openssl rand -base64 48
```

`PORT` lo define Railway automáticamente; la aplicación ya lo lee (`server.port=${PORT:8080}`).

## 8. Alternativa: AWS (si la universidad da créditos)

1. Crear una instancia EC2 (Ubuntu) y abrir los puertos 22, 80 y 8080 en el Security Group.
2. Instalar Docker: `sudo apt update && sudo apt install -y docker.io docker-compose-v2`.
3. Clonar el repositorio y ejecutar `sudo docker compose up -d --build`.
4. Probar `http://IP_PUBLICA:8080/actuator/health`.
5. Apagar la instancia cuando no se use para no consumir créditos.

## 9. Logging

Configurado en `src/main/resources/logback-spring.xml`: consola y archivo `logs/kioscopay.log` con rotación diaria (30 días).
INFO para operaciones de negocio, WARN para reglas rechazadas y ERROR para excepciones no controladas.
