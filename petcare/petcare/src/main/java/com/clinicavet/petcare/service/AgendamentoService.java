package com.clinicavet.petcare.service;

import com.clinicavet.petcare.model.Agendamento;
import com.clinicavet.petcare.repository.AgendamentoRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class AgendamentoService {

    private final AgendamentoRepository agendamentoRepository;

    public AgendamentoService(AgendamentoRepository agendamentoRepository) {
        this.agendamentoRepository = agendamentoRepository;
    }

    public Agendamento salvar(Agendamento agendamento) {
        return agendamentoRepository.save(agendamento);
    }

    public List<Agendamento> listarTodos() {
        return agendamentoRepository.findAll();
    }

    public Optional<Agendamento> buscarPorId(Long id) {
        return agendamentoRepository.findById(id);
    }

    public Agendamento atualizar(Long id, Agendamento agendamento) {
        Agendamento existente = agendamentoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Agendamento não encontrado"));
        existente.setDataAgendada(agendamento.getDataAgendada());
        return agendamentoRepository.save(existente);
    }

    public void deletar(Long id) {
        agendamentoRepository.deleteById(id);
    }
}