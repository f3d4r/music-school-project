package com.example.music_school.services;

import com.example.music_school.dto.NewsRequest;
import com.example.music_school.dto.NewsResponse;
import com.example.music_school.entities.News;
import com.example.music_school.entities.User;
import com.example.music_school.repositories.NewsRepository;
import com.example.music_school.repositories.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class NewsService {

    private final NewsRepository newsRepository;
    private final UserRepository userRepository;

    @Transactional(readOnly = true)
    public Page<NewsResponse> getAllNews(Pageable pageable) {
        return newsRepository.findAll(pageable)
                .map(this::toResponse);
    }

    @Transactional(readOnly = true)
    public NewsResponse getNewsById(Long id) {
        News news = newsRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Новость не найдена"));
        return toResponse(news);
    }

    @Transactional
    public NewsResponse createNews(NewsRequest request, String authorEmail) {
        User author = userRepository.findByEmail(authorEmail)
                .orElseThrow(() -> new IllegalArgumentException("Пользователь не найден"));

        News news = new News();
        news.setTitle(request.getTitle());
        news.setContent(request.getContent());
        news.setImagePath(request.getImagePath());
        news.setAuthor(author);
        
        News saved = newsRepository.save(news);
        return toResponse(saved);
    }

    @Transactional
    public NewsResponse updateNews(Long id, NewsRequest request) {
        News news = newsRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Новость не найдена"));

        news.setTitle(request.getTitle());
        news.setContent(request.getContent());
        news.setImagePath(request.getImagePath());

        News updated = newsRepository.save(news);
        return toResponse(updated);
    }

    @Transactional
    public void deleteNews(Long id) {
        if (!newsRepository.existsById(id)) {
            throw new IllegalArgumentException("Новость не найдена");
        }
        newsRepository.deleteById(id);
    }

    private NewsResponse toResponse(News news) {
        return new NewsResponse(
                news.getId(),
                news.getTitle(),
                news.getContent(),
                news.getImagePath(),
                news.getAuthor().getFirstName() + " " + news.getAuthor().getLastName(),
                news.getCreatedAt()
        );
    }
}