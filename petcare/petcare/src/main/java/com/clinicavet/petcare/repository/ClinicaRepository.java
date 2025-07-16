package com.clinicavet.petcare.repository;

import com.clinicavet.petcare.model.Clinica;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ClinicaRepository extends JpaRepository<Clinica, Long> {
}