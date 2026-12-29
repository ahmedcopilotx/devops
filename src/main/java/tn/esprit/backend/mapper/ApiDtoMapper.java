package tn.esprit.backend.mapper;

import tn.esprit.backend.dto.EntrepriseDto;
import tn.esprit.backend.dto.EquipeDto;
import tn.esprit.backend.dto.ProjetDetailleDto;
import tn.esprit.backend.dto.ProjetDto;
import tn.esprit.backend.entity.Entreprise;
import tn.esprit.backend.entity.Equipe;
import tn.esprit.backend.entity.Projet;
import tn.esprit.backend.entity.ProjetDetaille;

public final class ApiDtoMapper {

    private ApiDtoMapper() {
    }

    public static EntrepriseDto toDto(Entreprise entreprise) {
        return entreprise == null ? null
                : new EntrepriseDto(entreprise.getId(), entreprise.getNom(), entreprise.getAdresse());
    }

    public static Entreprise toEntity(EntrepriseDto entreprise) {
        return entreprise == null ? null : Entreprise.builder()
                .id(entreprise.id())
                .nom(entreprise.nom())
                .adresse(entreprise.adresse())
                .build();
    }

    public static EquipeDto toDto(Equipe equipe) {
        return equipe == null ? null : new EquipeDto(
                equipe.getId(),
                equipe.getNom(),
                equipe.getSpecialite(),
                toDto(equipe.getEntreprise()));
    }

    public static Equipe toEntity(EquipeDto equipe) {
        return equipe == null ? null : Equipe.builder()
                .id(equipe.id())
                .nom(equipe.nom())
                .specialite(equipe.specialite())
                .entreprise(toEntity(equipe.entreprise()))
                .build();
    }

    public static ProjetDto toDto(Projet projet) {
        return projet == null ? null : new ProjetDto(projet.getId(), projet.getSujet());
    }

    public static Projet toEntity(ProjetDto projet) {
        return projet == null ? null : Projet.builder()
                .id(projet.id())
                .sujet(projet.sujet())
                .build();
    }

    public static ProjetDetailleDto toDto(ProjetDetaille projetDetaille) {
        return projetDetaille == null ? null : new ProjetDetailleDto(
                projetDetaille.getId(),
                projetDetaille.getDescription(),
                projetDetaille.getTechnologie(),
                projetDetaille.getCoutProvisoire(),
                projetDetaille.getDateDebut());
    }

    public static ProjetDetaille toEntity(ProjetDetailleDto projetDetaille) {
        return projetDetaille == null ? null : ProjetDetaille.builder()
                .id(projetDetaille.id())
                .description(projetDetaille.description())
                .technologie(projetDetaille.technologie())
                .coutProvisoire(projetDetaille.coutProvisoire())
                .dateDebut(projetDetaille.dateDebut())
                .build();
    }
}
