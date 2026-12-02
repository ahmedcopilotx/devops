package tn.esprit.backend.service.impl;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import tn.esprit.backend.entity.Projet;
import tn.esprit.backend.entity.ProjetDetaille;
import tn.esprit.backend.repository.ProjetDetailleRepository;
import tn.esprit.backend.repository.ProjetRepository;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ProjetDetailleServiceImplTest {

    private ProjetDetailleRepository detailRepository;
    private ProjetRepository projetRepository;
    private ProjetDetailleServiceImpl service;

    @BeforeEach
    void setUp() {
        detailRepository = mock(ProjetDetailleRepository.class);
        projetRepository = mock(ProjetRepository.class);

        service = new ProjetDetailleServiceImpl(
                detailRepository,
                projetRepository
        );
    }

    @Test
    void addProjetDetaille_shouldSave() {
        ProjetDetaille detail = new ProjetDetaille();
        when(detailRepository.save(detail)).thenReturn(detail);

        assertSame(detail, service.addProjetDetaille(detail));
        verify(detailRepository).save(detail);
    }

    @Test
    void updateProjetDetaille_shouldSave() {
        ProjetDetaille detail = new ProjetDetaille();
        when(detailRepository.save(detail)).thenReturn(detail);

        assertSame(detail, service.updateProjetDetaille(detail));
        verify(detailRepository).save(detail);
    }

    @Test
    void deleteProjetDetaille_shouldDeleteById() {
        service.deleteProjetDetaille(1L);

        verify(detailRepository).deleteById(1L);
    }

    @Test
    void getProjetDetailleById_shouldReturnWhenFound() {
        ProjetDetaille detail = new ProjetDetaille();
        when(detailRepository.findById(1L)).thenReturn(Optional.of(detail));

        assertSame(detail, service.getProjetDetailleById(1L));
    }

    @Test
    void getProjetDetailleById_shouldReturnNullWhenNotFound() {
        when(detailRepository.findById(1L)).thenReturn(Optional.empty());

        assertNull(service.getProjetDetailleById(1L));
    }

    @Test
    void getAllProjetsDetailles_shouldReturnAll() {
        List<ProjetDetaille> details = List.of(
                new ProjetDetaille(),
                new ProjetDetaille()
        );

        when(detailRepository.findAll()).thenReturn(details);

        assertEquals(2, service.getAllProjetsDetailles().size());
    }

    @Test
    void getProjetDetaillesByProjet_shouldReturnMatchingDetails() {
        List<ProjetDetaille> details = List.of(new ProjetDetaille());
        when(detailRepository.findByProjetId(1L)).thenReturn(details);

        assertSame(details, service.getProjetDetaillesByProjet(1L));
    }

    @Test
    void assignProjetDetailleToProjet_shouldAssignAndSave() {
        ProjetDetaille detail = new ProjetDetaille();
        Projet projet = new Projet();

        when(detailRepository.findById(1L)).thenReturn(Optional.of(detail));
        when(projetRepository.findById(2L)).thenReturn(Optional.of(projet));
        when(detailRepository.save(detail)).thenReturn(detail);

        ProjetDetaille result = service.assignProjetDetailleToProjet(1L, 2L);

        assertSame(detail, result);
        assertSame(projet, detail.getProjet());
        verify(detailRepository).save(detail);
    }
}
