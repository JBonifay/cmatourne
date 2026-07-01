package com.calendarvoice.domain.conversation;

/**
 * Port : l'assistant qui comprend la demande et agit sur l'agenda.
 */
public interface SchedulingAssistant {

    AssistantReply converse(Utterance utterance, ConversationHistory history);
}
