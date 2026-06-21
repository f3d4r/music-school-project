package com.example.music_school.services;

import com.example.music_school.dto.EventRequest;
import com.example.music_school.dto.EventResponse;
import com.example.music_school.entities.Event;
import com.example.music_school.entities.User;
import com.example.music_school.repositories.EventRepository;
import com.example.music_school.repositories.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class EventService {
    
    private final EventRepository eventRepository;
    private final UserRepository userRepository;
    
    @Transactional(readOnly = true)
    public Page<EventResponse> getAllEvents(Pageable pageable) {
        return eventRepository.findAll(pageable)
                .map(this::toResponse);
    }
    
    @Transactional(readOnly = true)
    public EventResponse getEventById(Long id) {
        Event event = eventRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Событие не найдено"));
        return toResponse(event);
    }
    
    @Transactional
    public EventResponse createEvent(EventRequest request, String authorEmail) {
        User author = userRepository.findByEmail(authorEmail)
                .orElseThrow(() -> new IllegalArgumentException("Пользователь не найден"));
        
        Event event = new Event();
        event.setTitle(request.getTitle());
        event.setDescription(request.getDescription());
        event.setEventDate(request.getEventDate());
        event.setLocation(request.getLocation());
        event.setImagePath(request.getImagePath());
        event.setAuthor(author);
        
        Event saved = eventRepository.save(event);
        return toResponse(saved);
    }
    
    @Transactional
    public EventResponse updateEvent(Long id, EventRequest request) {
        Event event = eventRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Событие не найдено"));
        
        event.setTitle(request.getTitle());
        event.setDescription(request.getDescription());
        event.setEventDate(request.getEventDate());
        event.setLocation(request.getLocation());
        event.setImagePath(request.getImagePath());
        
        Event updated = eventRepository.save(event);
        return toResponse(updated);
    }
    
    @Transactional
    public void deleteEvent(Long id) {
        if (!eventRepository.existsById(id)) {
            throw new IllegalArgumentException("Событие не найдено");
        }
        eventRepository.deleteById(id);
    }
    
    private EventResponse toResponse(Event event) {
        return new EventResponse(
                event.getId(),
                event.getTitle(),
                event.getDescription(),
                event.getEventDate(),
                event.getLocation(),
                event.getImagePath(),
                event.getAuthor().getFirstName() + " " + event.getAuthor().getLastName(),
                event.getCreatedAt()
        );
    }
}
