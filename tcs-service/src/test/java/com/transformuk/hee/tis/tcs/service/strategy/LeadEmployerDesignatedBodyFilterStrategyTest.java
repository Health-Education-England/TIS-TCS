package com.transformuk.hee.tis.tcs.service.strategy;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

import com.transformuk.hee.tis.tcs.service.service.impl.PermissionService;
import java.util.Collections;
import java.util.Optional;
import java.util.Set;
import org.elasticsearch.common.collect.Tuple;
import org.elasticsearch.index.query.BoolQueryBuilder;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class LeadEmployerDesignatedBodyFilterStrategyTest {

  private static final String DESIGNATED_BODY_NW = "1-1RSSQ2H";
  @Mock
  private PermissionService permissionService;

  @InjectMocks
  private LeadEmployerDesignatedBodyFilterStrategy strategy;

  @Test
  void shouldNotFilterWhenUserIsNotLeadEmployer() {
    when(permissionService.isUserLeadEmployer()).thenReturn(false);
    assertFalse(strategy.getFilter(Collections.emptyList()).isPresent());
  }

  @ParameterizedTest(name = "designated bodies: {0}")
  @NullAndEmptySource
  void shouldNotFilterWhenLeadEmployerHasNoDesignatedBodies(Set<String> designatedBodies) {
    when(permissionService.isUserLeadEmployer()).thenReturn(true);
    when(permissionService.getUserProfileDesignatedBodies()).thenReturn(designatedBodies);

    assertFalse(strategy.getFilter(Collections.emptyList()).isPresent());
  }

  @Test
  void shouldFilterByOwnersMatchingDesignatedBodies() {
    when(permissionService.isUserLeadEmployer()).thenReturn(true);
    when(permissionService.getUserProfileDesignatedBodies()).thenReturn(Set.of(DESIGNATED_BODY_NW));

    Optional<Tuple<String, BoolQueryBuilder>> result =
        strategy.getFilter(Collections.emptyList());

    assertTrue(result.isPresent());
    assertEquals(LeadEmployerDesignatedBodyFilterStrategy.FILTER_NAME, result.get().v1());
    String query = result.get().v2().toString();
    assertTrue(query.contains("currentOwner"));
    assertTrue(query.contains("North West"));
  }

  @Test
  void shouldBuildOwnerFilterOnGivenField() {
    when(permissionService.isUserLeadEmployer()).thenReturn(true);
    when(permissionService.getUserProfileDesignatedBodies()).thenReturn(Set.of(DESIGNATED_BODY_NW));

    Optional<BoolQueryBuilder> result = strategy.getOwnerFilter("owner");

    assertTrue(result.isPresent());
    String query = result.get().toString();
    assertTrue(query.contains("\"owner\""));
    assertFalse(query.contains("currentOwner"));
    assertTrue(query.contains("North West"));
  }

  @Test
  void shouldBlockAllWhenDesignatedBodiesMapToNoOwner() {
    when(permissionService.isUserLeadEmployer()).thenReturn(true);
    when(permissionService.getUserProfileDesignatedBodies()).thenReturn(Set.of("UNKNOWN"));

    Optional<Tuple<String, BoolQueryBuilder>> result =
        strategy.getFilter(Collections.emptyList());

    assertTrue(result.isPresent());
    assertEquals(1, result.get().v2().mustNot().size());
    assertTrue(result.get().v2().toString().contains("match_all"));
  }
}

