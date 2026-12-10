package com.thusithakit.documentservice.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(
    name = "documents",
    indexes = {
        @Index(name = "idx_documents_owner_user_id", columnList = "owner_user_id"),
        @Index(name = "idx_documents_purchase_id", columnList = "purchase_id"),
        @Index(name = "idx_documents_status", columnList = "document_status"),
        @Index(name = "idx_documents_created_at", columnList = "created_at")
    }
)
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Document {

  @Id
  private UUID id;

  @Column(name = "owner_user_id", nullable = false, length = 255)
  private String ownerUserId;

  @Column(name = "purchase_id")
  private UUID purchaseId;

  @Column(name = "original_filename", nullable = false)
  private String originalFilename;

  @Column(name = "resource_type", nullable = false, length = 30)
  private String resourceType;

  @Column(name = "mime_type", nullable = false, length = 100)
  private String mimeType;

  @Column(name = "file_size", nullable = false)
  private Long fileSize;

  @Column(name = "cloudinary_public_id", nullable = false, unique = true, length = 500)
  private String cloudinaryPublicId;

  @Column(name = "cloudinary_resource_type", nullable = false, length = 30)
  private String cloudinaryResourceType;

  @Column(name = "cloudinary_delivery_type", nullable = false, length = 30)
  private String cloudinaryDeliveryType;

  @Enumerated(EnumType.STRING)
  @Column(name = "document_status", nullable = false, length = 30)
  private DocumentStatus documentStatus;

  @Column(name = "created_at", nullable = false, updatable = false)
  private Instant createdAt;

  @Column(name = "updated_at", nullable = false)
  private Instant updatedAt;

  @PrePersist
  protected void onCreate() {
    Instant now = Instant.now();

    if (id == null) {
      id = UUID.randomUUID();
    }

    if (documentStatus == null) {
      documentStatus = DocumentStatus.UPLOADED;
    }

    createdAt = now;
    updatedAt = now;
  }

  @PreUpdate
  protected void onUpdate() {
    updatedAt = Instant.now();
  }
}
