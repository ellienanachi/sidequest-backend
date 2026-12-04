package com.sidequest.DelaCruz.entity;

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
    private int user_id;

    @NotNull 
    @Column (name="quest_id", nullable=false)
    private int quest_id;

    @CreationTimestamp 
    @Column (name="saved_at", nullable = false, updatable = false)
    private String saved_at;
}
