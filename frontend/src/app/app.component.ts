import { Component, OnInit, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Produit } from './produit';
import { ProduitService } from './produit.service';

@Component({
  selector: 'app-root',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './app.component.html',
  styleUrl: './app.component.css'
})
export class AppComponent implements OnInit {
  private readonly service = inject(ProduitService);

  produits: Produit[] = [];
  form: Produit = this.vide();
  editionId: number | null = null;
  valeurStock = 0;
  erreur = '';

  ngOnInit(): void { this.charger(); }

  vide(): Produit { return { nom: '', categorie: '', prix: 0, quantite: 0 }; }

  charger(): void {
    this.service.getAll().subscribe({
      next: data => { this.produits = data; this.erreur = ''; },
      error: () => this.erreur = 'Backend injoignable (verifier le conteneur Spring Boot)'
    });
    this.service.valeurStock().subscribe({ next: v => this.valeurStock = v.valeurStock, error: () => {} });
  }

  enregistrer(): void {
    const obs = this.editionId === null
      ? this.service.add(this.form)
      : this.service.update(this.editionId, this.form);
    obs.subscribe({
      next: () => { this.annuler(); this.charger(); },
      error: () => this.erreur = 'Donnees invalides (nom obligatoire, prix et quantite >= 0)'
    });
  }

  editer(p: Produit): void { this.editionId = p.id ?? null; this.form = { ...p }; }

  supprimer(p: Produit): void {
    if (p.id !== undefined && confirm('Supprimer ' + p.nom + ' ?')) {
      this.service.delete(p.id).subscribe(() => this.charger());
    }
  }

  annuler(): void { this.editionId = null; this.form = this.vide(); }
}
