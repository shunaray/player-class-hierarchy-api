package com.example.playerclasses.repository;

import com.example.playerclasses.entity.PlayerClass;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PlayerClassRepository extends JpaRepository<PlayerClass, Long> {
}
