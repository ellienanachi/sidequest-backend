package com.sidequest.DelaCruz.entity;

import java.time.Instant;

import org.hibernate.annotations.CreationTimestamp;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.*;

@Entity 
@Table (name = "notifications")
@Getter 
@Setter 
@NoArgsConstructor 
public class Notifications {

    @Id 
    @GeneratedValue (strategy = GenerationType.AUTO)
    private int id;

    @NotNull 
    @Column  (name = "user_id", nullable = false)
    private int userId;

    @NotNull 
    @Column (name = "quest_id", nullable = false)
    private int questId;

    @NotNull 
    @Column (name = "type", nullable = false)
    private String type;

    @NotNull 
    @Column (name = "message", nullable = false)
    private String message;

    @NotNull
    @Column (name = "is_read", nullable = false)
    private boolean isRead;

    @CreationTimestamp 
    @Column (name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;
}
