package com.vet.citas.vet.citas.service;

import com.vet.citas.vet.citas.model.Citas;
import com.vet.citas.vet.citas.model.Categorias;
import com.vet.citas.vet.citas.model.Pet;
import com.vet.citas.vet.citas.model.User;
import com.vet.citas.vet.citas.repository.CategoryRepository;
import com.vet.citas.vet.citas.repository.CitasRepository;
import com.vet.citas.vet.citas.repository.PetRepository;
import com.vet.citas.vet.citas.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CitasService {

    private final CitasRepository repo;
    private final PetRepository petRepo;
    private final UserRepository userRepo;
    private final CategoryRepository categoryRepo;

    public CitasService(
            CitasRepository repo,
            PetRepository petRepo,
            UserRepository userRepo,
            CategoryRepository categoryRepo
    ) {
        this.repo = repo;
        this.petRepo = petRepo;
        this.userRepo = userRepo;
        this.categoryRepo = categoryRepo;
    }

    /* ========== LECTURA ========== */

    @Transactional(readOnly = true)
    public List<Citas> listAll() {
        return repo.findAll();
    }

    @Transactional(readOnly = true)
    public List<Citas> listByOwnerId(Long ownerId) {
        return repo.findByOwnerId(ownerId);
    }

    @Transactional(readOnly = true)
    public Citas findById(Long id) {
        return repo.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Cita no existe"));
    }

    /* ========== ESCRITURA ========== */

    @Transactional
    public Citas create(Citas c) {
        // Validar y rehidratar referencias
        Long petId = c.getPet() != null ? c.getPet().getId() : null;
        Long catId = c.getCategory() != null ? c.getCategory().getId() : null;
        Long vetId = c.getVet() != null ? c.getVet().getId() : null;

        if (petId == null) throw new IllegalArgumentException("Mascota es requerida");
        if (catId == null) throw new IllegalArgumentException("Categoría es requerida");

        Pet pet = petRepo.findById(petId)
                .orElseThrow(() -> new IllegalArgumentException("Mascota no existe"));
        Categorias cat = categoryRepo.findById(catId)
                .orElseThrow(() -> new IllegalArgumentException("Categoría no existe"));

        c.setPet(pet);
        c.setOwner(pet.getOwner()); // dueño se toma de la mascota
        c.setCategory(cat);

        if (vetId != null) {
            User vet = userRepo.findById(vetId)
                    .orElseThrow(() -> new IllegalArgumentException("Veterinario no existe"));
            c.setVet(vet);
        } else {
            c.setVet(null);
        }

        return repo.save(c);
    }

    @Transactional
    public Citas update(Long id, Citas form) {
        Citas c = findById(id);

        if (form.getPet() != null && form.getPet().getId() != null) {
            Pet pet = petRepo.findById(form.getPet().getId())
                    .orElseThrow(() -> new IllegalArgumentException("Mascota no existe"));
            c.setPet(pet);
            c.setOwner(pet.getOwner());
        }

        if (form.getCategory() != null && form.getCategory().getId() != null) {
            Categorias cat = categoryRepo.findById(form.getCategory().getId())
                    .orElseThrow(() -> new IllegalArgumentException("Categoría no existe"));
            c.setCategory(cat);
        }

        if (form.getVet() != null && form.getVet().getId() != null) {
            User vet = userRepo.findById(form.getVet().getId())
                    .orElseThrow(() -> new IllegalArgumentException("Veterinario no existe"));
            c.setVet(vet);
        } else {
            c.setVet(null);
        }

        c.setDateTime(form.getDateTime());
        c.setReason(form.getReason());
        c.setStatus(form.getStatus());

        return repo.save(c);
    }

    @Transactional
    public void delete(Long id) {
        Citas c = findById(id);
        repo.delete(c);
    }
}
