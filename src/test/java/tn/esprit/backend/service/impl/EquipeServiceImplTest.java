package tn.esprit.backend.service.impl;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import tn.esprit.backend.entity.Entreprise;
import tn.esprit.backend.entity.Equipe;
import tn.esprit.backend.entity.Projet;
import tn.esprit.backend.repository.EntrepriseRepository;
import tn.esprit.backend.repository.EquipeRepository;
import tn.esprit.backend.repository.ProjetRepository;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class EquipeServiceImplTest {

    private EquipeRepository equipeRepository;
    private EntrepriseRepository entrepriseRepository;
    private ProjetRepository projetRepository;
    private EquipeServiceImpl service;

    @BeforeEach
    void setUp() {
        equipeRepository = mock(EquipeRepository.class);
        entrepriseRepository = mock(EntrepriseRepository.class);
        projetRepository = mock(ProjetRepository.class);

        service = new EquipeServiceImpl(
                equipeRepository,
                entrepriseRepository,
                projetRepository
        );
    }

    @Test
    void addEquipe_shouldSaveEquipe() {
        Equipe equipe = new Equipe();
        when(equipeRepository.save(equipe)).thenReturn(equipe);

        assertSame(equipe, service.addEquipe(equipe));
        verify(equipeRepository).save(equipe);
    }

    @Test
    void updateEquipe_shouldSaveEquipe() {
        Equipe equipe = new Equipe();
        when(equipeRepository.save(equipe)).thenReturn(equipe);

        assertSame(equipe, service.updateEquipe(equipe));
        verify(equipeRepository).save(equipe);
    }

    @Test
    void deleteEquipe_shouldDeleteById() {
        service.deleteEquipe(1L);

        verify(equipeRepository).deleteById(1L);
    }

    @Test
    void getEquipeById_shouldReturnEquipeWhenFound() {
        Equipe equipe = new Equipe();
        when(equipeRepository.findById(1L)).thenReturn(Optional.of(equipe));

        assertSame(equipe, service.getEquipeById(1L));
    }

    @Test
    void getEquipeById_shouldReturnNullWhenNotFound() {
        when(equipeRepository.findById(1L)).thenReturn(Optional.empty());

        assertNull(service.getEquipeById(1L));
    }

    @Test
    void getAllEquipes_shouldReturnAllEquipes() {
        List<Equipe> equipes = List.of(new Equipe(), new Equipe());
        when(equipeRepository.findAll()).thenReturn(equipes);

        assertEquals(2, service.getAllEquipes().size());
    }

    @Test
    void getEquipesByEntreprise_shouldReturnMatchingEquipes() {
        List<Equipe> equipes = List.of(new Equipe());
        when(equipeRepository.findByEntrepriseId(1L)).thenReturn(equipes);

        assertSame(equipes, service.getEquipesByEntreprise(1L));
    }

    @Test
    void assignEquipeToEntreprise_shouldAssignAndSave() {
        Equipe equipe = new Equipe();
        Entreprise entreprise = new Entreprise();

        when(equipeRepository.findById(1L)).thenReturn(Optional.of(equipe));
        when(entrepriseRepository.findById(2L)).thenReturn(Optional.of(entreprise));
        when(equipeRepository.save(equipe)).thenReturn(equipe);

        Equipe result = service.assignEquipeToEntreprise(1L, 2L);

        assertSame(equipe, result);
        assertSame(entreprise, equipe.getEntreprise());
        verify(equipeRepository).save(equipe);
    }

    @Test
    void assignEquipeToProjet_shouldAssignAndSave() {
        Equipe equipe = new Equipe();
        Projet projet = new Projet();

        when(equipeRepository.findById(1L)).thenReturn(Optional.of(equipe));
        when(projetRepository.findById(2L)).thenReturn(Optional.of(projet));
        when(equipeRepository.save(equipe)).thenReturn(equipe);

        Equipe result = service.assignEquipeToProjet(1L, 2L);

        assertSame(equipe, result);
        assertTrue(equipe.getProjets().contains(projet));
        verify(equipeRepository).save(equipe);
    }
}
