package com.sabre.lmt.repository;

import com.sabre.lmt.model.LmtQueueElement;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.UUID;

public interface LmtQueueElementRepository extends JpaRepository<LmtQueueElement, UUID> {}