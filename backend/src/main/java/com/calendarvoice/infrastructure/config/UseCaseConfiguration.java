package com.calendarvoice.infrastructure.config;

import com.calendarvoice.application.CancelAppointment;
import com.calendarvoice.application.DetectConflicts;
import com.calendarvoice.application.HandleUserUtterance;
import com.calendarvoice.application.ListUpcomingAppointments;
import com.calendarvoice.application.RescheduleAppointment;
import com.calendarvoice.application.ScheduleAppointment;
import com.calendarvoice.application.SchedulingLock;
import com.calendarvoice.application.SynthesizeSpeech;
import com.calendarvoice.application.TranscribeSpeech;
import com.calendarvoice.domain.appointment.Agenda;
import com.calendarvoice.domain.conversation.SchedulingAssistant;
import com.calendarvoice.domain.conversation.SpeechSynthesizer;
import com.calendarvoice.domain.conversation.SpeechTranscriber;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Câblage Spring des use cases : la couche application reste sans annotation.
 */
@Configuration
public class UseCaseConfiguration {

    @Bean
    DetectConflicts detectConflicts(Agenda agenda) {
        return new DetectConflicts(agenda);
    }

    @Bean
    ScheduleAppointment scheduleAppointment(Agenda agenda, DetectConflicts detectConflicts, SchedulingLock lock) {
        return new ScheduleAppointment(agenda, detectConflicts, lock);
    }

    @Bean
    RescheduleAppointment rescheduleAppointment(Agenda agenda, DetectConflicts detectConflicts, SchedulingLock lock) {
        return new RescheduleAppointment(agenda, detectConflicts, lock);
    }

    @Bean
    CancelAppointment cancelAppointment(Agenda agenda) {
        return new CancelAppointment(agenda);
    }

    @Bean
    ListUpcomingAppointments listUpcomingAppointments(Agenda agenda) {
        return new ListUpcomingAppointments(agenda);
    }

    @Bean
    HandleUserUtterance handleUserUtterance(SchedulingAssistant assistant) {
        return new HandleUserUtterance(assistant);
    }

    @Bean
    TranscribeSpeech transcribeSpeech(SpeechTranscriber transcriber) {
        return new TranscribeSpeech(transcriber);
    }

    @Bean
    SynthesizeSpeech synthesizeSpeech(SpeechSynthesizer synthesizer) {
        return new SynthesizeSpeech(synthesizer);
    }
}
