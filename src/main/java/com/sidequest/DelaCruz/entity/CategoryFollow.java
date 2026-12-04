package com.sidequest.DelaCruz.entity;

import org.hibernate.annotations.CreationTimestamp;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity 
@Table (name = "category_follows")
@Getter 
@Setter 
@NoArgsConstructor 
public class CategoryFollow {
    

    @Id 
    @GeneratedValue(strategy = GenerationType.AUTO)
    private int id;

    @NotNull 
    @Column(name="user_id", nullable = false)
    private int userId;

    @NotNull 
    @Column (name="category_id", nullable = false)
    private int category_id;

    @CreationTimestamp 
    @Column(name="followed_at", nullable=false, updatable=false)
    private String followedAt;
}
