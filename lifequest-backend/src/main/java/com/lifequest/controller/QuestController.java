package com.lifequest.controller;

import com.lifequest.dto.CreateQuestRequest;
import com.lifequest.dto.QuestCompletionResponse;
import com.lifequest.dto.QuestResponse;
import com.lifequest.entity.Quest;
import com.lifequest.entity.QuestCompletionEvent;
import com.lifequest.repository.UserRepository;
import com.lifequest.service.QuestService;
import com.lifequest.service.QuestCompletionService;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;

import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/quests")
public class QuestController {

    private final QuestService questService;
    private final QuestCompletionService completionService;
    private final UserRepository userRepository;

    public QuestController(
            QuestService questService,
            QuestCompletionService completionService,
            UserRepository userRepository) {

        this.questService = questService;
        this.completionService = completionService;
        this.userRepository = userRepository;
    }

    @GetMapping
    public List<QuestResponse> getMyQuests(
            @AuthenticationPrincipal UserDetails userDetails) {

        return questService.getQuestsByEmail(
                        userDetails.getUsername()
                )
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @PostMapping
    public QuestResponse createQuest(
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestBody CreateQuestRequest request) {

        Quest quest = questService.createQuestForUser(
                userDetails.getUsername(),
                request
        );

        return toResponse(quest);
    }

    @PostMapping("/{questId}/complete")
    public QuestCompletionResponse completeQuest(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable Long questId) {

        Long userId = userRepository
                .findByEmail(userDetails.getUsername())
                .orElseThrow(() ->
                        new RuntimeException("User not found"))
                .getId();

        QuestCompletionEvent event =
                completionService.completeQuest(userId, questId);

        return new QuestCompletionResponse(
                event.getId(),
                event.getUser().getId(),
                event.getQuest().getId(),
                event.getXpAwarded(),
                event.getCompletedAt()
        );
    }

    private QuestResponse toResponse(Quest quest) {

        return new QuestResponse(
                quest.getId(),
                quest.getUser().getId(),
                quest.getTitle(),
                quest.getXp(),
                quest.getDifficulty(),
                quest.isCompleted()
        );
    }
}