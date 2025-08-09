package com.evcon.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
public class Registration {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private Long eventId;
    private String userUid;
    private String userEmail;
    private LocalDateTime registeredAt = LocalDateTime.now();
    // getters/setters
}
