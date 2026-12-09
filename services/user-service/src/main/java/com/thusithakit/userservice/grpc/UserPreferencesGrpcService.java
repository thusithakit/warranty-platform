
package com.thusithakit.userservice.grpc;

import com.thusithakit.userservice.entity.UserPreferences;
import com.thusithakit.userservice.repository.UserPreferencesRepository;
import com.thusithakit.contracts.user.v1.GetUserPreferencesRequest;
import com.thusithakit.contracts.user.v1.GetUserPreferencesResponse;
import com.thusithakit.contracts.user.v1.UserPreferencesServiceGrpc;

import io.grpc.Status;
import io.grpc.stub.StreamObserver;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class UserPreferencesGrpcService
    extends UserPreferencesServiceGrpc.UserPreferencesServiceImplBase {

  private static final Logger log =
      LoggerFactory.getLogger(UserPreferencesGrpcService.class);

  private final UserPreferencesRepository preferencesRepository;

  public UserPreferencesGrpcService(
      UserPreferencesRepository preferencesRepository
  ) {
    this.preferencesRepository = preferencesRepository;
  }

  @Override
  public void getUserPreferences(
      GetUserPreferencesRequest request,
      StreamObserver<GetUserPreferencesResponse> responseObserver
  ) {
    String userId = request.getKeycloakUserId();

    if (userId == null || userId.isBlank()) {
      responseObserver.onError(
          Status.INVALID_ARGUMENT
              .withDescription("Keycloak user ID is required")
              .asRuntimeException()
      );
      return;
    }

    try {
      UserPreferences preferences = preferencesRepository
          .findByKeycloakUserId(userId)
          .orElse(null);

      if (preferences == null) {
        GetUserPreferencesResponse response =
            GetUserPreferencesResponse.newBuilder()
                .setFound(false)
                .build();

        responseObserver.onNext(response);
        responseObserver.onCompleted();

        return;
      }

      GetUserPreferencesResponse.Builder response =
          GetUserPreferencesResponse.newBuilder()
              .setFound(true)
              .setInAppNotificationsEnabled(
                  preferences.isInAppNotificationsEnabled()
              )
              .setEmailNotificationsEnabled(
                  preferences.isEmailNotificationsEnabled()
              )
              .setPushNotificationsEnabled(
                  preferences.isPushNotificationsEnabled()
              )
              .setTimezone(preferences.getTimezone());

      Integer[] reminderDays =
          preferences.getWarrantyReminderDays();

      if (reminderDays != null) {
        for (Integer days : reminderDays) {
          if (days != null) {
            response.addWarrantyReminderDays(days);
          }
        }
      }

      responseObserver.onNext(response.build());
      responseObserver.onCompleted();

    } catch (Exception exception) {
      log.error(
          "Failed to retrieve preferences for user {}",
          userId,
          exception
      );

      responseObserver.onError(
          Status.INTERNAL
              .withDescription("Unable to retrieve user preferences")
              .withCause(exception)
              .asRuntimeException()
      );
    }
  }
}
