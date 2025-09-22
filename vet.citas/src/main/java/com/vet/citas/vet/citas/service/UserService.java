package com.vet.citas.vet.citas.service;

import com.vet.citas.vet.citas.model.User;
import com.vet.citas.vet.citas.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class UserService {

    private final UserRepository repo;

    public UserService(UserRepository repo) {
        this.repo = repo;
    }

    @Transactional(readOnly = true)
    public boolean existsByEmail(String email) {
        return repo.existsByEmail(email);
    }

    @Transactional
    public User register(User u) {
        // Por ahora SIN seguridad: guarda la contraseña tal cual.
        // Cuando activemos Spring Security, encriptaremos aquí con BCrypt.
        return repo.save(u);
    }

    @Transactional(readOnly = true)
    public List<User> listAll() {
        return repo.findAll();
    }
}
