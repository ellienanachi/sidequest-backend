package com.sidequest.DelaCruz.entity;

import java.time.Instant;

import org.hibernate.annotations.CreationTimestamp;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.*;

@Entity 
@Table (name = "quest_acceptance")
@Getter 
@Setter 
@NoArgsConstructor 
public class QuestAcceptance {

    @Id 
    @GeneratedValue (strategy = GenerationType.AUTO)
    private int id;

    @NotNull 
    @Column (name="quest_id", nullable = false)
    private int questId;

    @NotNull 
    @Column (name="adventurer_id", nullable = false)
    private int adventurerId;

    @NotNull 
    @Column (name="stats", nullable = false)
    private String status;

    @CreationTimestamp 
    @Column (name="accepted_at", nullable = false, updatable = false)
    private Instant  acceptedAt;
}