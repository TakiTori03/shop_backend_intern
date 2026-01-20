package com.shop.apiservice.repository;

import com.shop.shopcommon.entity.Comment;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CommentRepository extends JpaRepository<Comment, Long> {
}
