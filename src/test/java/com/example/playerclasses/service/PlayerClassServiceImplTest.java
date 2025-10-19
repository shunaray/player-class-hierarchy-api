package com.example.playerclasses.service;

import com.example.playerclasses.dto.HierarchicalPlayerClassDto;
import com.example.playerclasses.entity.PlayerClass;
import com.example.playerclasses.exception.CircularReferenceException;
import com.example.playerclasses.exception.InvalidParentException;
import com.example.playerclasses.repository.PlayerClassRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PlayerClassServiceImplTest {

    @Mock
    private PlayerClassRepository playerClassRepository;

    @InjectMocks
    private PlayerClassServiceImpl playerClassService;

    private PlayerClass warriorPlayerClass;
    private PlayerClass fighterPlayerClass;
    private PlayerClass wizardPlayerClass;

    @BeforeEach
    void setUp() {
        warriorPlayerClass = new PlayerClass(1L, "Warrior", "red", 0L);
        fighterPlayerClass = new PlayerClass(2L, "Fighter", "blue", 1L);
        wizardPlayerClass = new PlayerClass(3L, "Wizard", "green", 0L);
    }

    @Test
    void save_ShouldReturnSavedEntity() {
        when(playerClassRepository.save(warriorPlayerClass)).thenReturn(warriorPlayerClass);

        PlayerClass savedPlayerClass = playerClassService.save(warriorPlayerClass);

        assertEquals(warriorPlayerClass, savedPlayerClass);
        verify(playerClassRepository).save(warriorPlayerClass);
    }

    @Test
    void findById_ShouldReturnEntity() {
        when(playerClassRepository.findById(1L)).thenReturn(Optional.of(warriorPlayerClass));

        Optional<PlayerClass> foundPlayerClass = playerClassService.findById(1L);

        assertTrue(foundPlayerClass.isPresent());
        assertEquals(warriorPlayerClass, foundPlayerClass.get());
    }

    @Test
    void findAll_ShouldReturnAllEntities() {
        List<PlayerClass> allPlayerClasses = Arrays.asList(warriorPlayerClass, fighterPlayerClass, wizardPlayerClass);
        when(playerClassRepository.findAll()).thenReturn(allPlayerClasses);

        List<PlayerClass> retrievedPlayerClasses = playerClassService.findAll();

        assertEquals(3, retrievedPlayerClasses.size());
        assertEquals(allPlayerClasses, retrievedPlayerClasses);
    }

    @Test
    void getHierarchicalStructure_ShouldBuildHierarchy() {
        List<PlayerClass> allPlayerClasses = Arrays.asList(warriorPlayerClass, fighterPlayerClass, wizardPlayerClass);
        when(playerClassRepository.findAll()).thenReturn(allPlayerClasses);

        List<HierarchicalPlayerClassDto> hierarchicalStructure = playerClassService.getHierarchicalStructure();

        assertEquals(2, hierarchicalStructure.size());

        HierarchicalPlayerClassDto warriorHierarchicalDto = hierarchicalStructure.stream()
                .filter(hierarchicalDto -> "Warrior".equals(hierarchicalDto.getName()))
                .findFirst().orElse(null);

        assertNotNull(warriorHierarchicalDto);
        assertEquals("red", warriorHierarchicalDto.getColor());
        assertEquals(1, warriorHierarchicalDto.getSubClasses().size());
        assertEquals("Fighter", warriorHierarchicalDto.getSubClasses().get(0).getName());
        assertEquals("blue", warriorHierarchicalDto.getSubClasses().get(0).getColor());
    }

    @Test
    void save_ShouldThrowInvalidParentException_WhenParentDoesNotExist() {
        PlayerClass invalidPlayerClass = new PlayerClass(3L, "Test", "blue", 999L);
        when(playerClassRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(InvalidParentException.class, () -> playerClassService.save(invalidPlayerClass));
    }

    @Test
    void save_ShouldThrowCircularReferenceException_WhenSelfReference() {
        PlayerClass selfReferencingClass = new PlayerClass(1L, "Test", "blue", 1L);
        when(playerClassRepository.findById(1L)).thenReturn(Optional.of(selfReferencingClass));

        assertThrows(CircularReferenceException.class, () -> playerClassService.save(selfReferencingClass));
    }

    @Test
    void save_ShouldThrowCircularReferenceException_WhenIndirectCycleDetected() {
        PlayerClass parent = new PlayerClass(1L, "Parent", "red", 2L);
        PlayerClass grandParent = new PlayerClass(2L, "GrandParent", "green", 3L);
        PlayerClass updatingNode = new PlayerClass(3L, "Updating", "blue", 1L);

        when(playerClassRepository.findById(1L)).thenReturn(Optional.of(parent));
        when(playerClassRepository.findById(2L)).thenReturn(Optional.of(grandParent));

        assertThrows(CircularReferenceException.class, () -> playerClassService.save(updatingNode));
        verify(playerClassRepository, never()).save(updatingNode);
    }
}
