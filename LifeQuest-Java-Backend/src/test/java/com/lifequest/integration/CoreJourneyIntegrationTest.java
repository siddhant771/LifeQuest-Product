package com.lifequest.integration;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.context.TestPropertySource;

import java.time.LocalDate;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@TestPropertySource(properties = "lifequest.review.key=test-review-key")
class CoreJourneyIntegrationTest {
    @Autowired MockMvc mvc;
    @Autowired ObjectMapper json;
    @Test
    void registeredUserCanCompleteGoalProofAndEarnProgress() throws Exception {
        String email = "journey-" + UUID.randomUUID() + "@example.com";
        String password = "LifeQuest-test-123";

        mvc.perform(post("/api/v1/auth/register").contentType(MediaType.APPLICATION_JSON)
                        .content(json.writeValueAsString(new RegisterBody("Journey Tester", email, password))))
                .andExpect(status().isCreated());

        JsonNode login = body(mvc.perform(post("/api/v1/auth/login").contentType(MediaType.APPLICATION_JSON)
                .content(json.writeValueAsString(new LoginBody(email, password))))
                .andExpect(status().isOk()).andReturn());
        String token = login.get("accessToken").asText();
        assertFalse(token.isBlank());

        JsonNode createdProfile = body(mvc.perform(post("/api/v1/users/me/profile").header("Authorization", bearer(token)))
                .andExpect(status().isCreated()).andReturn());
        assertFalse(createdProfile.get("onboardingCompleted").asBoolean());
        JsonNode completedProfile = body(mvc.perform(put("/api/v1/users/me/profile")
                        .header("Authorization", bearer(token)).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"bio\":\"Preparing for an exam\",\"timezone\":\"Asia/Kolkata\"}"))
                .andExpect(status().isOk()).andReturn());
        assertTrue(completedProfile.get("onboardingCompleted").asBoolean());

        LocalDate today = LocalDate.now();
        LocalDate target = today.plusDays(35);
        JsonNode goal = body(mvc.perform(post("/api/v1/goals").header("Authorization", bearer(token))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json.writeValueAsString(new GoalBody("Prepare for GATE", "Study plan", "GATE",
                                "BEGINNER", "Complete core subjects", today, target, 60))))
                .andExpect(status().isCreated()).andReturn());
        String goalId = goal.get("id").asText();

        String otherEmail = "other-" + UUID.randomUUID() + "@example.com";
        mvc.perform(post("/api/v1/auth/register").contentType(MediaType.APPLICATION_JSON)
                        .content(json.writeValueAsString(new RegisterBody("Other User", otherEmail, password))))
                .andExpect(status().isCreated());
        JsonNode otherLogin = body(mvc.perform(post("/api/v1/auth/login").contentType(MediaType.APPLICATION_JSON)
                .content(json.writeValueAsString(new LoginBody(otherEmail, password))))
                .andExpect(status().isOk()).andReturn());
        mvc.perform(get("/api/v1/goals/{goalId}", goalId)
                        .header("Authorization", bearer(otherLogin.get("accessToken").asText())))
                .andExpect(status().isBadRequest());

        mvc.perform(post("/api/v1/goals/{goalId}/assessments", goalId).header("Authorization", bearer(token))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json.writeValueAsString(new AssessmentBody(2, 7, "BEGINNER", "Starting from basics", target))))
                .andExpect(status().isCreated());

        JsonNode roadmaps = body(mvc.perform(post("/api/v1/roadmaps/generate/{goalId}", goalId)
                        .header("Authorization", bearer(token)))
                .andExpect(status().isCreated()).andReturn());
        assertTrue(roadmaps.isArray() && !roadmaps.isEmpty());
        String roadmapId = roadmaps.get(0).get("id").asText();

        JsonNode milestones = body(mvc.perform(get("/api/v1/milestones/roadmap/{roadmapId}", roadmapId)
                        .header("Authorization", bearer(token)))
                .andExpect(status().isOk()).andReturn());
        assertTrue(milestones.isArray() && !milestones.isEmpty());
        String milestoneId = milestones.get(0).get("id").asText();
        JsonNode weeklyTargets = body(mvc.perform(get("/api/v1/weekly-targets/milestone/{milestoneId}", milestoneId)
                        .header("Authorization", bearer(token)))
                .andExpect(status().isOk()).andReturn());
        assertTrue(weeklyTargets.isArray() && !weeklyTargets.isEmpty());

        JsonNode mission = body(mvc.perform(post("/api/v1/missions").header("Authorization", bearer(token))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json.writeValueAsString(new MissionBody(goalId, weeklyTargets.get(0).get("id").asText(),
                                "Solve one practice set", "Complete and review the questions", "DAILY", "EASY", 30,
                                today, today, 25))))
                .andExpect(status().isCreated()).andReturn());
        String missionId = mission.get("id").asText();

        mvc.perform(patch("/api/v1/missions/{missionId}/status", missionId)
                        .header("Authorization", bearer(token)).param("status", "IN_PROGRESS"))
                .andExpect(status().isOk());

        JsonNode proof = body(mvc.perform(post("/api/v1/missions/{missionId}/proofs", missionId)
                        .header("Authorization", bearer(token)).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"evidenceType\":\"TEXT\",\"evidenceContent\":\"Finished practice set and reviewed mistakes\"}"))
                .andExpect(status().isCreated()).andReturn());
        String proofId = proof.get("id").asText();

        mvc.perform(post("/api/v1/proofs/{proofId}/review", proofId)
                        .header("Authorization", bearer(token)).header("X-LifeQuest-Review-Key", "test-review-key")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"approved\":true,\"reviewNote\":\"Verified\"}"))
                .andExpect(status().isOk());

        JsonNode progress = body(mvc.perform(get("/api/v1/progress/summary").header("Authorization", bearer(token)))
                .andExpect(status().isOk()).andReturn());
        assertEquals(25, progress.get("totalXp").asInt());
        assertEquals(1, progress.get("verifiedMissions").asInt());
        assertTrue(body(mvc.perform(get("/api/v1/achievements").header("Authorization", bearer(token)))
                .andExpect(status().isOk()).andReturn()).toString().contains("\"unlocked\":true"));
    }

    private JsonNode body(MvcResult result) throws Exception {
        return json.readTree(result.getResponse().getContentAsString());
    }

    private String bearer(String token) { return "Bearer " + token; }

    private record RegisterBody(String displayName, String email, String password) {}
    private record LoginBody(String email, String password) {}
    private record GoalBody(String title, String description, String category, String currentLevel,
                            String targetOutcome, LocalDate startDate, LocalDate targetDate, int dailyMinutes) {}
    private record AssessmentBody(int confidenceLevel, int hoursPerWeek, String experienceLevel,
                                  String baselineNotes, LocalDate targetDate) {}
    private record MissionBody(String goalId, String weeklyTargetId, String title, String description,
                               String missionType, String difficulty, int estimatedMinutes,
                               LocalDate scheduledDate, LocalDate dueDate, int xpReward) {}
}

