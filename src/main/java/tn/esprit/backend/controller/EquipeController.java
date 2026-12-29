package tn.esprit.backend.controller;

import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.*;
import tn.esprit.backend.dto.EquipeDto;
import tn.esprit.backend.mapper.ApiDtoMapper;
import tn.esprit.backend.service.IEquipeService;

import java.util.List;

@RestController
@RequestMapping("/equipe")
@AllArgsConstructor
public class EquipeController {

    IEquipeService equipeService;

    @PostMapping("/add")
    public EquipeDto addEquipe(@RequestBody EquipeDto equipe) {
        return ApiDtoMapper.toDto(equipeService.addEquipe(ApiDtoMapper.toEntity(equipe)));
    }

    @PutMapping("/update")
    public EquipeDto updateEquipe(@RequestBody EquipeDto equipe) {
        return ApiDtoMapper.toDto(equipeService.updateEquipe(ApiDtoMapper.toEntity(equipe)));
    }

    @DeleteMapping("/delete/{id}")
    public void deleteEquipe(@PathVariable Long id) {
        equipeService.deleteEquipe(id);
    }

    @GetMapping("/get/{id}")
    public EquipeDto getEquipeById(@PathVariable Long id) {
        return ApiDtoMapper.toDto(equipeService.getEquipeById(id));
    }

    @GetMapping("/all")
    public List<EquipeDto> getAllEquipes() {
        return equipeService.getAllEquipes().stream().map(ApiDtoMapper::toDto).toList();
    }

    @GetMapping("/by-entreprise/{entrepriseId}")
    public List<EquipeDto> getEquipesByEntreprise(@PathVariable Long entrepriseId) {
        return equipeService.getEquipesByEntreprise(entrepriseId).stream().map(ApiDtoMapper::toDto).toList();
    }

    @PutMapping("/assign-entreprise/{equipeId}/{entrepriseId}")
    public EquipeDto assignEquipeToEntreprise(@PathVariable Long equipeId, @PathVariable Long entrepriseId) {
        return ApiDtoMapper.toDto(equipeService.assignEquipeToEntreprise(equipeId, entrepriseId));
    }

    @PutMapping("/assign-projet/{equipeId}/{projetId}")
    public EquipeDto assignEquipeToProjet(@PathVariable Long equipeId, @PathVariable Long projetId) {
        return ApiDtoMapper.toDto(equipeService.assignEquipeToProjet(equipeId, projetId));
    }
}
