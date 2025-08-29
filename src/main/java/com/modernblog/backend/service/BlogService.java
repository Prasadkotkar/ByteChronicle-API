package com.modernblog.backend.service;

import com.modernblog.backend.dto.BlogDTO;
import com.modernblog.backend.model.Blog;
import com.modernblog.backend.repository.BlogRepository;
import org.commonmark.Extension;
import org.commonmark.ext.gfm.tables.TablesExtension;
import org.commonmark.node.Node;
import org.commonmark.parser.Parser;
import org.commonmark.renderer.html.HtmlRenderer;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

@Service
public class BlogService {

    @Autowired
    private BlogRepository blogRepository;

    private final Parser parser;
    private final HtmlRenderer renderer;

    public BlogService() {
        List<Extension> extensions = Arrays.asList(TablesExtension.create());
        this.parser = Parser.builder().extensions(extensions).build();
        this.renderer = HtmlRenderer.builder().extensions(extensions).build();
    }

    public Page<BlogDTO> getAllBlogs(int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        return blogRepository.findByStatusOrderByCreatedAtDesc(Blog.BlogStatus.APPROVED, pageable)
                .map(this::convertToDTO);
    }

    public List<BlogDTO> getPendingBlogs() {
        return blogRepository.findByStatusOrderByCreatedAtDesc(Blog.BlogStatus.PENDING)
                .stream()
                .map(this::convertToDTO)
                .toList();
    }

    public Optional<BlogDTO> getBlogById(Long id) {
        return blogRepository.findById(id)
                .map(this::convertToDTO);
    }

    public BlogDTO createBlog(Blog blog) {
        // New blogs start as PENDING
        blog.setStatus(Blog.BlogStatus.PENDING);
        
        // Convert markdown to HTML
        Node document = parser.parse(blog.getContent());
        String htmlContent = renderer.render(document);
        blog.setHtmlContent(htmlContent);
        
        Blog savedBlog = blogRepository.save(blog);
        return convertToDTO(savedBlog);
    }

    public BlogDTO approveBlog(Long id) {
        return blogRepository.findById(id)
                .map(blog -> {
                    blog.setStatus(Blog.BlogStatus.APPROVED);
                    Blog savedBlog = blogRepository.save(blog);
                    return convertToDTO(savedBlog);
                })
                .orElseThrow(() -> new RuntimeException("Blog not found with id: " + id));
    }

    public BlogDTO updateBlog(Long id, Blog blogDetails) {
        return blogRepository.findById(id)
                .map(blog -> {
                    blog.setTitle(blogDetails.getTitle());
                    blog.setContent(blogDetails.getContent());
                    blog.setSummary(blogDetails.getSummary());
                    blog.setAuthor(blogDetails.getAuthor());
                    blog.setTags(blogDetails.getTags());
                    blog.setFeaturedImage(blogDetails.getFeaturedImage());
                    
                    // Convert markdown to HTML
                    Node document = parser.parse(blog.getContent());
                    String htmlContent = renderer.render(document);
                    blog.setHtmlContent(htmlContent);
                    
                    Blog savedBlog = blogRepository.save(blog);
                    return convertToDTO(savedBlog);
                })
                .orElseThrow(() -> new RuntimeException("Blog not found with id: " + id));
    }

    public void deleteBlog(Long id) {
        blogRepository.deleteById(id);
    }

    public Page<BlogDTO> searchBlogs(String keyword, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        return blogRepository.findApprovedByTitleOrContentOrSummaryContainingIgnoreCase(keyword, pageable)
                .map(this::convertToDTO);
    }

    public Page<BlogDTO> getBlogsByTag(String tag, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        return blogRepository.findApprovedByTagIgnoreCase(tag, pageable)
                .map(this::convertToDTO);
    }

    public List<String> getAllTags() {
        return blogRepository.findAllApprovedTags();
    }

    private BlogDTO convertToDTO(Blog blog) {
        BlogDTO dto = new BlogDTO();
        dto.setId(blog.getId());
        dto.setTitle(blog.getTitle());
        dto.setContent(blog.getContent());
        dto.setHtmlContent(blog.getHtmlContent());
        dto.setSummary(blog.getSummary());
        dto.setAuthor(blog.getAuthor());
        dto.setTags(blog.getTags());
        dto.setFeaturedImage(blog.getFeaturedImage());
        dto.setReadingTime(blog.getReadingTime());
        dto.setCreatedAt(blog.getCreatedAt());
        dto.setUpdatedAt(blog.getUpdatedAt());
        dto.setStatus(blog.getStatus().toString());
        return dto;
    }
}
