# CmaTournée 🍻

> **Assistant vocal de gestion de rendez-vous pour soignants libéraux.**
> On dicte un rendez-vous en langage naturel — *« Planifie la prise de sang de
> Madame Colette tous les mardis à 15 h »* — un agent LLM le structure, détecte
> les conflits d'agenda et l'écrit dans Google Calendar. Le tout en mains libres,
> à la voix, dans les deux sens (transcription + synthèse vocale).

<p>
  <img alt="Java 25" src="https://img.shields.io/badge/Java-25-orange">
  <img alt="Spring Boot 4" src="https://img.shields.io/badge/Spring%20Boot-4.1-6DB33F">
  <img alt="Spring AI" src="https://img.shields.io/badge/Spring%20AI-2.0-6DB33F">
  <img alt="Angular 22" src="https://img.shields.io/badge/Angular-22-DD0031">
  <img alt="Clean Architecture" src="https://img.shields.io/badge/Clean%20Architecture-ports%2Fadapters-blue">
</p>

> ℹ️ **Projet personnel / prototype.** Il a été mis en ligne sur `cmatourne.fr`
> mais le projet business est aujourd'hui arrêté. Je le publie comme **projet de
> portfolio** pour illustrer un travail fullstack + IA + architecture propre — pas
> comme un produit avec une base d'utilisateurs en production.

---

## Points techniques notables

### 🤖 Une boucle d'agent LLM avec *function calling* (Spring AI)

Le cœur du produit n'est pas un simple appel « prompt → réponse ». C'est une
**boucle d'agent** : le modèle reçoit la demande vocale transcrite, puis décide
lui-même quels **outils** appeler pour agir sur l'agenda. Les outils sont exposés
au LLM via le *function calling* de Spring AI :

| Outil exposé au modèle | Use case appelé |
|------------------------|-----------------|
| `createEvent`   | `ScheduleAppointment` |
| `moveEvent`     | `RescheduleAppointment` |
| `cancelEvent`   | `CancelAppointment` |
| `listEvents`    | `ListUpcomingAppointments` |
| `checkConflicts`| `DetectConflicts` |

Le modèle enchaîne les appels (vérifier les conflits → proposer un créneau →
créer l'événement) jusqu'à formuler une réponse en langage naturel, elle-même
resynthétisée en voix. Les outils sont de simples adaptateurs vers les use cases
du domaine (`infrastructure/assistant/AgendaTools.java`) : **le LLM ne connaît
jamais Google Calendar ni la persistance, seulement le domaine.**

### 🧩 Clean Architecture — IA et calendrier en ports/adapters **interchangeables par configuration**

C'est le point que je valorise le plus. Le domaine définit des **ports** (interfaces)
et ne dépend d'aucune techno. Chaque intégration externe est un **adapter**
branché — ou remplacé — par **une simple ligne de configuration**, sans toucher
une seule ligne de code métier :

| Port (domaine) | Adapters interchangeables | Sélecteur |
|----------------|---------------------------|-----------|
| `Agenda` | `InMemoryAgenda` · `GoogleCalendarAgenda` | `calendarvoice.agenda = in-memory \| google` |
| `SchedulingAssistant` | `SpringAiAssistant` (OpenAI · Mistral) | `spring.ai.model.chat = openai \| mistral` |
| `SpeechSynthesizer` | `OpenAiSpeechSynthesizer` · `ElevenLabsSpeechSynthesizer` | `calendarvoice.tts.provider = openai \| elevenlabs` |
| `SpeechTranscriber` | `MistralVoxtralTranscriber` | — |

Le câblage vit dans un seul fichier, `AdapterConfiguration.java`, via des beans
`@ConditionalOnProperty`. Conséquence concrète : on développe et on teste
**sans clé API et sans Google** (agenda en mémoire, assistant stubbé), et on
passe en prod en changeant la configuration — pas le code.

```java
@Bean
@ConditionalOnProperty(name = "calendarvoice.agenda", havingValue = "in-memory", matchIfMissing = true)
Agenda inMemoryAgenda() { return new InMemoryAgenda(); }
```

### 🧱 Fullstack moderne, de bout en bout

- **Backend** — **Java 25**, **Spring Boot 4.1**, **Spring AI 2.0**. Clean
  Architecture stricte (`domain/` → `application/` → `infrastructure/`),
  DDD (agrégat `Appointment`, Value Objects `TimeSlot`, `Address`, `CareAct`,
  `RecurrenceRule`…), OAuth2 (Google), aucune base de données (les rendez-vous
  vivent dans l'agenda de l'utilisateur).
- **Frontend** — **Angular 22** (standalone components, signals, Vitest). Capture
  micro, transcription côté serveur (marche sur tous les navigateurs, pas
  seulement Chrome) et restitution vocale via lecture d'un MP3.
- **Voix bidirectionnelle** — *speech-to-text* via Mistral **Voxtral** (hébergé
  en UE) et *text-to-speech* via OpenAI ou ElevenLabs, tous deux derrière le même
  port du domaine.

### 🚀 Déploiement & CI/CD

- **Docker** — images multi-stage `backend` + `frontend` (nginx), un seul port
  exposé (80), reverse proxy Traefik + TLS Let's Encrypt.
- **CI/CD trunk-based** — GitHub Actions : tests sur chaque pull request ;
  build + publication des images sur **GHCR** déclenchés **uniquement par un tag
  `vX.Y.Z`** (les merges sur `main` ne consomment pas de minutes CI).
- **Déploiement continu** — sur le serveur, **Watchtower** tire et redémarre
  automatiquement les images `:latest` à chaque nouvelle release. Pas de push SSH
  depuis la CI.

---

## Architecture (ports & adapters)

Le domaine est au centre et ne dépend de rien. Les adapters gravitent autour et
sont interchangeables par configuration.

```mermaid
flowchart LR
    subgraph FE["Frontend — Angular 22"]
      UI["🎙 UI vocale<br/>(micro + lecture MP3)"]
    end

    subgraph WEB["infrastructure/web — REST (Spring MVC)"]
      CTRL["Controllers<br/>Conversation · Transcription · Speech · Appointment"]
    end

    subgraph CORE["Domaine + Application (aucune dépendance techno)"]
      direction TB
      APP["Use cases<br/>Schedule · Reschedule · Cancel<br/>DetectConflicts · ListUpcoming"]
      DOM["Domaine (DDD)<br/>Agrégat Appointment<br/>VOs: TimeSlot, Address, CareAct, RecurrenceRule"]
      PORTS(["PORTS (interfaces)<br/>Agenda · SchedulingAssistant<br/>SpeechTranscriber · SpeechSynthesizer"])
      APP --> DOM
      DOM --- PORTS
    end

    subgraph LLM["Adapters LLM (interchangeables)"]
      ASSIST["SpringAiAssistant<br/>+ AgendaTools (function calling)"]
      OAI(["OpenAI"])
      MIS(["Mistral / Voxtral"])
      ELV(["ElevenLabs"])
      ASSIST --- OAI & MIS & ELV
    end

    subgraph CAL["Adapters Agenda (interchangeables)"]
      MEM["InMemoryAgenda<br/>(démo / tests)"]
      GCAL["GoogleCalendarAgenda<br/>(OAuth2, RRULE)"]
    end

    UI -->|REST /api| CTRL --> APP
    PORTS -. "spring.ai.model.chat<br/>calendarvoice.tts.provider" .-> ASSIST
    PORTS -. "calendarvoice.agenda" .-> MEM
    PORTS -. "calendarvoice.agenda" .-> GCAL
```

> La flèche en pointillés = « choisi par configuration ». Changer d'adapter LLM
> ou de calendrier ne touche jamais au domaine.

---

## Stack technique

| Couche | Technologies |
|--------|--------------|
| **Backend** | Java 25 · Spring Boot 4.1 · Spring AI 2.0 · Spring Security (OAuth2) · Maven |
| **IA** | Function calling (Spring AI) · OpenAI `gpt-4.1-mini` · Mistral `mistral-small-latest` · Voxtral (STT) · ElevenLabs / OpenAI TTS |
| **Frontend** | Angular 22 (standalone, signals) · TypeScript 6 · Vitest |
| **Intégrations** | Google Calendar API (OAuth2, RRULE) · Stripe (Checkout, abonnement) |
| **Infra** | Docker · nginx · Traefik · GitHub Actions · GHCR · Watchtower |
| **Architecture** | Clean Architecture (ports/adapters) · DDD · Value Objects · TDD |

---

## Démarrage local (dev)

Aucune clé API ni Google requis pour démarrer : par défaut l'agenda est **en
mémoire**, le paiement est **désactivé**, et l'assistant répond « indisponible »
tant qu'aucune clé LLM n'est configurée.

```bash
# 1. Configuration (optionnelle pour un premier lancement)
cp .env.example backend/.env          # puis renseignez OPENAI_API_KEY pour activer l'assistant

# 2. Backend — port 8080
cd backend && ./mvnw spring-boot:run

# 3. Frontend — port 4200 (proxy /api → :8080)
cd frontend && npm install && npm start
```

Ouvrir **http://localhost:4200/app**, cliquer sur le micro et parler.

### Tests

```bash
cd backend  && ./mvnw verify   # unit (sans Spring, adapters in-memory) + E2E (MockMvc)
cd frontend && npm test        # Vitest
```

### Activer Google Calendar / Stripe (optionnel)

Renseignez les variables correspondantes dans `backend/.env` (voir
[`.env.example`](./.env.example)) puis passez `CALENDARVOICE_AGENDA=google` et/ou
`CALENDARVOICE_BILLING=stripe`. Le client OAuth2 Google se crée sur
[console.cloud.google.com](https://console.cloud.google.com) (API Google Calendar
activée, scope `calendar.events`).

---

## Structure du projet

```
backend/src/main/java/com/calendarvoice/
├── domain/            # entités, VOs, PORTS (interfaces) — zéro dépendance techno
│   ├── appointment/   # agrégat Appointment, Agenda (port), TimeSlot, Address…
│   └── conversation/  # SchedulingAssistant, SpeechTranscriber/Synthesizer (ports)
├── application/       # use cases (un par intention métier)
└── infrastructure/    # ADAPTERS
    ├── assistant/     # SpringAiAssistant + AgendaTools (function calling), TTS/STT
    ├── google/        # GoogleCalendarAgenda (OAuth2)
    ├── persistence/   # InMemoryAgenda
    ├── billing/       # Stripe
    ├── config/        # AdapterConfiguration — le câblage par configuration
    └── web/           # controllers REST + DTOs
frontend/              # Angular 22
compose.yaml           # backend + frontend (nginx) + Watchtower
```
