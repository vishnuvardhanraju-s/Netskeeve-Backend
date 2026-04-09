package com.netskeeve.moderation;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ModerationFlagRepository extends JpaRepository<ModerationFlag, Long> {
    Page<ModerationFlag> findByStatus(FlagStatus status, Pageable pageable);
}
