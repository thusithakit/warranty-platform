package com.thusithakit.warrantyservice.client;

import com.thusithakit.contracts.user.v1.GetUserPreferencesRequest;
import com.thusithakit.contracts.user.v1.GetUserPreferencesResponse;
import com.thusithakit.contracts.user.v1.UserPreferencesServiceGrpc;
import io.grpc.StatusRuntimeException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class UserPreferencesClient {

  private static final Logger log =
      LoggerFactory.getLogger(UserPreferencesClient.class);

  private static final List<Integer> DEFAULT_REMINDER_DAYS =
      List.of(30, 7, 1);

  private final UserPreferencesServiceGrpc.UserPreferencesServiceBlockingStub
      preferencesStub;

  public UserPreferencesClient(
      UserPreferencesServiceGrpc.UserPreferencesServiceBlockingStub preferencesStub
  ) {
    this.preferencesStub = preferencesStub;
  }

  public UserPreferences getPreferences(String keycloakUserId) {

    if (keycloakUserId == null || keycloakUserId.isBlank()) {
      throw new IllegalArgumentException("Keycloak user ID is required");
    }

    GetUserPreferencesRequest request =
        GetUserPreferencesRequest.newBuilder()
            .setKeycloakUserId(keycloakUserId)
            .build();

    try {
      GetUserPreferencesResponse response =
          preferencesStub.getUserPreferences(request);

      if (!response.getFound()) {
        log.info(
            "No preferences found for user {}. Using defaults.",
            keycloakUserId
        );

        return UserPreferences.defaults();
      }

      List<Integer> reminderDays =
          response.getWarrantyReminderDaysList();

      return new UserPreferences(
          reminderDays.isEmpty()
              ? DEFAULT_REMINDER_DAYS
              : reminderDays,
          response.getInAppNotificationsEnabled(),
          response.getEmailNotificationsEnabled(),
          response.getPushNotificationsEnabled(),
          response.getTimezone().isBlank()
              ? "Asia/Colombo"
              : response.getTimezone()
      );

    } catch (StatusRuntimeException exception) {
      log.error(
          "Failed to retrieve preferences for user {}: {}",
          keycloakUserId,
          exception.getStatus()
      );

      // Do not silently use defaults when the User Service is unavailable.
      throw new IllegalStateException(
          "Unable to retrieve user preferences",
          exception
      );
    }
  }

  public record UserPreferences(
      List<Integer> reminderDays,
      boolean inAppNotificationsEnabled,
      boolean emailNotificationsEnabled,
      boolean pushNotificationsEnabled,
      String timezone
  ) {
    public static UserPreferences defaults() {
      return new UserPreferences(
          DEFAULT_REMINDER_DAYS,
          true,
          true,
          true,
          "Asia/Colombo"
      );
    }
  }
}