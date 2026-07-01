package com.calendarvoice.infrastructure.assistant;

import com.calendarvoice.application.CancelAppointment;
import com.calendarvoice.application.DetectConflicts;
import com.calendarvoice.application.ListUpcomingAppointments;
import com.calendarvoice.application.RescheduleAppointment;
import com.calendarvoice.application.ScheduleAppointment;
import com.calendarvoice.domain.appointment.Appointment;
import com.calendarvoice.domain.appointment.Address;
import com.calendarvoice.domain.appointment.AppointmentId;
import com.calendarvoice.domain.appointment.CareAct;
import com.calendarvoice.domain.appointment.AppointmentNotFoundException;
import com.calendarvoice.domain.appointment.EventTitle;
import com.calendarvoice.domain.appointment.RecurrenceRule;
import com.calendarvoice.domain.appointment.ScheduleConflict;
import com.calendarvoice.domain.appointment.ScheduleConflictException;
import com.calendarvoice.domain.appointment.TimeSlot;
import com.calendarvoice.domain.conversation.PerformedAction;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;

import java.time.Duration;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

/**
 * Outils exposés au LLM : chaque méthode délègue à un use case.
 * Une instance par tour de conversation — elle collecte les actions réellement effectuées.
 */
public class AgendaTools {

    private static final DateTimeFormatter FRENCH_DATETIME =
            DateTimeFormatter.ofPattern("EEEE d MMMM 'à' HH:mm", Locale.FRENCH);

    private final ScheduleAppointment scheduleAppointment;
    private final RescheduleAppointment rescheduleAppointment;
    private final CancelAppointment cancelAppointment;
    private final ListUpcomingAppointments listUpcomingAppointments;
    private final DetectConflicts detectConflicts;
    private final List<PerformedAction> performedActions = new ArrayList<>();

    public AgendaTools(ScheduleAppointment scheduleAppointment,
                       RescheduleAppointment rescheduleAppointment,
                       CancelAppointment cancelAppointment,
                       ListUpcomingAppointments listUpcomingAppointments,
                       DetectConflicts detectConflicts) {
        this.scheduleAppointment = scheduleAppointment;
        this.rescheduleAppointment = rescheduleAppointment;
        this.cancelAppointment = cancelAppointment;
        this.listUpcomingAppointments = listUpcomingAppointments;
        this.detectConflicts = detectConflicts;
    }

    @Tool(description = "Crée un rendez-vous dans l'agenda. Pour un patient : titre « Mr Nom » ou « Mme Nom », "
            + "acte à effectuer obligatoire. Retourne l'identifiant créé ou la liste des conflits.")
    public String createEvent(
            @ToolParam(description = "Titre : « Mr Nom » ou « Mme Nom » pour un patient (ex : Mme Colette)") String title,
            @ToolParam(description = "Début au format ISO-8601 avec offset, ex : 2026-06-16T15:00:00+02:00") String startIso,
            @ToolParam(description = "Durée en minutes") int durationMinutes,
            @ToolParam(description = "true si le rendez-vous se répète chaque semaine à ce créneau", required = false) Boolean weekly,
            @ToolParam(description = "Acte à effectuer (prise de sang, pansement...), obligatoire pour un patient", required = false) String careAct,
            @ToolParam(description = "Adresse du patient si elle a été donnée", required = false) String address) {
        boolean patient = isPatientTitle(title);
        if (patient && (careAct == null || careAct.isBlank())) {
            return "ERREUR : l'acte à effectuer est obligatoire pour un rendez-vous patient. "
                    + "Demande à l'utilisateur quel soin réaliser avant de créer.";
        }
        try {
            TimeSlot slot = slot(startIso, durationMinutes);
            boolean recurring = Boolean.TRUE.equals(weekly);
            Appointment appointment = scheduleAppointment.execute(
                    new EventTitle(title), slot,
                    recurring ? RecurrenceRule.weekly() : null,
                    careAct == null || careAct.isBlank() ? null : new CareAct(careAct),
                    address == null || address.isBlank() ? null : new Address(address));
            performedActions.add(new PerformedAction(
                    PerformedAction.Kind.APPOINTMENT_SCHEDULED,
                    "%s — %s%s".formatted(title, french(slot.start()), recurring ? " (chaque semaine)" : "")));
            return "Rendez-vous créé (id %s) le %s%s%s."
                    .formatted(appointment.id().value(), french(slot.start()),
                            recurring ? ", répété chaque semaine" : "",
                            appointment.address().isPresent() ? ", adresse enregistrée" : "");
        } catch (ScheduleConflictException e) {
            return conflictReport(e.conflicts());
        } catch (DateTimeParseException e) {
            return "ERREUR : date de début invalide, attendu ISO-8601 avec offset (ex : 2026-06-16T15:00:00+02:00).";
        }
    }

    private static boolean isPatientTitle(String title) {
        String normalized = title == null ? "" : title.strip().toLowerCase(Locale.ROOT);
        return normalized.startsWith("mr ") || normalized.startsWith("mme ")
                || normalized.startsWith("m. ") || normalized.startsWith("monsieur ")
                || normalized.startsWith("madame ");
    }

    @Tool(description = "Déplace un rendez-vous existant vers un nouveau créneau. Utilise listEvents pour trouver son identifiant.")
    public String moveEvent(
            @ToolParam(description = "Identifiant du rendez-vous à déplacer") String eventId,
            @ToolParam(description = "Nouveau début au format ISO-8601 avec offset") String newStartIso,
            @ToolParam(description = "Durée en minutes") int durationMinutes) {
        try {
            TimeSlot newSlot = slot(newStartIso, durationMinutes);
            Appointment appointment = rescheduleAppointment.execute(AppointmentId.fromString(eventId), newSlot);
            performedActions.add(new PerformedAction(
                    PerformedAction.Kind.APPOINTMENT_RESCHEDULED,
                    "%s — déplacé au %s".formatted(appointment.title().value(), french(newSlot.start()))));
            return "Rendez-vous « %s » déplacé au %s."
                    .formatted(appointment.title().value(), french(newSlot.start()));
        } catch (ScheduleConflictException e) {
            return conflictReport(e.conflicts());
        } catch (AppointmentNotFoundException e) {
            return "ERREUR : aucun rendez-vous avec l'identifiant " + eventId + ".";
        } catch (DateTimeParseException e) {
            return "ERREUR : date invalide, attendu ISO-8601 avec offset.";
        }
    }

    @Tool(description = "Liste les rendez-vous de l'agenda entre deux dates, avec leurs identifiants.")
    public String listEvents(
            @ToolParam(description = "Début de période, ISO-8601 avec offset") String fromIso,
            @ToolParam(description = "Fin de période, ISO-8601 avec offset") String toIso) {
        try {
            var upcoming = listUpcomingAppointments.execute(ZonedDateTime.parse(fromIso), ZonedDateTime.parse(toIso));
            if (upcoming.isEmpty()) {
                return "Aucun rendez-vous sur cette période.";
            }
            return upcoming.stream()
                    .map(u -> "- [id %s] %s — %s%s%s".formatted(
                            u.appointment().id().value(),
                            u.appointment().title().value(),
                            french(u.nextOccurrence().start()),
                            careNote(u.appointment()),
                            seriesNote(u.appointment())))
                    .collect(Collectors.joining("\n"));
        } catch (DateTimeParseException e) {
            return "ERREUR : période invalide, attendu ISO-8601 avec offset.";
        }
    }

    @Tool(description = "Annule (supprime) un rendez-vous. Avec un id de série, annule TOUTE la série récurrente ; avec un id d'occurrence, seulement cette occurrence.")
    public String cancelEvent(
            @ToolParam(description = "Identifiant du rendez-vous ou de la série à annuler (obtenu via listEvents)") String eventId) {
        try {
            Appointment cancelled = cancelAppointment.execute(AppointmentId.fromString(eventId));
            performedActions.add(new PerformedAction(
                    PerformedAction.Kind.APPOINTMENT_CANCELLED,
                    "%s — annulé".formatted(cancelled.title().value())));
            return "Rendez-vous « %s » annulé%s."
                    .formatted(cancelled.title().value(),
                            cancelled.recurrence().isPresent() ? " (toute la série)" : "");
        } catch (AppointmentNotFoundException e) {
            return "ERREUR : aucun rendez-vous avec l'identifiant " + eventId + ".";
        }
    }

    @Tool(description = "Vérifie si un créneau est libre avant de proposer ou créer un rendez-vous.")
    public String checkConflicts(
            @ToolParam(description = "Début du créneau, ISO-8601 avec offset") String startIso,
            @ToolParam(description = "Durée en minutes") int durationMinutes) {
        try {
            List<ScheduleConflict> conflicts = detectConflicts.execute(slot(startIso, durationMinutes));
            return conflicts.isEmpty() ? "Créneau libre." : conflictReport(conflicts);
        } catch (DateTimeParseException e) {
            return "ERREUR : date invalide, attendu ISO-8601 avec offset.";
        }
    }

    public List<PerformedAction> performedActions() {
        return List.copyOf(performedActions);
    }

    private static TimeSlot slot(String startIso, int durationMinutes) {
        return new TimeSlot(ZonedDateTime.parse(startIso), Duration.ofMinutes(durationMinutes));
    }

    private static String french(ZonedDateTime moment) {
        return FRENCH_DATETIME.format(moment);
    }

    private static String careNote(Appointment appointment) {
        return appointment.careAct()
                .map(act -> " — acte : " + act.value())
                .orElse("");
    }

    private static String seriesNote(Appointment appointment) {
        if (appointment.recurrence().isPresent()) {
            return " (série récurrente : cet id déplace/annule TOUTE la série)";
        }
        return appointment.seriesId()
                .map(seriesId -> " (occurrence d'une série — id de série pour agir sur TOUTE la série : %s)"
                        .formatted(seriesId.value()))
                .orElse("");
    }

    private static String conflictReport(List<ScheduleConflict> conflicts) {
        return "CONFLIT avec :\n" + conflicts.stream()
                .map(c -> "- %s le %s".formatted(c.title().value(), french(c.slot().start())))
                .collect(Collectors.joining("\n"))
                + "\nPropose d'autres créneaux proches à l'utilisateur.";
    }
}
