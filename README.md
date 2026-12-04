# api-cp-crime-hearing-bulk-resulting

OpenAPI contract for the Common Platform bulk resulting for enforcement service
([service-cp-crime-hearing-bulk-resulting](https://github.com/hmcts/service-cp-crime-hearing-bulk-resulting)).

The build generates Spring interfaces and models from the specification and publishes them as a jar:

| Generated | Package |
|---|---|
| API interfaces | `uk.gov.hmcts.cp.bulkresulting.openapi.api` |
| Models | `uk.gov.hmcts.cp.bulkresulting.openapi.model` |

> API definitions follow the [HMCTS RESTful API Standards](https://hmcts.github.io/restful-api-standards/).

## Endpoints

Paths are relative to the service context path (`/bulkresulting`).

| Method | Path | Purpose |
|---|---|---|
| GET | `/hearings` | Enforcement hearings at a court that are eligible for bulk resulting, one page at a time, with the caller's in-flight count |
| GET | `/config` | Settings the UI must follow: `maxBatchSize` (the most hearings in one submission) |
| POST | `/batches` | Submit hearings at one court centre on one hearing date with one template of result lines; answers 202 with the hearings taken |
| GET | `/batches/{bulkId}` | Read a batch and the status of each of its hearings (support) |
| GET | `/batches?court={courtCentreId}&days={n}` | List the batches at a court centre created in the last `days` (1 to 90, default 30), newest first (support) |

The two batch reads are for support. Once the bulk resulting permission rule replaces the interim rule, they admit
holders of the bulk resulting permission (as the submit does) and members of the existing usersgroups group
"Second Line Support"; no court placement is checked.

Every call needs the `CJSCPPUID` header, which the gateway sets from the user's session. Errors are returned as
RFC 9457 problem details (`application/problem+json`).

## Build

```bash
./gradlew build
```

The specification is `src/main/resources/openapi/openapi-spec.yml`.

## Versioning and publishing

- Pushes to `main` publish a draft artefact `<projectVersion>-<short-sha>` (see `gradle.properties`).
- A GitHub release publishes the release version from the tag and the Swagger UI.

See [`docs`](./docs) for the versioning strategy, file conventions and the GitHub Actions workflows.

## License

This project is licensed under the [MIT License](LICENSE).
