package com.twitter.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;

@Entity
@Table(name = "users")
@Getter
@Setter
@NoArgsConstructor
@RequiredArgsConstructor
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NonNull
    @Column(name = "username", nullable = false, length = 30)
    private String username;

    @NonNull
    @Column(name = "email", nullable = false, length = 255)
    private String email;

    @NonNull
    @Column(name = "password_hash", nullable = false, length = 100)
    private String passwordHash;

    @NonNull
    @Column(name = "display_name", nullable = false, length = 100)
    private String displayName;

    @Column(name = "bio", nullable = true, length = 160)
    private String bio;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @PrePersist
    protected void onCreate() {
        if (this.createdAt == null) {
            this.createdAt = Instant.now();
        }
    }
}
