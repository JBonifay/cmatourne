import { Routes } from '@angular/router';

import { authGuard } from './guards/auth.guard';

export const routes: Routes = [
  {
    path: '',
    pathMatch: 'full',
    title: 'CmaTournée — Gérez votre tournée à la voix',
    loadComponent: () => import('./pages/landing/landing-page').then((m) => m.LandingPage),
  },
  {
    path: 'app',
    title: 'CmaTournée',
    canActivate: [authGuard],
    loadComponent: () => import('./pages/voice-chat/voice-chat-page').then((m) => m.VoiceChatPage),
  },
  {
    path: 'confidentialite',
    title: 'CmaTournée — Politique de confidentialité',
    loadComponent: () => import('./pages/legal/privacy-page').then((m) => m.PrivacyPage),
  },
  {
    path: 'conditions',
    title: "CmaTournée — Conditions d'utilisation",
    loadComponent: () => import('./pages/legal/terms-page').then((m) => m.TermsPage),
  },
  { path: '**', redirectTo: 'app' },
];
