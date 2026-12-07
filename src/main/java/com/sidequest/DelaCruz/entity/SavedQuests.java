package com.sidequest.DelaCruz.entity;

import java.time.Instant;

import org.hibernate.annotations.CreationTimestamp;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.*;

@Entity 
@Table (name = "saved_quests")
@Getter
@Setter 
@NoArgsConstructor 
public class SavedQuests {
    
    @Id
    @GeneratedValue (strategy = GenerationType.AUTO)
    private int id;

    @NotNull
    @Column (name="user_id", nullable = false)
    private int userId;

    @NotNull 
    @Column (name="quest_id", nullable=false)
    private int questId;

    @CreationTimestamp 
    @Column (name="saved_at", nullable = false, updatable = false)
    private Instant savedAt;
}
