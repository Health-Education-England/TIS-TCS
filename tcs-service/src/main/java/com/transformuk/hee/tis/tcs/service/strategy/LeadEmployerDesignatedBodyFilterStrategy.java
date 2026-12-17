package com.transformuk.hee.tis.tcs.service.strategy;

import com.transformuk.hee.tis.tcs.service.model.ColumnFilter;
import com.transformuk.hee.tis.tcs.service.service.impl.PermissionService;
import com.transformuk.hee.tis.tcs.service.service.mapper.DesignatedBodyMapper;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import org.apache.commons.collections4.CollectionUtils;
import org.elasticsearch.common.collect.Tuple;
import org.elasticsearch.index.query.BoolQueryBuilder;
import org.elasticsearch.index.query.QueryBuilders;
import org.springframework.stereotype.Component;

/**
 * Apply a filter if the current logged-in user is a Lead Employer with designated body codes.
 */
@Component
public class LeadEmployerDesignatedBodyFilterStrategy implements RoleBasedFilterStrategy {

  /**
   * Name of the applied filter group. Deliberately not "currentOwner", so that any currentOwner
   * column filter chosen by the user is still applied.
   */
  public static final String FILTER_NAME = "leadEmployerDesignatedBody";
  private static final String CURRENT_OWNER_FIELD = "currentOwner";

  private final PermissionService permissionService;

  public LeadEmployerDesignatedBodyFilterStrategy(PermissionService permissionService) {
    this.permissionService = permissionService;
  }

  @Override
  public Optional<Tuple<String, BoolQueryBuilder>> getFilter(List<ColumnFilter> columnFilters) {
    return getOwnerFilter(CURRENT_OWNER_FIELD)
        .map(filter -> new Tuple<>(FILTER_NAME, filter));
  }

  /**
   * Build the Lead Employer designated body filter against the given owner field, so it can be
   * reused by indices whose owner field has a different name (e.g. "owner" on posts).
   *
   * @param ownerField the ES field holding the owner name
   * @return the filter, or empty if the user is not a Lead Employer or has no designated bodies
   */
  public Optional<BoolQueryBuilder> getOwnerFilter(String ownerField) {
    if (!permissionService.isUserLeadEmployer()) {
      return Optional.empty();
    }

    Set<String> dbcs = permissionService.getUserProfileDesignatedBodies();
    if (CollectionUtils.isEmpty(dbcs)) {
      return Optional.empty();
    }

    Set<String> owners = DesignatedBodyMapper.map(dbcs);
    BoolQueryBuilder filter = new BoolQueryBuilder();

    if (owners.isEmpty()) {
      // DBCs present but none map to a known owner: do not leak other data
      filter.mustNot(QueryBuilders.matchAllQuery());
    } else {
      filter.must(QueryBuilders.termsQuery(ownerField, owners));
    }
    return Optional.of(filter);
  }
}
