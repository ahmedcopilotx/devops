package tn.esprit.backend.mapper;

import org.junit.jupiter.api.Test;
import tn.esprit.backend.dto.EntrepriseDto;
import tn.esprit.backend.dto.EquipeDto;
import tn.esprit.backend.entity.Entreprise;
import tn.esprit.backend.entity.Equipe;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ApiDtoMapperTest {

    @Test
    void equipeDtoPreservesItsEmpresaReferenceWithoutExposingEntities() {
        EquipeDto input = new EquipeDto(
                4L,
                "Platform",
                "Cloud",
                new EntrepriseDto(9L, "Example", "Tunis"));

        Equipe entity = ApiDtoMapper.toEntity(input);
        EquipeDto output = ApiDtoMapper.toDto(entity);

        assertEquals(input, output);
        assertEquals(9L, entity.getEntreprise().getId());
        assertNotNull(entity.getProjets());
        assertTrue(entity.getProjets().isEmpty());
    }

    @Test
    void mapperPreservesNullForMissingEntities() {
        assertNull(ApiDtoMapper.toDto((Entreprise) null));
        assertNull(ApiDtoMapper.toDto((Equipe) null));
    }
}
