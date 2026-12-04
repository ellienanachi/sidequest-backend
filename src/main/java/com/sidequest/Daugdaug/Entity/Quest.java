package com.sidequest.Daugdaug.Entity;

import com.sidequest.Daugdaug.Entity.QuestEnums.QuestStatus;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Entity
@Table(name = "quests")
public class Quest {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @ManyToOne
    @JoinColumn(name = "poster_id", nullable = false) //who posted
    private Users poster;

    @ManyToOne
    @JoinColumn(name = "category_id", nullable = false)
    private Category category;

    @OneToMany(mappedBy = "quest")
    private List <QuestPhotos> photos = new ArrayList<>();

    private String title;
    private String description;
    private String size;

    private int reward;

    private String location;

    @Enumerated(EnumType.STRING)
    private QuestStatus status = QuestStatus.OPEN;

    private LocalDateTime deadline;
    private LocalDateTime createdAt;

    @ManyToOne
    @JoinColumn(name = "reposted_from_id", nullable = true)
    private Quest repostedFrom;
}