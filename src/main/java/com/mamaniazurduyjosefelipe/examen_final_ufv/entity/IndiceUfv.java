package com.mamaniazurduyjosefelipe.examen_final_ufv.entity;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "indices_ufv")
public class IndiceUfv {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private LocalDate fecha;

    @Column(nullable = false)
    private Double indice;

    public IndiceUfv() {
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public LocalDate getFecha() { return fecha; }
    public void setFecha(LocalDate fecha) { this.fecha = fecha; }

    public Double getIndice() { return indice; }
    public void setIndice(Double indice) { this.indice = indice; }
}