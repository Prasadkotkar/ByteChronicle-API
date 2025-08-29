package com.modernblog.backend.repository;

import com.modernblog.backend.model.DeveloperKey;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface DeveloperKeyRepository extends JpaRepository<DeveloperKey, Long> {
    Optional<DeveloperKey> findFirstByOrderByUpdatedAtDesc();
}
