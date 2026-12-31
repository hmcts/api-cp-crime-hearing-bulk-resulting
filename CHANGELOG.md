# Changelog

## [0.5.0] - Unreleased

### Added
- `POST /batches` accepts AECB with an NHMC child and a single `aecSession` for the batch.
- **Breaking** `POST /batches` 400: new variant `SessionCheckProblem`, for session refusals
  before acceptance.
- **Breaking** `BatchHearingStep` gains `RESERVE` and `BatchHearingStatus` gains
  `SLOTS_UNAVAILABLE`. The latter sets `failedToShare` in search.

### Changed
- **Breaking** AECB sent without `aecSession` returns `INVALID_REQUEST` instead of
  `AECB_NOT_SUPPORTED`.
- AECB accepts up to 100 hearings within the configured limit. Slot allocation follows
  the first accepted submission's hearing order. Reordering hearing ids on replay
  preserves that priority. Changing the session with the same `bulkId` returns 409.
- `AECB_NOT_SUPPORTED` now covers unsupported next-hearing lines. Every validation mode
  checks NHMC prompts and compares each line's AECB short code with its definition.
- A template may have only one AECB line, and it must link to exactly one NHMC line of its own
  through `childLineIds`. Every validation mode checks this, and the template's links, when the
  template has an AECB line.
- An NHMC line that carries a `bookingReference` or `existingHearingId` prompt returns
  `TEMPLATE_INVALID` in every validation mode.
- The NHMC courthouse must be reference data's name for the session's OU code. A session
  with no OU code, or one reference data does not hold, returns 502 `DEPENDENCY_FAILED`.
- Hearing starts may fall anywhere from the session start up to but excluding its end.

## [0.4.0]

The source file's `info.version` stays `0.0.0`; the release build sets `0.4.0` from the tag.

### Added
- `GET /batches/{bulkId}` (`getBatch`) and `GET /batches` (`listBatches`): 503 `BATCH_DATA_CORRUPTED` when the batch store holds data the contract does not define for a batch (for example a stored template line with no `shortCode`, or an unknown stored status or step), so the stored batch is corrupted and cannot be read; 503 `DEPENDENCY_UNAVAILABLE` now covers only a batch store that cannot be read or times out. The code is also listed by `Problem.code`

### Changed
- **Breaking** `POST /batches` `hearingDate`: any date, past or future (Europe/London), with no range restriction; a future date is no longer refused
- `POST /batches` 400 `COURT_NOT_FOUND`: the description also names reference data answering with an organisation unit that has no OU code for `courtCentreId` (as well as a 404 or no organisation unit); the behaviour is unchanged

### Removed
- **Breaking** `HEARING_DATE_OUT_OF_RANGE`: no operation returns it. It is removed from the `SubmitRequestProblem` `code` enum (and so from its generated `CodeEnum`), from the `POST /batches` 400 description and from the codes listed by `Problem.code`

## [0.3.0]

### Changed
- **Breaking** `GET /hearings` `hearingDate`: any date, past or future, with no range restriction; a future date is no longer refused
- **Breaking** `BatchHearingStatus` `TECHNICAL` renamed `TECHNICAL_FAILURE`

## [0.2.0]

One release carries the search, settings and batch changes together; it breaks clients of 0.1.0, and the consumer, the bulk resulting component of the hearing user interface, moves to 0.2.0 in step. The source file's `info.version` is `0.0.0`; the build sets the released version.

### Added
- `CodedProblem`: a problem the service generates, with `code` required. Every response the service generates answers with it (400, 404, 409, 422, 502 and 503; the 400 and 409 answers of `POST /batches` through its coded variants); 401 and 403 keep `Problem`, because the authorisation filter answers a request without `CJSCPPUID`, and the authorisation rule a caller it refuses, with no code
- `GET /hearings`: 400 `BUSINESS_TYPE_NOT_ALLOWED`
- `EligibleHearing.businessType` (required): the code of the bulk business type whose listing session the hearing was found in, for example `ENF` or `ENF_AUTO`; a hearing returned for more than one bulk business type is shown once, with the first of those codes in ascending order
- `GET /config`: 403 for a caller the authorisation rule refuses
- `POST /batches` (`submitBatch`): submit hearings at one court centre on one `hearingDate` (today or earlier, Europe/London) with one `template` of result lines and an optional `attendanceType` (`NOT_PRESENT` when absent); answers 202 `BatchSubmitted` with the number of hearings taken and the hearings not taken because they are in flight in another batch
- `POST /batches` replay: a request whose `bulkId` is already recorded, from the same user with the same content (compared after defaults are applied, ignoring field order, formatting and the order of `hearingIds`; the order of template lines counts), is answered at once with the recorded 202 or 409 `NO_HEARINGS_TAKEN`, without repeating any check; any other request with that `bulkId` gets 409 `BULK_ID_REUSED`. A refused request records nothing, with one exception: a 503 that follows a lost acknowledgement of the take from the batch store, when the batch cannot be read back, may follow a recorded batch, so the client resends a submission answered 503 with the same `bulkId`
- `POST /batches` refusals: 400 `INVALID_REQUEST` (a property the request does not declare included), `BATCH_SIZE_EXCEEDED`, `HEARING_DATE_OUT_OF_RANGE`, `COURT_NOT_FOUND`, `HEARING_NOT_FOUND`, `HEARING_NOT_AT_COURT`, `HEARING_NOT_ON_DATE`, `HEARING_NOT_BULK_BUSINESS_TYPE`, `AECB_NOT_SUPPORTED` and `TEMPLATE_INVALID`, in the order the checks run; 401 `UNAUTHENTICATED`; 403, including `DEPENDENCY_ACCESS_DENIED` (a refusal of the submitter's own profile read from usersgroups is 502 `DEPENDENCY_FAILED`); 409 `NO_HEARINGS_TAKEN` and `BULK_ID_REUSED`; 422 `TOO_MANY_RESULTS`; 502 `DEPENDENCY_FAILED`; 503 `AUTHORISATION_UNAVAILABLE` and `DEPENDENCY_UNAVAILABLE` (a Common Platform dependency, or the service's batch store, unavailable, timed out or unable to complete the take). Once the bulk resulting permission rule is enabled, a caller whose permissions cannot be read from usersgroups gets the rule's 403
- Problem variants for the `POST /batches` refusals, each with `code` required and limited to its own codes: `SubmitRequestProblem`; `HearingCheckProblem`, which requires `hearingIds` (the four hearing checks); `TemplateRefusalProblem`, which requires `templateProblems` (`TEMPLATE_INVALID`, `AECB_NOT_SUPPORTED`); `NoHearingsTakenProblem`, which requires `hearingIds`; and `BulkIdReusedProblem`. The 400 and 409 answers are one of them, chosen by `code`
- `GET /batches/{bulkId}` (`getBatch`; 404 `BATCH_NOT_FOUND`) and `GET /batches` (`listBatches`; `court`, the court centre id, required; `days` from 1 to 90, 30 by default): read a batch, or list the batches at a court centre newest first, for support, with no defendant data; 503 `DEPENDENCY_UNAVAILABLE` when the batch store cannot be read or holds a value the contract does not define. Until the bulk resulting permission rule is enabled the interim rule admits any identified caller; then both admit holders of the bulk resulting permission, as `POST /batches` does, and members of the existing usersgroups group "Second Line Support", with no check of the caller's court placements and no new support role
- `batches` tag and the schemas `BatchSubmission`, `TemplateResultLine` and `TemplatePrompt` (all three refusing undeclared properties with 400 `INVALID_REQUEST`; `TemplateResultLine.autoPopulateBooleanResult` is a result definition id, a UUID string, as reference data and the hearing user interface's share line carry it), `BatchSubmitted`, `BatchDetail`, `BatchHearing` (a `TakenBatchHearing` or a `NotTakenBatchHearing`; both require `caseIds`, and a `NotTakenBatchHearing` requires `takenByBulkId`), `BatchSummary`, `BatchList` and `TemplateProblem`, with the enums `AttendanceType`, `ResultLevel`, `BatchStatus`, `BatchHearingStatus`, `BatchHearingStep`, `TemplateValidationMode` and `TemplateCheck`

### Changed
- **Breaking** The repository is renamed `api-cp-crime-hearing-bulk-resulting` (was `api-cp-crime-results-bulkresulting`), and from this release the jar is published as `uk.gov.hmcts.cp:api-cp-crime-hearing-bulk-resulting`. 0.1.0 stays available under the old artifact id. The Java packages are unchanged
- **Breaking** `GET /hearings` `hearingDate`: today or earlier (Europe/London), with no lower limit; a future date is refused with `HEARING_DATE_OUT_OF_RANGE`, and any past date is accepted, so a hearing that failed to share can be retried on a later day
- **Breaking** `GET /hearings` `businessType`: a string of at least one character that must be a bulk business type in reference data (400 `BUSINESS_TYPE_NOT_ALLOWED`); every bulk business type when omitted
- **Breaking** `GET /hearings` order and groups: rows with `failedToShare` true first as one part, ordered by the displayed defendant's sort name (the last name, or the organisation name for an organisation), first name, courtroom name, courtroom id, then hearing id; they count towards the 100 rows of a page and carry on to the next page when there are more. The rest follow, ordered by courtroom name, courtroom id, sort name, first name, then hearing id (names ignoring case, a missing name last). Groups are consecutive rows of one courtroom (one hearing date per search), with a new group where the `failedToShare` rows end; group headings are built by the client from `hearingDate`, `courtRoomName` and the rows' `failedToShare`, with no field added
- **Breaking** `HearingGroup.courtRoomId` is required
- `EligibleHearing.failedToShare`: true only when the latest bulk attempt ended `DRAFT_IN_PROGRESS`, `CONFLICT`, `VALIDATION_FAILED`, `TECHNICAL` or `NOT_SHARED`; a latest attempt that found the hearing not eligible gives false; attempts not taken or whose submit was refused are ignored; the latest attempt is the one in the batch created most recently
- `HearingSearchResponse.pageSize`: always 100 (minimum and maximum 100)
- `GET /hearings`: hearings with a draft that bulk did not write are left out for every caller; the 400 description gives the order of the checks (parameter, date, business type, courtroom); 422 is decided on listing's total for each business type searched, at or above the configured cap; 403 covers a caller the authorisation rule refuses or `DEPENDENCY_ACCESS_DENIED`, and no longer refers to the caller's court centres; 502 covers reference data with no bulk business type and a listing answer without its total; 503 covers reference data
- `GET /hearings` 401: also a `CJSCPPUID` that is not a user id (0.1.0: a missing header only), named `UNAUTHENTICATED`; `GET /config` 401 is named `UNAUTHENTICATED`
- `GET /config` describes the batch size the user interface follows; `maxBatchSize` is the batch size `POST /batches` enforces
- `Problem`: its description says which answers may carry no code, and `code` lists the codes the API returns
- `GET /`: described as a legacy greeting retained from the service template, not a health check
- `ouCode` example: a synthetic OU code
- `info.contact`: the email address replaced by the repository's address
- `info.version`: `0.0.0` in the source, set by the build

### Removed
- **Breaking** `searchWindowDays` from `GET /config` (`BulkResultingConfig`), with nothing replacing it: the search has no date window or look-back
- **Breaking** the `BusinessType` schema and its generated enum model

## [0.1.0]

### Added
- `GET /hearings`: search for enforcement hearings on a single `hearingDate` eligible for bulk resulting, sorted, grouped by hearing date and courtroom, and paged (100 rows), with display fields for one defendant on each hearing (the first returned by listing), the full case detail, the caller's in-flight count and the "failed to share" flag
- `GET /config`: `maxBatchSize` and `searchWindowDays` (28 days: hearings can be searched from today to 4 weeks ahead)
- `Problem` (RFC 9457) error body for 400 (`HEARING_DATE_OUT_OF_RANGE` for a date outside the search window), 401, 403, 422 (`TOO_MANY_RESULTS`), 502 and 503
