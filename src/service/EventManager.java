package service;

import model.Event;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;
import java.util.UUID;

public class EventManager {
    private final EventRepository repo;
    private final List<Event> events = new ArrayList<>();

    public EventManager(EventRepository repo) {
        this.repo = repo;
        this.events.addAll(repo.loadAll());
    }

    public List<Event> getAllEvents() {
        return Collections.unmodifiableList(events);
    }

    public void addEvent(Event e) {
        events.add(e);
        repo.saveAll(events);
    }

    public Optional<Event> findById(UUID id){
        return events.stream().filter(ev -> ev.getId().equals(id)).findFirst();
    }

    public List<Event> getUpcomingByCity(String city) {
        LocalDateTime now = LocalDateTime.now();
        return events.stream()
                .filter(e -> e.getCity().equalsIgnoreCase(city))
                .filter(e -> !e.getStartTime().isBefore(now))
                .sorted(Comparator.comparing(Event::getStartTime))
                .collect(Collectors.toList());
    }

    public List<Event> getNearbyByTime(String city) {
        LocalDateTime now = LocalDateTime.now();
        return events.stream()
                .filter(e -> e.getCity().equalsIgnoreCase(city))
                .sorted(Comparator.comparingLong(e -> Math.abs(java.time.Duration.between(now, e.getStartTime()).toMinutes())))
                .collect(Collectors.toList());
    }

    public List<Event> getPastEvents() {
        return events.stream()
                .filter(Event::hasPassed)
                .sorted(Comparator.comparing(Event::getStartTime).reversed())
                .collect(Collectors.toList());
    }

    public boolean registerParticipation(UUID userId, UUID eventId) {
        Optional<Event> opt = findById(eventId);
        if (opt.isPresent()) {
            Event e = opt.get();
            boolean added = e.addParticipant(userId);
            if (added) repo.saveAll(events);
            return added;
        }
        return false;
    }

    public boolean cancelParticipation(UUID userId, UUID eventId) {
        Optional<Event> opt = findById(eventId);
        if (opt.isPresent()) {
            Event e = opt.get();
            boolean removed = e.removeParticipant(userId);
            if (removed) repo.saveAll(events);
            return removed;
        }
        return false;
    }

    public List<Event> getUserParticipations(UUID userId){
        return events.stream().filter(e -> e.getParticipants().contains(userId)).sorted(Comparator.comparing(Event::getStartTime)).collect(Collectors.toList());
    }

    public void save(){
        repo.saveAll(events);
    }
}
