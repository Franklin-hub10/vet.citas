package com.vet.citas.vet.citas.service;

import com.vet.citas.vet.citas.model.Categorias;
import com.vet.citas.vet.citas.repository.CategoryRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CategoryService {

    private final CategoryRepository repo;

    public CategoryService(CategoryRepository repo) {
        this.repo = repo;
    }

    // Quita readOnly, porque podemos necesitar insertar semillas
    @Transactional
    public List<Categorias> listActive() {
        List<Categorias> list = repo.findByActiveTrue();
        if (list.isEmpty()) {
            // Semilla mínima (solo una vez)
            repo.save(new Categorias("Consulta", "Consulta general"));
            repo.save(new Categorias("Vacunación", "Aplicación de vacunas"));
            repo.save(new Categorias("Desparasitación", "Tratamiento antiparasitario"));
            return repo.findByActiveTrue();
        }
        return list;
    }

    @Transactional
    public Categorias save(Categorias c) {
        return repo.save(c);
    }
}
