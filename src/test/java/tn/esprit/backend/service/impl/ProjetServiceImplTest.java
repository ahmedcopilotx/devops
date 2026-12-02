package tn.esprit.backend.service.impl;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import tn.esprit.backend.entity.Projet;
import tn.esprit.backend.repository.ProjetRepository;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ProjetServiceImplTest {

    private ProjetRepository repository;
    private ProjetServiceImpl service;

    @BeforeEach
    void setUp() {
        repository = mock(ProjetRepository.class);
        service = new ProjetServiceImpl(repository);
    }

    @Test
    void addProjet_shouldSaveProjet() {
        Projet projet = new Projet();
        when(repository.save(projet)).thenReturn(projet);

        assertSame(projet, service.addProjet(projet));
        verify(repository).save(projet);
    }

    @Test
    void updateProjet_shouldSaveProjet() {
        Projet projet = new Projet();
        when(repository.save(projet)).thenReturn(projet);

        assertSame(projet, service.updateProjet(projet));
        verify(repository).save(projet);
    }

    @Test
    void deleteProjet_shouldDeleteById() {
        service.deleteProjet(1L);

        verify(repository).deleteById(1L);
    }

    @Test
    void getProjetById_shouldReturnProjetWhenFound() {
        Projet projet = new Projet();
        when(repository.findById(1L)).thenReturn(Optional.of(projet));

        assertSame(projet, service.getProjetById(1L));
    }

    @Test
    void getProjetById_shouldReturnNullWhenNotFound() {
        when(repository.findById(1L)).thenReturn(Optional.empty());

        assertNull(service.getProjetById(1L));
    }

    @Test
    void getAllProjets_shouldReturnAllProjets() {
        List<Projet> projets = List.of(new Projet(), new Projet());
        when(repository.findAll()).thenReturn(projets);

        assertEquals(2, service.getAllProjets().size());
        verify(repository).findAll();
    }
}
