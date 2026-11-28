package com.mamaniazurduyjosefelipe.examen_final_ufv.service;

import com.mamaniazurduyjosefelipe.examen_final_ufv.entity.IndiceUfv;
import com.mamaniazurduyjosefelipe.examen_final_ufv.repository.IndiceUfvRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
public class IndiceUfvService {

    @Autowired
    private IndiceUfvRepository repository;

    public List<IndiceUfv> listarTodos() {
        return repository.findAll();
    }

    public Optional<IndiceUfv> buscarPorId(Long id) {
        return repository.findById(id);
    }

    public Optional<IndiceUfv> buscarPorFecha(LocalDate fecha) {
        return repository.findByFecha(fecha);
    }

    public IndiceUfv guardar(IndiceUfv ufv) {
        return repository.save(ufv);
    }

    public void eliminar(Long id) {
        repository.deleteById(id);
    }
}