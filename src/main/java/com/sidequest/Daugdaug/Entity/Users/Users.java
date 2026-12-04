package com.sidequest.Daugdaug.Entity.Users;

import com.sidequest.Daugdaug.Entity.UserEnums.Role;
import com.sidequest.Daugdaug.Entity.UserEnums.Status;
import com.sidequest.Daugdaug.Entity.UserEnums.Tier;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;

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
    private Role role = Role.STUDENT;
    @Enumerated(EnumType.STRING)
    private Status status = Status.ACTIVE;
    @Enumerated(EnumType.STRING)
    private Tier tier = Tier.FREE;

    private int energy;
    private LocalDateTime energyUpdatedAt;
    private LocalDateTime tierExpiry;
    private String preferredLocation;

    @CreationTimestamp
    private LocalDateTime createdAt;
}
