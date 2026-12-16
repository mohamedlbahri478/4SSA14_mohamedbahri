import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Produit } from './produit';

@Injectable({ providedIn: 'root' })
export class ProduitService {
  // URL relative : en Docker, nginx redirige /api vers le backend Spring Boot
  private readonly api = '/api/produits';
  private readonly http = inject(HttpClient);

  getAll(): Observable<Produit[]> { return this.http.get<Produit[]>(this.api); }
  add(p: Produit): Observable<Produit> { return this.http.post<Produit>(this.api, p); }
  update(id: number, p: Produit): Observable<Produit> { return this.http.put<Produit>(`${this.api}/${id}`, p); }
  delete(id: number): Observable<void> { return this.http.delete<void>(`${this.api}/${id}`); }
  valeurStock(): Observable<{ valeurStock: number }> {
    return this.http.get<{ valeurStock: number }>(`${this.api}/stats/valeur-stock`);
  }
}
