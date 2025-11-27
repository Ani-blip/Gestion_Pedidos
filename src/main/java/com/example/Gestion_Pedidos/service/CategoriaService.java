package com.example.Gestion_Pedidos.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.Gestion_Pedidos.entity.Categoria;
import com.example.Gestion_Pedidos.repository.CategoriaRepository;

import java.util.List;

@Service
@Transactional
public class CategoriaService {
    
    private final CategoriaRepository categoriaRepository;
    
    public CategoriaService(CategoriaRepository categoriaRepository) {
        this.categoriaRepository = categoriaRepository;
    }
    
    public List<Categoria> listarTodas() {
        return categoriaRepository.findAll();
    }
    
    public List<Categoria> listarActivas() {
        return categoriaRepository.findByActivaTrue();
    }
    
    public Categoria obtenerPorId(Long id) {
        return categoriaRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Categoría no encontrada con id: " + id));
    }
    
    public Categoria crear(Categoria categoria) {
        return categoriaRepository.save(categoria);
    }
    
    public Categoria actualizar(Long id, Categoria categoriaActualizada) {
        Categoria categoria = obtenerPorId(id);
        categoria.setNombre(categoriaActualizada.getNombre());
        categoria.setDescripcion(categoriaActualizada.getDescripcion());
        return categoriaRepository.save(categoria);
    }
    
    public void eliminar(Long id) {
        Categoria categoria = obtenerPorId(id);
        categoria.setActiva(false);
        categoriaRepository.save(categoria);
    }
}