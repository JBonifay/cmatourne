export type Speaker = 'USER' | 'ASSISTANT';

export interface ChatMessage {
  speaker: Speaker;
  text: string;
}

export interface PerformedAction {
  kind: string;
  summary: string;
}

export interface ConversationResponse {
  reply: string;
  actions: PerformedAction[];
}

export interface Appointment {
  id: string;
  title: string;
  start: string;
  end: string;
  recurring: boolean;
}

export interface CurrentUser {
  authenticated: boolean;
  loginAvailable: boolean;
  email?: string;
  name?: string;
}

export interface CalendarInfo {
  id: string;
  name: string;
  primary: boolean;
  selected: boolean;
}

export interface BillingStatus {
  enabled: boolean;
  active: boolean;
}

export interface CheckoutSession {
  url: string;
}
