package com.sidequest.DelaCruz.entity;

import org.hibernate.annotations.CreationTimestamp;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;

@Entity 
@Table (name = "payments")
@Getter 
@Setter 
@NoArgsConstructor 
public class Payments {

    @Id 
    @GeneratedValue (strategy = GenerationType.AUTO)
    private int id;

    @NotNull 
    @Column (name="payer_id", nullable = false)
    private int payer_id;

    @Column (name = "acceptance_id")
    private int acceptance_id;

    @NotNull 
    @Positive 
    @Column (name="amount", nullable = false)
    private float amount;

    @NotBlank
    @Column (nullable = false, length = 30)
    private String method;

    @Column (nullable = false, length = 30)
    private String status;

    @CreationTimestamp 
    @Column (name = "created_at", nullable = false, updatable = false)
    private String created_at;
}
