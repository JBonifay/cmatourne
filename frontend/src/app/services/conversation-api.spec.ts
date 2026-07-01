import { provideHttpClient, withFetch } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';

import { ConversationApi, SubscriptionRequiredError } from './conversation-api';

describe('ConversationApi', () => {
  let httpTesting: HttpTestingController;
  let api: ConversationApi;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideHttpClient(withFetch()), provideHttpClientTesting()],
    });
    httpTesting = TestBed.inject(HttpTestingController);
    api = TestBed.inject(ConversationApi);
  });

  afterEach(() => {
    httpTesting.verify();
  });

  it('should raise a SubscriptionRequiredError when the backend answers 402', () => {
    let received: unknown = null;
    api.sendMessage('Planifie un rendez-vous', []).subscribe({
      error: (sendError: unknown) => {
        received = sendError;
      },
    });

    httpTesting
      .expectOne('/api/conversation')
      .flush('', { status: 402, statusText: 'Payment Required' });

    expect(received).toBeInstanceOf(SubscriptionRequiredError);
  });

  it('should raise a generic error for other failures', () => {
    let received: unknown = null;
    api.sendMessage('Planifie un rendez-vous', []).subscribe({
      error: (sendError: unknown) => {
        received = sendError;
      },
    });

    httpTesting
      .expectOne('/api/conversation')
      .flush('', { status: 500, statusText: 'Internal Server Error' });

    expect(received).toBeInstanceOf(Error);
    expect(received).not.toBeInstanceOf(SubscriptionRequiredError);
  });
});
