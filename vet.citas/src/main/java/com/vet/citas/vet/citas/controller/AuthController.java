package com.vet.citas.vet.citas.controller;

import com.vet.citas.vet.citas.dto.RegisterDTO;
import com.vet.citas.vet.citas.service.RegisterService;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Set;

@Controller
@RequestMapping("/auth")
public class AuthController {

    private final RegisterService registerService;

    public AuthController(RegisterService registerService) {
        this.registerService = registerService;
    }

    @GetMapping("/login")
    public String login() { return "auth/login"; }

    @GetMapping("/registro")
    public String registroAlias() { return "redirect:/auth/register"; }

    @GetMapping("/register")
    public String registerForm(Model model, Authentication auth) {
        RegisterDTO dto = new RegisterDTO();

        boolean isLogged = auth != null && auth.isAuthenticated();
        boolean isAdmin = false;
        boolean isVet = false;

        if (isLogged) {
            Set<String> roles = AuthorityUtils.authorityListToSet(auth.getAuthorities());
            isAdmin = roles.contains("ROLE_ADMIN");
            isVet   = roles.contains("ROLE_VET");
        }

        model.addAttribute("form", dto);
        model.addAttribute("isAdmin", isAdmin);
        model.addAttribute("isVet", isVet);

        // Solo para ADMIN mostramos el selector de rol
        if (isAdmin) {
            model.addAttribute("roles", List.of("ADMIN", "VET", "CLIENT"));
        }

        return "auth/register";
    }

    @PostMapping("/register")
    public String register(@ModelAttribute("form") @Valid RegisterDTO form,
                           @RequestParam(value = "roleName", required = false) String roleName,
                           Authentication auth) {

        boolean isLogged = auth != null && auth.isAuthenticated();

        if (!isLogged) {
            // Autoregistro público => CLIENT
            registerService.registerPublic(form);
            return "redirect:/auth/login?registered";
        }

        Set<String> roles = AuthorityUtils.authorityListToSet(auth.getAuthorities());
        boolean isAdmin = roles.contains("ROLE_ADMIN");
        boolean isVet   = roles.contains("ROLE_VET");

        if (isAdmin) {
            // ADMIN elige el rol en el select (roleName)
            registerService.registerManaged(form, roleName);
            return "redirect:/auth/register?created";
        } else if (isVet) {
            // VET solo puede crear CLIENT
            registerService.registerManaged(form, "CLIENT");
            return "redirect:/auth/register?created";
        }

        // CLIENT logueado no puede crear usuarios
        return "redirect:/auth/login?error";
    }
}
