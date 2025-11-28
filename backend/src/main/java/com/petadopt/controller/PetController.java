package com.petadopt.controller;

import com.petadopt.dto.PetDTO;
import com.petadopt.model.PetStatus;
import com.petadopt.service.PetService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/pets")
@Tag(name = "Pets", description = "Pet management endpoints")
@Slf4j
public class PetController {

    @Autowired
    private PetService petService;

    @GetMapping
    @Operation(summary = "Get all available pets")
    public ResponseEntity<List<PetDTO>> getAllPets() {
        log.info("Fetching all available pets");
        List<PetDTO> pets = petService.getAllAvailablePets();
        return ResponseEntity.ok(pets);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get pet by ID")
    public ResponseEntity<PetDTO> getPetById(@PathVariable Long id) {
        log.info("Fetching pet with id: {}", id);
        PetDTO pet = petService.getPetById(id);
        return ResponseEntity.ok(pet);
    }

    @GetMapping("/search")
    @Operation(summary = "Search pets by criteria")
    public ResponseEntity<List<PetDTO>> searchPets(
            @RequestParam(required = false) String species,
            @RequestParam(required = false) String breed,
            @RequestParam(required = false) String location) {
        log.info("Searching pets with species: {}, breed: {}, location: {}", species, breed, location);
        List<PetDTO> pets = petService.searchPets(species, breed, location);
        return ResponseEntity.ok(pets);
    }

    @PostMapping
    @PreAuthorize("hasRole('SHELTER')")
    @Operation(summary = "Create new pet (Shelter only)")
    public ResponseEntity<PetDTO> createPet(
            @RequestParam Long shelterId,
            @Valid @RequestBody PetDTO petDTO) {
        log.info("Creating new pet for shelter: {}", shelterId);
        PetDTO createdPet = petService.createPet(shelterId, petDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdPet);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('SHELTER')")
    @Operation(summary = "Update pet (Shelter only)")
    public ResponseEntity<PetDTO> updatePet(
            @PathVariable Long id,
            @Valid @RequestBody PetDTO petDTO) {
        log.info("Updating pet with id: {}", id);
        PetDTO updatedPet = petService.updatePet(id, petDTO);
        return ResponseEntity.ok(updatedPet);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('SHELTER')")
    @Operation(summary = "Delete pet (Shelter only)")
    public ResponseEntity<?> deletePet(@PathVariable Long id) {
        log.info("Deleting pet with id: {}", id);
        petService.deletePet(id);
        return ResponseEntity.ok().body("{\"message\": \"Pet deleted successfully\"}");
    }

    @PatchMapping("/{id}/status")
    @PreAuthorize("hasRole('SHELTER')")
    @Operation(summary = "Update pet status (Shelter only)")
    public ResponseEntity<PetDTO> updatePetStatus(
            @PathVariable Long id,
            @RequestParam PetStatus status) {
        log.info("Updating pet status to: {}", status);
        PetDTO updatedPet = petService.updatePetStatus(id, status);
        return ResponseEntity.ok(updatedPet);
    }
}
