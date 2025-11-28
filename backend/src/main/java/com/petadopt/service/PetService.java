package com.petadopt.service;

import com.petadopt.dto.PetDTO;
import com.petadopt.model.Pet;
import com.petadopt.model.PetStatus;
import com.petadopt.model.Shelter;
import com.petadopt.repository.PetRepository;
import com.petadopt.repository.ShelterRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Slf4j
@Transactional
public class PetService {

    @Autowired
    private PetRepository petRepository;

    @Autowired
    private ShelterRepository shelterRepository;

    public List<PetDTO> getAllAvailablePets() {
        return petRepository.findByStatus(PetStatus.AVAILABLE)
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public PetDTO getPetById(Long id) {
        Pet pet = petRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Pet not found"));
        return convertToDTO(pet);
    }

    public List<PetDTO> searchPets(String species, String breed, String location) {
        List<Pet> pets = petRepository.searchPets(PetStatus.AVAILABLE, species, breed, location);
        return pets.stream().map(this::convertToDTO).collect(Collectors.toList());
    }

    public List<PetDTO> getPetsByShelter(Long shelterId) {
        return petRepository.findByShelterId(shelterId)
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Transactional
    public PetDTO createPet(Long shelterId, PetDTO petDTO) {
        Shelter shelter = shelterRepository.findById(shelterId)
                .orElseThrow(() -> new IllegalArgumentException("Shelter not found"));

        Pet pet = Pet.builder()
                .name(petDTO.getName())
                .species(petDTO.getSpecies())
                .breed(petDTO.getBreed())
                .gender(petDTO.getGender())
                .age(petDTO.getAge())
                .description(petDTO.getDescription())
                .location(petDTO.getLocation())
                .imageUrl(petDTO.getImageUrl())
                .images(petDTO.getImages())
                .status(PetStatus.AVAILABLE)
                .dateOfBirth(petDTO.getDateOfBirth())
                .color(petDTO.getColor())
                .weight(petDTO.getWeight())
                .microchipId(petDTO.getMicrochipId())
                .shelter(shelter)
                .build();

        pet = petRepository.save(pet);
        log.info("Pet created: {} in shelter {}", pet.getName(), shelterId);
        return convertToDTO(pet);
    }

    @Transactional
    public PetDTO updatePet(Long petId, PetDTO petDTO) {
        Pet pet = petRepository.findById(petId)
                .orElseThrow(() -> new IllegalArgumentException("Pet not found"));

        pet.setName(petDTO.getName());
        pet.setSpecies(petDTO.getSpecies());
        pet.setBreed(petDTO.getBreed());
        pet.setGender(petDTO.getGender());
        pet.setAge(petDTO.getAge());
        pet.setDescription(petDTO.getDescription());
        pet.setLocation(petDTO.getLocation());
        pet.setImageUrl(petDTO.getImageUrl());
        if (petDTO.getImages() != null) {
            pet.setImages(petDTO.getImages());
        }
        pet.setDateOfBirth(petDTO.getDateOfBirth());
        pet.setColor(petDTO.getColor());
        pet.setWeight(petDTO.getWeight());
        pet.setMicrochipId(petDTO.getMicrochipId());

        pet = petRepository.save(pet);
        log.info("Pet updated: {}", petId);
        return convertToDTO(pet);
    }

    @Transactional
    public void deletePet(Long petId) {
        petRepository.deleteById(petId);
        log.info("Pet deleted: {}", petId);
    }

    @Transactional
    public PetDTO updatePetStatus(Long petId, PetStatus status) {
        Pet pet = petRepository.findById(petId)
                .orElseThrow(() -> new IllegalArgumentException("Pet not found"));
        pet.setStatus(status);
        pet = petRepository.save(pet);
        log.info("Pet status updated to {}: {}", status, petId);
        return convertToDTO(pet);
    }

    private PetDTO convertToDTO(Pet pet) {
        return PetDTO.builder()
                .id(pet.getId())
                .name(pet.getName())
                .species(pet.getSpecies())
                .breed(pet.getBreed())
                .gender(pet.getGender())
                .age(pet.getAge())
                .description(pet.getDescription())
                .location(pet.getLocation())
                .imageUrl(pet.getImageUrl())
                .images(pet.getImages())
                .status(pet.getStatus())
                .dateOfBirth(pet.getDateOfBirth())
                .color(pet.getColor())
                .weight(pet.getWeight())
                .microchipId(pet.getMicrochipId())
                .shelterId(pet.getShelter().getId())
                .createdAt(pet.getCreatedAt())
                .build();
    }
}
