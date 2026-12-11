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

## Frontend indítása

```bash
cd blog-fe
npm ci        # első alkalommal, vagy ha a függőségek változtak
npm start
```

Az alkalmazás ezen a címen érhető el: <http://localhost:4200/>. Fájlmódosításkor automatikusan újratölt.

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

- [`.github/workflows/pr.yml`](.github/workflows/pr.yml): minden pull requestnél lefuttatja a backend buildet és teszteket.
- [`.github/dependabot.yml`](.github/dependabot.yml): heti függőségfrissítések (Gradle, npm), havi GitHub Actions frissítések.
