package com.vet.citas.vet.citas.repository;

import com.vet.citas.vet.citas.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByUsername(String username);
    boolean existsByUsername(String username);

    Optional<User> findByEmail(String email);
    boolean existsByEmail(String email);

    // NUEVO: listar usuarios que tengan un rol por nombre (p.ej.: "CLIENT")
    List<User> findDistinctByRoles_Name(String name);
}
