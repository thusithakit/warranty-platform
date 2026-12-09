package com.thusithakit.warrantyservice.controller;

import com.thusithakit.warrantyservice.client.UserPreferencesClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/internal/test")
public class UserPreferencesTestController {

  private final UserPreferencesClient preferencesClient;

  public UserPreferencesTestController(
      UserPreferencesClient preferencesClient
  ) {
    this.preferencesClient = preferencesClient;
  }

  @GetMapping("/user-preferences/{userId}")
  public ResponseEntity<?> getPreferences(
      @PathVariable String userId
  ) {
    UserPreferencesClient.UserPreferences preferences =
        preferencesClient.getPreferences(userId);

    return ResponseEntity.ok(Map.of(
        "reminderDays", preferences.reminderDays(),
        "inAppNotificationsEnabled",
        preferences.inAppNotificationsEnabled(),
        "emailNotificationsEnabled",
        preferences.emailNotificationsEnabled(),
        "pushNotificationsEnabled",
        preferences.pushNotificationsEnabled(),
        "timezone", preferences.timezone()
    ));
  }
}