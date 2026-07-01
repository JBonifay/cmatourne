package com.calendarvoice.application;

/**
 * Port : moniteur rendant atomiques la détection de conflit et l'écriture.
 * Les agendas des utilisateurs étant indépendants, le verrou est porté par
 * l'adapter (global pour l'agenda partagé in-memory, par utilisateur pour Google).
 */
public interface SchedulingLock {

    Object forCurrentUser();
}
