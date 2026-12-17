package com.transformuk.hee.tis.tcs;


import static org.mockito.internal.util.collections.Sets.newSet;

import com.transformuk.hee.tis.security.model.AuthenticatedUser;
import com.transformuk.hee.tis.security.model.Trust;
import com.transformuk.hee.tis.security.model.UserProfile;
import com.transformuk.hee.tis.security.model.Programme;
import java.util.Set;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

public class TestUtils {

  public static void mockUserprofile(String userName, String... designatedBodyCodes) {
    UserProfile userProfile = new UserProfile();
    userProfile.setUserName(userName);
    userProfile.setDesignatedBodyCodes(newSet(designatedBodyCodes));
    AuthenticatedUser authenticatedUser = new AuthenticatedUser(userName, "dummyToekn", userProfile,
        null);
    UsernamePasswordAuthenticationToken authenticationToken = new
        UsernamePasswordAuthenticationToken(authenticatedUser, null);

    SecurityContextHolder.getContext().setAuthentication(authenticationToken);
  }

  public static void mockUserProfileWithPermissions(String userName, Set<String> permissions) {
    UserProfile userProfile = new UserProfile();
    userProfile.setUserName(userName);
    userProfile.setPermissions(permissions);
    AuthenticatedUser authenticatedUser = new AuthenticatedUser(userName, "dummyToken", userProfile,
        null);
    UsernamePasswordAuthenticationToken authenticationToken = new
        UsernamePasswordAuthenticationToken(authenticatedUser, null);

    SecurityContextHolder.getContext().setAuthentication(authenticationToken);
  }

  public static void mockUserProfileWithAssociatedTrusts(String userName, Set<Trust> trusts) {
    UserProfile userProfile = new UserProfile();
    userProfile.setUserName(userName);
    userProfile.setAssignedTrusts(trusts);
    AuthenticatedUser authenticatedUser = new AuthenticatedUser(userName, "dummyToken", userProfile,
        null);
    UsernamePasswordAuthenticationToken authenticationToken = new
        UsernamePasswordAuthenticationToken(authenticatedUser, null);

    SecurityContextHolder.getContext().setAuthentication(authenticationToken);
  }

  public static void mockUserProfileWithRolesAndAssociations(
      String userName, Set<String> roles, Set<Trust> trusts, Set<Programme> programmes) {

    UserProfile userProfile = new UserProfile();
    userProfile.setUserName(userName);
    userProfile.setRoles(roles);
    userProfile.setAssignedTrusts(trusts);
    userProfile.setAssignedProgrammes(programmes);

    AuthenticatedUser authenticatedUser =
        new AuthenticatedUser(userName, "dummyToken", userProfile, null);

    UsernamePasswordAuthenticationToken authenticationToken =
        new UsernamePasswordAuthenticationToken(authenticatedUser, null);

    SecurityContextHolder.getContext().setAuthentication(authenticationToken);
  }

  public static void mockUserProfileWithRolesAndDesignatedBodies(
      String userName, Set<String> roles, Set<String> designatedBodyCodes) {

    UserProfile userProfile = new UserProfile();
    userProfile.setUserName(userName);
    userProfile.setRoles(roles);
    userProfile.setDesignatedBodyCodes(designatedBodyCodes);

    AuthenticatedUser authenticatedUser =
        new AuthenticatedUser(userName, "dummyToken", userProfile, null);

    UsernamePasswordAuthenticationToken authenticationToken =
        new UsernamePasswordAuthenticationToken(authenticatedUser, null);

    SecurityContextHolder.getContext().setAuthentication(authenticationToken);
  }
}
