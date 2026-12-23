# Campus Equipment Lending · Lab 03

A Spring Boot directory of campus lending desks and physical equipment. Each item belongs to one existing desk. This lab covers profiles and listings only.

## Local setup

Install JDK 21 and run `sh mvnw spring-boot:run` (Windows: `mvnw.cmd spring-boot:run`). The Maven wrapper downloads dependencies on first use. The API runs at http://localhost:8080. Hibernate updates the schema in a local H2 relational database at `./data/campus.mv.db`. Restart in the same directory to retain the records. No external database server is needed.

## API

| Method | Desk route | Equipment route | Successful result |
| --- | --- | --- | --- |
| POST | /api/profiles | /api/listings | 201 created record |
| GET | /api/profiles | /api/listings | 200 page |
| GET | /api/profiles/{id} | /api/listings/{id} | 200 record |
| PUT | /api/profiles/{id} | /api/listings/{id} | 200 full replacement |
| PATCH | /api/profiles/{id} | /api/listings/{id} | 200 updated record |
| GET | /api/profiles/search?tag=media | /api/listings/search?tag=camera | 200 page of matches |
| GET | — | /api/listings/by-owner/{ownerId} | 200 page of items for a desk |

## Request and response rules

POST and PUT require every editable field shown below. Each operation has a separate request DTO. Responses add a generated id and represent the owner by ownerId. PATCH preserves omitted fields, rejects explicit nulls and accepts {} as a no-op. A supplied tags array replaces the previous set and [] clears it.

Names are 2–100 characters and summaries or descriptions are 5–1000 characters after trimming. Contact email must be valid, unique ignoring case and at most 254 characters. Each required tags array accepts 0–10 entries, each 1–40 nonblank characters after trimming. The limit applies before deduplication. Stored tags are lowercase and unique. Searches require a whole tag and ignore case. IDs must be positive integers.

### Collection responses

List, search and by-owner queries filter in the database and sort by ascending generated ID. Use page (zero-based, default 0) and size (1–100, default 10). Pages beyond the last return HTTP 200 with empty content and accurate totals. An existing desk with no items returns an empty page. For example, a search without matches returns

```json
{"content":[],"page":0,"size":10,"totalElements":0,"totalPages":0,"first":true,"last":true}
```

### Errors

Malformed requests and invalid values return 400. Missing profiles, items or owners return 404. Email conflicts return 409. Unsupported methods and media types retain 405 and 415. Unexpected exceptions are logged on the server and return 500 with the message "Internal server error". The errors object is empty when no field applies.

```json
{"status":400,"message":"Invalid request parameters","path":"/api/listings","errors":{"size":"must be less than or equal to 100"}}
```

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
curl "$api/listings/search?tag=CAMERA&page=0&size=2"
curl "$api/listings/by-owner/1?page=0&size=5"
curl -i "$api/listings?size=101"
```

The GET by ID should show the new description with the same ID, name, tags and owner.

## Verification

Run `sh mvnw -B clean package && python3 verify.py` with Python 3.9+ and assertions enabled. The executable HTTP checklist starts the packaged application on a free local port, uses a temporary H2 file, stops the application, starts it again and verifies both saved records. It covers all routes, full and partial updates, response fields, case-insensitive exact searches, owner reassignment, empty results and 400/404/409 responses. The workflow in .github/workflows/check.yml runs both commands on push.

The Maven test simulates an unexpected exception with an isolated MockMvc controller and verifies the safe 500 response. No failure route is deployed. The HTTP checks also exercise malformed JSON, unsupported methods and content types, validation limits, nulls, duplicate tags, rollback, all five paginated routes, distinct counts, stable order, empty matches and out-of-range pages.

[GitHub Actions verification](https://github.com/abhipranay31/Campus-Equipment-Lending/actions/runs/51342405180) passed on Java 21, including the simulated 500 test, all 13 routes and persistence across restart on file-backed H2.
