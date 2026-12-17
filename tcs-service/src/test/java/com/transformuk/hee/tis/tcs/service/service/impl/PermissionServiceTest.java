package com.transformuk.hee.tis.tcs.service.service.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.transformuk.hee.tis.security.model.Trust;
import com.transformuk.hee.tis.tcs.TestUtils;
import java.util.Collections;
import java.util.Optional;
import java.util.Set;
import org.assertj.core.util.Sets;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class PermissionServiceTest {

  private static final String TEST_USER = "test user";
  private static final String OTHER_PERMISSION = "random permission";
  private static final String TRUST_ID = "random permission";
  private static final String DESIGNATED_BODY_CODE_NW = "1-1RSSQ2H";

  @InjectMocks
  private PermissionService testObj;

  @Test
  void canViewSensitiveDataShouldReturnTrueWhenUserHasCorrectPermission() {
    TestUtils.mockUserProfileWithPermissions(TEST_USER,
        Sets.newLinkedHashSet(PermissionService.VIEW_SENSITIVE_DATA_ROLE));
    boolean result = testObj.canViewSensitiveData();

    assertTrue(result);
  }

  @Test
  void canViewSensitiveDataShouldReturnFalseWhenUserDoesNotHaveCorrectPermission() {
    TestUtils.mockUserProfileWithPermissions(TEST_USER, Sets.newLinkedHashSet(OTHER_PERMISSION));
    boolean result = testObj.canViewSensitiveData();

    assertFalse(result);
  }

  @Test
  void canEditSensitiveDataShouldReturnTrueWhenUserHasCorrectPermission() {
    TestUtils.mockUserProfileWithPermissions(TEST_USER,
        Sets.newLinkedHashSet(PermissionService.EDIT_SENSITIVE_DATA_ROLE));
    boolean result = testObj.canEditSensitiveData();

    assertTrue(result);
  }

  @Test
  void canEditSensitiveDataShouldReturnFalseWhenUserDoesNotHaveCorrectPermission() {
    TestUtils.mockUserProfileWithPermissions(TEST_USER, Sets.newLinkedHashSet(OTHER_PERMISSION));
    boolean result = testObj.canEditSensitiveData();

    assertFalse(result);
  }

  @Test
  void isUserTrustAdminWillReturnTrueWhenTheyHaveAnAssociatedTrust() {
    Trust trust = new Trust(1L, "ABC", "ST TRUST");
    TestUtils.mockUserProfileWithAssociatedTrusts(TEST_USER, Sets.newLinkedHashSet(trust));
    boolean result = testObj.isUserTrustAdmin();

    assertTrue(result);

  }

  @Test
  void isUserTrustAdminWillReturnFalseWhenTheyHaveNoAssociatedTrust() {

    TestUtils.mockUserProfileWithAssociatedTrusts(TEST_USER, Sets.newLinkedHashSet());
    boolean result1 = testObj.isUserTrustAdmin();

    assertFalse(result1);

    TestUtils.mockUserProfileWithAssociatedTrusts(TEST_USER, null);
    boolean result2 = testObj.isUserTrustAdmin();

    assertFalse(result2);
  }

  @Test
  void canApprovePlacementWillReturnTrueWhenUserHasCorrectPermission() {
    TestUtils.mockUserProfileWithPermissions(TEST_USER,
        Sets.newLinkedHashSet(PermissionService.APPROVE_PLACEMENT_PERM));
    boolean result = testObj.canApprovePlacement();

    assertTrue(result);
  }

  @Test
  void canApprovePlacementWillReturnFalseWhenUserDoesNotHaveCorrectPermission() {
    TestUtils.mockUserProfileWithPermissions(TEST_USER, Sets.newLinkedHashSet(OTHER_PERMISSION));
    boolean result = testObj.canApprovePlacement();

    assertFalse(result);
  }

  @Test
  void shouldGetUserProfileDesignatedBodies() {
    TestUtils.mockUserprofile("jamesh", "1-1RUZV6H");
    Set<String> expectedBodies = Collections.singleton("1-1RUZV6H");

    Set<String> result = testObj.getUserProfileDesignatedBodies();
    assertEquals(expectedBodies, result);
  }

  @Test
  void isUserLeadEmployerShouldReturnTrueWhenUserHasLeadEmployerRole() {
    TestUtils.mockUserProfileWithRolesAndAssociations(TEST_USER,
        Sets.newLinkedHashSet(PermissionService.LEAD_EMPLOYER_ROLE, "Other Role"),
        Collections.emptySet(), Collections.emptySet());
    boolean result = testObj.isUserLeadEmployer();

    assertTrue(result);
  }

  @Test
  void isUserLeadEmployerShouldReturnFalseWhenUserDoesNotHaveLeadEmployerRole() {
    TestUtils.mockUserProfileWithRolesAndAssociations(TEST_USER,
        Sets.newLinkedHashSet("Other Role"), Collections.emptySet(), Collections.emptySet());
    boolean result = testObj.isUserLeadEmployer();

    assertFalse(result);
  }

  @Test
  void isUserLeadEmployerShouldReturnFalseWhenUserHasNoRoles() {
    TestUtils.mockUserProfileWithRolesAndAssociations(TEST_USER,
        Collections.emptySet(), Collections.emptySet(), Collections.emptySet());
    boolean result = testObj.isUserLeadEmployer();

    assertFalse(result);
  }

  @Test
  void getLeadEmployerOwnersShouldReturnEmptyWhenUserIsNotLeadEmployer() {
    TestUtils.mockUserProfileWithRolesAndDesignatedBodies(TEST_USER,
        Sets.newLinkedHashSet("Other Role"),
        Sets.newLinkedHashSet(DESIGNATED_BODY_CODE_NW));

    assertFalse(testObj.getLeadEmployerOwners().isPresent());
  }

  @ParameterizedTest(name = "designated bodies: {0}")
  @NullAndEmptySource
  void getLeadEmployerOwnersShouldReturnEmptyWhenNoDesignatedBodies(
      Set<String> designatedBodies) {
    TestUtils.mockUserProfileWithRolesAndDesignatedBodies(TEST_USER,
        Sets.newLinkedHashSet(PermissionService.LEAD_EMPLOYER_ROLE), designatedBodies);

    assertFalse(testObj.getLeadEmployerOwners().isPresent());
  }

  @Test
  void getLeadEmployerOwnersShouldMapDesignatedBodiesToOwners() {
    TestUtils.mockUserProfileWithRolesAndDesignatedBodies(TEST_USER,
        Sets.newLinkedHashSet(PermissionService.LEAD_EMPLOYER_ROLE),
        Sets.newLinkedHashSet(DESIGNATED_BODY_CODE_NW));

    Optional<Set<String>> result = testObj.getLeadEmployerOwners();

    assertTrue(result.isPresent());
    assertEquals(Sets.newLinkedHashSet("North West"), result.get());
  }

  @Test
  void getLeadEmployerOwnersShouldReturnEmptySetWhenDesignatedBodiesMapToNoOwner() {
    TestUtils.mockUserProfileWithRolesAndDesignatedBodies(TEST_USER,
        Sets.newLinkedHashSet(PermissionService.LEAD_EMPLOYER_ROLE),
        Sets.newLinkedHashSet("UNKNOWN"));

    Optional<Set<String>> result = testObj.getLeadEmployerOwners();

    assertTrue(result.isPresent());
    assertTrue(result.get().isEmpty());
  }
}
