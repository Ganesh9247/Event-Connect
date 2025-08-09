package com.evcon.controller;

import com.evcon.model.Event;
import com.evcon.model.Registration;
import com.evcon.repository.EventRepository;
import com.evcon.repository.RegistrationRepository;
import com.google.firebase.auth.FirebaseToken;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*") // restrict in production
public class EventController {

    private final EventRepository eventRepository;
    private final RegistrationRepository regRepo;

    public EventController(EventRepository eventRepository, RegistrationRepository regRepo) {
        this.eventRepository = eventRepository;
        this.regRepo = regRepo;
    }

    @GetMapping("/events")
    public List<Event> allEvents() {
        return eventRepository.findAll();
    }

    @PostMapping("/events")
    public Event createEvent(@RequestBody Event event, HttpServletRequest req) {
        // require auth
        FirebaseToken token = (FirebaseToken) req.getAttribute("firebaseUser");
        if (token == null) throw new RuntimeException("Unauthorized");
        event.setHost(token.getEmail());
        return eventRepository.save(event);
    }

    @PostMapping("/events/{id}/register")
    public Registration registerEvent(@PathVariable Long id, HttpServletRequest req) {
        FirebaseToken token = (FirebaseToken) req.getAttribute("firebaseUser");
        if (token == null) throw new RuntimeException("Unauthorized");
        Optional<Event> eOpt = eventRepository.findById(id);
        if (eOpt.isEmpty()) throw new RuntimeException("Event not found");
        Registration r = new Registration();
        r.setEventId(id);
        r.setUserUid(token.getUid());
        r.setUserEmail(token.getEmail());
        return regRepo.save(r);
    }

    @GetMapping("/users/registrations")
    public List<Registration> myRegs(HttpServletRequest req) {
        FirebaseToken token = (FirebaseToken) req.getAttribute("firebaseUser");
        if (token == null) throw new RuntimeException("Unauthorized");
        return regRepo.findByUserUid(token.getUid());
    }
}
