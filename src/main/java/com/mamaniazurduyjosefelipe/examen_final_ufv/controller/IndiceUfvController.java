package com.mamaniazurduyjosefelipe.examen_final_ufv.controller;

import com.mamaniazurduyjosefelipe.examen_final_ufv.entity.IndiceUfv;
import com.mamaniazurduyjosefelipe.examen_final_ufv.service.IndiceUfvService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/ufv")
@CrossOrigin(origins = "*")
public class IndiceUfvController {

    @Autowired
    private IndiceUfvService service;

    @GetMapping
    public List<IndiceUfv> listarTodos() {
        return service.listarTodos();
    }

    @GetMapping("/buscar")
    public ResponseEntity<IndiceUfv> buscarPorFecha(@RequestParam LocalDate fecha) {
        return service.buscarPorFecha(fecha)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping
    public IndiceUfv crear(@RequestBody IndiceUfv ufv) {
        return service.guardar(ufv);
    }

    @PutMapping("/{id}")
    public ResponseEntity<IndiceUfv> actualizar(@PathVariable Long id, @RequestBody IndiceUfv detalles) {
        return service.buscarPorId(id).map(ufv -> {
            ufv.setFecha(detalles.getFecha());
            ufv.setIndice(detalles.getIndice());
            return ResponseEntity.ok(service.guardar(ufv));
        }).orElseGet(() -> ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        if (service.buscarPorId(id).isPresent()) {
            service.eliminar(id);
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }
}