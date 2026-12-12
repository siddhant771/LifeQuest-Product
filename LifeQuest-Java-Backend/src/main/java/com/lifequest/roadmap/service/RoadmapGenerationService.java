package com.lifequest.roadmap.service;

import com.lifequest.assessment.repository.GoalAssessmentRepository;
import com.lifequest.goal.entity.Goal;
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
        Goal goal = goals.findById(goalId).filter(g -> g.getUserId().equals(userId))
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

        RoadmapPlan plan = planFor(goal.getCategory(), goal.getTitle());
        String level = assessment.getExperienceLevel();
        int hours = assessment.getHoursPerWeek();
        Roadmap roadmap = roadmaps.save(Roadmap.create(goalId,
                goal.getTitle() + " — Personal Growth Roadmap",
                "A " + plan.label() + " plan based on your " + level.toLowerCase() + " level and "
                        + hours + " available hours per week. Adjust weekly targets as you learn.",
                version, start, finish));

        for (int phase = 0; phase < plan.phaseTitles().length; phase++) {
            int phaseStartWeek = phase * totalWeeks / 3;
            int phaseEndWeek = (phase + 1) * totalWeeks / 3;
            LocalDate phaseStart = start.plusWeeks(phaseStartWeek);
            if (!phaseStart.isBefore(finish)) break;
            LocalDate phaseEnd = start.plusWeeks(phaseEndWeek).minusDays(1);
            if (phaseEnd.isAfter(finish)) phaseEnd = finish;
            Milestone milestone = milestones.save(Milestone.create(roadmap.getId(), plan.phaseTitles()[phase],
                    plan.phaseDescriptions()[phase], phase + 1, phaseStart, phaseEnd));
            for (int week = 1; week <= weeksPerPhase; week++) {
                LocalDate weekStart = phaseStart.plusWeeks(week - 1L);
                if (weekStart.isAfter(phaseEnd)) break;
                LocalDate weekEnd = weekStart.plusDays(6);
                if (weekEnd.isAfter(phaseEnd)) weekEnd = phaseEnd;
                String weeklyTitle = plan.weeklyTitles()[(week - 1) % plan.weeklyTitles().length];
                String weeklyDescription = "Spend about " + Math.max(1, hours)
                        + " hours this week on " + plan.focus()
                        + ". Finish the task, note what was difficult, and review your progress.";
                weeklyTargets.save(WeeklyTarget.create(milestone.getId(), weeklyTitle,
                        weeklyDescription, week, weekStart, weekEnd));
            }
        }
        return roadmap.getId();
    }

    private RoadmapPlan planFor(String category, String title) {
        String value = ((category == null ? "" : category) + " " + (title == null ? "" : title))
                .toLowerCase();

        if (containsAny(value, "upsc", "gate", "ssc", "bank", "exam", "academic", "study")) {
            return new RoadmapPlan("exam preparation", "syllabus coverage, revision, and practice tests",
                    new String[]{"Map the syllabus and build foundations", "Practice topics and strengthen weak areas", "Revise and measure exam readiness"},
                    new String[]{"Break the syllabus into small topics and study the basics.",
                            "Solve topic-wise questions and revise difficult concepts.",
                            "Take a timed practice test, review mistakes, and plan revision."},
                    new String[]{"Map the syllabus and set weekly study blocks", "Study core topics and make concise notes",
                            "Solve topic-wise questions and review errors", "Revise previous topics with active recall",
                            "Take a timed mock test and analyse the result"});
        }
        if (containsAny(value, "career", "technology", "tech", "software", "android", "java", "developer", "coding")) {
            return new RoadmapPlan("career development", "technical skills, practical projects, and interview preparation",
                    new String[]{"Strengthen technical foundations", "Build and improve a practical project", "Prepare to demonstrate your skills"},
                    new String[]{"Identify the core skills for your target role and close the biggest gaps.",
                            "Build a small working feature and test it end to end.",
                            "Polish the project, explain design decisions, and practise interview questions."},
                    new String[]{"Review fundamentals and identify skill gaps", "Practise core concepts with small exercises",
                            "Build one complete project feature", "Test, document, and improve the project",
                            "Practise explaining your work and solving interview problems"});
        }
        if (containsAny(value, "fitness", "health", "gym", "strength", "weight")) {
            return new RoadmapPlan("health and fitness", "consistent training, recovery, and sustainable habits",
                    new String[]{"Establish a safe and consistent routine", "Build strength and healthy habits", "Review progress and sustain the routine"},
                    new String[]{"Set a realistic baseline and create a routine you can repeat.",
                            "Progress gradually while protecting sleep, recovery, and nutrition.",
                            "Review consistency and adjust the routine to remain sustainable."},
                    new String[]{"Set a baseline and plan realistic sessions", "Build consistency with manageable sessions",
                            "Track recovery and adjust effort", "Review progress and improve one habit",
                            "Plan the next sustainable training block"});
        }
        return new RoadmapPlan("personal growth", "foundational learning, deliberate practice, and measurable habits",
                new String[]{"Set a clear foundation", "Practise consistently", "Review progress and make it sustainable"},
                new String[]{"Clarify the outcome and create a small repeatable routine.",
                        "Practise the most important actions and track consistency.",
                        "Review what worked, improve weak areas, and set the next milestone."},
                new String[]{"Define the outcome and plan small daily actions", "Build a repeatable routine",
                        "Practise the most important skill", "Review progress and remove obstacles",
                        "Reflect and plan the next week"});
    }

    private boolean containsAny(String value, String... terms) {
        for (String term : terms) {
            if (value.contains(term)) return true;
        }
        return false;
    }

    private record RoadmapPlan(String label, String focus, String[] phaseTitles,
            String[] phaseDescriptions, String[] weeklyTitles) {}
}
