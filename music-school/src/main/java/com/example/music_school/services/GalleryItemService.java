package com.example.music_school.services;

import com.example.music_school.dto.GalleryItemRequest;
import com.example.music_school.dto.GalleryItemResponse;
import com.example.music_school.entities.GalleryItem;
import com.example.music_school.entities.User;
import com.example.music_school.repositories.GalleryItemRepository;
import com.example.music_school.repositories.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class GalleryItemService {

    private final GalleryItemRepository galleryItemRepository;
    private final UserRepository userRepository;

    @Transactional(readOnly = true)
    public Page<GalleryItemResponse> getAllGalleryItems(Pageable pageable) {
        return galleryItemRepository.findAll(pageable)
                .map(this::toResponse);
    }

    @Transactional(readOnly = true)
    public GalleryItemResponse getGalleryItemById(Long id) {
        GalleryItem item = galleryItemRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Элемент галереи не найден"));
        return toResponse(item);
    }

    @Transactional
    public GalleryItemResponse createGalleryItem(GalleryItemRequest request, String authorEmail) {
        User author = userRepository.findByEmail(authorEmail)
                .orElseThrow(() -> new IllegalArgumentException("Пользователь не найден"));

        GalleryItem item = new GalleryItem();
        item.setTitle(request.getTitle());
        item.setDescription(request.getDescription());
        item.setImagePath(request.getImagePath());
        item.setAuthor(author);
        
        GalleryItem saved = galleryItemRepository.save(item);
        return toResponse(saved);
    }

    @Transactional
    public GalleryItemResponse updateGalleryItem(Long id, GalleryItemRequest request) {
        GalleryItem item = galleryItemRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Элемент галереи не найден"));

        item.setTitle(request.getTitle());
        item.setDescription(request.getDescription());
        item.setImagePath(request.getImagePath());

        GalleryItem updated = galleryItemRepository.save(item);
        return toResponse(updated);
    }

    @Transactional
    public void deleteGalleryItem(Long id) {
        if (!galleryItemRepository.existsById(id)) {
            throw new IllegalArgumentException("Элемент галереи не найден");
        }
        galleryItemRepository.deleteById(id);
    }

    private GalleryItemResponse toResponse(GalleryItem item) {
        return new GalleryItemResponse(
                item.getId(),
                item.getTitle(),
                item.getDescription(),
                item.getImagePath(),
                item.getAuthor().getFirstName() + " " + item.getAuthor().getLastName(),
                item.getCreatedAt()
        );
    }
}