package com.mamaniazurduyjosefelipe.examen_final_ufv.repository;

import com.mamaniazurduyjosefelipe.examen_final_ufv.entity.IndiceUfv;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.Optional;

@Repository
public interface IndiceUfvRepository extends JpaRepository<IndiceUfv, Long> {
    Optional<IndiceUfv> findByFecha(LocalDate fecha);
}