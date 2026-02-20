package com.renovation.site.repository;

import com.renovation.site.model.BlogPost;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface BlogPostRepository extends JpaRepository<BlogPost, Long> {
    List<BlogPost> findByPublishedTrueOrderBySortOrderAscCreatedAtDesc();
    List<BlogPost> findAllByOrderBySortOrderAscCreatedAtDesc();
    Optional<BlogPost> findByIdAndPublishedTrue(Long id);
}
