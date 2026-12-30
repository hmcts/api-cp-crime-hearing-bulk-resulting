package uk.gov.hmcts.cp.bulkresulting.openapi;

import org.junit.jupiter.api.Test;
import org.yaml.snakeyaml.Yaml;
import uk.gov.hmcts.cp.bulkresulting.openapi.api.BatchesApi;
import uk.gov.hmcts.cp.bulkresulting.openapi.api.ConfigApi;
import uk.gov.hmcts.cp.bulkresulting.openapi.api.HearingsApi;
import uk.gov.hmcts.cp.bulkresulting.openapi.api.RootApi;
import uk.gov.hmcts.cp.bulkresulting.openapi.model.AecSession;
import uk.gov.hmcts.cp.bulkresulting.openapi.model.AttendanceType;
import uk.gov.hmcts.cp.bulkresulting.openapi.model.BatchHearing;
import uk.gov.hmcts.cp.bulkresulting.openapi.model.BatchHearingStatus;
import uk.gov.hmcts.cp.bulkresulting.openapi.model.BatchHearingStep;
import uk.gov.hmcts.cp.bulkresulting.openapi.model.BatchStatus;
import uk.gov.hmcts.cp.bulkresulting.openapi.model.BatchSubmission;
import uk.gov.hmcts.cp.bulkresulting.openapi.model.BulkResultingConfig;
import uk.gov.hmcts.cp.bulkresulting.openapi.model.CourtSession;
import uk.gov.hmcts.cp.bulkresulting.openapi.model.EligibleHearing;
import uk.gov.hmcts.cp.bulkresulting.openapi.model.HearingCase;
import uk.gov.hmcts.cp.bulkresulting.openapi.model.HearingCheckProblem;
import uk.gov.hmcts.cp.bulkresulting.openapi.model.HearingDefendant;
import uk.gov.hmcts.cp.bulkresulting.openapi.model.HearingGroup;
import uk.gov.hmcts.cp.bulkresulting.openapi.model.HearingOffence;
import uk.gov.hmcts.cp.bulkresulting.openapi.model.HearingSearchResponse;
import uk.gov.hmcts.cp.bulkresulting.openapi.model.NotTakenBatchHearing;
import uk.gov.hmcts.cp.bulkresulting.openapi.model.Problem;
import uk.gov.hmcts.cp.bulkresulting.openapi.model.SessionCheckProblem;
import uk.gov.hmcts.cp.bulkresulting.openapi.model.SubmitRequestProblem;
import uk.gov.hmcts.cp.bulkresulting.openapi.model.TakenBatchHearing;
import uk.gov.hmcts.cp.bulkresulting.openapi.model.TemplatePrompt;
import uk.gov.hmcts.cp.bulkresulting.openapi.model.TemplateRefusalProblem;
import uk.gov.hmcts.cp.bulkresulting.openapi.model.TemplateResultLine;
import uk.gov.hmcts.cp.bulkresulting.openapi.model.TemplateValidationMode;

import java.io.IOException;
import java.io.InputStream;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class OpenApiObjectsTest {

    @Test
    void generated_apis_should_have_expected_methods() {
        assertThat(RootApi.class).hasDeclaredMethods("getRoot");
        assertThat(HearingsApi.class).hasDeclaredMethods("searchHearings");
        assertThat(ConfigApi.class).hasDeclaredMethods("getConfig");
        assertThat(BatchesApi.class).hasDeclaredMethods("submitBatch", "listBatches", "getBatch");
    }

    @Test
    void search_response_should_have_expected_fields() {
        assertThat(HearingSearchResponse.class)
                .hasDeclaredFields("page", "pageSize", "totalPages", "totalMatched", "displayedCount",
                        "inFlightCount", "groups");
    }

    @Test
    void hearing_group_should_have_expected_fields() {
        assertThat(HearingGroup.class).hasDeclaredFields("hearingDate", "courtRoomId", "courtRoomName", "hearings");
    }

    @Test
    void eligible_hearing_should_have_expected_fields() {
        assertThat(EligibleHearing.class)
                .hasDeclaredFields("hearingId", "hearingType", "businessType", "failedToShare", "defendantName", "firstName",
                        "lastName", "organisationName", "dateOfBirth", "accountNumber", "urn", "offenceTitles",
                        "cases");
    }

    @Test
    void hearing_case_should_have_expected_fields() {
        assertThat(HearingCase.class).hasDeclaredFields("caseId", "urn", "accountNumber", "defendants");
    }

    @Test
    void hearing_defendant_should_have_expected_fields() throws NoSuchFieldException {
        assertThat(HearingDefendant.class)
                .hasDeclaredFields("defendantId", "firstName", "lastName", "organisationName", "dateOfBirth", "offences");
        assertThat(HearingDefendant.class.getDeclaredField("dateOfBirth").getType()).isEqualTo(LocalDate.class);
    }

    @Test
    void hearing_offence_should_have_expected_fields() {
        assertThat(HearingOffence.class).hasDeclaredFields("offenceId", "offenceCode", "offenceTitle");
    }

    @Test
    void config_should_have_expected_fields() {
        assertThat(BulkResultingConfig.class).hasDeclaredFields("maxBatchSize");
    }

    @Test
    void problem_should_have_expected_fields() {
        assertThat(Problem.class).hasDeclaredFields("type", "title", "status", "detail", "instance", "code");
        assertThat(HearingCheckProblem.class).hasDeclaredFields("code", "hearingIds");
        assertThat(TemplateRefusalProblem.class).hasDeclaredFields("code", "templateProblems");
    }

    @Test
    void submit_request_problem_should_carry_only_its_request_codes() {
        assertThat(SubmitRequestProblem.CodeEnum.values())
                .extracting(SubmitRequestProblem.CodeEnum::getValue)
                .containsExactly("INVALID_REQUEST", "BATCH_SIZE_EXCEEDED", "COURT_NOT_FOUND");
        assertThatThrownBy(() -> SubmitRequestProblem.CodeEnum.fromValue("HEARING_DATE_OUT_OF_RANGE"))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void batch_hearing_status_should_have_expected_values() {
        assertThat(BatchHearingStatus.values())
                .extracting(BatchHearingStatus::getValue)
                .containsExactly("PENDING", "IN_PROGRESS", "UNCONFIRMED", "SUCCESS", "SHARED_ELSEWHERE",
                        "NOT_ELIGIBLE", "DRAFT_IN_PROGRESS", "CONFLICT", "VALIDATION_FAILED", "TECHNICAL_FAILURE",
                        "NOT_SHARED", "SLOTS_UNAVAILABLE");
    }

    @Test
    void aec_session_should_be_optional_with_three_required_fields_when_present() throws IOException {
        final Map<String, Object> schemas = child(child(loadSpec(), "components"), "schemas");
        final Map<String, Object> batch = child(schemas, "BatchSubmission");
        assertThat(batch.get("required")).isEqualTo(
                List.of("bulkId", "courtCentreId", "hearingDate", "hearingIds", "template"));
        final Map<String, Object> session = child(schemas, "AecSession");
        assertThat(session.get("additionalProperties")).isEqualTo(false);
        assertThat(session.get("required")).isEqualTo(List.of("courtScheduleId", "hearingStartTime", "duration"));
        final Map<String, Object> fields = child(session, "properties");
        assertThat(fields).containsOnlyKeys("courtScheduleId", "hearingStartTime", "duration");
        assertThat(child(fields, "duration")).containsEntry("minimum", 1);
        assertThat(BatchSubmission.builder().build().getAecSession()).isNull();

        final AecSession selected = AecSession.builder().courtScheduleId(UUID.randomUUID())
                .hearingStartTime(Instant.parse("2027-01-20T10:00:00Z")).duration(20).build();
        assertThat(BatchSubmission.builder().aecSession(selected).build().getAecSession()).isEqualTo(selected);
    }

    @Test
    void session_refusals_should_be_a_distinct_submit_problem() throws IOException {
        final Map<String, Object> post = child(child(child(loadSpec(), "paths"), "/batches"), "post");
        final Map<String, Object> badRequest = child(child(post, "responses"), "400");
        final Map<String, Object> problem = child(child(badRequest, "content"), "application/problem+json");
        assertThat((List<?>) child(problem, "schema").get("oneOf"))
                .anyMatch(Map.of("$ref", "#/components/schemas/SessionCheckProblem")::equals);
        assertThat(SessionCheckProblem.CodeEnum.values())
                .extracting(SessionCheckProblem.CodeEnum::getValue)
                .containsExactly("SESSION_NOT_FOUND", "SESSION_INACTIVE", "SESSION_NOT_MAGISTRATES",
                        "SESSION_NOT_SLOT_BASED", "SESSION_DATE_NOT_ALLOWED", "SESSION_TIME_MISMATCH");
    }

    @Test
    void batch_status_should_have_expected_values() {
        assertThat(BatchStatus.values())
                .extracting(BatchStatus::getValue)
                .containsExactly("IN_PROGRESS", "COMPLETED", "PARTIAL", "FAILED", "REFUSED");
    }

    @Test
    void batch_reads_should_name_batch_data_corrupted_and_dependency_unavailable_on_503() throws IOException {
        final Map<String, Object> spec = loadSpec();
        final Map<String, Object> paths = child(spec, "paths");
        final List<String> descriptions = List.of(
                (String) child(child(child(child(paths, "/batches"), "get"), "responses"), "503").get("description"),
                (String) child(child(child(child(paths, "/batches/{bulkId}"), "get"), "responses"), "503")
                        .get("description"));

        assertThat(descriptions).allSatisfy(description -> assertThat(description)
                .contains("BATCH_DATA_CORRUPTED", "DEPENDENCY_UNAVAILABLE"));
        final String problemCodes = (String) child(child(child(child(child(spec, "components"), "schemas"),
                "Problem"), "properties"), "code").get("description");
        assertThat(problemCodes).contains("BATCH_DATA_CORRUPTED");
    }

    @Test
    void court_session_should_have_expected_values() {
        assertThat(CourtSession.values())
                .extracting(CourtSession::getValue)
                .containsExactly("ANY", "AM", "PM", "AD");
    }

    @Test
    void batch_submission_should_default_attendance_to_not_present() {
        assertThat(BatchSubmission.builder().build().getAttendanceType()).isEqualTo(AttendanceType.NOT_PRESENT);
    }

    @Test
    void taken_batch_hearing_step_should_be_the_step_enum() throws NoSuchFieldException {
        assertThat(BatchHearingStep.fromValue("RESERVE")).isEqualTo(BatchHearingStep.RESERVE);
        assertThat(TakenBatchHearing.class.getDeclaredField("step").getType()).isEqualTo(BatchHearingStep.class);
        assertThat(BatchHearing.class).isInterface();
        assertThat(BatchHearing.class).isAssignableFrom(TakenBatchHearing.class);
        assertThat(BatchHearing.class).isAssignableFrom(NotTakenBatchHearing.class);
    }

    @Test
    void template_result_line_auto_populate_should_be_a_result_definition_id() throws NoSuchFieldException {
        assertThat(TemplateResultLine.class.getDeclaredField("autoPopulateBooleanResult").getType())
                .isEqualTo(UUID.class);
        assertThat(TemplateResultLine.class.getDeclaredField("nonStandaloneAncillaryResult").getType())
                .isEqualTo(Boolean.class);
    }

    @Test
    void template_prompt_should_have_expected_fields() {
        assertThat(TemplatePrompt.class).hasDeclaredFields("id", "promptRef", "label", "value", "welshValue");
    }

    @Test
    void template_validation_mode_should_have_expected_values() {
        assertThat(TemplateValidationMode.values())
                .extracting(TemplateValidationMode::getValue)
                .containsExactly("enforce", "log-only", "off");
        assertThatThrownBy(() -> TemplateValidationMode.fromValue("strict"))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void search_response_builder_should_nest_groups_cases_defendants_and_offences() {
        final UUID hearingId = UUID.randomUUID();
        final HearingOffence offence = HearingOffence.builder()
                .offenceId(UUID.randomUUID()).offenceCode("CODE01").offenceTitle("Offence title").build();
        final HearingDefendant defendant = HearingDefendant.builder()
                .defendantId(UUID.randomUUID()).firstName("Ann").lastName("Example")
                .dateOfBirth(LocalDate.of(1990, 1, 1)).offences(List.of(offence)).build();
        final HearingCase hearingCase = HearingCase.builder()
                .caseId(UUID.randomUUID()).urn("URN0001").accountNumber("ACC0001")
                .defendants(List.of(defendant)).build();
        final EligibleHearing hearing = EligibleHearing.builder()
                .hearingId(hearingId).hearingType("Enforcement").businessType("ENF").failedToShare(false)
                .defendantName("Ann Example").firstName("Ann").lastName("Example")
                .urn("URN0001").accountNumber("ACC0001").offenceTitles(List.of("Offence title"))
                .cases(List.of(hearingCase)).build();
        final HearingGroup group = HearingGroup.builder()
                .hearingDate(LocalDate.of(2026, 12, 1)).courtRoomId(UUID.randomUUID()).courtRoomName("Courtroom 01")
                .hearings(List.of(hearing)).build();

        final HearingSearchResponse response = HearingSearchResponse.builder()
                .page(1).pageSize(100).totalPages(1).totalMatched(1).displayedCount(1).inFlightCount(0)
                .groups(List.of(group)).build();

        assertThat(response.getGroups().getFirst().getHearings()).singleElement()
                .satisfies(h -> {
                    assertThat(h.getHearingId()).isEqualTo(hearingId);
                    assertThat(h.getBusinessType()).isEqualTo("ENF");
                    assertThat(h.getCases().getFirst().getDefendants().getFirst().getOffences())
                            .containsExactly(offence);
                });
    }

    private static Map<String, Object> loadSpec() throws IOException {
        try (InputStream in = OpenApiObjectsTest.class.getResourceAsStream("/openapi/openapi-spec.yml")) {
            assertThat(in).isNotNull();
            return new Yaml().load(in);
        }
    }

    @SuppressWarnings("unchecked")
    private static Map<String, Object> child(final Map<String, Object> node, final String key) {
        assertThat(node).containsKey(key);
        return (Map<String, Object>) node.get(key);
    }
}
