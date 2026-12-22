package com.microservico.matheus.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.server.ResponseStatusException;

import com.microservico.matheus.dto.AbrirComandaRequest;
import com.microservico.matheus.dto.ComandaResponse;
import com.microservico.matheus.dto.CriarPedidoComandaRequest;
import com.microservico.matheus.dto.FormaPagamentoResponse;
import com.microservico.matheus.dto.MesaRequest;
import com.microservico.matheus.dto.MesaResponse;
import com.microservico.matheus.dto.PedidoInternoResponse;
import com.microservico.matheus.events.OrderEventPublisher;
import com.microservico.matheus.model.Comanda;
import com.microservico.matheus.model.FormaPagamento;
import com.microservico.matheus.model.ItemPedido;
import com.microservico.matheus.model.Mesa;
import com.microservico.matheus.model.Pedido;
import com.microservico.matheus.model.StatusComanda;
import com.microservico.matheus.model.StatusPedido;
import com.microservico.matheus.model.TipoEntrega;
import com.microservico.matheus.repositories.ComandaRepository;
import com.microservico.matheus.repositories.FormaPagamentoRepository;
import com.microservico.matheus.repositories.MesaRepository;
import com.microservico.matheus.repositories.PedidoRepository;
import com.microservico.matheus.repositories.ProdutoRepository;
import com.microservico.matheus.model.Produto;

@Service
public class OperacaoSalaoService {
    private static final EnumSet<StatusPedido> STATUS_COZINHA = EnumSet.of(
            StatusPedido.NOVO, StatusPedido.CONFIRMADO,
            StatusPedido.ENVIADO_COZINHA, StatusPedido.EM_PREPARO);

    private final MesaRepository mesaRepository;
    private final ComandaRepository comandaRepository;
    private final PedidoRepository pedidoRepository;
    private final ProdutoRepository produtoRepository;
    private final FormaPagamentoRepository formaPagamentoRepository;
    private final OrderEventPublisher orderEventPublisher;

    public OperacaoSalaoService(
            MesaRepository mesaRepository,
            ComandaRepository comandaRepository,
            PedidoRepository pedidoRepository,
            ProdutoRepository produtoRepository,
            FormaPagamentoRepository formaPagamentoRepository,
            OrderEventPublisher orderEventPublisher) {
        this.mesaRepository = mesaRepository;
        this.comandaRepository = comandaRepository;
        this.pedidoRepository = pedidoRepository;
        this.produtoRepository = produtoRepository;
        this.formaPagamentoRepository = formaPagamentoRepository;
        this.orderEventPublisher = orderEventPublisher;
    }

    @Transactional(readOnly = true)
    public List<MesaResponse> listarMesas() {
        return respostasMesa(mesaRepository.findAllByOrderByNumeroAsc());
    }

    @Transactional(readOnly = true)
    public List<MesaResponse> listarMesasAtivas() {
        return respostasMesa(mesaRepository.findAllByAtivaTrueOrderByNumeroAsc());
    }

    private List<MesaResponse> respostasMesa(List<Mesa> mesas) {
        Map<Long, Comanda> abertasPorMesa = comandaRepository.findAllByStatusOrderByAbertaEmDesc(StatusComanda.ABERTA)
                .stream()
                .collect(Collectors.toMap(comanda -> comanda.getMesa().getId(), Function.identity(), (first, ignored) -> first));
        return mesas.stream()
                .map(mesa -> {
                    Comanda aberta = abertasPorMesa.get(mesa.getId());
                    return new MesaResponse(
                            mesa.getId(),
                            mesa.getNumero(),
                            mesa.getNome(),
                            mesa.isAtiva(),
                            aberta == null ? null : aberta.getId(),
                            aberta == null ? null : aberta.getCodigo(),
                            aberta == null ? BigDecimal.ZERO : totalComanda(aberta.getId()));
                })
                .toList();
    }

    @Transactional
    public MesaResponse criarMesa(MesaRequest request) {
        if (mesaRepository.existsByNumero(request.numero())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Já existe uma mesa com esse número.");
        }
        Mesa mesa = new Mesa(request.numero(), request.nome().trim());
        mesa.setAtiva(request.ativa());
        return paraMesa(mesaRepository.save(mesa), null);
    }

    @Transactional
    public MesaResponse atualizarMesa(Long id, MesaRequest request) {
        Mesa mesa = mesaRepository.findForUpdate(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Mesa não encontrada."));
        boolean temComandaAberta = comandaRepository
                .findByMesaIdAndStatus(id, StatusComanda.ABERTA).isPresent();
        if (temComandaAberta && (!request.ativa() || request.numero() != mesa.getNumero())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Feche a comanda antes de desativar ou renumerar a mesa.");
        }
        if (request.numero() != mesa.getNumero() && mesaRepository.existsByNumeroAndIdNot(request.numero(), id)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Já existe uma mesa com esse número.");
        }
        mesa.setNumero(request.numero());
        mesa.setNome(request.nome().trim());
        mesa.setAtiva(request.ativa());
        return paraMesa(mesaRepository.save(mesa), null);
    }

    @Transactional
    public ComandaResponse abrirComanda(AbrirComandaRequest request) {
        Mesa mesa = mesaRepository.findForUpdate(request.mesaId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Mesa não encontrada."));
        if (!mesa.isAtiva()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Ative a mesa antes de abrir uma comanda.");
        }
        if (comandaRepository.findByMesaIdAndStatus(mesa.getId(), StatusComanda.ABERTA).isPresent()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Esta mesa já possui uma comanda aberta.");
        }
        Comanda comanda = new Comanda("CMD-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase(), mesa);
        return paraComanda(comandaRepository.save(comanda));
    }

    @Transactional(readOnly = true)
    public List<ComandaResponse> listarComandasAbertas() {
        return comandaRepository.findAllByStatusOrderByAbertaEmDesc(StatusComanda.ABERTA).stream()
                .map(this::paraComanda)
                .toList();
    }

    @Transactional
    public ComandaResponse adicionarPedido(Long comandaId, CriarPedidoComandaRequest request) {
        Comanda comanda = comandaRepository.findForUpdate(comandaId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Comanda não encontrada."));
        exigirComandaAberta(comanda);

        Map<Long, Produto> produtos = produtoRepository.findAllById(
                        request.itens().stream().map(item -> item.produtoId()).distinct().toList())
                .stream()
                .collect(Collectors.toMap(Produto::getId, Function.identity()));
        if (request.itens().stream().anyMatch(item -> !produtos.containsKey(item.produtoId()))) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Um ou mais produtos não existem no cardápio.");
        }
        if (request.itens().stream().map(item -> produtos.get(item.produtoId())).anyMatch(produto -> !produto.isDisponivel())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Remova os produtos indisponíveis antes de enviar à cozinha.");
        }

        String observacoes = StringUtils.hasText(request.observacoes()) ? request.observacoes().trim() : null;
        Pedido pedido = new Pedido(
                comanda.getCodigo(),
                "",
                TipoEntrega.SALAO,
                null,
                observacoes,
                BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP));
        pedido.setComanda(comanda);
        pedido.setStatus(StatusPedido.ENVIADO_COZINHA);
        BigDecimal total = BigDecimal.ZERO;
        for (var itemRequest : request.itens()) {
            Produto produto = produtos.get(itemRequest.produtoId());
            BigDecimal preco = BigDecimal.valueOf(produto.getPreco()).setScale(2, RoundingMode.HALF_UP);
            ItemPedido item = new ItemPedido(produto.getNome(), itemRequest.quantidade(), preco);
            pedido.adicionarItem(item);
            total = total.add(item.getSubtotal());
        }
        pedido.setTotal(total);
        pedidoRepository.save(pedido);
        orderEventPublisher.orderCreated(pedido);
        return paraComanda(comanda);
    }

    @Transactional(readOnly = true)
    public List<PedidoInternoResponse> listarCozinha() {
        return pedidoRepository.findAllByStatusInOrderByCriadoEmAsc(STATUS_COZINHA)
                .stream()
                .map(this::paraPedidoInterno)
                .toList();
    }

    @Transactional
    public PedidoInternoResponse atualizarStatusCozinha(Long pedidoId, StatusPedido novoStatus) {
        Pedido pedido = pedidoRepository.findById(pedidoId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Pedido não encontrado."));
        boolean transicaoValida = ((pedido.getStatus() == StatusPedido.NOVO
                        || pedido.getStatus() == StatusPedido.CONFIRMADO
                        || pedido.getStatus() == StatusPedido.ENVIADO_COZINHA)
                        && novoStatus == StatusPedido.EM_PREPARO)
                || (pedido.getStatus() == StatusPedido.EM_PREPARO && novoStatus == StatusPedido.PRONTO);
        if (!transicaoValida) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "O pedido não pode avançar para essa etapa.");
        }
        pedido.setStatus(novoStatus);
        pedido = pedidoRepository.save(pedido);
        orderEventPublisher.orderStatusChanged(pedido);
        return paraPedidoInterno(pedido);
    }

    @Transactional
    public ComandaResponse fecharComanda(Long comandaId, Long formaPagamentoId) {
        Comanda comanda = comandaRepository.findForUpdate(comandaId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Comanda não encontrada."));
        exigirComandaAberta(comanda);
        List<Pedido> pedidos = pedidoRepository.findAllByComandaIdOrderByCriadoEmAsc(comandaId);
        if (pedidos.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Adicione ao menos um pedido antes de fechar a comanda.");
        }
        if (pedidos.stream().anyMatch(pedido -> pedido.getStatus() != StatusPedido.PRONTO)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Aguarde todos os pedidos ficarem prontos antes de fechar.");
        }
        FormaPagamento formaPagamento = formaPagamentoRepository.findById(formaPagamentoId)
                .filter(FormaPagamento::isAtiva)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Selecione um meio de pagamento ativo."));

        BigDecimal total = pedidos.stream()
                .map(Pedido::getTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(2, RoundingMode.HALF_UP);
        comanda.setTotalFinal(total);
        comanda.setFormaPagamento(formaPagamento);
        comanda.setFechadaEm(LocalDateTime.now());
        comanda.setStatus(StatusComanda.FECHADA);
        pedidos.forEach(pedido -> pedido.setStatus(StatusPedido.FINALIZADO));
        pedidoRepository.saveAll(pedidos);
        comandaRepository.save(comanda);
        return paraComanda(comanda);
    }

    private void exigirComandaAberta(Comanda comanda) {
        if (comanda.getStatus() != StatusComanda.ABERTA) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Esta comanda já está fechada.");
        }
    }

    private BigDecimal totalComanda(Long comandaId) {
        return pedidoRepository.findAllByComandaIdOrderByCriadoEmAsc(comandaId).stream()
                .map(Pedido::getTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(2, RoundingMode.HALF_UP);
    }

    private MesaResponse paraMesa(Mesa mesa, Comanda comanda) {
        return new MesaResponse(
                mesa.getId(), mesa.getNumero(), mesa.getNome(), mesa.isAtiva(),
                comanda == null ? null : comanda.getId(),
                comanda == null ? null : comanda.getCodigo(),
                comanda == null ? BigDecimal.ZERO : totalComanda(comanda.getId()));
    }

    private ComandaResponse paraComanda(Comanda comanda) {
        List<Pedido> pedidos = pedidoRepository.findAllByComandaIdOrderByCriadoEmAsc(comanda.getId());
        BigDecimal total = comanda.getTotalFinal() == null
                ? pedidos.stream().map(Pedido::getTotal).reduce(BigDecimal.ZERO, BigDecimal::add)
                : comanda.getTotalFinal();
        return new ComandaResponse(
                comanda.getId(),
                comanda.getCodigo(),
                comanda.getMesa().getNumero(),
                comanda.getMesa().getNome(),
                comanda.getStatus(),
                comanda.getAbertaEm(),
                comanda.getFechadaEm(),
                total.setScale(2, RoundingMode.HALF_UP),
                comanda.getFormaPagamentoNome(),
                pedidos.stream().map(this::paraPedidoInterno).toList());
    }

    private PedidoInternoResponse paraPedidoInterno(Pedido pedido) {
        Comanda comanda = pedido.getComanda();
        return new PedidoInternoResponse(
                pedido.getId(),
                pedido.getTipoEntrega(),
                comanda == null ? null : comanda.getCodigo(),
                comanda == null ? null : comanda.getMesa().getNumero(),
                comanda == null ? null : comanda.getMesa().getNome(),
                comanda == null ? pedido.getNomeCliente() : null,
                pedido.getStatus(),
                pedido.getCriadoEm(),
                pedido.getObservacoes(),
                pedido.getTotal(),
                pedido.getItens().stream()
                        .map(item -> new PedidoInternoResponse.ItemResponse(
                                item.getNomeProduto(), item.getQuantidade(), item.getSubtotal()))
                        .toList());
    }
}
