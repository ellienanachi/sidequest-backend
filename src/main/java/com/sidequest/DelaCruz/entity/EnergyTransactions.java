package com.sidequest.DelaCruz.entity;

import java.time.Instant;

import org.hibernate.annotations.CreationTimestamp;

import jakarta.persistence.*;
import jakarta.validation.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;


@Entity 
@Table (name="energy_transactions")
@Getter 
@Setter 
@NoArgsConstructor 
public class EnergyTransactions {

    @Id 
    @GeneratedValue (strategy = GenerationType.AUTO)
    private int id;

    @NotNull 
    @Column (name="user_id", nullable = false)
    private int user_id;

    @NotNull 
    @Column (name="change", nullable = false)
    private int change;

    @NotBlank 
    @Column (nullable = false, length = 100)
    private String reason;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;
}
