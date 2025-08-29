package com.modernblog.backend.repository;

import com.modernblog.backend.model.Blog;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BlogRepository extends JpaRepository<Blog, Long> {
    
    Page<Blog> findByStatusOrderByCreatedAtDesc(Blog.BlogStatus status, Pageable pageable);
    
    List<Blog> findByStatusOrderByCreatedAtDesc(Blog.BlogStatus status);
    
    @Query("SELECT b FROM Blog b WHERE b.status = 'APPROVED' AND " +
           "(LOWER(b.title) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
           "OR LOWER(b.content) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
           "OR LOWER(b.summary) LIKE LOWER(CONCAT('%', :keyword, '%'))) " +
           "ORDER BY b.createdAt DESC")
    Page<Blog> findApprovedByTitleOrContentOrSummaryContainingIgnoreCase(@Param("keyword") String keyword, Pageable pageable);
    
    @Query("SELECT b FROM Blog b JOIN b.tags t WHERE b.status = 'APPROVED' AND LOWER(t) = LOWER(:tag) ORDER BY b.createdAt DESC")
    Page<Blog> findApprovedByTagIgnoreCase(@Param("tag") String tag, Pageable pageable);
    
    List<Blog> findByAuthorIgnoreCaseAndStatusOrderByCreatedAtDesc(String author, Blog.BlogStatus status);
    
    @Query("SELECT DISTINCT t FROM Blog b JOIN b.tags t WHERE b.status = 'APPROVED' ORDER BY t")
    List<String> findAllApprovedTags();
}
