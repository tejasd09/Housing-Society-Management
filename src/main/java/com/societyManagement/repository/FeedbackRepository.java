package com.societyManagement.repository;

import com.societyManagement.model.Feedback;
import com.societyManagement.model.FeedbackDto;
import com.societyManagement.model.FeedbackType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface FeedbackRepository extends JpaRepository<Feedback,Long> {


    List<Feedback> findByUser_Id(Long userId);
}
