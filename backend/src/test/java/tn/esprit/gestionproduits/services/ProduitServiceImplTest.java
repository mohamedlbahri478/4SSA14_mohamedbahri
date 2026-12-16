package tn.esprit.gestionproduits.services;

import io.micrometer.core.instrument.simple.SimpleMeterRegistry;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import tn.esprit.gestionproduits.entities.Produit;
import tn.esprit.gestionproduits.exceptions.ProduitNotFoundException;
import tn.esprit.gestionproduits.repositories.ProduitRepository;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class ProduitServiceImplTest {

    private ProduitRepository repository;
    private ProduitServiceImpl service;

    @BeforeEach
    void setUp() {
        repository = mock(ProduitRepository.class);
        service = new ProduitServiceImpl(repository, new SimpleMeterRegistry());
    }

    @Test
    void addEnregistreLeProduit() {
        Produit p = new Produit("Clavier", "Informatique", 45.5, 10);
        when(repository.save(any(Produit.class))).thenAnswer(inv -> {
            Produit arg = inv.getArgument(0);
            arg.setId(1L);
            return arg;
        });
        Produit saved = service.add(p);
        assertEquals(1L, saved.getId());
        verify(repository).save(p);
    }

    @Test
    void getByIdLeveExceptionSiAbsent() {
        when(repository.findById(99L)).thenReturn(Optional.empty());
        assertThrows(ProduitNotFoundException.class, () -> service.getById(99L));
    }

    @Test
    void updateModifieLesChamps() {
        Produit existant = new Produit("Souris", "Informatique", 10, 5);
        existant.setId(2L);
        when(repository.findById(2L)).thenReturn(Optional.of(existant));
        when(repository.save(any(Produit.class))).thenAnswer(inv -> inv.getArgument(0));
        Produit maj = service.update(2L, new Produit("Souris sans fil", "Informatique", 20, 8));
        assertEquals("Souris sans fil", maj.getNom());
        assertEquals(20, maj.getPrix());
        assertEquals(8, maj.getQuantite());
    }

    @Test
    void deleteSupprimeLeProduit() {
        Produit existant = new Produit("Ecran", "Informatique", 300, 2);
        when(repository.findById(3L)).thenReturn(Optional.of(existant));
        service.delete(3L);
        verify(repository).delete(existant);
    }

    @Test
    void valeurStockCalculeLaSomme() {
        when(repository.findAll()).thenReturn(List.of(
                new Produit("A", "X", 10, 2),
                new Produit("B", "X", 5, 4)));
        assertEquals(40.0, service.valeurStock(), 0.001);
    }
}
