package com.calendarvoice.infrastructure.assistant;

import com.calendarvoice.AbstractUnitTest;
import com.calendarvoice.application.CancelAppointment;
import com.calendarvoice.application.DetectConflicts;
import com.calendarvoice.application.ListUpcomingAppointments;
import com.calendarvoice.application.RescheduleAppointment;
import com.calendarvoice.application.ScheduleAppointment;
import com.calendarvoice.domain.conversation.PerformedAction;
import com.calendarvoice.infrastructure.persistence.InMemoryAgenda;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class AgendaToolsTest extends AbstractUnitTest {

    InMemoryAgenda agenda = new InMemoryAgenda();
    DetectConflicts detectConflicts = new DetectConflicts(agenda);
    AgendaTools tools = new AgendaTools(
            new ScheduleAppointment(agenda, detectConflicts, () -> agenda),
            new RescheduleAppointment(agenda, detectConflicts, () -> agenda),
            new CancelAppointment(agenda),
            new ListUpcomingAppointments(agenda),
            detectConflicts);

    @Test
    void should_createAppointmentAndRecordAction_whenSlotIsFree() {
        String result = tools.createEvent("Mme Colette", "2026-06-16T15:00:00+02:00", 30, true, "Prise de sang", null);

        assertThat(result).contains("créé", "chaque semaine");
        assertThat(tools.performedActions())
                .extracting(PerformedAction::kind)
                .containsExactly(PerformedAction.Kind.APPOINTMENT_SCHEDULED);
        assertThat(agenda.within(
                java.time.ZonedDateTime.parse("2026-06-16T00:00:00+02:00"),
                java.time.ZonedDateTime.parse("2026-06-17T00:00:00+02:00"))).hasSize(1);
    }

    @Test
    void should_reportConflictWithoutAction_whenSlotIsTaken() {
        tools.createEvent("Mme Colette", "2026-06-16T15:00:00+02:00", 30, false, "Prise de sang", null);

        String result = tools.createEvent("Mr Martin", "2026-06-16T15:10:00+02:00", 30, false, "Pansement", null);

        assertThat(result).startsWith("CONFLIT").contains("Mme Colette");
        assertThat(tools.performedActions()).hasSize(1);
    }

    @Test
    void should_moveAppointment_byIdReturnedFromListing() {
        tools.createEvent("Mme Colette", "2026-06-16T15:00:00+02:00", 30, false, "Prise de sang", null);
        String listing = tools.listEvents("2026-06-16T00:00:00+02:00", "2026-06-17T00:00:00+02:00");
        String id = listing.substring(listing.indexOf("[id ") + 4, listing.indexOf("]"));

        String result = tools.moveEvent(id, "2026-06-17T10:00:00+02:00", 30);

        assertThat(result).contains("déplacé");
        assertThat(tools.performedActions())
                .extracting(PerformedAction::kind)
                .containsExactly(
                        PerformedAction.Kind.APPOINTMENT_SCHEDULED,
                        PerformedAction.Kind.APPOINTMENT_RESCHEDULED);
    }

    @Test
    void should_cancelAppointmentAndRecordAction_whenItExists() {
        tools.createEvent("Mme Colette", "2026-06-16T15:00:00+02:00", 30, false, "Prise de sang", null);
        String listing = tools.listEvents("2026-06-16T00:00:00+02:00", "2026-06-17T00:00:00+02:00");
        String id = listing.substring(listing.indexOf("[id ") + 4, listing.indexOf("]"));

        String result = tools.cancelEvent(id);

        assertThat(result).contains("annulé");
        assertThat(tools.performedActions())
                .extracting(PerformedAction::kind)
                .containsExactly(
                        PerformedAction.Kind.APPOINTMENT_SCHEDULED,
                        PerformedAction.Kind.APPOINTMENT_CANCELLED);
        assertThat(tools.listEvents("2026-06-16T00:00:00+02:00", "2026-06-17T00:00:00+02:00"))
                .isEqualTo("Aucun rendez-vous sur cette période.");
    }

    @Test
    void should_reportUnknownAppointment_whenCancellingMissingId() {
        assertThat(tools.cancelEvent("inconnu")).startsWith("ERREUR");
        assertThat(tools.performedActions()).isEmpty();
    }

    @Test
    void should_askForCareAct_whenMissingOnPatientAppointment() {
        String result = tools.createEvent("Mme Colette", "2026-06-16T15:00:00+02:00", 30, false, null, null);

        assertThat(result).startsWith("ERREUR").contains("acte");
        assertThat(tools.performedActions()).isEmpty();
    }

    @Test
    void should_confirmStoredAddress_withoutRepeatingIt() {
        String result = tools.createEvent(
                "Mme Colette", "2026-06-16T15:00:00+02:00", 30, false, "Prise de sang", "12 rue des Lilas, Toulon");

        assertThat(result).contains("adresse enregistrée");
        assertThat(result).doesNotContain("Lilas");
    }

    @Test
    void should_reportFreeSlot_whenNoConflict() {
        assertThat(tools.checkConflicts("2026-06-16T15:00:00+02:00", 30)).isEqualTo("Créneau libre.");
    }

    @Test
    void should_reportInvalidDate_insteadOfFailing() {
        assertThat(tools.createEvent("Tournée pharmacie", "mardi prochain", 30, false, null, null)).startsWith("ERREUR");
        assertThat(tools.performedActions()).isEmpty();
    }
}
