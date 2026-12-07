import { Component, inject, OnInit, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Api, Beneficiary, errorOf } from '../services/api';

@Component({
  selector: 'app-beneficiaries',
  imports: [FormsModule],
  template: `
    <div class="row g-4">
      <div class="col-lg-4">
        <div class="card shadow-sm">
          <div class="card-header fw-bold">{{ form.id ? 'Modifier' : 'Nouveau' }} beneficiaire</div>
          <div class="card-body">
            <form (ngSubmit)="save()">
              <div class="mb-2">
                <label class="form-label">Type de personne</label>
                <select class="form-select" [(ngModel)]="form.type" name="type">
                  <option value="PHYSIQUE">Physique</option>
                  <option value="MORALE">Morale</option>
                </select>
              </div>
              <div class="mb-2"><label class="form-label">Nom</label>
                <input class="form-control" [(ngModel)]="form.nom" name="nom" required></div>
              <div class="mb-2"><label class="form-label">Prenom</label>
                <input class="form-control" [(ngModel)]="form.prenom" name="prenom" [disabled]="form.type === 'MORALE'"></div>
              <div class="mb-3"><label class="form-label">RIB (24 chiffres)</label>
                <input class="form-control font-monospace" [(ngModel)]="form.rib" name="rib" maxlength="30"></div>
              @if (error()) { <div class="alert alert-danger py-2">{{ error() }}</div> }
              @if (message()) { <div class="alert alert-success py-2">{{ message() }}</div> }
              <button class="btn btn-primary" type="submit"><i class="bi bi-check-lg"></i> Enregistrer</button>
              @if (form.id) { <button class="btn btn-link" type="button" (click)="reset()">Annuler</button> }
            </form>
          </div>
        </div>
      </div>
      <div class="col-lg-8">
        <div class="card shadow-sm">
          <div class="card-header d-flex justify-content-between align-items-center">
            <span class="fw-bold">Mes beneficiaires</span>
            <input class="form-control form-control-sm w-50" placeholder="Rechercher par nom..." [(ngModel)]="keyword" (input)="load()">
          </div>
          <table class="table table-hover mb-0">
            <thead><tr><th>Nom</th><th>Prenom</th><th>RIB</th><th>Type</th><th></th></tr></thead>
            <tbody>
              @for (b of list(); track b.id) {
                <tr>
                  <td>{{ b.nom }}</td><td>{{ b.prenom || '-' }}</td>
                  <td class="font-monospace small">{{ b.rib }}</td>
                  <td><span class="badge" [class.bg-info]="b.type === 'PHYSIQUE'" [class.bg-secondary]="b.type === 'MORALE'">{{ b.type }}</span></td>
                  <td class="text-end">
                    <button class="btn btn-sm btn-outline-primary me-1" (click)="edit(b)"><i class="bi bi-pencil"></i></button>
                    <button class="btn btn-sm btn-outline-danger" (click)="remove(b)"><i class="bi bi-trash"></i></button>
                  </td>
                </tr>
              } @empty { <tr><td colspan="5" class="text-center text-muted py-4">Aucun beneficiaire</td></tr> }
            </tbody>
          </table>
        </div>
      </div>
    </div>
  `
})
export class Beneficiaries implements OnInit {
  private api = inject(Api);
  list = signal<Beneficiary[]>([]);
  error = signal('');
  message = signal('');
  keyword = '';
  form: Beneficiary = this.empty();

  ngOnInit() { this.load(); }

  empty(): Beneficiary { return { nom: '', prenom: '', rib: '', type: 'PHYSIQUE' }; }
  load() { this.api.beneficiaries(this.keyword).subscribe({ next: l => this.list.set(l), error: e => this.error.set(errorOf(e)) }); }
  reset() { this.form = this.empty(); }
  edit(b: Beneficiary) { this.form = { ...b }; this.error.set(''); this.message.set(''); }

  save() {
    this.error.set(''); this.message.set('');
    this.api.saveBeneficiary(this.form).subscribe({
      next: () => { this.message.set('Beneficiaire enregistre'); this.reset(); setTimeout(() => this.load(), 400); },
      error: e => this.error.set(errorOf(e))
    });
  }

  remove(b: Beneficiary) {
    if (!confirm(`Supprimer ${b.nom} ?`)) return;
    this.api.deleteBeneficiary(b.id!).subscribe({ next: () => setTimeout(() => this.load(), 400), error: e => this.error.set(errorOf(e)) });
  }
}
