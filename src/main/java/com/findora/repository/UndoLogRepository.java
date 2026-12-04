package com.findora.repository;

import com.findora.domain.entity.UndoLogEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UndoLogRepository extends JpaRepository<UndoLogEntity, Long> {

    Optional<UndoLogEntity> findTopByUndoneFalseOrderByIdDesc();
}
