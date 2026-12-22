package com.microservico.matheus;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.ArgumentMatchers.anyCollection;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import com.microservico.matheus.model.Comanda;
import com.microservico.matheus.events.OrderEventPublisher;
import com.microservico.matheus.model.FormaPagamento;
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
import com.microservico.matheus.service.OperacaoSalaoService;

@ExtendWith(MockitoExtension.class)
class OperacaoSalaoServiceTest {
    @Mock
    private MesaRepository mesaRepository;

    @Mock
    private ComandaRepository comandaRepository;

    @Mock
    private PedidoRepository pedidoRepository;

    @Mock
    private ProdutoRepository produtoRepository;

    @Mock
    private FormaPagamentoRepository formaPagamentoRepository;

    @Mock
    private OrderEventPublisher orderEventPublisher;

    @InjectMocks
    private OperacaoSalaoService service;

    @Test
    void cozinhaAvancaPedidoNaOrdemEsperada() {
        Pedido pedido = pedido(StatusPedido.ENVIADO_COZINHA);
        when(pedidoRepository.findById(8L)).thenReturn(Optional.of(pedido));
        when(pedidoRepository.save(pedido)).thenReturn(pedido);

        service.atualizarStatusCozinha(8L, StatusPedido.EM_PREPARO);
        service.atualizarStatusCozinha(8L, StatusPedido.PRONTO);

        assertEquals(StatusPedido.PRONTO, pedido.getStatus());
        verify(pedidoRepository, times(2)).save(pedido);
    }

    @Test
    void cozinhaNaoPodePularEtapaDePreparo() {
        Pedido pedido = pedido(StatusPedido.ENVIADO_COZINHA);
        when(pedidoRepository.findById(8L)).thenReturn(Optional.of(pedido));

        ResponseStatusException error = assertThrows(
                ResponseStatusException.class,
                () -> service.atualizarStatusCozinha(8L, StatusPedido.PRONTO));

        assertEquals(HttpStatus.CONFLICT, error.getStatusCode());
        assertEquals(StatusPedido.ENVIADO_COZINHA, pedido.getStatus());
    }

    @Test
    void filaCozinhaIncluiPedidosNovosMasRemoveOsProntos() {
        when(pedidoRepository.findAllByStatusInOrderByCriadoEmAsc(anyCollection())).thenReturn(List.of());

        service.listarCozinha();

        verify(pedidoRepository).findAllByStatusInOrderByCriadoEmAsc(argThat(statuses ->
                statuses.contains(StatusPedido.NOVO)
                        && statuses.contains(StatusPedido.ENVIADO_COZINHA)
                        && !statuses.contains(StatusPedido.PRONTO)));
    }

    @Test
    void cozinhaPreparaDeliveryERemoveDaFilaAoMarcarPronto() {
        Pedido pedido = new Pedido(
                "Ana", "11999990000", TipoEntrega.DELIVERY, "Rua 1", null, new BigDecimal("32.50"));
        when(pedidoRepository.findById(8L)).thenReturn(Optional.of(pedido));
        when(pedidoRepository.save(pedido)).thenReturn(pedido);

        var preparando = service.atualizarStatusCozinha(8L, StatusPedido.EM_PREPARO);
        var pronto = service.atualizarStatusCozinha(8L, StatusPedido.PRONTO);

        assertEquals(TipoEntrega.DELIVERY, preparando.tipoEntrega());
        assertEquals("Ana", preparando.cliente());
        assertEquals(StatusPedido.PRONTO, pronto.status());
        verify(orderEventPublisher, times(2)).orderStatusChanged(pedido);
    }

    @Test
    void fechamentoRegistraMeioEFinalizaSemProcessarPagamento() {
        Mesa mesa = new Mesa(4, "Varanda");
        Comanda comanda = mock(Comanda.class);
        Pedido pedido = mock(Pedido.class);
        FormaPagamento forma = new FormaPagamento("Pix", 1);
        BigDecimal total = new BigDecimal("32.50");
        LocalDateTime createdAt = LocalDateTime.now();
        when(comanda.getId()).thenReturn(12L);
        when(comanda.getMesa()).thenReturn(mesa);
        when(comanda.getCodigo()).thenReturn("CMD-TESTE");
        when(comanda.getStatus()).thenReturn(StatusComanda.ABERTA, StatusComanda.FECHADA);
        when(comanda.getAbertaEm()).thenReturn(LocalDateTime.now());
        when(comanda.getFormaPagamentoNome()).thenReturn("Pix");
        when(comandaRepository.findForUpdate(12L)).thenReturn(Optional.of(comanda));
        when(pedidoRepository.findAllByComandaIdOrderByCriadoEmAsc(12L)).thenReturn(List.of(pedido));
        when(pedido.getId()).thenReturn(21L);
        when(pedido.getTotal()).thenReturn(total);
        when(pedido.getComanda()).thenReturn(comanda);
        when(pedido.getStatus()).thenReturn(StatusPedido.PRONTO);
        when(pedido.getCriadoEm()).thenReturn(createdAt);
        when(pedido.getObservacoes()).thenReturn(null);
        when(pedido.getItens()).thenReturn(List.of());
        when(formaPagamentoRepository.findById(3L)).thenReturn(Optional.of(forma));
        doReturn(comanda).when(comandaRepository).save(comanda);

        var response = service.fecharComanda(12L, 3L);

        assertEquals(StatusComanda.FECHADA, response.status());
        assertEquals(total, response.total());
        assertEquals("Pix", response.formaPagamentoNome());
        verify(comanda).setFormaPagamento(forma);
        verify(comanda).setStatus(StatusComanda.FECHADA);
        verify(pedido).setStatus(StatusPedido.FINALIZADO);
    }

    private Pedido pedido(StatusPedido status) {
        Mesa mesa = new Mesa(4, "Varanda");
        Comanda comanda = new Comanda("CMD-TESTE", mesa);
        Pedido pedido = new Pedido(
                "CMD-TESTE", "", TipoEntrega.SALAO, null, null, new BigDecimal("32.50"));
        pedido.setComanda(comanda);
        pedido.setStatus(status);
        return pedido;
    }
}
