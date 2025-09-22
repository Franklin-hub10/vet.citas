package com.vet.citas.vet.citas.service;

import com.vet.citas.vet.citas.dto.RegisterDTO;
import com.vet.citas.vet.citas.model.Role;
import com.vet.citas.vet.citas.model.User;
import com.vet.citas.vet.citas.repository.RoleRepository;
import com.vet.citas.vet.citas.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class RegisterService {

    private final PasswordEncoder encoder;
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;

    public RegisterService(PasswordEncoder encoder,
                           UserRepository userRepository,
                           RoleRepository roleRepository) {
        this.encoder = encoder;
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
    }

    // Auto-registro público (si NO está logueado). Siempre CLIENT.
    @Transactional
    public void registerPublic(RegisterDTO dto) {
        validate(dto);

        if (userRepository.existsByUsername(dto.getUsername())) {
            throw new IllegalArgumentException("El usuario ya existe");
        }
        if (userRepository.existsByEmail(dto.getEmail())) {
            throw new IllegalArgumentException("El email ya está registrado");
        }

        User u = new User();
        u.setUsername(dto.getUsername());
        u.setEmail(dto.getEmail());
        u.setPassword(encoder.encode(dto.getPassword()));

        Role client = roleRepository.findByName("CLIENT")
                .orElseThrow(() -> new IllegalStateException("Rol CLIENT no existe"));
        u.getRoles().add(client);

        userRepository.save(u);
    }

    // Registro gestionado (cuando hay alguien logueado).
    // roleName aceptará "ADMIN", "VET" o "CLIENT". Si viene null/blank, se fuerza CLIENT.
    @Transactional
    public void registerManaged(RegisterDTO dto, String roleName) {
        validate(dto);

        if (userRepository.existsByUsername(dto.getUsername())) {
            throw new IllegalArgumentException("El usuario ya existe");
        }
        if (userRepository.existsByEmail(dto.getEmail())) {
            throw new IllegalArgumentException("El email ya está registrado");
        }

        String finalRole = (roleName == null || roleName.isBlank()) ? "CLIENT" : roleName.toUpperCase();

        User u = new User();
        u.setUsername(dto.getUsername());
        u.setEmail(dto.getEmail());
        u.setPassword(encoder.encode(dto.getPassword()));

        Role role = roleRepository.findByName(finalRole)
                .orElseThrow(() -> new IllegalStateException("Rol " + finalRole + " no existe"));
        u.getRoles().add(role);

        userRepository.save(u);
    }

    private void validate(RegisterDTO dto) {
        if (!dto.getPassword().equals(dto.getConfirmPassword())) {
            throw new IllegalArgumentException("Las contraseñas no coinciden");
        }
        // Aquí podrías agregar validaciones adicionales si las necesitas.
    }
}
