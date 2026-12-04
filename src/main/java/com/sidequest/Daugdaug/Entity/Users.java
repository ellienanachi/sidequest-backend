package com.sidequest.Daugdaug.Entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Entity
@Table (name = "users")
public class Users {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    private String email;
    private String password;
    private String fullName;

    @Enumerated(EnumType.STRING)
    private Role role;
    @Enumerated(EnumType.STRING)
    private Status status;
    @Enumerated(EnumType.STRING)
    private Tier tier;

    private int energy;
    private LocalDateTime energyUpdatedAt;
    private LocalDateTime tierExpiry;
    private String preferredLocation;
}

enum Role{
    STUDENT,
    ADMIN
}

enum Status{
    ACTIVE,
    INACTIVE,
    SUSPENDED,
    BANNED
}

enum Tier{
    FREE,
    PAID
}
