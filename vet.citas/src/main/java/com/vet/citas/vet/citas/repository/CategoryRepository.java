package com.vet.citas.vet.citas.repository;

import com.vet.citas.vet.citas.model.Categorias;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CategoryRepository extends JpaRepository<Categorias, Long> {
    Optional<Categorias> findByNameIgnoreCase(String name);
    boolean existsByNameIgnoreCase(String name);
    List<Categorias> findByActiveTrue();
}
