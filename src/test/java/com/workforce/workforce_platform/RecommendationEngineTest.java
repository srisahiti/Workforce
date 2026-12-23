package com.workforce.workforce_platform;

import com.workforce.workforce_platform.model.*;
import com.workforce.workforce_platform.repository.EmployeeRepository;
import com.workforce.workforce_platform.repository.RecommendationRepository;
import com.workforce.workforce_platform.service.MLPredictionService;
import com.workforce.workforce_platform.service.RecommendationEngine;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class RecommendationEngineTest {

    private final EmployeeRepository employees = mock(EmployeeRepository.class);
    private final RecommendationRepository recommendations = mock(RecommendationRepository.class);
    private final MLPredictionService ml = mock(MLPredictionService.class);
    private final RecommendationEngine engine = new RecommendationEngine(employees, ml, recommendations);

    private final Project project = new Project(1, "Test Project", "AI",
            List.of(new Skill("Java", "Required"), new Skill("SQL", "Required")), 6);

    @BeforeEach
    void setUp() {
        when(employees.findAll()).thenReturn(List.of(
                new Employee(1, "Half", "AI", 2, 80, List.of(new Skill("Java", "Advanced"))),
                new Employee(2, "Full", "AI", 2, 80,
                        List.of(new Skill("java", "Advanced"), new Skill("SQL", "Advanced")))));
    }

    private void mlAnswers(Map<?, ?> answer) {
        doReturn(answer).when(ml).predict(anyInt(), anyDouble(), anyInt(), anyInt(),
                anyInt(), anyInt(), anyInt(), any(), anyDouble());
    }

    @Test
    void usesSkillsOnlyWhenMlIsDown() {
        mlAnswers(null);
        List<RecommendationResult> result = engine.rank(project);
        assertEquals("Full", result.get(0).getRecommendedEmployee());
        assertEquals(100, result.get(0).getSkillMatch(), 0.01);
        assertEquals(50, result.get(1).getSkillMatch(), 0.01);
    }

    @Test
    void combinesSkillAndMlScores() {
        mlAnswers(Map.of("suitable", true, "probability", 0.5));
        // 100 * 0.7 + 50 * 0.3
        assertEquals(85, engine.rank(project).get(0).getSkillMatch(), 0.01);
    }

    @Test
    void leavesOutUnsuitablePeople() {
        mlAnswers(Map.of("suitable", false, "probability", 0.1));
        assertTrue(engine.rank(project).isEmpty());
    }

    @Test
    void assignSavesTheChosenPerson() {
        mlAnswers(null);
        when(recommendations.save(any())).thenAnswer(call -> call.getArgument(0));
        assertEquals(1, engine.assign(project, 1).getEmployeeId());
        verify(recommendations).deleteAll(any());
    }

    @Test
    void assignRejectsUnknownEmployee() {
        mlAnswers(null);
        assertThrows(ResponseStatusException.class, () -> engine.assign(project, 99));
        verify(recommendations, never()).save(any());
    }
}