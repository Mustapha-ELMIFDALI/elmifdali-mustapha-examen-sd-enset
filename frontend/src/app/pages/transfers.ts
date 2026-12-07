import { Component, computed, inject, OnInit, signal } from '@angular/core';
import { DatePipe, DecimalPipe } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Api, Beneficiary, errorOf, Transfer } from '../services/api';

@Component({
  selector: 'app-transfers',
  imports: [FormsModule, DatePipe, DecimalPipe],
  template: `
    <div class="row g-4">
      <div class="col-lg-4">
        <div class="card shadow-sm">
          <div class="card-header fw-bold">Nouveau virement</div>
          <div class="card-body">
            <form (ngSubmit)="create()">
              <div class="mb-2"><label class="form-label">Beneficiaire</label>
                <select class="form-select" [(ngModel)]="form.beneficiaryId" name="beneficiaryId">
                  <option value="">-- choisir --</option>
                  @for (b of beneficiaries(); track b.id) { <option [value]="b.id">{{ b.nom }} {{ b.prenom }}</option> }
                </select></div>
              <div class="mb-2"><label class="form-label">RIB du compte debite</label>
                <input class="form-control font-monospace" [(ngModel)]="form.sourceRib" name="sourceRib"></div>
              <div class="mb-2"><label class="form-label">Montant (DH)</label>
                <input class="form-control" type="number" [(ngModel)]="form.amount" name="amount" min="100"></div>
              <div class="mb-2"><label class="form-label">Description</label>
                <input class="form-control" [(ngModel)]="form.description" name="description"></div>
              <div class="mb-3"><label class="form-label">Type</label>
                <select class="form-select" [(ngModel)]="form.type" name="type">
                  <option value="NORMAL">Normal</option><option value="INSTANTANE">Instantane</option>
                </select></div>
              @if (error()) { <div class="alert alert-danger py-2">{{ error() }}</div> }
              @if (message()) { <div class="alert alert-success py-2">{{ message() }}</div> }
              <button class="btn btn-primary" type="submit"><i class="bi bi-send"></i> Envoyer</button>
            </form>
          </div>
        </div>
      </div>
      <div class="col-lg-8">
        <div class="card shadow-sm">
          <div class="card-header d-flex justify-content-between align-items-center">
            <span class="fw-bold">Mes virements</span>
            <select class="form-select form-select-sm w-auto" [(ngModel)]="status" (change)="load()">
              <option value="">Tous les etats</option>
              <option>PENDING</option><option>EXECUTED</option><option>REJECTED</option><option>CANCELED</option>
            </select>
          </div>
          <table class="table table-hover mb-0 small">
            <thead><tr><th>Date</th><th>Beneficiaire</th><th>Description</th><th class="text-end">Montant</th><th>Type</th><th>Etat</th><th></th></tr></thead>
            <tbody>
              @for (t of transfers(); track t.id) {
                <tr>
                  <td>{{ t.date | date: 'dd/MM/yy HH:mm' }}</td>
                  <td>{{ names()[t.beneficiaryId] || '?' }}</td>
                  <td>{{ t.description }} @if (t.reason) { <div class="text-danger">{{ t.reason }}</div> }</td>
                  <td class="text-end">{{ t.amount | number: '1.2-2' }} DH</td>
                  <td>{{ t.type }}</td>
                  <td><span class="badge" [class]="badge(t.status)">{{ t.status }}</span></td>
                  <td class="text-end text-nowrap">
                    @if (t.status === 'PENDING') {
                      <button class="btn btn-sm btn-outline-success me-1" title="Executer" (click)="act(t, 'execute')"><i class="bi bi-check2"></i></button>
                      <button class="btn btn-sm btn-outline-danger me-1" title="Rejeter" (click)="act(t, 'reject')"><i class="bi bi-x-lg"></i></button>
                      <button class="btn btn-sm btn-outline-secondary" title="Annuler" (click)="act(t, 'cancel')"><i class="bi bi-slash-circle"></i></button>
                    }
                  </td>
                </tr>
              } @empty { <tr><td colspan="7" class="text-center text-muted py-4">Aucun virement</td></tr> }
            </tbody>
          </table>
        </div>
      </div>
    </div>
  `
})
export class Transfers implements OnInit {
  private api = inject(Api);
  transfers = signal<Transfer[]>([]);
  beneficiaries = signal<Beneficiary[]>([]);
  names = computed(() => Object.fromEntries(this.beneficiaries().map(b => [b.id, `${b.nom} ${b.prenom ?? ''}`.trim()])));
  error = signal('');
  message = signal('');
  status = '';
  form = this.empty();

  ngOnInit() {
    this.api.beneficiaries().subscribe(l => this.beneficiaries.set(l));
    this.load();
  }

  empty() { return { beneficiaryId: '', sourceRib: '', amount: 0, description: '', type: 'NORMAL' }; }
  load() { this.api.transfers(this.status).subscribe({ next: l => this.transfers.set(l), error: e => this.error.set(errorOf(e)) }); }

  create() {
    this.error.set(''); this.message.set('');
    this.api.createTransfer(this.form).subscribe({
      next: () => { this.message.set('Virement enregistre'); this.form = this.empty(); setTimeout(() => this.load(), 400); },
      error: e => this.error.set(errorOf(e))
    });
  }

  act(t: Transfer, action: 'execute' | 'cancel' | 'reject') {
    let reason: string | undefined;
    if (action === 'reject') {
      reason = prompt('Motif du rejet') ?? undefined;
      if (!reason) return;
    }
    this.api.changeStatus(t.id, action, reason).subscribe({
      next: () => setTimeout(() => this.load(), 400),
      error: e => this.error.set(errorOf(e))
    });
  }

  badge(s: string) {
    return { PENDING: 'bg-warning text-dark', EXECUTED: 'bg-success', REJECTED: 'bg-danger', CANCELED: 'bg-secondary' }[s] ?? '';
  }
}
