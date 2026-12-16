package tn.esprit.gestionproduits.controllers;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import tn.esprit.gestionproduits.entities.Produit;
import tn.esprit.gestionproduits.services.IProduitService;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/produits")
@CrossOrigin(origins = "*")
public class ProduitRestController {

    private final IProduitService service;

    public ProduitRestController(IProduitService service) {
        this.service = service;
    }

    @GetMapping
    public List<Produit> getAll(@RequestParam(required = false) String categorie) {
        return categorie == null ? service.getAll() : service.getByCategorie(categorie);
    }

    @GetMapping("/{id}")
    public Produit getById(@PathVariable Long id) {
        return service.getById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Produit add(@Valid @RequestBody Produit produit) {
        return service.add(produit);
    }

    @PutMapping("/{id}")
    public Produit update(@PathVariable Long id, @Valid @RequestBody Produit produit) {
        return service.update(id, produit);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }

    @GetMapping("/stats/valeur-stock")
    public Map<String, Double> valeurStock() {
        return Map.of("valeurStock", service.valeurStock());
    }
}
