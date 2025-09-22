package com.vet.citas.vet.citas.controller;

import com.vet.citas.vet.citas.dto.RegisterDTO;
import com.vet.citas.vet.citas.model.Role;
import com.vet.citas.vet.citas.model.User;
import com.vet.citas.vet.citas.repository.RoleRepository;
import com.vet.citas.vet.citas.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequestMapping("/vet/clients")
public class VetClientsController {

    private final UserRepository userRepo;
    private final RoleRepository roleRepo;
    private final PasswordEncoder encoder;

    public VetClientsController(UserRepository userRepo,
                                RoleRepository roleRepo,
                                PasswordEncoder encoder) {
        this.userRepo = userRepo;
        this.roleRepo = roleRepo;
        this.encoder = encoder;
    }

    @GetMapping
    public String list(Model model) {
        // Filtra usuarios que tengan el rol con name = "CLIENT"
        List<User> clients = userRepo.findAll().stream()
                .filter(u -> u.getRoles() != null &&
                        u.getRoles().stream().anyMatch(r -> "CLIENT".equalsIgnoreCase(r.getName())))
                .toList();
        model.addAttribute("users", clients);
        return "vet/clients/list";
    }

    @GetMapping("/new")
    public String form(Model model) {
        model.addAttribute("form", new RegisterDTO());
        return "vet/clients/form";
    }

    @PostMapping
    public String create(@ModelAttribute("form") RegisterDTO dto) {
        // (opcional) puede validar duplicados aquí con userRepo.existsByUsername/existsByEmail
        User u = new User();
        u.setUsername(dto.getUsername());       // NO existe setName(), use setUsername
        u.setEmail(dto.getEmail());
        u.setPassword(encoder.encode(dto.getPassword()));

        // Agrega el rol CLIENT desde la tabla roles
        Role client = roleRepo.findByName("CLIENT")
                .orElseThrow(() -> new IllegalStateException("Rol CLIENT no existe"));
        u.getRoles().add(client);               // NO existe setRole(), use el Set<Role>

        userRepo.save(u);
        return "redirect:/vet/clients";
    }
}
