package com.vet.citas.vet.citas.controller;

import com.vet.citas.vet.citas.model.Pet;
import com.vet.citas.vet.citas.service.PetService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/pets")
public class PetController {

    private final PetService service;

    public PetController(PetService service) {
        this.service = service;
    }

    // LISTA
    @GetMapping
    public String list(Model model) {
        model.addAttribute("pets", service.listForCurrentUser());
        return "pets/listaPets"; // templates/pets/listaPets.html
    }

    // NUEVO
    @GetMapping("/new")
    public String createForm(Model model) {
        model.addAttribute("pet", new Pet());
        // Para ADMIN, enviamos lista de posibles dueños (clientes y/o todos)
        model.addAttribute("candidateOwners", service.listCandidateOwnersForAdmin());
        return "pets/formPets"; // templates/pets/formPets.html
    }

    // CREAR
    // ADMIN puede pasar ownerId para asociar a otro usuario; CLIENT ignora ownerId y se asigna a sí mismo.
    @PostMapping
    public String create(@Valid @ModelAttribute("pet") Pet pet,
                         BindingResult br,
                         @RequestParam(value = "ownerId", required = false) Long ownerId,
                         Model model) {
        if (br.hasErrors()) {
            model.addAttribute("candidateOwners", service.listCandidateOwnersForAdmin());
            return "pets/formPets";
        }
        service.create(pet, ownerId);
        return "redirect:/pets";
    }

    // EDITAR (form)
    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, Model model) {
        model.addAttribute("pet", service.findByIdForEdit(id));
        // Si quisieras permitir que ADMIN cambie el dueño en edición, puedes volver a pasar candidateOwners aquí.
        model.addAttribute("candidateOwners", service.listCandidateOwnersForAdmin());
        return "pets/formPets";
    }

    // ACTUALIZAR
    @PostMapping("/{id}")
    public String update(@PathVariable Long id,
                         @Valid @ModelAttribute("pet") Pet pet,
                         BindingResult br,
                         @RequestParam(value = "ownerId", required = false) Long ownerId,
                         Model model) {
        if (br.hasErrors()) {
            model.addAttribute("candidateOwners", service.listCandidateOwnersForAdmin());
            return "pets/formPets";
        }
        service.updateForCurrentUser(id, pet, ownerId);
        return "redirect:/pets";
    }

    // ELIMINAR
    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id) {
        service.deleteForCurrentUser(id);
        return "redirect:/pets";
    }

    // Para que un SecurityException no te dé 500, devolvemos 403
    @ExceptionHandler(SecurityException.class)
    @ResponseStatus(HttpStatus.FORBIDDEN)
    public String handleSecurity() {
        return "error/403"; // crea una vista simple 403 si aún no la tienes
    }
}
