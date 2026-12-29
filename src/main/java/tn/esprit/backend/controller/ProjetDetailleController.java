package tn.esprit.backend.controller;

import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.*;
import tn.esprit.backend.dto.ProjetDetailleDto;
import tn.esprit.backend.mapper.ApiDtoMapper;
import tn.esprit.backend.service.IProjetDetailleService;

import java.util.List;

@RestController
@RequestMapping("/projet-detaille")
@AllArgsConstructor
public class ProjetDetailleController {

    IProjetDetailleService projetDetailleService;

    @PostMapping("/add")
    public ProjetDetailleDto addProjetDetaille(@RequestBody ProjetDetailleDto projetDetaille) {
        return ApiDtoMapper.toDto(
                projetDetailleService.addProjetDetaille(ApiDtoMapper.toEntity(projetDetaille)));
    }

    @PutMapping("/update")
    public ProjetDetailleDto updateProjetDetaille(@RequestBody ProjetDetailleDto projetDetaille) {
        return ApiDtoMapper.toDto(
                projetDetailleService.updateProjetDetaille(ApiDtoMapper.toEntity(projetDetaille)));
    }

    @DeleteMapping("/delete/{id}")
    public void deleteProjetDetaille(@PathVariable Long id) {
        projetDetailleService.deleteProjetDetaille(id);
    }

    @GetMapping("/get/{id}")
    public ProjetDetailleDto getProjetDetailleById(@PathVariable Long id) {
        return ApiDtoMapper.toDto(projetDetailleService.getProjetDetailleById(id));
    }

    @GetMapping("/all")
    public List<ProjetDetailleDto> getAllProjetsDetailles() {
        return projetDetailleService.getAllProjetsDetailles().stream().map(ApiDtoMapper::toDto).toList();
    }

    @GetMapping("/by-projet/{projetId}")
    public List<ProjetDetailleDto> getProjetDetaillesByProjet(@PathVariable Long projetId) {
        return projetDetailleService.getProjetDetaillesByProjet(projetId).stream()
                .map(ApiDtoMapper::toDto)
                .toList();
    }

    @PutMapping("/assign-projet/{projetDetailleId}/{projetId}")
    public ProjetDetailleDto assignProjetDetailleToProjet(
            @PathVariable Long projetDetailleId,
            @PathVariable Long projetId) {
        return ApiDtoMapper.toDto(
                projetDetailleService.assignProjetDetailleToProjet(projetDetailleId, projetId));
    }
}
