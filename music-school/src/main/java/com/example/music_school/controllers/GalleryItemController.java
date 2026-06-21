package com.example.music_school.controllers;

import com.example.music_school.dto.GalleryItemRequest;
import com.example.music_school.dto.GalleryItemResponse;
import com.example.music_school.services.GalleryItemService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/gallery")
@RequiredArgsConstructor
public class GalleryItemController {
    
    private final GalleryItemService galleryItemService;
    
    @GetMapping
    public Page<GalleryItemResponse> getAllGalleryItems(@PageableDefault(size = 12, sort = "createdAt") Pageable pageable) {
        return galleryItemService.getAllGalleryItems(pageable);
    }
    
    @GetMapping("/{id}")
    public GalleryItemResponse getGalleryItemById(@PathVariable Long id) {
        return galleryItemService.getGalleryItemById(id);
    }
    
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public GalleryItemResponse createGalleryItem(@Valid @RequestBody GalleryItemRequest request, Authentication authentication) {
        return galleryItemService.createGalleryItem(request, authentication.getName());
    }
    
    @PutMapping("/{id}")
    public GalleryItemResponse updateGalleryItem(@PathVariable Long id, @Valid @RequestBody GalleryItemRequest request) {
        return galleryItemService.updateGalleryItem(id, request);
    }
    
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteGalleryItem(@PathVariable Long id) {
        galleryItemService.deleteGalleryItem(id);
    }
}
