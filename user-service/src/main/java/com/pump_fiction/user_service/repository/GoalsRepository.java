package com.pump_fiction.user_service.repository;

import com.pump_fiction.user_service.model.Goals;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface GoalsRepository extends JpaRepository<Goals, UUID> {
    Optional<Goals> findByUserId(UUID userId);
    void deleteByUserId(UUID userId);
}
