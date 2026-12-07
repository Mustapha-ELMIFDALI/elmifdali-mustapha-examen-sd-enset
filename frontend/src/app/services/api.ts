import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';

export const API = 'http://localhost:9999/api';

export interface Beneficiary { id?: string; nom: string; prenom?: string; rib: string; type: 'PHYSIQUE' | 'MORALE'; }
export interface Transfer {
  id: string; beneficiaryId: string; sourceRib: string; amount: number; description: string; date: string;
  type: 'NORMAL' | 'INSTANTANE'; status: 'PENDING' | 'EXECUTED' | 'REJECTED' | 'CANCELED'; reason?: string;
}

@Injectable({ providedIn: 'root' })
export class Api {
  private http = inject(HttpClient);

  beneficiaries(keyword = '') { return this.http.get<Beneficiary[]>(`${API}/beneficiaries`, { params: keyword ? { keyword } : {} }); }
  saveBeneficiary(b: Beneficiary) {
    return b.id ? this.http.put(`${API}/beneficiaries/${b.id}`, b) : this.http.post(`${API}/beneficiaries`, b);
  }
  deleteBeneficiary(id: string) { return this.http.delete(`${API}/beneficiaries/${id}`); }

  transfers(status = '') { return this.http.get<Transfer[]>(`${API}/transfers`, { params: status ? { status } : {} }); }
  createTransfer(t: any) { return this.http.post(`${API}/transfers`, t); }
  changeStatus(id: string, action: 'execute' | 'cancel' | 'reject', reason?: string) {
    return this.http.put(`${API}/transfers/${id}/${action}`, action === 'reject' ? { reason } : {});
  }

  chat(message: string, conversationId: string) {
    return this.http.post<{ answer: string }>(`${API}/chat`, { message, conversationId });
  }
}

export function errorOf(e: any): string {
  return e?.error?.error ?? 'Service indisponible';
}
