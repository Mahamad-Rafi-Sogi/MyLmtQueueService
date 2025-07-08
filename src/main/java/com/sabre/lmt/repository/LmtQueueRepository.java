package com.sabre.lmt.repository;

import com.sabre.lmt.model.LmtQueue;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface LmtQueueRepository extends JpaRepository<LmtQueue, String> {

    Optional<LmtQueue> findByLniata(String lniata);
    void deleteByLniata(String lniata); // Optional: use this if you want direct delete

}