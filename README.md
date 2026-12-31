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

## AECB adjournments

Include one `aecSession` if any submitted short code is AECB. Omit it for other templates.
Every validation mode checks each line against its definition on the hearing date. If only
one of the two codes identifies AECB, the service returns `400 TEMPLATE_INVALID`.

To offer sessions, search listing's `hearingSlots` with `minAvailableSlots` set to the number of
hearings selected. Start the search from the day after the hearing date, or from today if that is
later. An earlier session is refused with `400 SESSION_DATE_NOT_ALLOWED`. A session can still fill
up between the search and the reservation. `minAvailableSlots` has no effect until the
courtscheduler and listing changes that support it are deployed: until then it is ignored, and the
search also returns sessions with too few free slots.

Send only one AECB line in a template. Give it its own NHMC line, and name that line's `lineId` as the
only entry in the AECB line's `childLineIds`. Every validation mode refuses a second AECB line, or a
missing or shared child, with `400 TEMPLATE_INVALID`.

Leave `bookingReference` and `existingHearingId` out of the NHMC prompts, even when empty. The service
supplies the first, and the second would point the result at a hearing that already exists. Every
validation mode refuses either with `400 TEMPLATE_INVALID`.

Name the courthouse in the NHMC prompt as reference data names the court for the session's OU code.

Send the clerk's chosen hearing time. A session from 10:00 to 13:00 accepts 10:00 and 11:00
but excludes 13:00. The length of the next hearing comes from the NHMC estimated duration prompt,
which is still required. Neither it nor a number of slots goes in `aecSession`: the service reserves
one slot for each hearing taken.

```json
{
  "aecSession": {
    "courtScheduleId": "3f1b6c2e-8a4d-4e7b-9c1a-2d5e6f7a8b9c",
    "hearingStartTime": "2027-01-20T11:00:00Z"
  }
}
```

Submit up to the smaller of `maxBatchSize` and 100 hearings in selection order. The service checks
the session before returning 202 and reserves slots afterwards. If only some slots remain, the first
hearings taken in the original order receive them. The others return to search with `failedToShare`.
Retry with the same `bulkId` and session to preserve the original allocation order.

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
