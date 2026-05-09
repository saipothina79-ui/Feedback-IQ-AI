package com.feedbackiq.backend.repo;

import com.feedbackiq.backend.domain.FeedbackItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface FeedbackRepository extends JpaRepository<FeedbackItem, Long>, JpaSpecificationExecutor<FeedbackItem> {
}
