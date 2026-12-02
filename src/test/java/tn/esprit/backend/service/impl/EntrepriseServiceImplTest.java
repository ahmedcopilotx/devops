package tn.esprit.backend.service.impl;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import tn.esprit.backend.entity.Entreprise;
import tn.esprit.backend.repository.EntrepriseRepository;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class EntrepriseServiceImplTest {

    private EntrepriseRepository repository;
    private EntrepriseServiceImpl service;

    @BeforeEach
    void setUp() {
        repository = mock(EntrepriseRepository.class);
        service = new EntrepriseServiceImpl(repository);
    }

    @Test
    void addEntreprise_shouldSaveAndReturnEntreprise() {
        Entreprise entreprise = new Entreprise();

        when(repository.save(entreprise)).thenReturn(entreprise);

        Entreprise result = service.addEntreprise(entreprise);

        assertSame(entreprise, result);
        verify(repository).save(entreprise);
    }

    @Test
    void updateEntreprise_shouldSaveAndReturnEntreprise() {
        Entreprise entreprise = new Entreprise();

        when(repository.save(entreprise)).thenReturn(entreprise);

        Entreprise result = service.updateEntreprise(entreprise);

        assertSame(entreprise, result);
        verify(repository).save(entreprise);
    }

    @Test
    void deleteEntreprise_shouldDeleteById() {
        service.deleteEntreprise(1L);

        verify(repository).deleteById(1L);
    }

    @Test
    void getEntrepriseById_shouldReturnEntrepriseWhenFound() {
        Entreprise entreprise = new Entreprise();

        when(repository.findById(1L)).thenReturn(Optional.of(entreprise));

        Entreprise result = service.getEntrepriseById(1L);

        assertSame(entreprise, result);
        verify(repository).findById(1L);
    }

    @Test
    void getEntrepriseById_shouldReturnNullWhenNotFound() {
        when(repository.findById(1L)).thenReturn(Optional.empty());

        Entreprise result = service.getEntrepriseById(1L);

        assertNull(result);
    }

    @Test
    void getAllEntreprises_shouldReturnAllEntreprises() {
        List<Entreprise> entreprises = List.of(
                new Entreprise(),
                new Entreprise()
        );

        when(repository.findAll()).thenReturn(entreprises);

        List<Entreprise> result = service.getAllEntreprises();

        assertEquals(2, result.size());
        assertSame(entreprises, result);
        verify(repository).findAll();
    }
}
