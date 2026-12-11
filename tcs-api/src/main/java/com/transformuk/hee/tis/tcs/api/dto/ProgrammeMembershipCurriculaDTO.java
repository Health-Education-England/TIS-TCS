package com.transformuk.hee.tis.tcs.api.dto;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import lombok.Data;

/**
 * A DTO that extends the ProgrammeMembership entity and adds curricula data.
 */
@Data
public class ProgrammeMembershipCurriculaDTO extends ProgrammeMembershipDTO {

  /**
   * A single curriculum associated with the programme membership.
   *
   * @deprecated a programme membership can have multiple curricula, use {@link #curricula}.
   */
  @Deprecated(
      since = "6.34.0"
  )
  private CurriculumDTO curriculumDTO;

  /**
   * The distinct curricula associated with the programme membership's curriculum memberships.
   */
  private List<CurriculumDTO> curricula = new ArrayList<>();

  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    if (o == null || getClass() != o.getClass()) {
      return false;
    }
    if (!super.equals(o)) {
      return false;
    }
    ProgrammeMembershipCurriculaDTO that = (ProgrammeMembershipCurriculaDTO) o;
    return Objects.equals(curriculumDTO, that.curriculumDTO)
        && Objects.equals(curricula, that.curricula);
  }

  @Override
  public int hashCode() {
    return Objects.hash(super.hashCode(), curriculumDTO, curricula);
  }
}
