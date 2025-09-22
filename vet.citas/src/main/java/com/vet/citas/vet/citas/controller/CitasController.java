package com.vet.citas.vet.citas.controller;

import com.vet.citas.vet.citas.model.Citas;
import com.vet.citas.vet.citas.model.User;
import com.vet.citas.vet.citas.repository.PetRepository;
import com.vet.citas.vet.citas.repository.UserRepository;
import com.vet.citas.vet.citas.service.CategoryService;
import com.vet.citas.vet.citas.service.CitasService;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequestMapping("/citas")
public class CitasController {

    /* Vistas */
    private static final String VIEW_LIST = "citas/listaCitas";
    private static final String VIEW_FORM = "citas/formCitas";
    private static final String REDIRECT_LIST = "redirect:/citas";

    /* Atributos para las vistas */
    private static final String ATTR_CITAS    = "citas";
    private static final String ATTR_CITA     = "cita";
    private static final String ATTR_PETS     = "pets";
    private static final String ATTR_CATS     = "categories";
    private static final String ATTR_STATUSES = "statuses";
    private static final String ATTR_VETS     = "vets";

    private final CitasService service;
    private final CategoryService categoryService;
    private final PetRepository petRepo;
    private final UserRepository userRepo;

    public CitasController(
            CitasService service,
            CategoryService categoryService,
            PetRepository petRepo,
            UserRepository userRepo
    ) {
        this.service = service;
        this.categoryService = categoryService;
        this.petRepo = petRepo;
        this.userRepo = userRepo;
    }

    /* =================== Helpers =================== */

    private boolean hasRole(Authentication a, String roleAuthority) {
        return a != null && a.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .anyMatch(roleAuthority::equals);
    }

    // Chequea si un User posee un rol por nombre (ADMIN, VET, CLIENT)
    private boolean userHasRoleName(User u, String roleName) {
        return u.getRoles() != null &&
                u.getRoles().stream().anyMatch(r -> roleName.equalsIgnoreCase(r.getName()));
    }

    /** Llena combos según rol (dueños, mascotas, categorías, estados, vets) */
    private void fillCommon(Model model, Authentication auth) {
        var cats = categoryService.listActive();
        model.addAttribute(ATTR_CATS, cats);
        model.addAttribute("categorias", cats); // compatibilidad si alguna vista usa "categorias"
        model.addAttribute(ATTR_STATUSES, Citas.Status.values());

        // veterinarios → usuarios con rol VET
        List<User> vets = userRepo.findAll().stream()
                .filter(u -> userHasRoleName(u, "VET"))
                .toList();
        model.addAttribute(ATTR_VETS, vets);

        boolean isClient = hasRole(auth, "ROLE_CLIENT");
        model.addAttribute("isClient", isClient);

        if (isClient) {
            // CLIENT → solo ve sus mascotas
            User me = userRepo.findByUsername(auth.getName()).orElseThrow();
            model.addAttribute(ATTR_PETS, petRepo.findByOwnerId(me.getId()));
        } else {
            // ADMIN y VET → ven lista de dueños y todas las mascotas
            model.addAttribute("owners", userRepo.findDistinctByRoles_Name("CLIENT"));
            model.addAttribute(ATTR_PETS, petRepo.findAll());
        }
    }

    /* =================== LISTA =================== */

    @GetMapping
    public String list(Model model, Authentication auth) {
        if (hasRole(auth, "ROLE_CLIENT")) {
            User me = userRepo.findByUsername(auth.getName()).orElseThrow();
            model.addAttribute(ATTR_CITAS, service.listByOwnerId(me.getId()));
        } else {
            model.addAttribute(ATTR_CITAS, service.listAll());
        }
        return VIEW_LIST;
    }

    /* =================== NUEVA =================== */

    @GetMapping("/new")
    public String form(Model model, Authentication auth) {
        model.addAttribute(ATTR_CITA, new Citas());
        fillCommon(model, auth);
        return VIEW_FORM;
    }

    @PostMapping
    public String create(@Valid @ModelAttribute(ATTR_CITA) Citas cita,
                         BindingResult br,
                         Model model,
                         Authentication auth) {
        if (br.hasErrors()) {
            fillCommon(model, auth);
            return VIEW_FORM;
        }
        service.create(cita);
        return REDIRECT_LIST;
    }

    /* =================== EDITAR =================== */

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, Model model, Authentication auth) {
        model.addAttribute(ATTR_CITA, service.findById(id));
        fillCommon(model, auth);
        return VIEW_FORM;
    }

    @PostMapping("/{id}")
    public String update(@PathVariable Long id,
                         @Valid @ModelAttribute(ATTR_CITA) Citas cita,
                         BindingResult br,
                         Model model,
                         Authentication auth) {
        if (br.hasErrors()) {
            fillCommon(model, auth);
            return VIEW_FORM;
        }
        service.update(id, cita);
        return REDIRECT_LIST;
    }

    /* =================== ELIMINAR =================== */

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id) {
        service.delete(id);
        return REDIRECT_LIST;
    }
}
