package com.lifequest.roadmap.service;

import com.lifequest.assessment.repository.GoalAssessmentRepository;
import com.lifequest.goal.repository.GoalRepository;
import com.lifequest.milestone.entity.Milestone;
import com.lifequest.milestone.repository.MilestoneRepository;
import com.lifequest.roadmap.entity.Roadmap;
import com.lifequest.roadmap.repository.RoadmapRepository;
import com.lifequest.weeklytarget.entity.WeeklyTarget;
import com.lifequest.weeklytarget.repository.WeeklyTargetRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.UUID;

@Service
public class RoadmapGenerationService {
    private final GoalRepository goals;
    private final GoalAssessmentRepository assessments;
    private final RoadmapRepository roadmaps;
    private final MilestoneRepository milestones;
    private final WeeklyTargetRepository weeklyTargets;

    public RoadmapGenerationService(GoalRepository goals, GoalAssessmentRepository assessments,
            RoadmapRepository roadmaps, MilestoneRepository milestones,
            WeeklyTargetRepository weeklyTargets) {
        this.goals = goals;
        this.assessments = assessments;
        this.roadmaps = roadmaps;
        this.milestones = milestones;
        this.weeklyTargets = weeklyTargets;
    }

    @Transactional
    public UUID generate(UUID userId, UUID goalId) {
        var goal = goals.findById(goalId).filter(g -> g.getUserId().equals(userId))
                .orElseThrow(() -> new IllegalArgumentException("Goal not found"));
        var assessment = assessments.findByGoalIdAndUserIdOrderByCreatedAtDesc(goalId, userId)
                .stream().findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Complete an assessment before generating a roadmap"));

        LocalDate start = goal.getStartDate().isAfter(LocalDate.now()) ? goal.getStartDate() : LocalDate.now();
        LocalDate finish = assessment.getTargetDate() != null ? assessment.getTargetDate()
                : (goal.getTargetDate() != null ? goal.getTargetDate() : start.plusWeeks(12));
        if (!finish.isAfter(start)) finish = start.plusWeeks(3);
        int totalWeeks = (int) Math.max(3, Math.min(24, ChronoUnit.WEEKS.between(start, finish) + 1));
        int weeksPerPhase = (int) Math.ceil(totalWeeks / 3.0);
        int version = roadmaps.findTopByGoalIdOrderByVersionDesc(goalId).map(r -> r.getVersion() + 1).orElse(1);

        String level = assessment.getExperienceLevel();
        int hours = assessment.getHoursPerWeek();
        String focus = focusFor(goal.getCategory());
        String[] phaseTitles = {"Build the foundation", "Develop consistent practice", "Apply and demonstrate"};
        String[] phaseDescriptions = {
                "Learn the essential concepts and establish a sustainable routine.",
                "Build capability through structured weekly practice and feedback.",
                "Apply what you have learned and produce a measurable outcome."
        };
        Roadmap roadmap = roadmaps.save(Roadmap.create(goalId,
                goal.getTitle() + " — Personal Growth Roadmap", 
                "Deterministic starter plan based on your " + level.toLowerCase() + " assessment, " + hours
                        + " available hours per week, and " + focus + " focus. You can edit it as you learn.",
                version, start, finish));

        for (int phase = 0; phase < 3; phase++) {
            LocalDate phaseStart = start.plusWeeks((long) phase * weeksPerPhase);
            if (!phaseStart.isBefore(finish)) break;
            LocalDate phaseEnd = phaseStart.plusWeeks(weeksPerPhase).minusDays(1);
            if (phaseEnd.isAfter(finish)) phaseEnd = finish;
            Milestone milestone = milestones.save(Milestone.create(roadmap.getId(), phaseTitles[phase],
                    phaseDescriptions[phase] + " Focus area: " + focus + ".", phase + 1, phaseStart, phaseEnd));
            for (int week = 1; week <= weeksPerPhase; week++) {
                LocalDate weekStart = phaseStart.plusWeeks(week - 1L);
                if (weekStart.isAfter(phaseEnd)) break;
                LocalDate weekEnd = weekStart.plusDays(6);
                if (weekEnd.isAfter(phaseEnd)) weekEnd = phaseEnd;
                String weeklyTitle = switch (week) {
                    case 1 -> "Understand and plan the key basics";
                    case 2 -> "Practice the core skill";
                    case 3 -> "Complete a small practical challenge";
                    default -> "Review progress and improve weak areas";
                };
                String weeklyDescription = "Allocate approximately " + Math.max(1, hours) +
                        " hours this week to " + focus + ". Keep sessions short and record what you learn.";
                weeklyTargets.save(WeeklyTarget.create(milestone.getId(), weeklyTitle,
                        weeklyDescription, week, weekStart, weekEnd));
            }
        }
        return roadmap.getId();
    }

    private String focusFor(String category) {
        String value = category == null ? "" : category.toLowerCase();
        if (value.contains("fitness") || value.contains("health")) return "fitness, recovery, and habit consistency";
        if (value.contains("exam") || value.contains("academic") || value.contains("study")) return "concept learning, revision, and practice tests";
        if (value.contains("career") || value.contains("technology") || value.contains("tech")) return "technical fundamentals, projects, and interview practice";
        if (value.contains("sport")) return "fundamentals, deliberate drills, and performance review";
        return "foundational learning, deliberate practice, and measurable outcomes";
    }
}
