package com.ifpr.gerenciador.controllers;

import com.ifpr.gerenciador.models.StatusTarefa;
import com.ifpr.gerenciador.models.Tarefa;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.ui.Model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Controller
@RequestMapping("/tarefas")
public class TarefaController {

    private List<Tarefa> listaDeTarefas = new ArrayList<>();
    private long contadorId = 1; // Gerenciador de IDs único para evitar duplicidade

    public TarefaController() {
        // Inicialização de dados para fins didáticos
        listaDeTarefas.add(new Tarefa(contadorId++, "Estudar Spring Boot", "Revisar conceitos de MVC", LocalDate.now()));
        listaDeTarefas.add(new Tarefa(contadorId++, "Configurar Thymeleaf", "Ajustar templates HTML", LocalDate.now()));
        listaDeTarefas.add(new Tarefa(contadorId++, "Exercícios IFPR", "Finalizar lista de Desenvolvimento Web III", LocalDate.now()));
    }

    @GetMapping({"", "/", "/listar"})
    public String listarTarefas(Model model) {
        model.addAttribute("tarefas", listaDeTarefas);
        return "tarefa-lista";
    }

    @GetMapping("/cadastrar")
    public String exibirFormularioCadastro() {
        return "tarefa-cadastro";
    }

    @PostMapping("/salvar")
    public String salvarTarefa(Tarefa tarefa) {
        tarefa.setId(contadorId++); // Garante ID único mesmo após exclusões
        this.listaDeTarefas.add(tarefa);
        return "redirect:/tarefas";
    }

    @GetMapping("/remover/{id}")
    public String removerTarefa(@PathVariable Long id) {
        listaDeTarefas.removeIf(t -> t.getId().equals(id));
        return "redirect:/tarefas";
    }

    @GetMapping("/editar/{id}")
    public String exibirFormularioEdicao(@PathVariable Long id, Model model) {
        Tarefa tarefa = listaDeTarefas.stream()
                .filter(t -> t.getId().equals(id))
                .findFirst()
                .orElse(null);
        
        model.addAttribute("tarefa", tarefa);
        return "tarefa-editar";
    }

    @PostMapping("/atualizar")
    public String atualizarTarefa(Tarefa tarefaAtualizada) {
        for (int i = 0; i < listaDeTarefas.size(); i++) {
            if (listaDeTarefas.get(i).getId().equals(tarefaAtualizada.getId())) {
                listaDeTarefas.set(i, tarefaAtualizada);
                break;
            }
        }
        return "redirect:/tarefas";
    }

    @GetMapping("/detalhes/{id}")
    public String exibirDetalhes(@PathVariable Long id, Model model) {
        listaDeTarefas.stream()
                .filter(t -> t.getId().equals(id))
                .findFirst()
                .ifPresent(t -> model.addAttribute("tarefa", t));
        return "tarefa-detalhes";
    }

    @GetMapping("/em-andamento")
    public String listarEmAndamento(Model model) {
        List<Tarefa> filtradas = listaDeTarefas.stream()
                .filter(t -> t.getStatus() == StatusTarefa.EM_ANDAMENTO)
                .toList();
        
        model.addAttribute("tarefas", filtradas);
        return "tarefa-lista";
    }
}