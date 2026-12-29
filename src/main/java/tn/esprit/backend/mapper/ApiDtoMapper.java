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
        if (entreprise == null) {
            return null;
        }
        Entreprise entity = new Entreprise();
        entity.setId(entreprise.id());
        entity.setNom(entreprise.nom());
        entity.setAdresse(entreprise.adresse());
        return entity;
    }

    public static EquipeDto toDto(Equipe equipe) {
        return equipe == null ? null : new EquipeDto(
                equipe.getId(),
                equipe.getNom(),
                equipe.getSpecialite(),
                toDto(equipe.getEntreprise()));
    }

    public static Equipe toEntity(EquipeDto equipe) {
        if (equipe == null) {
            return null;
        }
        Equipe entity = new Equipe();
        entity.setId(equipe.id());
        entity.setNom(equipe.nom());
        entity.setSpecialite(equipe.specialite());
        entity.setEntreprise(toEntity(equipe.entreprise()));
        return entity;
    }

    public static ProjetDto toDto(Projet projet) {
        return projet == null ? null : new ProjetDto(projet.getId(), projet.getSujet());
    }

    public static Projet toEntity(ProjetDto projet) {
        if (projet == null) {
            return null;
        }
        Projet entity = new Projet();
        entity.setId(projet.id());
        entity.setSujet(projet.sujet());
        return entity;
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
        if (projetDetaille == null) {
            return null;
        }
        ProjetDetaille entity = new ProjetDetaille();
        entity.setId(projetDetaille.id());
        entity.setDescription(projetDetaille.description());
        entity.setTechnologie(projetDetaille.technologie());
        entity.setCoutProvisoire(projetDetaille.coutProvisoire());
        entity.setDateDebut(projetDetaille.dateDebut());
        return entity;
    }
}
