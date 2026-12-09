package com.thusithakit.warrantyservice.service;

import com.thusithakit.warrantyservice.client.UserPreferencesClient;
import com.thusithakit.warrantyservice.client.UserPreferencesClient.UserPreferences;
import com.thusithakit.warrantyservice.entity.Warranty;
import com.thusithakit.warrantyservice.repository.WarrantyRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class WarrantyReminderService {

  private static final Logger log =
      LoggerFactory.getLogger(WarrantyReminderService.class);

  private final WarrantyRepository warrantyRepository;
  private final UserPreferencesClient userPreferencesClient;
  private final WarrantyReminderPersistenceService persistenceService;

  public WarrantyReminderService(
      WarrantyRepository warrantyRepository,
      UserPreferencesClient userPreferencesClient,
      WarrantyReminderPersistenceService persistenceService
  ) {
    this.warrantyRepository = warrantyRepository;
    this.userPreferencesClient = userPreferencesClient;
    this.persistenceService = persistenceService;
  }

  public int generateDueReminders() {

    LocalDate searchFrom = LocalDate.now(ZoneId.of("Asia/Colombo"));
    LocalDate searchUntil = searchFrom.plusDays(365);

    List<Warranty> warranties =
        warrantyRepository.findActiveWarrantiesEndingBetween(
            searchFrom,
            searchUntil
        );

    // Retrieve preferences once per user per scheduler execution.
    Map<String, UserPreferences> preferencesCache = new HashMap<>();

    int generatedCount = 0;

    for (Warranty warranty : warranties) {

      String userId = warranty.getUserId();

      UserPreferences preferences = preferencesCache.computeIfAbsent(
          userId,
          userPreferencesClient::getPreferences
      );

      LocalDate today = LocalDate.now(
          ZoneId.of(preferences.timezone())
      );

      for (Integer daysBefore : preferences.reminderDays()) {

        LocalDate scheduledFor =
            warranty.getEndDate().minusDays(daysBefore);

        if (scheduledFor.isAfter(today)) {
          continue;
        }

        boolean created = persistenceService.createReminderIfAbsent(
            warranty,
            daysBefore,
            scheduledFor
        );

        if (created) {
          generatedCount++;
        }
      }
    }

    log.info(
        "Generated {} warranty reminders for {} warranties",
        generatedCount,
        warranties.size()
    );

    return generatedCount;
  }
}