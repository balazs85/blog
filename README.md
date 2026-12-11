# Blog

Egyszerű blog alkalmazás tanulási céllal. Két részből áll:

| Modul | Technológia | Port |
|-------|-------------|------|
| [`blog-be`](blog-be) | Spring Boot 4, Java 25, JPA, H2 (in-memory) | `8070` |
| [`blog-fe`](blog-fe) | Angular 22 | `4200` |

## Előfeltételek

- **JDK 25**: a Gradle toolchain (Azul) automatikusan letölti, ha nincs telepítve.
- **Node.js 26.x** és **npm 11.x** (lásd `engines` a [blog-fe/package.json](blog-fe/package.json) fájlban).

A Gradle-t nem kell telepíteni, a repóban lévő wrapper (`./gradlew`) használható.

## Backend indítása

A repó gyökeréből:

```bash
./gradlew :blog-be:bootRun
```

- API: <http://localhost:8070/api/posts>
- H2 konzol: <http://localhost:8070/h2-console>
  (JDBC URL: `jdbc:h2:mem:testdb`, user: `sa`, jelszó: üres)

Az adatbázis in-memory, ezért a tartalma minden újraindításkor törlődik, és a `data.sql` tölti fel újra
kezdeti adatokkal.

Példa kérések: [blog-be/etc/bruno/Blog](blog-be/etc/bruno/Blog) (Bruno collection).

### CORS

A frontend másik origin-ről hívja a backendet, ezért a backend CORS-t engedélyez az `/api/**` útvonalakra
([CorsConfig](blog-be/src/main/java/com/example/blog/common/config/CorsConfig.java)).

| Property | Környezeti változó | Alapérték | Jelentés |
|----------|--------------------|-----------|----------|
| `app.cors.allowed-origins` | `APP_CORS_ALLOWED_ORIGINS` | `http://localhost:4200` | Engedélyezett origin-ek, vesszővel elválasztva |
| `app.cors.enabled` | `APP_CORS_ENABLED` | `true` | `false`-ra állítva kikapcsolja (pl. ha API gateway kezeli a CORS-t) |

Élesben az `APP_CORS_ALLOWED_ORIGINS` értékét a frontend tényleges címére kell állítani.

## Frontend indítása

```bash
cd blog-fe
npm ci        # első alkalommal, vagy ha a függőségek változtak
npm start
```

Az alkalmazás ezen a címen érhető el: <http://localhost:4200/>. Fájlmódosításkor automatikusan újratölt.

## OpenAPI és generált API kliens

A backend a springdoc segítségével publikálja az API leírását:

- Swagger UI: <http://localhost:8070/swagger-ui.html>
- Spec (futó appból): <http://localhost:8070/v3/api-docs>

A spec fájlba mentett, **bekommitolt** változata: [blog-be/openapi/openapi.json](blog-be/openapi/openapi.json).
A frontend ebből generálja a modelleket és az Angular HTTP szolgáltatásokat
([ng-openapi-gen](https://github.com/cyclosproject/ng-openapi-gen)) a `blog-fe/src/app/api` mappába.

Ha megváltozik a backend API (controller, DTO), az alábbi két lépést kell futtatni, és a változásokat commitolni:

```bash
./gradlew :blog-be:generateOpenApiDocs   # blog-be/openapi/openapi.json újragenerálása (elindítja az appot)
cd blog-fe && npm run generate:api       # blog-fe/src/app/api újragenerálása
```

A generált fájlokat ne szerkeszd kézzel. A PR pipeline ellenőrzi, hogy naprakészek-e.

## Build és tesztek

```bash
# Backend (a gyökérből)
./gradlew :blog-be:build

# Frontend
cd blog-fe
npm run build
npm test
```

## CI

- [`.github/workflows/pr.yml`](.github/workflows/pr.yml): minden pull requestnél lefuttatja a backend és a frontend buildet és teszteket, és ellenőrzi, hogy az OpenAPI spec és a generált kliens naprakész-e.
- [`.github/dependabot.yml`](.github/dependabot.yml): heti függőségfrissítések (Gradle, npm), havi GitHub Actions frissítések.
