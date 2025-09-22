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

@Controller
@RequestMapping("/admin/users")
public class UserAdminController {

    private final UserRepository userRepo;
    private final RoleRepository roleRepo;
    private final PasswordEncoder encoder;

    public UserAdminController(UserRepository userRepo,
                               RoleRepository roleRepo,
                               PasswordEncoder encoder) {
        this.userRepo = userRepo;
        this.roleRepo = roleRepo;
        this.encoder = encoder;
    }

    @GetMapping
    public String list(Model model) {
        model.addAttribute("users", userRepo.findAll());
        return "admin/users/list";
    }

    @GetMapping("/new")
    public String form(Model model) {
        model.addAttribute("form", new RegisterDTO());
        // Como Role es ENTIDAD, no existe Role.values(). Cargamos desde la BD.
        model.addAttribute("roles", roleRepo.findAll()); // cada Role tiene getId(), getName()
        return "admin/users/form";
    }

    @PostMapping
    public String create(@ModelAttribute("form") RegisterDTO dto,
                         @RequestParam("roleName") String roleName) {
        // Busca el rol por nombre (ADMIN, VET o CLIENT)
        Role role = roleRepo.findByName(roleName)
                .orElseThrow(() -> new IllegalArgumentException("Rol no existe: " + roleName));

        User u = new User();
        u.setUsername(dto.getUsername());         // NO existe setName(...)
        u.setEmail(dto.getEmail());
        u.setPassword(encoder.encode(dto.getPassword()));

        // Como User tiene Set<Role>, agregamos el rol:
        u.getRoles().add(role);                   // NO existe setRole(...)

        userRepo.save(u);
        return "redirect:/admin/users";


    }



}
