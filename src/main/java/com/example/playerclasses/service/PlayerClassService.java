package com.example.playerclasses.service;

import com.example.playerclasses.dto.HierarchicalPlayerClassDto;
import com.example.playerclasses.entity.PlayerClass;

import java.util.List;
import java.util.Optional;

/**
 * Service interface for managing player classes.
 */
public interface PlayerClassService {

    /**
     * Saves a single player class entity.
     *
     * @param playerClass the player class entity to save
     * @return the saved player class entity
     */
    PlayerClass save(PlayerClass playerClass);

    /**
     * Saves multiple player class entities in a batch operation.
     * Normalizes parent IDs (converts 0 to null) before saving.
     * Validates parent-child relationships and checks for circular references.
     *
     * @param playerClasses the list of player class entities to save
     * @return the list of saved player class entities
     */
    List<PlayerClass> saveAll(List<PlayerClass> playerClasses);

    /**
     * Finds a player class by its ID.
     */
    Optional<PlayerClass> findById(Long id);

    /**
     * Retrieves all player classes as a flat list.
     */
    List<PlayerClass> findAll();

    /**
     * Retrieves player classes in hierarchical structure.
     * Uses an efficient O(n) algorithm to build the hierarchy.
     */
    List<HierarchicalPlayerClassDto> getHierarchicalStructure();
}
