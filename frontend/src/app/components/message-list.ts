import { Component, ElementRef, afterRenderEffect, input, viewChild } from '@angular/core';

import { ChatMessage } from '../models/types';

@Component({
  selector: 'app-message-list',
  templateUrl: './message-list.html',
  styleUrl: './message-list.css',
})
export class MessageList {
  readonly messages = input.required<ChatMessage[]>();

  private readonly bottom = viewChild.required<ElementRef<HTMLDivElement>>('bottom');

  constructor() {
    afterRenderEffect(() => {
      this.messages();
      this.bottom().nativeElement.scrollIntoView({ behavior: 'smooth' });
    });
  }
}
