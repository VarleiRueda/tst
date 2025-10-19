package com.example.demomvc.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.ModelAndView;

import com.example.demomvc.entity.Tarefa;
import com.example.demomvc.service.TarefaService;

import jakarta.validation.Valid;

@Controller
@RequestMapping("/tarefas")
public class TarefaController {

    @Autowired
    private TarefaService service;

    // --- endpoints MVC / HTML existentes ---

    @GetMapping("/cadastro")
    public String cadastro(Tarefa tarefa) {
        return "tarefa/cadastro";
    }

    @PostMapping("/salvar")
    public String salvar(@Valid Tarefa tarefa, BindingResult result) {
        if (result.hasErrors()) {
            return "tarefa/cadastro";
        }
        service.salvar(tarefa);
        return "redirect:/tarefas/lista";
    }

    @GetMapping("/lista")
    public ModelAndView lista() {
        ModelAndView mv = new ModelAndView("tarefa/lista");
        mv.addObject("tarefas", service.buscaTodos());
        return mv;
    }

    @PostMapping("/editar")
    public String editar(@Valid Tarefa tarefa, BindingResult result) {
        if (result.hasErrors()) {
            return "tarefa/cadastro";
        }
        service.editar(tarefa);
        return "redirect:/tarefas/lista";
    }

    @GetMapping("/excluir/{id}")
    public String excluir(@PathVariable("id") Long id) {
        service.excluir(id);
        return "redirect:/tarefas/lista";
    }

    @GetMapping("/editar/{id}")
    public ModelAndView preEditar(@PathVariable("id") Long id) {
        ModelAndView mv = new ModelAndView("tarefa/cadastro");
        Tarefa tarefa = service.buscarPorId(id);
        mv.addObject("tarefa", tarefa);
        return mv;
    }

    // --- novos endpoints JSON / REST ---

    // **GET** → /tarefas/api/cadastro  → listar todas as tarefas
    @GetMapping("/api/cadastro")
    @ResponseBody
    public List<Tarefa> listarTarefasJson() {
        return service.buscaTodos();
    }

    // **POST** → /tarefas/api/cadastro  → cadastrar nova tarefa
    @PostMapping("/api/cadastro")
    @ResponseBody
    public ResponseEntity<Tarefa> cadastrarTarefaJson(@RequestBody @Valid Tarefa tarefa, BindingResult result) {
        if (result.hasErrors()) {
            return ResponseEntity.badRequest().build();
        }

        Tarefa salva = service.salvar(tarefa);
        return ResponseEntity.ok(salva);
    }

    // **GET** → /tarefas/api/{id}
    @GetMapping("/api/{id}")
    @ResponseBody
    public ResponseEntity<Tarefa> buscarTarefaPorIdJson(@PathVariable("id") Long id) {
        Tarefa tarefa = service.buscarPorId(id);
        if (tarefa == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(tarefa);
    }

    // **PUT** → /tarefas/api/{id}
    @PutMapping("/api/{id}")
    @ResponseBody
    public ResponseEntity<Tarefa> atualizarTarefaJson(
            @PathVariable("id") Long id,
            @RequestBody @Valid Tarefa tarefa,
            BindingResult result) {

        if (result.hasErrors()) {
            return ResponseEntity.badRequest().build();
        }

        Tarefa existente = service.buscarPorId(id);
        if (existente == null) {
            return ResponseEntity.notFound().build();
        }

        tarefa.setId(id);
        service.editar(tarefa);
        return ResponseEntity.ok(tarefa);
    }

    // **DELETE** → /tarefas/api/{id}
    @DeleteMapping("/api/{id}")
    @ResponseBody
    public ResponseEntity<Void> deletarTarefaJson(@PathVariable("id") Long id) {
        Tarefa existente = service.buscarPorId(id);
        if (existente == null) {
            return ResponseEntity.notFound().build();
        }

        service.excluir(id);
        return ResponseEntity.noContent().build();
    }
}
