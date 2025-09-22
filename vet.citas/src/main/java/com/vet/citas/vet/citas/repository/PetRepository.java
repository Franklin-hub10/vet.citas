package com.vet.citas.vet.citas.repository;

import com.vet.citas.vet.citas.model.Pet;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PetRepository extends JpaRepository<Pet, Long> {
    List<Pet> findByOwnerId(Long ownerId);



    // Útil si prefiere consultas por username:
    List<Pet> findByOwnerUsernameIgnoreCase(String username);

    boolean existsByIdAndOwnerId(Long id, Long ownerId);
}
