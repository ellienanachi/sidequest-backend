package com.sidequest.Sanchez.community.repository;

import com.sidequest.Sanchez.community.entity.GuildRank;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface GuildRankRepository extends JpaRepository<GuildRank, Long> {

	Optional<GuildRank> findByUserId(Integer userId);
}
