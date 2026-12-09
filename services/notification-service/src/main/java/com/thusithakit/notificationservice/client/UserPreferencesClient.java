package com.thusithakit.notificationservice.client;

import com.thusithakit.contracts.user.v1.GetUserPreferencesRequest;
import com.thusithakit.contracts.user.v1.GetUserPreferencesResponse;
import com.thusithakit.contracts.user.v1.UserPreferencesServiceGrpc;
import io.grpc.StatusRuntimeException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class UserPreferencesClient {

  private static final Logger log =
      LoggerFactory.getLogger(UserPreferencesClient.class);

  private final UserPreferencesServiceGrpc.UserPreferencesServiceBlockingStub
      preferencesStub;

  public UserPreferencesClient(
      UserPreferencesServiceGrpc.UserPreferencesServiceBlockingStub preferencesStub
  ) {
    this.preferencesStub = preferencesStub;
  }

  public NotificationPreferences getPreferences(String keycloakUserId) {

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
        return NotificationPreferences.defaults();
      }

      return new NotificationPreferences(
          response.getInAppNotificationsEnabled(),
          response.getEmailNotificationsEnabled(),
          response.getPushNotificationsEnabled()
      );

    } catch (StatusRuntimeException exception) {
      log.error(
          "Failed to retrieve notification preferences for user {}: {}",
          keycloakUserId,
          exception.getStatus()
      );

      throw new IllegalStateException(
          "Unable to retrieve notification preferences",
          exception
      );
    }
  }

  public record NotificationPreferences(
      boolean inAppEnabled,
      boolean emailEnabled,
      boolean pushEnabled
  ) {
    public static NotificationPreferences defaults() {
      return new NotificationPreferences(true, true, true);
    }
  }
}