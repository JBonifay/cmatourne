package com.calendarvoice.infrastructure.web;

import com.calendarvoice.application.HandleUserUtterance;
import com.calendarvoice.domain.conversation.AssistantReply;
import com.calendarvoice.domain.conversation.ConversationHistory;
import com.calendarvoice.domain.conversation.ConversationTurn;
import com.calendarvoice.domain.conversation.Speaker;
import com.calendarvoice.domain.conversation.Utterance;
import com.calendarvoice.infrastructure.web.dto.ConversationRequest;
import com.calendarvoice.infrastructure.web.dto.ConversationResponse;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/conversation")
public class ConversationController {

    private final HandleUserUtterance handleUserUtterance;

    public ConversationController(HandleUserUtterance handleUserUtterance) {
        this.handleUserUtterance = handleUserUtterance;
    }

    @PostMapping
    public ConversationResponse converse(@Valid @RequestBody ConversationRequest request) {
        AssistantReply reply = handleUserUtterance.execute(
                new Utterance(request.message()),
                toHistory(request.history()));
        return ConversationResponse.from(reply);
    }

    private ConversationHistory toHistory(List<ConversationRequest.TurnDto> turns) {
        if (turns == null) {
            return ConversationHistory.empty();
        }
        return new ConversationHistory(turns.stream()
                .map(turn -> new ConversationTurn(Speaker.valueOf(turn.speaker()), turn.text()))
                .toList());
    }
}
