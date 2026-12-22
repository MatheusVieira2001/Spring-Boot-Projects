package com.microservico.matheus.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.server.ResponseStatusException;

import com.microservico.matheus.dto.CriarPedidoRequest;
import com.microservico.matheus.dto.PedidoAdminResponse;
import com.microservico.matheus.dto.PedidoCriadoResponse;
import com.microservico.matheus.dto.StatusPedidoResponse;
import com.microservico.matheus.events.OrderEventPublisher;
import com.microservico.matheus.model.ItemPedido;
import com.microservico.matheus.model.Pedido;
import com.microservico.matheus.model.Produto;
import com.microservico.matheus.model.StatusPedido;
import com.microservico.matheus.model.TipoEntrega;
import com.microservico.matheus.repositories.PedidoRepository;
import com.microservico.matheus.repositories.ProdutoRepository;

@Service
public class PedidoService {
    private final PedidoRepository pedidoRepository;
    private final ProdutoRepository produtoRepository;
    private final OrderEventPublisher orderEventPublisher;

    public PedidoService(
            PedidoRepository pedidoRepository,
            ProdutoRepository produtoRepository,
            OrderEventPublisher orderEventPublisher) {
        this.pedidoRepository = pedidoRepository;
        this.produtoRepository = produtoRepository;
        this.orderEventPublisher = orderEventPublisher;
    }

    @Transactional
    public PedidoCriadoResponse criar(CriarPedidoRequest request) {
        if (request.tipoEntrega() == TipoEntrega.SALAO) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Pedidos de salão devem ser criados pela operação interna.");
        }
        if (request.tipoEntrega() == TipoEntrega.DELIVERY && !StringUtils.hasText(request.endereco())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Informe o endereço para entrega.");
        }

        Map<Long, Produto> produtos = produtoRepository.findAllById(
                        request.itens().stream().map(item -> item.produtoId()).distinct().toList())
                .stream()
                .collect(Collectors.toMap(Produto::getId, Function.identity()));

        if (request.itens().stream().anyMatch(item -> !produtos.containsKey(item.produtoId()))) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Um ou mais produtos não existem no cardápio.");
        }

        Pedido pedido = new Pedido(
                request.nomeCliente().trim(),
                request.telefone().trim(),
                request.tipoEntrega(),
                StringUtils.hasText(request.endereco()) ? request.endereco().trim() : null,
                StringUtils.hasText(request.observacoes()) ? request.observacoes().trim() : null,
                BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP));

        BigDecimal total = BigDecimal.ZERO;
        for (var itemRequest : request.itens()) {
            Produto produto = produtos.get(itemRequest.produtoId());
            BigDecimal preco = BigDecimal.valueOf(produto.getPreco()).setScale(2, RoundingMode.HALF_UP);
            ItemPedido item = new ItemPedido(produto.getNome(), itemRequest.quantidade(), preco);
            pedido.adicionarItem(item);
            total = total.add(item.getSubtotal());
        }
        pedido.setTotal(total);

        Pedido salvo = pedidoRepository.save(pedido);
        orderEventPublisher.orderCreated(salvo);
        return new PedidoCriadoResponse(salvo.getId(), salvo.getStatus(), salvo.getTotal(), salvo.getCriadoEm());
    }

    @Transactional(readOnly = true)
    public StatusPedidoResponse consultarStatus(Long id) {
        Pedido pedido = encontrar(id);
        if (pedido.getTipoEntrega() == TipoEntrega.SALAO) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Pedido não encontrado.");
        }
        return new StatusPedidoResponse(pedido.getId(), pedido.getStatus());
    }

    @Transactional(readOnly = true)
    public List<PedidoAdminResponse> listar() {
        return pedidoRepository.findAllByTipoEntregaNotOrderByCriadoEmDesc(TipoEntrega.SALAO).stream()
                .map(this::paraRespostaAdmin)
                .toList();
    }

    @Transactional
    public PedidoAdminResponse atualizarStatus(Long id, StatusPedido status) {
        Pedido pedido = encontrar(id);
        if (pedido.getTipoEntrega() == TipoEntrega.SALAO) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Pedidos de salão devem avançar pela tela da cozinha.");
        }
        if (pedido.getStatus() != status) {
            pedido.setStatus(status);
            pedido = pedidoRepository.save(pedido);
            orderEventPublisher.orderStatusChanged(pedido);
        }
        return paraRespostaAdmin(pedido);
    }

    private Pedido encontrar(Long id) {
        return pedidoRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Pedido não encontrado."));
    }

    private PedidoAdminResponse paraRespostaAdmin(Pedido pedido) {
        return new PedidoAdminResponse(
                pedido.getId(),
                pedido.getNomeCliente(),
                pedido.getTelefone(),
                pedido.getTipoEntrega(),
                pedido.getEndereco(),
                pedido.getObservacoes(),
                pedido.getStatus(),
                pedido.getTotal(),
                pedido.getCriadoEm(),
                pedido.getItens().stream()
                        .map(item -> new PedidoAdminResponse.ItemResponse(
                                item.getNomeProduto(), item.getQuantidade(), item.getSubtotal()))
                        .toList());
    }
}
