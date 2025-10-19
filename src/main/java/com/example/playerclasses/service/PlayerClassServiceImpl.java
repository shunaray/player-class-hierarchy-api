package com.example.playerclasses.service;

import com.example.playerclasses.annotation.LogMethodParam;
import com.example.playerclasses.dto.HierarchicalPlayerClassDto;
import com.example.playerclasses.entity.PlayerClass;
import com.example.playerclasses.exception.CircularReferenceException;
import com.example.playerclasses.exception.InvalidParentException;
import com.example.playerclasses.repository.PlayerClassRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Service implementation for managing player class hierarchy.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class PlayerClassServiceImpl implements PlayerClassService {

    private final PlayerClassRepository playerClassRepository;

    @Override
    @LogMethodParam
    @Transactional
    public PlayerClass save(PlayerClass playerClass) {
        if (playerClass.getParentId() != null && playerClass.getParentId() == 0) {
            playerClass.setParentId(null);
        }

        validateParentChildRelationship(playerClass);
        if (playerClass.getId() != null) {
            validateNoCycles(playerClass);
        }
        PlayerClass savedEntity = playerClassRepository.save(playerClass);
        log.info("Successfully saved player class with id: {}", savedEntity.getId());
        return savedEntity;
    }

    @LogMethodParam
    @Override
    @Transactional
    public List<PlayerClass> saveAll(List<PlayerClass> playerClasses) {
        // Normalize parent IDs (0 to null)
        playerClasses.forEach(playerClass -> {
            if (playerClass.getParentId() != null && playerClass.getParentId() == 0) {
                playerClass.setParentId(null);
            }
        });

        // Validate and save
        List<PlayerClass> savedEntities = playerClasses.stream()
                .map(this::save)
                .toList();

        log.info("Successfully saved {} player classes", savedEntities.size());
        return savedEntities;
    }

    @Override
    @LogMethodParam
    @Transactional(readOnly = true)
    public Optional<PlayerClass> findById(Long id) {
        return playerClassRepository.findById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public List<PlayerClass> findAll() {
        return playerClassRepository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public List<HierarchicalPlayerClassDto> getHierarchicalStructure() {
        List<PlayerClass> allPlayerClasses = playerClassRepository.findAll();
        log.debug("Building hierarchical structure for {} player classes", allPlayerClasses.size());
        return buildHierarchicalStructure(allPlayerClasses);
    }

    private List<HierarchicalPlayerClassDto> buildHierarchicalStructure(List<PlayerClass> allPlayerClasses) {
        Map<Long, List<PlayerClass>> parentIdToChildrenMap = allPlayerClasses.stream()
                .filter(playerClass -> playerClass.getParentId() != null && playerClass.getParentId() != 0)
                .collect(Collectors.groupingBy(PlayerClass::getParentId));

        return allPlayerClasses.stream()
                .filter(playerClass -> playerClass.getParentId() == null || playerClass.getParentId() == 0)
                .map(rootPlayerClass -> buildHierarchicalDto(rootPlayerClass, parentIdToChildrenMap))
                .toList();
    }

    private HierarchicalPlayerClassDto buildHierarchicalDto(PlayerClass currentPlayerClass,
                                                            Map<Long, List<PlayerClass>> parentIdToChildrenMap) {
        HierarchicalPlayerClassDto hierarchicalDto = new HierarchicalPlayerClassDto();
        hierarchicalDto.setName(currentPlayerClass.getName());
        hierarchicalDto.setColor(currentPlayerClass.getColor());

        List<PlayerClass> childPlayerClasses = parentIdToChildrenMap.get(currentPlayerClass.getId());
        if (childPlayerClasses != null && !childPlayerClasses.isEmpty()) {
            hierarchicalDto.setSubClasses(childPlayerClasses.stream()
                    .map(childPlayerClass -> buildHierarchicalDto(childPlayerClass, parentIdToChildrenMap))
                    .toList());
        }

        return hierarchicalDto;
    }

    private void validateParentChildRelationship(PlayerClass playerClass) {
        if (playerClass.getParentId() != null && playerClass.getParentId() != 0) {
            Optional<PlayerClass> parent = playerClassRepository.findById(playerClass.getParentId());
            if (parent.isEmpty()) {
                throw new InvalidParentException("Parent with ID " + playerClass.getParentId() + " does not exist");
            }
        }
    }

    private void validateNoCycles(PlayerClass playerClass) {
        Set<Long> visited = new HashSet<>();
        Long currentId = playerClass.getParentId();

        while (currentId != null && currentId != 0) {
            if (visited.contains(currentId)) {
                throw new CircularReferenceException("Circular reference detected in parent-child relationship");
            }
            if (currentId.equals(playerClass.getId())) {
                throw new CircularReferenceException("Circular reference detected: cannot set self as parent");
            }
            visited.add(currentId);

            Optional<PlayerClass> parent = playerClassRepository.findById(currentId);
            if (parent.isEmpty()) {
                break;
            }
            PlayerClass parentClass = parent.get();
            currentId = parentClass.getParentId();
        }
    }
}
