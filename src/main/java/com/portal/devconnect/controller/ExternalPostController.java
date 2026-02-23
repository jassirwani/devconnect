package com.portal.devconnect.controller;

import com.portal.devconnect.dto.CreatePostRequest;
import com.portal.devconnect.dto.Post;
import com.portal.devconnect.service.ExternalPostService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/external/posts")
@Tag(name = "Content API", description = "Sample external content API proxy")
public class ExternalPostController {

    private final ExternalPostService externalPostService;

    public ExternalPostController(ExternalPostService externalPostService) {
        this.externalPostService = externalPostService;
    }

    @GetMapping
    @Operation(summary = "Get all posts")
    public ResponseEntity<List<Post>> getAllPosts() {
        return ResponseEntity.ok(externalPostService.getAllPosts());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get one post by ID")
    public ResponseEntity<Post> getPostById(@PathVariable Integer id) {
        return ResponseEntity.ok(externalPostService.getPostById(id));
    }

    @PostMapping
    @Operation(summary = "Create a post")
    public ResponseEntity<Post> createPost(@RequestBody CreatePostRequest request) {
        return ResponseEntity.ok(externalPostService.createPost(request));
    }
}
