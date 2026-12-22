package com.microservico.matheus;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.server.ResponseStatusException;

import com.microservico.matheus.dto.CriarPedidoRequest;
import com.microservico.matheus.dto.ItemPedidoRequest;
import com.microservico.matheus.events.OrderEventPublisher;
import com.microservico.matheus.model.Pedido;
import com.microservico.matheus.model.Produto;
import com.microservico.matheus.model.StatusPedido;
import com.microservico.matheus.model.TipoEntrega;
import com.microservico.matheus.repositories.PedidoRepository;
import com.microservico.matheus.repositories.ProdutoRepository;
import com.microservico.matheus.service.PedidoService;

@ExtendWith(MockitoExtension.class)
class PedidoServiceTest {
    @Mock
    private PedidoRepository pedidoRepository;

    @Mock
    private ProdutoRepository produtoRepository;

    @Mock
    private OrderEventPublisher orderEventPublisher;

    @InjectMocks
    private PedidoService pedidoService;

    @Test
    void criaPedidoComTotalCalculadoPeloPrecoDoCardapio() {
        Produto produto = produto(7L, 12.50);
        when(produtoRepository.findAllById(List.of(7L))).thenReturn(List.of(produto));
        when(pedidoRepository.save(org.mockito.ArgumentMatchers.any(Pedido.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
        CriarPedidoRequest request = new CriarPedidoRequest(
                "  Ana  ", "  11999990000  ", TipoEntrega.RETIRADA, null, null,
                List.of(new ItemPedidoRequest(7L, 2)));

        var response = pedidoService.criar(request);

        assertEquals(new BigDecimal("25.00"), response.total());
        assertEquals(StatusPedido.NOVO, response.status());
        verify(pedidoRepository).save(org.mockito.ArgumentMatchers.argThat(pedido ->
                "Ana".equals(pedido.getNomeCliente())
                        && "11999990000".equals(pedido.getTelefone())
                        && pedido.getItens().get(0).getPrecoUnitario().equals(new BigDecimal("12.50"))));
    }

    @Test
    void exigeEnderecoQuandoEntregaEmCasa() {
        CriarPedidoRequest request = new CriarPedidoRequest(
                "Ana", "11999990000", TipoEntrega.DELIVERY, " ", null,
                List.of(new ItemPedidoRequest(7L, 1)));

        assertThrows(ResponseStatusException.class, () -> pedidoService.criar(request));
    }

    @Test
    void rejeitaProdutoForaDoCardapio() {
        when(produtoRepository.findAllById(List.of(404L))).thenReturn(List.of());
        CriarPedidoRequest request = new CriarPedidoRequest(
                "Ana", "11999990000", TipoEntrega.RETIRADA, null, null,
                List.of(new ItemPedidoRequest(404L, 1)));

        assertThrows(ResponseStatusException.class, () -> pedidoService.criar(request));
    }

    private Produto produto(Long id, double preco) {
        return new Produto(id, "Pizza", "Muçarela", "Pizzas", preco);
    }
}
