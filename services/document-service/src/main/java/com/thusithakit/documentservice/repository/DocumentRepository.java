package com.thusithakit.documentservice.repository;

import com.thusithakit.documentservice.entity.Document;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface DocumentRepository extends JpaRepository<Document, UUID> {

  List<Document> findAllByOwnerUserIdOrderByCreatedAtDesc(String ownerUserId);

  Optional<Document> findByIdAndOwnerUserId(UUID id, String ownerUserId);

  boolean existsByCloudinaryPublicId(String cloudinaryPublicId);
}
