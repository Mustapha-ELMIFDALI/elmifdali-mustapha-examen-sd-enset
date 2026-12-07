import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Api, errorOf } from '../services/api';

interface Msg { from: 'user' | 'bot'; text: string; }

@Component({
  selector: 'app-assistant',
  imports: [FormsModule],
  template: `
    <div class="card shadow-sm mx-auto" style="max-width: 860px">
      <div class="card-header fw-bold"><i class="bi bi-robot"></i> Assistant (lecture des beneficiaires et virements via MCP)</div>
      <div class="card-body chat-box">
        @for (m of messages(); track $index) {
          <div class="d-flex mb-2" [class.justify-content-end]="m.from === 'user'">
            <div class="msg" [class.msg-user]="m.from === 'user'" [class.msg-bot]="m.from === 'bot'">{{ m.text }}</div>
          </div>
        }
        @if (loading()) { <div class="text-muted small"><span class="spinner-border spinner-border-sm"></span> L'assistant reflechit...</div> }
      </div>
      <div class="card-footer">
        <form class="d-flex gap-2" (ngSubmit)="send()">
          <input class="form-control" [(ngModel)]="question" name="q" placeholder="Ex : quels virements sont en attente ?">
          <button class="btn btn-primary" [disabled]="loading()"><i class="bi bi-send"></i></button>
        </form>
      </div>
    </div>
  `
})
export class Assistant {
  private api = inject(Api);
  private conversation = crypto.randomUUID();
  messages = signal<Msg[]>([{ from: 'bot', text: 'Bonjour, je peux vous renseigner sur vos beneficiaires et vos virements.' }]);
  loading = signal(false);
  question = '';

  send() {
    const q = this.question.trim();
    if (!q) return;
    this.messages.update(m => [...m, { from: 'user', text: q }]);
    this.question = '';
    this.loading.set(true);
    this.api.chat(q, this.conversation).subscribe({
      next: r => { this.messages.update(m => [...m, { from: 'bot', text: r.answer }]); this.loading.set(false); },
      error: e => { this.messages.update(m => [...m, { from: 'bot', text: errorOf(e) }]); this.loading.set(false); }
    });
  }
}
