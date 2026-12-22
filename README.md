# Campus Equipment Lending · Lab 02

A Spring Boot directory of campus lending desks and physical equipment. Each item belongs to one existing desk. This lab covers profiles and listings only.

## Local setup

Install JDK 21 and run `sh mvnw spring-boot:run` (Windows: `mvnw.cmd spring-boot:run`). The Maven wrapper downloads dependencies on first use. The API runs at http://localhost:8080. Hibernate updates the schema in a local H2 relational database at `./data/campus.mv.db`. Restart in the same directory to retain the records. No external database server is needed.

## API

| Method | Desk route | Equipment route | Successful result |
| --- | --- | --- | --- |
| POST | /api/profiles | /api/listings | 201 created record |
| GET | /api/profiles | /api/listings | 200 array |
| GET | /api/profiles/{id} | /api/listings/{id} | 200 record |
| PUT | /api/profiles/{id} | /api/listings/{id} | 200 full replacement |
| PATCH | /api/profiles/{id} | /api/listings/{id} | 200 updated record |
| GET | /api/profiles/search?tag=media | /api/listings/search?tag=camera | 200 matches |
| GET | — | /api/listings/by-owner/{ownerId} | 200 items for a desk |

Use JSON request bodies. Each resource has separate create, replace, patch and response DTOs. POST and PUT require all fields in the examples. Responses add a generated id. A listing exposes only ownerId for the relationship. PATCH ignores missing and null values. A supplied tags array replaces the previous set. Tags must contain 1–50 nonblank categories, are trimmed, lowercased and deduplicated, and match whole names without regard to case. Contact email is normalized to lowercase and unique across desks.

Invalid inputs and unknown JSON fields return 400. Missing records or owners return 404. Duplicate emails return 409. Empty lists and unmatched searches return 200 with [].

## Example requests

Use the returned profile ID for ownerId and the by-owner path. The sample assumes an empty database.

```sh
api=http://localhost:8080/api
curl -i "$api/profiles" -H 'Content-Type: application/json' -d '{"deskName":"Media Lab Lending Desk","email":"media-desk@example.test","equipmentSummary":"Camera and audio equipment","tags":["media"]}'
curl -i "$api/listings" -H 'Content-Type: application/json' -d '{"assetName":"Camera CAM-014","description":"Mirrorless camera kit with battery and bag","tags":["camera"],"ownerId":1}'
curl "$api/profiles/search?tag=MeDiA"
curl "$api/listings/search?tag=Camera"
curl "$api/listings/by-owner/1"
curl -i -X PATCH "$api/listings/1" -H 'Content-Type: application/json' -d '{"description":"Kit with tripod"}'
curl "$api/listings/1"
```

The last GET should show the new description with the same ID, name, tags and owner.

## Verification

Run `sh mvnw -B clean package && python3 verify.py` with Python 3.9+ and assertions enabled. The executable HTTP checklist starts the packaged application on a free local port, uses a temporary H2 file, stops the application, starts it again and verifies both saved records. It covers all routes, full and partial updates, response fields, case-insensitive exact searches, owner reassignment, empty results and 400/404/409 responses. The workflow in .github/workflows/check.yml runs both commands on push.

[GitHub Actions run 1](https://github.com/abhipranay31/Campus-Equipment-Lending/actions/runs/51120147731) passed the Java 21 Maven build and HTTP checklist for all 13 endpoints, including the error cases and a restart with the same H2 file.
