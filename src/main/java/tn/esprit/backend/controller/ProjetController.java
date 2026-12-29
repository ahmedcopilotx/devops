package tn.esprit.backend.controller;

import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.*;
import tn.esprit.backend.dto.ProjetDto;
import tn.esprit.backend.mapper.ApiDtoMapper;
import tn.esprit.backend.service.IProjetService;

import java.util.List;

@RestController
@RequestMapping("/projet")
@AllArgsConstructor
public class ProjetController {

    IProjetService projetService;

    @PostMapping("/add")
    public ProjetDto addProjet(@RequestBody ProjetDto projet) {
        return ApiDtoMapper.toDto(projetService.addProjet(ApiDtoMapper.toEntity(projet)));
    }

    @PutMapping("/update")
    public ProjetDto updateProjet(@RequestBody ProjetDto projet) {
        return ApiDtoMapper.toDto(projetService.updateProjet(ApiDtoMapper.toEntity(projet)));
    }

    @DeleteMapping("/delete/{id}")
    public void deleteProjet(@PathVariable Long id) {
        projetService.deleteProjet(id);
    }

    @GetMapping("/get/{id}")
    public ProjetDto getProjetById(@PathVariable Long id) {
        return ApiDtoMapper.toDto(projetService.getProjetById(id));
    }

    @GetMapping("/all")
    public List<ProjetDto> getAllProjets() {
        return projetService.getAllProjets().stream().map(ApiDtoMapper::toDto).toList();
    }
}
