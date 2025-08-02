package com.societyManagement.repository;

import com.societyManagement.model.Announcement;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AnnouncementRepository extends JpaRepository<Announcement,Long> {
    List<Announcement> findAllByOrderByCreatedDateDesc();
}
