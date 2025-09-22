package com.vet.citas.vet.citas.service;

import com.vet.citas.vet.citas.model.Pet;
import com.vet.citas.vet.citas.model.User;
import com.vet.citas.vet.citas.repository.PetRepository;
import com.vet.citas.vet.citas.repository.UserRepository;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class PetService {

    private final PetRepository petRepo;
    private final UserRepository userRepo;

    public PetService(PetRepository petRepo, UserRepository userRepo) {
        this.petRepo = petRepo;
        this.userRepo = userRepo;
    }

    // === Helpers de seguridad ===
    private User getCurrentUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String username = auth.getName(); // autenticación por username
        return userRepo.findByUsername(username)
                .orElseThrow(() -> new IllegalStateException("Usuario no encontrado: " + username));
    }

    // Chequea si el usuario tiene un rol por nombre (ADMIN, VET, CLIENT)
    private boolean hasRole(User u, String roleName) {
        if (u.getRoles() == null) return false;
        return u.getRoles().stream().anyMatch(r -> roleName.equalsIgnoreCase(r.getName()));
    }

    private boolean isAdmin(User u)  { return hasRole(u, "ADMIN"); }
    private boolean isVet(User u)    { return hasRole(u, "VET"); }
    private boolean isClient(User u) { return hasRole(u, "CLIENT"); }

    // === Lecturas ===
    @Transactional(readOnly = true)
    public List<Pet> listForCurrentUser() {
        User u = getCurrentUser();
        if (isAdmin(u) || isVet(u)) {
            return petRepo.findAll();
        }
        // CLIENT: solo las propias
        return petRepo.findByOwnerId(u.getId());
    }

    /**
     * Devuelve candidatos a dueño para ADMIN (por simplicidad: todos los usuarios).
     * Para filtrar solo clientes, crea un método en el repositorio para buscar por rol, o filtra en memoria.
     */
    @Transactional(readOnly = true)
    public List<User> listCandidateOwnersForAdmin() {
        User u = getCurrentUser();
        if (isAdmin(u)) {
            return userRepo.findAll();
        }
        return List.of(); // VET/CLIENT no ven selector de dueños
    }

    @Transactional(readOnly = true)
    public Pet findByIdForEdit(Long id) {
        User u = getCurrentUser();
        Pet p = petRepo.findById(id).orElseThrow(() -> new IllegalArgumentException("Mascota no existe"));

        if (isAdmin(u)) return p;
        if (isVet(u)) throw new SecurityException("El veterinario no puede editar mascotas (solo lectura)");
        // CLIENT: solo si es suya
        if (!p.getOwner().getId().equals(u.getId())) {
            throw new SecurityException("No tiene permisos sobre esta mascota");
        }
        return p;
    }

    // === Escrituras ===

    /**
     * Crear mascota.
     * - ADMIN: debe indicar ownerId (dueño); si no lo hace, se rechaza.
     * - CLIENT: se asigna a sí mismo, se ignora ownerId si viene.
     * - VET: prohibido crear.
     */
    @Transactional
    public Pet create(Pet pet, Long ownerId) {
        User current = getCurrentUser();

        if (isVet(current)) {
            throw new SecurityException("El veterinario no puede crear mascotas");
        }

        if (isAdmin(current)) {
            if (ownerId == null) {
                throw new IllegalArgumentException("ADMIN: Debe seleccionar un dueño para la mascota");
            }
            User owner = userRepo.findById(ownerId)
                    .orElseThrow(() -> new IllegalArgumentException("Dueño no existe"));
            pet.setOwner(owner);
        } else {
            // CLIENT: siempre para sí mismo
            pet.setOwner(current);
        }

        return petRepo.save(pet);
    }

    /**
     * Actualizar mascota.
     * - ADMIN: puede actualizar cualquiera; opcionalmente puede cambiar el dueño (si se pasa ownerId).
     * - CLIENT: solo puede actualizar las suyas; ownerId ignorado.
     * - VET: prohibido.
     */
    @Transactional
    public Pet updateForCurrentUser(Long id, Pet form, Long ownerId) {
        User current = getCurrentUser();
        Pet p = petRepo.findById(id).orElseThrow(() -> new IllegalArgumentException("Mascota no existe"));

        if (isVet(current)) {
            throw new SecurityException("El veterinario no puede editar mascotas");
        }

        if (isAdmin(current)) {
            // ADMIN puede cambiar dueño si se envía ownerId
            if (ownerId != null) {
                User newOwner = userRepo.findById(ownerId)
                        .orElseThrow(() -> new IllegalArgumentException("Dueño no existe"));
                p.setOwner(newOwner);
            }
        } else {
            // CLIENT: verificar titularidad
            if (!p.getOwner().getId().equals(current.getId())) {
                throw new SecurityException("No tiene permisos para editar esta mascota");
            }
        }

        // Actualizar campos editables
        p.setName(form.getName());
        p.setSpecies(form.getSpecies());
        p.setBreed(form.getBreed());
        p.setBirthdate(form.getBirthdate());
        p.setNotes(form.getNotes());

        return petRepo.save(p);
    }

    /**
     * Eliminar mascota.
     * - ADMIN: cualquiera.
     * - CLIENT: solo las suyas.
     * - VET: prohibido.
     */
    @Transactional
    public void deleteForCurrentUser(Long id) {
        User current = getCurrentUser();
        Pet p = petRepo.findById(id).orElseThrow(() -> new IllegalArgumentException("Mascota no existe"));

        if (isVet(current)) {
            throw new SecurityException("El veterinario no puede eliminar mascotas");
        }
        if (!isAdmin(current) && !p.getOwner().getId().equals(current.getId())) {
            throw new SecurityException("No tiene permisos para eliminar esta mascota");
        }
        petRepo.delete(p);
    }
}
