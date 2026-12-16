package tn.esprit.gestionproduits.services;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import org.springframework.stereotype.Service;
import tn.esprit.gestionproduits.entities.Produit;
import tn.esprit.gestionproduits.exceptions.ProduitNotFoundException;
import tn.esprit.gestionproduits.repositories.ProduitRepository;

import java.util.List;

@Service
public class ProduitServiceImpl implements IProduitService {

    private final ProduitRepository repository;
    private final Counter produitsCrees;
    private final Counter produitsSupprimes;

    public ProduitServiceImpl(ProduitRepository repository, MeterRegistry registry) {
        this.repository = repository;
        // Metriques metier exposees sur /actuator/prometheus
        this.produitsCrees = Counter.builder("produits_crees")
                .description("Nombre de produits crees").register(registry);
        this.produitsSupprimes = Counter.builder("produits_supprimes")
                .description("Nombre de produits supprimes").register(registry);
        registry.gauge("produits_en_base", repository, ProduitRepository::count);
    }

    @Override
    public List<Produit> getAll() {
        return repository.findAll();
    }

    @Override
    public Produit getById(Long id) {
        return repository.findById(id).orElseThrow(() -> new ProduitNotFoundException(id));
    }

    @Override
    public List<Produit> getByCategorie(String categorie) {
        return repository.findByCategorieIgnoreCase(categorie);
    }

    @Override
    public Produit add(Produit produit) {
        produit.setId(null);
        Produit saved = repository.save(produit);
        produitsCrees.increment();
        return saved;
    }

    @Override
    public Produit update(Long id, Produit produit) {
        Produit existant = getById(id);
        existant.setNom(produit.getNom());
        existant.setCategorie(produit.getCategorie());
        existant.setPrix(produit.getPrix());
        existant.setQuantite(produit.getQuantite());
        return repository.save(existant);
    }

    @Override
    public void delete(Long id) {
        Produit existant = getById(id);
        repository.delete(existant);
        produitsSupprimes.increment();
    }

    @Override
    public double valeurStock() {
        return repository.findAll().stream()
                .mapToDouble(p -> p.getPrix() * p.getQuantite())
                .sum();
    }
}
