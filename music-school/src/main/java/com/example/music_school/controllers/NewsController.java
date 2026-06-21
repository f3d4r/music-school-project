package com.example.music_school.controllers;

import com.example.music_school.dto.NewsRequest;
import com.example.music_school.dto.NewsResponse;
import com.example.music_school.services.NewsService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/news")
@RequiredArgsConstructor
public class NewsController {
    
    private final NewsService newsService;
    
    @GetMapping
    public Page<NewsResponse> getAllNews(@PageableDefault(size = 10, sort = "createdAt") Pageable pageable) {
        return newsService.getAllNews(pageable);
    }
    
    @GetMapping("/{id}")
    public NewsResponse getNewsById(@PathVariable Long id) {
        return newsService.getNewsById(id);
    }
    
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public NewsResponse createNews(@Valid @RequestBody NewsRequest request, Authentication authentication) {
        return newsService.createNews(request, authentication.getName());
    }
    
    @PutMapping("/{id}")
    public NewsResponse updateNews(@PathVariable Long id, @Valid @RequestBody NewsRequest request) {
        return newsService.updateNews(id, request);
    }
    
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteNews(@PathVariable Long id) {
        newsService.deleteNews(id);
    }
}
