package com.example.demomvc.service;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.demomvc.entity.Tarefa;
import com.example.demomvc.repository.TarefaRepository;

@Service
@Transactional
public class TarefaServiceImpl implements TarefaService {

    @Autowired
    private TarefaRepository dao;

    @Override
    public Tarefa salvar(Tarefa tarefa) {
        return dao.save(tarefa);
    }

    @Override
    public void editar(Tarefa tarefa) {
        dao.save(tarefa); // Atualiza se o ID existir
    }

    @Override
    public void excluir(Long id) {
        dao.deleteById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public Tarefa buscarPorId(Long id) {
        Optional<Tarefa> tarefa = dao.findById(id);
        return tarefa.orElse(null);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Tarefa> buscaTodos() {
        return dao.findAll();
    }
}
