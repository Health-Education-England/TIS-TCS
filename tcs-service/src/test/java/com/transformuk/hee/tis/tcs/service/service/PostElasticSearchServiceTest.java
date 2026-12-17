/*
 * The MIT License (MIT)
 *
 * Copyright 2026 Crown Copyright (NHS England)
 *
 * Permission is hereby granted, free of charge, to any person obtaining a copy of this software and
 * associated documentation files (the "Software"), to deal in the Software without restriction,
 * including without limitation the rights to use, copy, modify, merge, publish, distribute,
 * sublicense, and/or sell copies of the Software, and to permit persons to whom the Software is
 * furnished to do so, subject to the following conditions:
 *
 * The above copyright notice and this permission notice shall be included in all copies or
 * substantial portions of the Software.
 *
 * THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR IMPLIED, INCLUDING BUT
 * NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY, FITNESS FOR A PARTICULAR PURPOSE AND
 * NONINFRINGEMENT. IN NO EVENT SHALL THE AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM,
 * DAMAGES OR OTHER LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
 * OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE SOFTWARE.
 */

package com.transformuk.hee.tis.tcs.service.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyIterable;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import com.transformuk.hee.tis.tcs.api.dto.PostViewDTO;
import com.transformuk.hee.tis.tcs.api.enumeration.Status;
import com.transformuk.hee.tis.tcs.service.api.decorator.PostViewDecorator;
import com.transformuk.hee.tis.tcs.service.job.post.PostView;
import com.transformuk.hee.tis.tcs.service.model.ColumnFilter;
import com.transformuk.hee.tis.tcs.service.service.helper.SqlQuerySupplier;
import com.transformuk.hee.tis.tcs.service.service.impl.PermissionService;
import com.transformuk.hee.tis.tcs.service.service.mapper.PostViewMapper;
import com.transformuk.hee.tis.tcs.service.mapper.PostViewRowMapper;
import com.transformuk.hee.tis.tcs.service.strategy.LeadEmployerDesignatedBodyFilterStrategy;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;
import org.elasticsearch.index.query.BoolQueryBuilder;
import org.elasticsearch.index.query.QueryBuilders;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.elasticsearch.core.ElasticsearchOperations;
import org.springframework.data.elasticsearch.core.IndexOperations;
import org.springframework.data.elasticsearch.core.SearchHit;
import org.springframework.data.elasticsearch.core.SearchHits;
import org.springframework.data.elasticsearch.core.query.NativeSearchQuery;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;

@ExtendWith(MockitoExtension.class)
class PostElasticSearchServiceTest {

  private static final Long POST_ID = 111L;
  private static final Long PROGRAMME_ID = 222L;
  private static final Long SPECIAL_ID = 333L;
  private static final String QUERY_TEMPLATE =
      "SELECT * FROM post_view WHERECLAUSE ORDERBYCLAUSE LIMITCLAUSE";
  private static final UUID FUNDING_SUBTYPE_ID_1 = UUID.randomUUID();
  private static final UUID FUNDING_SUBTYPE_ID_2 = UUID.randomUUID();
  private static final String FIELD_FUNDING_SUBTYPE_IDS = "fundingSubtypeIds";

  @Mock
  private ElasticsearchOperations elasticsearchOperations;
  @Mock
  private PostViewDecorator postViewDecorator;
  @Mock
  private PermissionService permissionService;
  @Mock
  private PostViewMapper postViewMapper;
  @Mock
  private SqlQuerySupplier sqlQuerySupplier;
  @Mock
  private NamedParameterJdbcTemplate namedParameterJdbcTemplate;
  @Mock
  private IndexOperations indexOperations;
  @Mock
  private LeadEmployerDesignatedBodyFilterStrategy leadEmployerFilterStrategy;

  @InjectMocks
  private PostElasticSearchService postElasticSearchService;
  private PostView postView;
  private PostViewDTO postViewDto;

  @Captor
  private ArgumentCaptor<MapSqlParameterSource> paramSourceCaptor;

  @BeforeEach
  void setUp() {
    postView = new PostView();
    postView.setId(1000L);
    postView.setNationalPostNumber("EOE/123/ABC/001");
    postView.setStatus(Status.CURRENT);
    postView.setOwner("East of England");
    postView.setProgrammeNames(Lists.newArrayList("General Surgery"));
    postView.setCurrentTraineeSurnames("Smith");
    postView.setCurrentTraineeForenames("John");
    postView.setPrimarySpecialtyId(100L);
    postView.setPrimarySpecialtyCode("GPE");
    postView.setPrimarySpecialtyName("General Surgery");
    postView.setPrimarySiteId(200L);
    postView.setApprovedGradeId(300L);
    postView.setFundingSubtypeIds(
        Lists.newArrayList(FUNDING_SUBTYPE_ID_1.toString(), FUNDING_SUBTYPE_ID_2.toString()));

    postViewDto = new PostViewDTO();
    postViewDto.setId(1000L);
    postViewDto.setNationalPostNumber("EOE/123/ABC/001");
    postViewDto.setStatus(Status.CURRENT);
    postViewDto.setOwner("East of England");
    postViewDto.setProgrammeNames("General Surgery");
    postViewDto.setCurrentTraineeSurname("Smith");
    postViewDto.setCurrentTraineeForenames("John");
    postViewDto.setPrimarySpecialtyId(100L);
    postViewDto.setPrimarySpecialtyCode("GPE");
    postViewDto.setPrimarySpecialtyName("General Surgery");
    postViewDto.setPrimarySiteId(200L);
    postViewDto.setApprovedGradeId(300L);
    postViewDto.setFundingSubtypeIds(
        Lists.newArrayList(FUNDING_SUBTYPE_ID_1, FUNDING_SUBTYPE_ID_2));

    lenient().when(postViewMapper.toDtos(anyList())).thenReturn(List.of(postViewDto));

    lenient().when(permissionService.isUserTrustAdmin()).thenReturn(false);
    lenient().when(permissionService.isProgrammeObserver()).thenReturn(false);
  }

  @Test
  void shouldElasticsearchReturnCorrectPostViewDtosUsingColumnFilters() {
    List<ColumnFilter> filters = Lists.newArrayList(
        columnFilter("status", Status.CURRENT),
        columnFilter("owner", "East of England", "Wessex")
    );

    Pageable pageable = PageRequest.of(
        0,
        100,
        Sort.by(Sort.Order.asc("nationalPostNumber"), Sort.Order.asc("id"))
    );
    SearchHits<PostView> mockedSearchHits = searchHits(postView);

    when(postViewMapper.toDtos(anyList())).thenReturn(List.of(postViewDto));

    when(elasticsearchOperations.search(any(NativeSearchQuery.class), eq(PostView.class)))
        .thenReturn(mockedSearchHits);

    Page<PostViewDTO> result = postElasticSearchService.searchForPage(null, filters, pageable);

    assertThat(result.getContent()).hasSize(1);

    PostViewDTO dto = result.getContent().get(0);
    assertThat(dto.getId()).isEqualTo(1000L);
    assertThat(dto.getNationalPostNumber()).isEqualTo("EOE/123/ABC/001");
    assertThat(dto.getStatus()).isEqualTo(Status.CURRENT);
    assertThat(dto.getOwner()).isEqualTo("East of England");
    assertThat(dto.getProgrammeNames()).isEqualTo("General Surgery");
    assertThat(dto.getCurrentTraineeSurname()).isEqualTo("Smith");
    assertThat(dto.getCurrentTraineeForenames()).isEqualTo("John");
    assertThat(dto.getFundingSubtypeIds()).containsExactlyInAnyOrder(FUNDING_SUBTYPE_ID_1,
        FUNDING_SUBTYPE_ID_2);

    verify(postViewDecorator).decorate(result.getContent());
  }

  @Test
  void shouldUseNationalPostNumberDirectlyForSorting() {
    Pageable pageable = PageRequest.of(
        0,
        100,
        Sort.by(Sort.Order.asc("nationalPostNumber"), Sort.Order.desc("id"))
    );

    SearchHits<PostView> mockedSearchHits = searchHits(postView);

    when(elasticsearchOperations.search(any(NativeSearchQuery.class), eq(PostView.class)))
        .thenReturn(mockedSearchHits);

    postElasticSearchService.searchForPage(null, Collections.emptyList(), pageable);

    ArgumentCaptor<NativeSearchQuery> queryCaptor =
        ArgumentCaptor.forClass(NativeSearchQuery.class);

    verify(elasticsearchOperations).search(queryCaptor.capture(), eq(PostView.class));

    Pageable actualPageable = queryCaptor.getValue().getPageable();

    assertThat(actualPageable.getPageNumber()).isZero();
    assertThat(actualPageable.getPageSize()).isEqualTo(100);

    List<Sort.Order> orders = Lists.newArrayList(actualPageable.getSort().iterator());

    assertThat(orders).hasSize(2);
    assertThat(orders.get(0).getProperty()).isEqualTo("nationalPostNumber");
    assertThat(orders.get(0).isAscending()).isTrue();

    assertThat(orders.get(1).getProperty()).isEqualTo("id");
    assertThat(orders.get(1).isDescending()).isTrue();
  }

  @Test
  void shouldBuildTextSearchQueryForStringSearchTerm() {
    Pageable pageable = PageRequest.of(0, 20, Sort.by("id"));

    SearchHits<PostView> mockedSearchHits = searchHits(postView);

    when(elasticsearchOperations.search(any(NativeSearchQuery.class), eq(PostView.class)))
        .thenReturn(mockedSearchHits);

    postElasticSearchService.searchForPage("Smith", Collections.emptyList(), pageable);

    ArgumentCaptor<NativeSearchQuery> queryCaptor =
        ArgumentCaptor.forClass(NativeSearchQuery.class);

    verify(elasticsearchOperations).search(queryCaptor.capture(), eq(PostView.class));

    String queryAsString = queryCaptor.getValue().getQuery().toString();

    assertThat(queryAsString).contains(
        "nationalPostNumber",
        "programmeNames",
        "currentTraineeForenames",
        "Smith"
    );
  }

  @Test
  void shouldBuildNumericTextSearchQueryWithIdFields() {
    Pageable pageable = PageRequest.of(0, 20, Sort.by("id"));

    SearchHits<PostView> mockedSearchHits = searchHits(postView);

    when(elasticsearchOperations.search(any(NativeSearchQuery.class), eq(PostView.class)))
        .thenReturn(mockedSearchHits);

    postElasticSearchService.searchForPage("100", Collections.emptyList(), pageable);

    ArgumentCaptor<NativeSearchQuery> queryCaptor =
        ArgumentCaptor.forClass(NativeSearchQuery.class);

    verify(elasticsearchOperations).search(queryCaptor.capture(), eq(PostView.class));

    String queryAsString = queryCaptor.getValue().getQuery().toString();

    assertThat(queryAsString).contains(
        "id",
        "primarySiteId",
        "approvedGradeId",
        "primarySpecialtyId"
    );
  }

  @Test
  void shouldBuildTermQueryForFundingSubtypeIdsColumnFilter() {
    List<ColumnFilter> filters = Collections.singletonList(
        columnFilter(FIELD_FUNDING_SUBTYPE_IDS, FUNDING_SUBTYPE_ID_1, FUNDING_SUBTYPE_ID_2)
    );

    Pageable pageable = PageRequest.of(0, 20, Sort.by("id"));

    SearchHits<PostView> mockedSearchHits = searchHits(postView);

    when(elasticsearchOperations.search(any(NativeSearchQuery.class), eq(PostView.class)))
        .thenReturn(mockedSearchHits);

    postElasticSearchService.searchForPage(null, filters, pageable);

    ArgumentCaptor<NativeSearchQuery> queryCaptor =
        ArgumentCaptor.forClass(NativeSearchQuery.class);

    verify(elasticsearchOperations).search(queryCaptor.capture(), eq(PostView.class));

    String queryAsString = queryCaptor.getValue().getQuery().toString();

    assertThat(queryAsString).contains(FIELD_FUNDING_SUBTYPE_IDS, FUNDING_SUBTYPE_ID_1.toString(),
        FUNDING_SUBTYPE_ID_2.toString());
  }

  @Test
  void shouldThrowExceptionForUnsupportedColumnFilter() {
    List<ColumnFilter> filters = Collections.singletonList(
        columnFilter("unsupportedFilter", "test")
    );

    Pageable pageable = PageRequest.of(0, 20, Sort.by("id"));

    assertThatThrownBy(() ->
        postElasticSearchService.searchForPage(null, filters, pageable)
    )
        .isInstanceOf(IllegalStateException.class)
        .hasMessageContaining("unsupportedFilter")
        .hasMessageContaining("Failed to search posts in Elasticsearch.");
  }

  @Test
  void shouldSkipNullColumnFilterValues() {
    List<ColumnFilter> filters = Collections.singletonList(
        columnFilter("owner", null, "East of England")
    );

    Pageable pageable = PageRequest.of(0, 20, Sort.by("id"));

    SearchHits<PostView> mockedSearchHits = searchHits(postView);

    when(elasticsearchOperations.search(any(NativeSearchQuery.class), eq(PostView.class)))
        .thenReturn(mockedSearchHits);

    postElasticSearchService.searchForPage(null, filters, pageable);

    ArgumentCaptor<NativeSearchQuery> queryCaptor =
        ArgumentCaptor.forClass(NativeSearchQuery.class);

    verify(elasticsearchOperations).search(queryCaptor.capture(), eq(PostView.class));

    String queryAsString = queryCaptor.getValue().getQuery().toString();

    assertThat(queryAsString).contains("East of England");
  }

  @Test
  void shouldUseEnumNameForEnumColumnFilterValues() {
    List<ColumnFilter> filters = Collections.singletonList(
        columnFilter("status", Status.CURRENT)
    );

    Pageable pageable = PageRequest.of(0, 20, Sort.by("id"));

    SearchHits<PostView> mockedSearchHits = searchHits(postView);

    when(elasticsearchOperations.search(any(NativeSearchQuery.class), eq(PostView.class)))
        .thenReturn(mockedSearchHits);

    postElasticSearchService.searchForPage(null, filters, pageable);

    ArgumentCaptor<NativeSearchQuery> queryCaptor =
        ArgumentCaptor.forClass(NativeSearchQuery.class);

    verify(elasticsearchOperations).search(queryCaptor.capture(), eq(PostView.class));

    String queryAsString = queryCaptor.getValue().getQuery().toString();

    assertThat(queryAsString).contains("status", "CURRENT");
  }

  @Test
  void shouldApplyTrustPermissionFilterWhenUserIsTrustAdmin() {
    Pageable pageable = PageRequest.of(0, 20, Sort.by("id"));

    when(permissionService.isUserTrustAdmin()).thenReturn(true);
    when(permissionService.getUsersTrustIds()).thenReturn(Sets.newHashSet(10L, 20L));
    when(permissionService.isProgrammeObserver()).thenReturn(false);

    SearchHits<PostView> mockedSearchHits = searchHits(postView);

    when(elasticsearchOperations.search(any(NativeSearchQuery.class), eq(PostView.class)))
        .thenReturn(mockedSearchHits);

    postElasticSearchService.searchForPage(null, Collections.emptyList(), pageable);

    ArgumentCaptor<NativeSearchQuery> queryCaptor =
        ArgumentCaptor.forClass(NativeSearchQuery.class);

    verify(elasticsearchOperations).search(queryCaptor.capture(), eq(PostView.class));

    String queryAsString = queryCaptor.getValue().getQuery().toString();

    assertThat(queryAsString).contains("trustIds", "10", "20");
  }

  @Test
  void shouldApplyProgrammePermissionFilterWhenUserIsProgrammeObserver() {
    Pageable pageable = PageRequest.of(0, 20, Sort.by("id"));

    when(permissionService.isUserTrustAdmin()).thenReturn(false);
    when(permissionService.isProgrammeObserver()).thenReturn(true);
    when(permissionService.getUsersProgrammeIds()).thenReturn(Sets.newHashSet(100L, 200L));

    SearchHits<PostView> mockedSearchHits = searchHits(postView);

    when(elasticsearchOperations.search(any(NativeSearchQuery.class), eq(PostView.class)))
        .thenReturn(mockedSearchHits);

    postElasticSearchService.searchForPage(null, Collections.emptyList(), pageable);

    ArgumentCaptor<NativeSearchQuery> queryCaptor =
        ArgumentCaptor.forClass(NativeSearchQuery.class);

    verify(elasticsearchOperations).search(queryCaptor.capture(), eq(PostView.class));

    String queryAsString = queryCaptor.getValue().getQuery().toString();

    assertThat(queryAsString).contains("programmeIds", "100", "200");
  }

  @Test
  void shouldApplyLeadEmployerDesignatedBodyFilterOnOwnerField() {
    Pageable pageable = PageRequest.of(0, 20, Sort.by("id"));

    BoolQueryBuilder leadEmployerFilter = new BoolQueryBuilder()
        .must(QueryBuilders.termsQuery("owner", "East of England"));
    when(leadEmployerFilterStrategy.getOwnerFilter("owner"))
        .thenReturn(Optional.of(leadEmployerFilter));

    SearchHits<PostView> mockedSearchHits = searchHits(postView);

    when(elasticsearchOperations.search(any(NativeSearchQuery.class), eq(PostView.class)))
        .thenReturn(mockedSearchHits);

    postElasticSearchService.searchForPage(null, Collections.emptyList(), pageable);

    ArgumentCaptor<NativeSearchQuery> queryCaptor =
        ArgumentCaptor.forClass(NativeSearchQuery.class);

    verify(elasticsearchOperations).search(queryCaptor.capture(), eq(PostView.class));
    verify(leadEmployerFilterStrategy).getOwnerFilter("owner");

    String queryAsString = queryCaptor.getValue().getQuery().toString();

    assertThat(queryAsString).contains("owner", "East of England");
  }

  @Test
  void shouldNotApplyLeadEmployerFilterWhenStrategyReturnsEmpty() {
    Pageable pageable = PageRequest.of(0, 20, Sort.by("id"));

    when(leadEmployerFilterStrategy.getOwnerFilter("owner")).thenReturn(Optional.empty());

    SearchHits<PostView> mockedSearchHits = searchHits(postView);

    when(elasticsearchOperations.search(any(NativeSearchQuery.class), eq(PostView.class)))
        .thenReturn(mockedSearchHits);

    postElasticSearchService.searchForPage(null, Collections.emptyList(), pageable);

    ArgumentCaptor<NativeSearchQuery> queryCaptor =
        ArgumentCaptor.forClass(NativeSearchQuery.class);

    verify(elasticsearchOperations).search(queryCaptor.capture(), eq(PostView.class));

    String queryAsString = queryCaptor.getValue().getQuery().toString();

    assertThat(queryAsString).doesNotContain("owner");
  }

  @SuppressWarnings("unchecked")
  private SearchHits<PostView> searchHits(PostView... postViews) {
    SearchHits<PostView> searchHits = mock(SearchHits.class);

    List<SearchHit<PostView>> hits = Arrays.stream(postViews)
        .map(pView -> {
          SearchHit<PostView> searchHit = mock(SearchHit.class);
          when(searchHit.getContent()).thenReturn(pView);
          return searchHit;
        })
        .collect(Collectors.toList());

    when(searchHits.getSearchHits()).thenReturn(hits);
    when(searchHits.getTotalHits()).thenReturn((long) postViews.length);

    return searchHits;
  }

  private ColumnFilter columnFilter(String name, Object... values) {
    return new ColumnFilter(name, Arrays.asList(values));
  }

  @Test
  void updatePostDocumentShouldDeleteSaveAndRefreshWhenResultIsNotEmpty() {
    List<PostView> postViews = Lists.newArrayList(new PostView());

    mockBaseQuery(postViews);

    postElasticSearchService.updatePostDocument(POST_ID);

    verify(namedParameterJdbcTemplate).query(
        eq("SELECT * FROM post_view WHERE p.id=:id ORDER BY id DESC "),
        paramSourceCaptor.capture(),
        any(PostViewRowMapper.class));
    assertEquals(POST_ID, paramSourceCaptor.getValue().getValue("id"));

    verify(elasticsearchOperations).delete(POST_ID.toString(), PostView.class);
    verify(elasticsearchOperations).save(postViews);
    verify(indexOperations).refresh();

    inOrder(elasticsearchOperations, indexOperations)
        .verify(elasticsearchOperations).delete(POST_ID.toString(), PostView.class);
    inOrder(elasticsearchOperations, indexOperations)
        .verify(elasticsearchOperations).save(postViews);
    inOrder(elasticsearchOperations, indexOperations)
        .verify(indexOperations).refresh();
  }

  @Test
  void updatePostDocumentShouldDeleteAndRefreshWhenResultIsEmpty() {
    mockBaseQuery(Collections.emptyList());

    postElasticSearchService.updatePostDocument(POST_ID);

    verify(namedParameterJdbcTemplate).query(
        eq("SELECT * FROM post_view WHERE p.id=:id ORDER BY id DESC "),
        paramSourceCaptor.capture(),
        any(PostViewRowMapper.class));
    assertEquals(POST_ID, paramSourceCaptor.getValue().getValue("id"));

    verify(elasticsearchOperations).delete(POST_ID.toString(), PostView.class);
    verify(elasticsearchOperations, never()).save(anyIterable());
    verify(indexOperations).refresh();
  }

  @Test
  void updatePostDocumentsForSpecialtyShouldThrowWhenSpecialtyIdIsNull() {
    assertThrows(NullPointerException.class,
        () -> postElasticSearchService.updatePostDocumentsForSpecialty(null));
  }

  @Test
  void updatePostDocumentsForSpecialtyShouldSaveWhenResultIsNotEmpty() {
    List<PostView> postViews = Lists.newArrayList(new PostView());

    when(sqlQuerySupplier.getQuery(SqlQuerySupplier.POST_VIEW)).thenReturn(QUERY_TEMPLATE);
    when(namedParameterJdbcTemplate.query(any(String.class), any(MapSqlParameterSource.class),
        any(PostViewRowMapper.class))).thenReturn(postViews);

    postElasticSearchService.updatePostDocumentsForSpecialty(SPECIAL_ID);

    verify(namedParameterJdbcTemplate).query(
        eq("SELECT * FROM post_view WHERE sp.id=:id ORDER BY id DESC "),
        paramSourceCaptor.capture(),
        any(PostViewRowMapper.class));
    assertEquals(SPECIAL_ID, paramSourceCaptor.getValue().getValue("id"));

    verify(elasticsearchOperations).save(postViews);
    verify(elasticsearchOperations, never()).delete(any(String.class), eq(PostView.class));
    verify(elasticsearchOperations, never()).indexOps(PostView.class);
  }

  @Test
  void updatePostDocumentsForSpecialtyShouldSkipSaveWhenResultIsEmpty() {
    when(sqlQuerySupplier.getQuery(SqlQuerySupplier.POST_VIEW)).thenReturn(QUERY_TEMPLATE);
    when(namedParameterJdbcTemplate.query(any(String.class), any(MapSqlParameterSource.class),
        any(PostViewRowMapper.class))).thenReturn(Collections.emptyList());

    postElasticSearchService.updatePostDocumentsForSpecialty(SPECIAL_ID);

    verify(namedParameterJdbcTemplate).query(
        eq("SELECT * FROM post_view WHERE sp.id=:id ORDER BY id DESC "),
        paramSourceCaptor.capture(),
        any(PostViewRowMapper.class));
    assertEquals(SPECIAL_ID, paramSourceCaptor.getValue().getValue("id"));

    verify(elasticsearchOperations, never()).save(anyIterable());
    verify(elasticsearchOperations, never()).delete(any(String.class), eq(PostView.class));
  }

  @Test
  void updatePostDocumentsForProgrammeShouldThrowWhenProgrammeIdIsNull() {
    assertThrows(NullPointerException.class,
        () -> postElasticSearchService.updatePostDocumentsForProgramme(null));
  }

  @Test
  void updatePostDocumentsForProgrammeShouldSaveWhenResultIsNotEmpty() {
    List<PostView> postViews = Lists.newArrayList(new PostView());

    when(sqlQuerySupplier.getQuery(SqlQuerySupplier.POST_VIEW)).thenReturn(QUERY_TEMPLATE);
    when(namedParameterJdbcTemplate.query(any(String.class), any(MapSqlParameterSource.class),
        any(PostViewRowMapper.class))).thenReturn(postViews);

    postElasticSearchService.updatePostDocumentsForProgramme(PROGRAMME_ID);

    verify(namedParameterJdbcTemplate).query(
        eq("SELECT * FROM post_view WHERE EXISTS (SELECT 1 FROM `ProgrammePost` pp2 "
            + "WHERE pp2.`postId` = p.`id` AND pp2.`programmeId` = :id) ORDER BY id DESC "),
        paramSourceCaptor.capture(),
        any(PostViewRowMapper.class));
    assertEquals(PROGRAMME_ID, paramSourceCaptor.getValue().getValue("id"));

    verify(elasticsearchOperations).save(postViews);
    verify(elasticsearchOperations, never()).delete(any(String.class), eq(PostView.class));
    verify(elasticsearchOperations, never()).indexOps(PostView.class);
  }

  @Test
  void updatePostDocumentsForProgrammeShouldSkipSaveWhenResultIsEmpty() {
    when(sqlQuerySupplier.getQuery(SqlQuerySupplier.POST_VIEW)).thenReturn(QUERY_TEMPLATE);
    when(namedParameterJdbcTemplate.query(any(String.class), any(MapSqlParameterSource.class),
        any(PostViewRowMapper.class))).thenReturn(Collections.emptyList());

    postElasticSearchService.updatePostDocumentsForProgramme(PROGRAMME_ID);

    verify(namedParameterJdbcTemplate).query(
        eq("SELECT * FROM post_view WHERE EXISTS (SELECT 1 FROM `ProgrammePost` pp2 "
            + "WHERE pp2.`postId` = p.`id` AND pp2.`programmeId` = :id) ORDER BY id DESC "),
        paramSourceCaptor.capture(),
        any(PostViewRowMapper.class));
    assertEquals(PROGRAMME_ID, paramSourceCaptor.getValue().getValue("id"));

    verify(elasticsearchOperations, never()).save(anyIterable());
    verify(elasticsearchOperations, never()).delete(any(String.class), eq(PostView.class));
  }

  @Test
  void shouldContainCaseInsensitiveNationalPostNumberSearch() {
    SearchHits<PostView> mockedSearchHits = searchHits(postView);

    when(elasticsearchOperations.search(any(NativeSearchQuery.class), eq(PostView.class)))
        .thenReturn(mockedSearchHits);

    when(postViewMapper.toDtos(anyList())).thenReturn(List.of(postViewDto));

    ArgumentCaptor<NativeSearchQuery> queryCaptor =
        ArgumentCaptor.forClass(NativeSearchQuery.class);

    postElasticSearchService.searchForPage(
        "nwn",
        Collections.emptyList(),
        PageRequest.of(0, 20)
    );

    verify(elasticsearchOperations).search(queryCaptor.capture(), eq(PostView.class));

    String queryAsString = queryCaptor.getValue().getQuery().toString();

    assertThat(queryAsString)
        .contains("nationalPostNumber", "*nwn*", "*NWN*");
  }

  private void mockBaseQuery(List<PostView> queryResult) {
    when(sqlQuerySupplier.getQuery(SqlQuerySupplier.POST_VIEW)).thenReturn(QUERY_TEMPLATE);
    when(elasticsearchOperations.indexOps(PostView.class)).thenReturn(indexOperations);
    when(namedParameterJdbcTemplate.query(any(String.class), any(MapSqlParameterSource.class),
        any(PostViewRowMapper.class))).thenReturn(queryResult);
  }
}
