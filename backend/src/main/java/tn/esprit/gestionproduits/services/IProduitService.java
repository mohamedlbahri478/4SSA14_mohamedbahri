package tn.esprit.gestionproduits.services;

import tn.esprit.gestionproduits.entities.Produit;

import java.util.List;

public interface IProduitService {
    List<Produit> getAll();
    Produit getById(Long id);
    List<Produit> getByCategorie(String categorie);
    Produit add(Produit produit);
    Produit update(Long id, Produit produit);
    void delete(Long id);
    double valeurStock();
}
