package com.petadopt.repository;

import com.petadopt.model.Pet;
import com.petadopt.model.PetStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PetRepository extends JpaRepository<Pet, Long> {
    List<Pet> findByShelterId(Long shelterId);
    List<Pet> findByStatus(PetStatus status);
    List<Pet> findByLocationContainingIgnoreCase(String location);
    
    @Query("SELECT p FROM Pet p WHERE p.status = :status AND " +
           "(:species IS NULL OR p.species = :species) AND " +
           "(:breed IS NULL OR p.breed = :breed) AND " +
           "(:location IS NULL OR p.location ILIKE CONCAT('%', :location, '%'))")
    List<Pet> searchPets(
            @Param("status") PetStatus status,
            @Param("species") String species,
            @Param("breed") String breed,
            @Param("location") String location
    );
}
