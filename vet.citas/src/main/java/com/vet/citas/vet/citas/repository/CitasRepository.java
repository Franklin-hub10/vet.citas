package com.vet.citas.vet.citas.repository;

import com.vet.citas.vet.citas.model.Citas;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;

public interface CitasRepository extends JpaRepository<Citas, Long> {
    List<Citas> findByPetId(Long petId);
    List<Citas> findByOwnerId(Long ownerId);
    List<Citas> findByVetId(Long vetId);
    List<Citas> findByDateTimeBetween(LocalDateTime start, LocalDateTime end);
}
