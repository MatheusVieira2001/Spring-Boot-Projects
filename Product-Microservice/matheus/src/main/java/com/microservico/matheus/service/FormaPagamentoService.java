package com.microservico.matheus.service;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.microservico.matheus.dto.FormaPagamentoRequest;
import com.microservico.matheus.dto.FormaPagamentoResponse;
import com.microservico.matheus.model.FormaPagamento;
import com.microservico.matheus.repositories.ComandaRepository;
import com.microservico.matheus.repositories.FormaPagamentoRepository;

@Service
public class FormaPagamentoService {
    private final FormaPagamentoRepository repository;
    private final ComandaRepository comandaRepository;

    public FormaPagamentoService(
            FormaPagamentoRepository repository,
            ComandaRepository comandaRepository) {
        this.repository = repository;
        this.comandaRepository = comandaRepository;
    }

    @Transactional(readOnly = true)
    public List<FormaPagamentoResponse> listarTodas() {
        return repository.findAllByOrderByOrdemExibicaoAscNomeAsc().stream()
                .map(this::resposta)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<FormaPagamentoResponse> listarAtivas() {
        return repository.findAllByAtivaTrueOrderByOrdemExibicaoAscNomeAsc().stream()
                .map(this::resposta)
                .toList();
    }

    @Transactional
    public FormaPagamentoResponse criar(FormaPagamentoRequest request) {
        String nome = request.nome().trim();
        if (repository.existsByNomeIgnoreCase(nome)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Já existe um meio de pagamento com esse nome.");
        }
        FormaPagamento forma = new FormaPagamento(nome, request.ordemExibicao());
        forma.setAtiva(request.ativa());
        return resposta(repository.save(forma));
    }

    @Transactional
    public FormaPagamentoResponse atualizar(Long id, FormaPagamentoRequest request) {
        FormaPagamento forma = repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Meio de pagamento não encontrado."));
        String nome = request.nome().trim();
        if (!forma.getNome().equalsIgnoreCase(nome) && repository.existsByNomeIgnoreCase(nome)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Já existe um meio de pagamento com esse nome.");
        }
        forma.setNome(nome);
        forma.setAtiva(request.ativa());
        forma.setOrdemExibicao(request.ordemExibicao());
        return resposta(repository.save(forma));
    }

    @Transactional
    public void remover(Long id) {
        FormaPagamento forma = repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Meio de pagamento não encontrado."));
        if (comandaRepository.existsByFormaPagamentoId(id)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Este meio já foi registrado em uma comanda. Desative-o para impedir novos usos.");
        }
        repository.delete(forma);
    }

    private FormaPagamentoResponse resposta(FormaPagamento forma) {
        return new FormaPagamentoResponse(
                forma.getId(), forma.getNome(), forma.isAtiva(), forma.getOrdemExibicao());
    }
}
