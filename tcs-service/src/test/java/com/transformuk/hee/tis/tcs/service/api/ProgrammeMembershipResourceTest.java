package com.transformuk.hee.tis.tcs.service.api;

import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.hasSize;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import com.transformuk.hee.tis.tcs.api.dto.CurriculumDTO;
import com.transformuk.hee.tis.tcs.api.dto.CurriculumMembershipDTO;
import com.transformuk.hee.tis.tcs.api.dto.ProgrammeMembershipCurriculaDTO;
import com.transformuk.hee.tis.tcs.api.dto.ProgrammeMembershipDTO;
import com.transformuk.hee.tis.tcs.api.dto.ProgrammeMembershipSummaryDTO;
import com.transformuk.hee.tis.tcs.service.Application;
import com.transformuk.hee.tis.tcs.service.api.validation.ProgrammeMembershipValidator;
import com.transformuk.hee.tis.tcs.service.exception.ProgrammeMembershipNotFoundException;
import com.transformuk.hee.tis.tcs.service.service.ProgrammeMembershipService;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.context.junit4.SpringRunner;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

@RunWith(SpringRunner.class)
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT, classes = Application.class)
public class ProgrammeMembershipResourceTest {

  private static final String PROGRAMME_NAME = "Programme name";
  private static final String PROGRAMME_NUMBER = "999";
  private static final Long PROGRAMME_MEMBERSHIP_ID = 999L;
  private static final Long PROGRAMME_MEMBERSHIP_ID_2 = 976L;
  private static final String TRAINEE_ID = "1";
  private static final Long TRAINEE_ID_LONG = Long.parseLong(TRAINEE_ID);
  private static final String PROGRAMME_ID = "4567";
  private static final String DESTINATION_1 = "destination 1";
  private static final String DESTINATION_2 = "destination 2";
  private static final String REASON_1 = "reason 1";
  private static final String REASON_2 = "reason 2";
  private static final long CURRICULUM_ID1 = 1L;
  private static final long CURRICULUM_ID2 = 2L;
  private static final UUID PROGRAMME_UUID1 =
      UUID.fromString("337cd2fa-4620-4fbe-a323-b1ce00fb2194");
  private static final String PROGRAMME_NAME1 = "programme1";
  private static final LocalDate PROGRAMME_START_DATE1 =
      LocalDate.of(2020, 2, 3);
  private static final UUID PROGRAMME_UUID2 =
      UUID.fromString("8c64e5f0-b45e-4105-b473-2b9bfc58b9fd");
  private static final String PROGRAMME_NAME2 = "programme2";
  private static final LocalDate PROGRAMME_START_DATE2 =
      LocalDate.of(2024, 5, 3);
  @MockBean
  private ProgrammeMembershipService programmeMembershipServiceMock;
  @MockBean
  private ProgrammeMembershipValidator programmeMembershipValidatorMock;

  private ProgrammeMembershipResource testObj;

  private MockMvc mockMvc;

  @Before
  public void setup() {
    testObj = new ProgrammeMembershipResource(programmeMembershipServiceMock,
        programmeMembershipValidatorMock);
    mockMvc = MockMvcBuilders.standaloneSetup(testObj).build();
  }

  @Test
  public void getProgrammeMembershipForTraineeShouldReturnDtoOfFoundMemberships() throws Exception {
    ProgrammeMembershipCurriculaDTO programmeMembershipCurriculaDTO = new ProgrammeMembershipCurriculaDTO();
    programmeMembershipCurriculaDTO.setProgrammeNumber(PROGRAMME_NUMBER);
    programmeMembershipCurriculaDTO.setProgrammeName(PROGRAMME_NAME);
    programmeMembershipCurriculaDTO.setProgrammeId(1L);
    programmeMembershipCurriculaDTO.setId(PROGRAMME_MEMBERSHIP_ID);

    when(programmeMembershipServiceMock.findProgrammeMembershipsForTrainee(1L))
        .thenReturn(Lists.newArrayList(programmeMembershipCurriculaDTO));

    mockMvc.perform(get("/api/trainee/{traineeId}/programme-memberships", TRAINEE_ID)
        .contentType(MediaType.APPLICATION_JSON))
        .andExpect(jsonPath("$.*.programmeId").value(hasItem(1)))
        .andExpect(jsonPath("$.*.programmeName").value(hasItem(PROGRAMME_NAME)))
        .andExpect(jsonPath("$.*.programmeNumber").value(hasItem(PROGRAMME_NUMBER)))
        .andExpect(jsonPath("$.*.id").value(hasItem(PROGRAMME_MEMBERSHIP_ID.intValue())))
        .andExpect(status().isOk());
    verify(programmeMembershipServiceMock).findProgrammeMembershipsForTrainee(TRAINEE_ID_LONG);
  }

  @Test
  public void shouldGetProgrammeMembershipSummaryList() throws Exception {
    ProgrammeMembershipCurriculaDTO programmeMembershipCurriculaDTO =
        new ProgrammeMembershipCurriculaDTO();
    programmeMembershipCurriculaDTO.setProgrammeNumber(PROGRAMME_NUMBER);
    programmeMembershipCurriculaDTO.setProgrammeName(PROGRAMME_NAME);
    programmeMembershipCurriculaDTO.setProgrammeId(1L);
    programmeMembershipCurriculaDTO.setId(PROGRAMME_MEMBERSHIP_ID);

    ProgrammeMembershipSummaryDTO dto1 = new ProgrammeMembershipSummaryDTO();
    dto1.setProgrammeMembershipUuid(String.valueOf(PROGRAMME_UUID1));
    dto1.setProgrammeName(PROGRAMME_NAME1);
    dto1.setProgrammeStartDate(PROGRAMME_START_DATE1);

    ProgrammeMembershipSummaryDTO dto2 = new ProgrammeMembershipSummaryDTO();
    dto2.setProgrammeMembershipUuid(String.valueOf(PROGRAMME_UUID2));
    dto2.setProgrammeName(PROGRAMME_NAME2);
    dto2.setProgrammeStartDate(PROGRAMME_START_DATE2);

    List<ProgrammeMembershipSummaryDTO> programmeMembershipDtos = Arrays.asList(dto1, dto2);

    Set<UUID> uuidSet = new HashSet<>();
    uuidSet.add(PROGRAMME_UUID1);
    uuidSet.add(PROGRAMME_UUID2);

    when(programmeMembershipServiceMock.findProgrammeMembershipSummariesByUuid(uuidSet))
        .thenReturn(programmeMembershipDtos);

    mockMvc.perform(
            get("/api/programme-memberships/summary-list")
                .param("ids", uuidSet.stream().map(UUID::toString)
                    .collect(Collectors.joining(",")))
        )
        .andExpect(status().isOk())
        .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
        .andExpect(jsonPath("$.[*].programmeMembershipUuid").value(containsInAnyOrder(
            PROGRAMME_UUID1.toString(), PROGRAMME_UUID2.toString())))
        .andExpect(jsonPath("$.[*].programmeName")
            .value(containsInAnyOrder(PROGRAMME_NAME1, PROGRAMME_NAME2)))
        .andExpect(jsonPath("$.[*].programmeStartDate").value(containsInAnyOrder(
            Arrays.asList(2020, 2, 3), Arrays.asList(2024, 5, 3)
        )))
        .andExpect(jsonPath("$", hasSize(2)));
  }

  @Test
  public void shouldReturnNotFoundWhenSummaryListIsEmpty() throws Exception {
    Set<UUID> uuidSet = new HashSet<>();
    uuidSet.add(PROGRAMME_UUID1);
    uuidSet.add(PROGRAMME_UUID2);

    when(programmeMembershipServiceMock.findProgrammeMembershipSummariesByUuid(uuidSet))
        .thenReturn(Collections.emptyList());

    mockMvc.perform(
            get("/api/programme-memberships/summary-list")
                .param("ids", uuidSet.stream().map(UUID::toString)
                    .collect(Collectors.joining(",")))
        )
        .andExpect(status().isOk());
  }

  @Test
  public void getProgrammeMembershipDetailsShouldReturnFoundDto() throws Exception {
    ProgrammeMembershipCurriculaDTO programmeMembershipCurriculaDTO = new ProgrammeMembershipCurriculaDTO();
    programmeMembershipCurriculaDTO.setProgrammeNumber(PROGRAMME_NUMBER);
    programmeMembershipCurriculaDTO.setProgrammeName(PROGRAMME_NAME);
    programmeMembershipCurriculaDTO.setProgrammeId(1L);
    programmeMembershipCurriculaDTO.setId(PROGRAMME_MEMBERSHIP_ID);

    Set<Long> ids = Collections.singleton(PROGRAMME_MEMBERSHIP_ID);

    when(programmeMembershipServiceMock.findProgrammeMembershipDetailsByIds(ids))
        .thenReturn(Collections.singletonList(programmeMembershipCurriculaDTO));

    mockMvc.perform(get("/api/programme-memberships/details/{id}", PROGRAMME_MEMBERSHIP_ID)
            .contentType(MediaType.APPLICATION_JSON))
        .andExpect(jsonPath("$.*.programmeId").value(hasItem(1)))
        .andExpect(jsonPath("$.*.programmeName").value(hasItem(PROGRAMME_NAME)))
        .andExpect(jsonPath("$.*.programmeNumber").value(hasItem(PROGRAMME_NUMBER)))
        .andExpect(jsonPath("$.*.id").value(hasItem(PROGRAMME_MEMBERSHIP_ID.intValue())))
        .andExpect(status().isOk());
    verify(programmeMembershipServiceMock).findProgrammeMembershipDetailsByIds(ids);
  }

  @Test
  public void getAllProgrammeMembershipsForTraineeShouldReturnGroupedMembershipsWithCurricula()
      throws Exception {
    CurriculumMembershipDTO cm1 = new CurriculumMembershipDTO();
    cm1.setId(11L);
    cm1.setCurriculumId(CURRICULUM_ID1);
    CurriculumMembershipDTO cm2 = new CurriculumMembershipDTO();
    cm2.setId(12L);
    cm2.setCurriculumId(CURRICULUM_ID2);

    CurriculumDTO curriculum1 = new CurriculumDTO();
    curriculum1.setId(CURRICULUM_ID1);
    curriculum1.setName("curriculum 1");
    CurriculumDTO curriculum2 = new CurriculumDTO();
    curriculum2.setId(CURRICULUM_ID2);
    curriculum2.setName("curriculum 2");

    ProgrammeMembershipCurriculaDTO pmc = new ProgrammeMembershipCurriculaDTO();
    pmc.setUuid(PROGRAMME_UUID1);
    pmc.setProgrammeId(1L);
    pmc.setProgrammeName(PROGRAMME_NAME);
    pmc.setProgrammeNumber(PROGRAMME_NUMBER);
    pmc.setCurriculumMemberships(Lists.newArrayList(cm1, cm2));
    pmc.setCurricula(Sets.newHashSet(curriculum1, curriculum2));

    when(programmeMembershipServiceMock.findAllProgrammeMembershipsForTrainee(TRAINEE_ID_LONG))
        .thenReturn(Lists.newArrayList(pmc));

    mockMvc.perform(get("/api/trainee/{traineeId}/programme-memberships/all", TRAINEE_ID)
            .contentType(MediaType.APPLICATION_JSON))
        .andExpect(status().isOk())
        .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
        .andExpect(jsonPath("$", hasSize(1)))
        .andExpect(jsonPath("$[0].uuid").value(PROGRAMME_UUID1.toString()))
        .andExpect(jsonPath("$[0].programmeId").value(1))
        .andExpect(jsonPath("$[0].programmeName").value(PROGRAMME_NAME))
        .andExpect(jsonPath("$[0].programmeNumber").value(PROGRAMME_NUMBER))
        .andExpect(jsonPath("$[0].curriculumMemberships", hasSize(2)))
        .andExpect(jsonPath("$[0].curriculumMemberships[*].id")
            .value(containsInAnyOrder(11, 12)))
        .andExpect(jsonPath("$[0].curricula", hasSize(2)))
        .andExpect(jsonPath("$[0].curricula[*].id")
            .value(containsInAnyOrder((int) CURRICULUM_ID1, (int) CURRICULUM_ID2)))
        .andExpect(jsonPath("$[0].curricula[*].name")
            .value(containsInAnyOrder("curriculum 1", "curriculum 2")));

    verify(programmeMembershipServiceMock).findAllProgrammeMembershipsForTrainee(TRAINEE_ID_LONG);
  }

  @Test
  public void getAllProgrammeMembershipsForTraineeShouldIncludeMembershipsWithoutCurricula()
      throws Exception {
    ProgrammeMembershipCurriculaDTO pmc = new ProgrammeMembershipCurriculaDTO();
    pmc.setUuid(PROGRAMME_UUID2);
    pmc.setProgrammeId(1L);
    pmc.setCurriculumMemberships(Lists.newArrayList());

    when(programmeMembershipServiceMock.findAllProgrammeMembershipsForTrainee(TRAINEE_ID_LONG))
        .thenReturn(Lists.newArrayList(pmc));

    mockMvc.perform(get("/api/trainee/{traineeId}/programme-memberships/all", TRAINEE_ID)
            .contentType(MediaType.APPLICATION_JSON))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$", hasSize(1)))
        .andExpect(jsonPath("$[0].uuid").value(PROGRAMME_UUID2.toString()))
        .andExpect(jsonPath("$[0].curriculumMemberships", hasSize(0)))
        .andExpect(jsonPath("$[0].curricula", hasSize(0)));
  }

  @Test
  public void getAllProgrammeMembershipsForTraineeShouldReturnMultipleMemberships()
      throws Exception {
    ProgrammeMembershipCurriculaDTO pmc1 = new ProgrammeMembershipCurriculaDTO();
    pmc1.setUuid(PROGRAMME_UUID1);
    ProgrammeMembershipCurriculaDTO pmc2 = new ProgrammeMembershipCurriculaDTO();
    pmc2.setUuid(PROGRAMME_UUID2);

    when(programmeMembershipServiceMock.findAllProgrammeMembershipsForTrainee(TRAINEE_ID_LONG))
        .thenReturn(Lists.newArrayList(pmc1, pmc2));

    mockMvc.perform(get("/api/trainee/{traineeId}/programme-memberships/all", TRAINEE_ID))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$", hasSize(2)))
        .andExpect(jsonPath("$[*].uuid")
            .value(containsInAnyOrder(PROGRAMME_UUID1.toString(), PROGRAMME_UUID2.toString())));
  }

  @Test
  public void getAllProgrammeMembershipsForTraineeShouldReturnEmptyListWhenNoneFound()
      throws Exception {
    when(programmeMembershipServiceMock.findAllProgrammeMembershipsForTrainee(TRAINEE_ID_LONG))
        .thenReturn(Collections.emptyList());

    mockMvc.perform(get("/api/trainee/{traineeId}/programme-memberships/all", TRAINEE_ID))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$", hasSize(0)));

    verify(programmeMembershipServiceMock).findAllProgrammeMembershipsForTrainee(TRAINEE_ID_LONG);
  }

  @Test
  public void getAllProgrammeMembershipsForTraineeShouldReturnBadRequestForInvalidTraineeId()
      throws Exception {
    mockMvc.perform(get("/api/trainee/{traineeId}/programme-memberships/all", "not-a-number"))
        .andExpect(status().isBadRequest());

    verify(programmeMembershipServiceMock, never()).findAllProgrammeMembershipsForTrainee(any());
  }

  @Test
  public void getAllProgrammeMembershipsForTraineeShouldNotCallOtherTraineeLookups()
      throws Exception {
    when(programmeMembershipServiceMock.findAllProgrammeMembershipsForTrainee(TRAINEE_ID_LONG))
        .thenReturn(Collections.emptyList());

    mockMvc.perform(get("/api/trainee/{traineeId}/programme-memberships/all", TRAINEE_ID))
        .andExpect(status().isOk());

    verify(programmeMembershipServiceMock, never()).findProgrammeMembershipsForTrainee(any());
    verify(programmeMembershipServiceMock, never())
        .findProgrammeMembershipsForTraineeRolledUp(any());
  }

  @Test
  public void getRolledUpProgrammeMembershipForTraineeShouldSearchForProgrammeMembershipsForTraineeAndRollThemUp()
      throws Exception {
    LocalDate pmc1StartDate = LocalDate.of(1999, 1, 2);
    LocalDate pmc1EndDate = LocalDate.of(2000, 1, 2);
    LocalDate pmc2StartDate = LocalDate.of(2001, 1, 2);
    LocalDate pmc2EndDate = LocalDate.of(2002, 1, 2);

    ProgrammeMembershipCurriculaDTO pmc1 = new ProgrammeMembershipCurriculaDTO(), pmc2 = new ProgrammeMembershipCurriculaDTO();
    ;
    pmc1.setProgrammeStartDate(pmc1StartDate);
    pmc1.setProgrammeEndDate(pmc1EndDate);
    pmc1.setProgrammeId(1L);
    pmc1.setId(PROGRAMME_MEMBERSHIP_ID);

    pmc2.setProgrammeStartDate(pmc2StartDate);
    pmc2.setProgrammeEndDate(pmc2EndDate);
    pmc2.setProgrammeId(1L);
    pmc2.setId(PROGRAMME_MEMBERSHIP_ID_2);

    when(programmeMembershipServiceMock.findProgrammeMembershipsForTraineeRolledUp(TRAINEE_ID_LONG))
        .thenReturn(Lists.newArrayList(pmc1, pmc2));

    mockMvc.perform(get("/api/trainee/{traineeId}/programme-memberships/rolled-up", TRAINEE_ID)
        .contentType(MediaType.APPLICATION_JSON))
        .andExpect(jsonPath("$.*.programmeId").value(hasItem(1)))
        .andExpect(jsonPath("$.*.id").value(hasItem(999)))
        .andExpect(jsonPath("$.*.id").value(hasItem(976)))
        .andExpect(status().isOk());

    verify(programmeMembershipServiceMock)
        .findProgrammeMembershipsForTraineeRolledUp(TRAINEE_ID_LONG);
  }

  @Test
  public void getProgrammeMembershipForTraineeAndProgrammeReturnAListOfPMCForThatTraineeAndProgramme()
      throws Exception {

    ProgrammeMembershipCurriculaDTO pmcDto1 = new ProgrammeMembershipCurriculaDTO(), pmcDto2 = new ProgrammeMembershipCurriculaDTO();
    pmcDto1.setId(1L);
    pmcDto1.setProgrammeId(Long.parseLong(PROGRAMME_ID));
    pmcDto1.setLeavingReason(REASON_1);
    pmcDto1.setProgrammeName(PROGRAMME_NAME);
    pmcDto1.setProgrammeNumber(PROGRAMME_NUMBER);

    pmcDto2.setId(2L);
    pmcDto2.setProgrammeId(Long.parseLong(PROGRAMME_ID));
    pmcDto2.setLeavingReason(REASON_2);
    pmcDto2.setProgrammeName(PROGRAMME_NAME);
    pmcDto2.setProgrammeNumber(PROGRAMME_NUMBER);

    List<ProgrammeMembershipCurriculaDTO> pmcList = Lists.newArrayList(pmcDto1, pmcDto2);
    when(programmeMembershipServiceMock
        .findProgrammeMembershipsForTraineeAndProgramme(Long.parseLong(TRAINEE_ID),
            Long.parseLong(PROGRAMME_ID)))
        .thenReturn(pmcList);

    mockMvc.perform(
        get("/api/trainee/{traineeId}/programme/{programmeId}/programme-memberships", TRAINEE_ID,
            PROGRAMME_ID))
        .andExpect(jsonPath("$.*.id").value(hasItem(1)))
        .andExpect(jsonPath("$.*.id").value(hasItem(2)))
        .andExpect(jsonPath("$.*.programmeId").value(hasItem(Integer.parseInt(PROGRAMME_ID))))
        .andExpect(jsonPath("$.*.leavingReason").value(hasItem(REASON_1)))
        .andExpect(jsonPath("$.*.leavingReason").value(hasItem(REASON_2)))
        .andExpect(jsonPath("$.*.programmeName").value(hasItem(PROGRAMME_NAME)))
        .andExpect(jsonPath("$.*.programmeNumber").value(hasItem(PROGRAMME_NUMBER)))
        .andExpect(status().isOk());

    verify(programmeMembershipServiceMock)
        .findProgrammeMembershipsForTraineeAndProgramme(Long.parseLong(TRAINEE_ID),
            Long.parseLong(PROGRAMME_ID));
  }

  @Test
  public void removeProgrammeMembershipAndItsCurriculumShouldDeletePMWithAllItsCurricula()
      throws Exception {
    ProgrammeMembershipDTO programmeMembershipDTO = new ProgrammeMembershipDTO();
    CurriculumMembershipDTO cmDto1 = new CurriculumMembershipDTO(), cmDto2 = new CurriculumMembershipDTO();
    cmDto1.setId(CURRICULUM_ID1);
    cmDto2.setId(CURRICULUM_ID2);
    programmeMembershipDTO.setCurriculumMemberships(Lists.newArrayList(cmDto1, cmDto2));

    mockMvc.perform(post("/api/programme-memberships/delete/")
        .content(TestUtil.convertObjectToJsonBytes(programmeMembershipDTO))
        .contentType(MediaType.APPLICATION_JSON))
        .andExpect(status().isOk())
        .andExpect(header().string("X-tcsApp-alert", "tcsApp.programmeMembership.deleted"))
        .andExpect(header().string("X-tcsApp-params", CURRICULUM_ID1 + "," + CURRICULUM_ID2));

    verify(programmeMembershipServiceMock).delete(CURRICULUM_ID1);
    verify(programmeMembershipServiceMock).delete(CURRICULUM_ID2);
  }

  @Test
  public void shouldGetProgrammeMembershipByUuidWhenIdParamIsAUuid()
      throws Exception {
    mockMvc.perform(get("/api/programme-memberships/" + UUID.randomUUID()));

    verify(programmeMembershipServiceMock).findOne(any(UUID.class));
  }

  @Test
  public void shouldGetProgrammeMembershipByIdWhenIdParamIsNotAUuid()
      throws Exception {
    mockMvc.perform(get("/api/programme-memberships/" + 1L));

    verify(programmeMembershipServiceMock).findOne(any(Long.class));
  }

  @Test
  public void deleteProgrammeMembershipByUuidShouldDeleteAndReturnOk() throws Exception {
    mockMvc.perform(delete("/api/programme-memberships/uuid/{uuid}", PROGRAMME_UUID1))
        .andExpect(status().isOk());

    verify(programmeMembershipServiceMock).delete(PROGRAMME_UUID1);
    verify(programmeMembershipServiceMock, never()).delete(any(Long.class));
  }

  @Test
  public void deleteProgrammeMembershipByUuidShouldReturnNotFoundWhenMissing() throws Exception {
    doThrow(new ProgrammeMembershipNotFoundException(PROGRAMME_UUID1))
        .when(programmeMembershipServiceMock).delete(PROGRAMME_UUID1);

    mockMvc.perform(delete("/api/programme-memberships/uuid/{uuid}", PROGRAMME_UUID1))
        .andExpect(status().isNotFound());

    verify(programmeMembershipServiceMock).delete(PROGRAMME_UUID1);
  }

  @Test
  public void deleteProgrammeMembershipByUuidShouldReturnBadRequestWhenInvalidUuid()
      throws Exception {
    mockMvc.perform(delete("/api/programme-memberships/uuid/{uuid}", "not-a-uuid"))
        .andExpect(status().isBadRequest());

    verify(programmeMembershipServiceMock, never()).delete(any(UUID.class));
  }
}
