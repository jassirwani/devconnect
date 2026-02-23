package com.portal.devconnect.service;

import com.portal.devconnect.dto.CreatePostRequest;
import com.portal.devconnect.dto.Post;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.Arrays;
import java.util.List;

@Service
public class ExternalPostService {

    private final RestTemplate restTemplate;
    private final String externalBaseUrl;

    public ExternalPostService(RestTemplate restTemplate,
                               @Value("${external.api.base-url}") String externalBaseUrl) {
        this.restTemplate = restTemplate;
        this.externalBaseUrl = externalBaseUrl;
    }

    public List<Post> getAllPosts() {
        Post[] posts = restTemplate.getForObject(externalBaseUrl + "/posts", Post[].class);
        return posts == null ? List.of() : Arrays.asList(posts);
    }

    public Post getPostById(Integer id) {
        return restTemplate.getForObject(externalBaseUrl + "/posts/{id}", Post.class, id);
    }

    public Post createPost(CreatePostRequest request) {
        return restTemplate.postForObject(externalBaseUrl + "/posts", request, Post.class);
    }
}
