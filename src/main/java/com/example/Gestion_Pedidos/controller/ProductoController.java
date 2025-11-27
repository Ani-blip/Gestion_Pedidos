package com.example.Gestion_Pedidos.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.example.Gestion_Pedidos.entity.Producto;
import com.example.Gestion_Pedidos.repository.ProductoRepository;

import java.util.List;

@RestController
@RequestMapping("/api/v1/productos")
@Tag(name = "Catálogo", description = "Catálogo de productos disponibles")
@CrossOrigin(origins = "*", maxAge = 3600)
public class ProductoController {
    
    private final ProductoRepository productoRepository;
    
    public ProductoController(ProductoRepository productoRepository) {
        this.productoRepository = productoRepository;
    }
    
    @GetMapping
    @Operation(summary = "Listar productos activos")
    public ResponseEntity<List<Producto>> listarProductos() {
        return ResponseEntity.ok(productoRepository.findByActivoTrue());
    }
    
    @GetMapping("/{id}")
    @Operation(summary = "Obtener producto por ID")
    public ResponseEntity<Producto> obtenerProducto(@PathVariable Long id) {
        Producto producto = productoRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Producto no encontrado"));
        return ResponseEntity.ok(producto);
    }
    
    @GetMapping("/categoria/{categoriaId}")
    @Operation(summary = "Productos por categoría")
    public ResponseEntity<List<Producto>> listarPorCategoria(@PathVariable Long categoriaId) {
        return ResponseEntity.ok(productoRepository.findByCategoriaId(categoriaId));
    }
}