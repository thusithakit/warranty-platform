package com.thusithakit.warrantyservice.service;

import com.thusithakit.warrantyservice.entity.Warranty;
import com.thusithakit.warrantyservice.entity.WarrantyOutboxEvent;
import com.thusithakit.warrantyservice.entity.WarrantyReminderDispatch;
import com.thusithakit.warrantyservice.event.WarrantyExpiringSoonData;
import com.thusithakit.warrantyservice.event.WarrantyExpiringSoonEventEnvelope;
import com.thusithakit.warrantyservice.repository.WarrantyOutboxEventRepository;
import com.thusithakit.warrantyservice.repository.WarrantyReminderDispatchRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.ObjectMapper;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

@Service
public class WarrantyReminderPersistenceService {

  private final WarrantyReminderDispatchRepository dispatchRepository;
  private final WarrantyOutboxEventRepository outboxRepository;
  private final ObjectMapper objectMapper;

  public WarrantyReminderPersistenceService(
      WarrantyReminderDispatchRepository dispatchRepository,
      WarrantyOutboxEventRepository outboxRepository,
      ObjectMapper objectMapper
  ) {
    this.dispatchRepository = dispatchRepository;
    this.outboxRepository = outboxRepository;
    this.objectMapper = objectMapper;
  }

  @Transactional
  public boolean createReminderIfAbsent(
      Warranty warranty,
      Integer daysBefore,
      LocalDate scheduledFor
  ) {
    int inserted = dispatchRepository.insertIfAbsent(
        warranty.getId(),
        warranty.getUserId(),
        warranty.getPurchaseId(),
        daysBefore,
        scheduledFor
    );

    if (inserted == 0) {
      return false;
    }

    createOutboxEvent(warranty, daysBefore, scheduledFor);

    return true;
  }

  private void createOutboxEvent(
      Warranty warranty,
      Integer daysBefore,
      LocalDate scheduledFor
  ) {
    Instant occurredAt = Instant.now();

    WarrantyReminderDispatch dispatch = dispatchRepository
        .findByWarrantyAndDaysBefore(
            warranty.getId(),
            daysBefore
        )
        .orElseThrow(() ->
            new IllegalStateException(
                "Reminder dispatch was not found after insertion"
            )
        );

    WarrantyExpiringSoonData data = new WarrantyExpiringSoonData(
        dispatch.getId(),
        warranty.getId(),
        warranty.getPurchaseId(),
        warranty.getUserId(),
        warranty.getEndDate(),
        daysBefore,
        scheduledFor
    );

    WarrantyExpiringSoonEventEnvelope envelope =
        new WarrantyExpiringSoonEventEnvelope(
            UUID.randomUUID(),
            "WarrantyExpiringSoon",
            1,
            "WARRANTY",
            warranty.getId(),
            occurredAt,
            data
        );

    WarrantyOutboxEvent outboxEvent = new WarrantyOutboxEvent(
        warranty.getId(),
        "WarrantyExpiringSoon",
        objectMapper.valueToTree(envelope),
        occurredAt
    );

    outboxRepository.save(outboxEvent);
  }
}