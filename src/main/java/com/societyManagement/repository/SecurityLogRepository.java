package com.societyManagement.repository;

import com.societyManagement.model.SecurityLog;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SecurityLogRepository extends JpaRepository<SecurityLog, Long> {
    List<SecurityLog> findByFlat_Id(Long flatId);
}

