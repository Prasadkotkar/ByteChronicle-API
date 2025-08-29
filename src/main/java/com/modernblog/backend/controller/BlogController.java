package com.modernblog.backend.controller;

import com.modernblog.backend.dto.BlogDTO;
import com.modernblog.backend.model.Blog;
import com.modernblog.backend.service.BlogService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/blogs")
@CrossOrigin(origins = "http://localhost:3000")
public class BlogController {

    @Autowired
    private BlogService blogService;

    @GetMapping
    public ResponseEntity<Page<BlogDTO>> getAllBlogs(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Page<BlogDTO> blogs = blogService.getAllBlogs(page, size);
        return ResponseEntity.ok(blogs);
    }

    @GetMapping("/{id}")
    public ResponseEntity<BlogDTO> getBlogById(@PathVariable Long id) {
        return blogService.getBlogById(id)
                .map(blog -> ResponseEntity.ok(blog))
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<BlogDTO> createBlog(@Valid @RequestBody Blog blog) {
        BlogDTO createdBlog = blogService.createBlog(blog);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdBlog);
    }

    @PutMapping("/{id}")
    public ResponseEntity<BlogDTO> updateBlog(@PathVariable Long id, @Valid @RequestBody Blog blogDetails) {
        try {
            BlogDTO updatedBlog = blogService.updateBlog(id, blogDetails);
            return ResponseEntity.ok(updatedBlog);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteBlog(@PathVariable Long id) {
        blogService.deleteBlog(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/search")
    public ResponseEntity<Page<BlogDTO>> searchBlogs(
            @RequestParam String keyword,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Page<BlogDTO> blogs = blogService.searchBlogs(keyword, page, size);
        return ResponseEntity.ok(blogs);
    }

    @GetMapping("/tags/{tag}")
    public ResponseEntity<Page<BlogDTO>> getBlogsByTag(
            @PathVariable String tag,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Page<BlogDTO> blogs = blogService.getBlogsByTag(tag, page, size);
        return ResponseEntity.ok(blogs);
    }

    @GetMapping("/tags")
    public ResponseEntity<List<String>> getAllTags() {
        List<String> tags = blogService.getAllTags();
        return ResponseEntity.ok(tags);
    }

    @GetMapping("/pending")
    public ResponseEntity<List<BlogDTO>> getPendingBlogs() {
        List<BlogDTO> pendingBlogs = blogService.getPendingBlogs();
        return ResponseEntity.ok(pendingBlogs);
    }

    @PutMapping("/{id}/approve")
    public ResponseEntity<BlogDTO> approveBlog(@PathVariable Long id) {
        try {
            BlogDTO approvedBlog = blogService.approveBlog(id);
            return ResponseEntity.ok(approvedBlog);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }
}
