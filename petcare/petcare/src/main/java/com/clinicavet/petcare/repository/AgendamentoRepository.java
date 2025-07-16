package com.clinicavet.petcare.repository;

import com.clinicavet.petcare.model.Agendamento;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AgendamentoRepository extends JpaRepository<Agendamento, Long> {
}