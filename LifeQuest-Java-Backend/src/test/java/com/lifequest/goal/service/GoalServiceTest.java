package com.lifequest.goal.service;

import com.lifequest.goal.dto.CreateGoalRequest;
import com.lifequest.goal.dto.GoalResponse;
import com.lifequest.goal.entity.Goal;
import com.lifequest.goal.entity.GoalStatus;
import com.lifequest.goal.repository.GoalRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class GoalServiceTest {
    private GoalRepository repository;
    private GoalService service;
    private UUID ownerId;
    private Goal goal;

    @BeforeEach
    void setUp() {
        repository = mock(GoalRepository.class);
        service = new GoalService(repository);
        ownerId = UUID.randomUUID();
        goal = Goal.create(ownerId, new CreateGoalRequest(
                "Build a portfolio",
                null,
                "CAREER",
                "BEGINNER",
                "Publish three projects",
                LocalDate.now(),
                LocalDate.now().plusDays(30),
                45
        ));
        when(repository.findById(goal.getId())).thenReturn(Optional.of(goal));
        when(repository.save(any(Goal.class))).thenAnswer(invocation -> invocation.getArgument(0));
    }

    @Test
    void activeGoalCanBePaused() {
        GoalResponse response = service.updateStatus(ownerId, goal.getId(), GoalStatus.PAUSED);

        assertEquals(GoalStatus.PAUSED, response.status());
        verify(repository).save(goal);
    }

    @Test
    void pausedGoalCanBeResumed() {
        goal.setStatus(GoalStatus.PAUSED);

        GoalResponse response = service.updateStatus(ownerId, goal.getId(), GoalStatus.ACTIVE);

        assertEquals(GoalStatus.ACTIVE, response.status());
        verify(repository).save(goal);
    }

    @Test
    void archivedGoalCannotBeReactivated() {
        goal.setStatus(GoalStatus.ARCHIVED);

        assertThrows(IllegalArgumentException.class,
                () -> service.updateStatus(ownerId, goal.getId(), GoalStatus.ACTIVE));

        verify(repository, never()).save(any(Goal.class));
    }

    @Test
    void anotherUserCannotChangeGoalStatus() {
        assertThrows(IllegalArgumentException.class,
                () -> service.updateStatus(UUID.randomUUID(), goal.getId(), GoalStatus.PAUSED));

        verify(repository, never()).save(any(Goal.class));
    }

    @Test
    void repeatingCurrentStatusIsIdempotent() {
        GoalResponse response = service.updateStatus(ownerId, goal.getId(), GoalStatus.ACTIVE);

        assertEquals(GoalStatus.ACTIVE, response.status());
        verify(repository, never()).save(any(Goal.class));
    }
}
