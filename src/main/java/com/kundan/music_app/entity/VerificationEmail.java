package com.kundan.music_app.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@AllArgsConstructor
@NoArgsConstructor
@Data
public class VerificationEmail {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    private String otp;

    private String email;

    private LocalDateTime expiryDateTime;
}
