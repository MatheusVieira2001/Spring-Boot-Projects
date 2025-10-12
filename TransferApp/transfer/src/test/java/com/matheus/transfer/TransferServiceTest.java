package com.matheus.transfer;

import com.matheus.transfer.dto.TransferDTO;
import com.matheus.transfer.entity.Transfer;
import com.matheus.transfer.entity.User;
import com.matheus.transfer.repository.TransferRepository;
import com.matheus.transfer.repository.UserRepository;
import com.matheus.transfer.service.TransferService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class TransferServiceTest {
    private static final Logger logger = LogManager.getLogger(TransferServiceTest.class);
    @Mock
    private TransferRepository transferRepository;
    @Mock
    private UserRepository userRepository;
    @InjectMocks
    private TransferService transferService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        logger.info("[SETUP] Mocking repositories para os testes");
    }

    @Test
    void deveAgendarTransferenciaComTaxaCorreta() {
        logger.info("[TESTE] Iniciando teste: deveAgendarTransferenciaComTaxaCorreta");
        try {
            TransferDTO dto = new TransferDTO();
            dto.setSourceAccount("111");
            dto.setDestinationAccount("222");
            dto.setAmount(new BigDecimal("100.00"));
            dto.setTransferDate(LocalDate.now());
            Long userId = 1L;

            User user = new User();
            user.setId(userId);
            when(userRepository.findById(userId)).thenReturn(Optional.of(user));
            when(transferRepository.save(any(Transfer.class))).thenAnswer(i -> i.getArgument(0));

            Transfer agendada = transferService.scheduleTransfer(dto, userId.toString());

            assertNotNull(agendada);
            assertEquals("111", agendada.getSourceAccount());
            assertEquals("222", agendada.getDestinationAccount());
            assertEquals(dto.getAmount(), agendada.getAmount());
            assertEquals(0, new BigDecimal("3.00").compareTo(agendada.getTax()));
            logger.info("[SUCESSO] Transferência agendada corretamente.");
        } catch(Exception e) {
            logger.error("[ERRO] Falha durante teste de agendamento: {}", e.getMessage());
            throw e;
        }
    }

    @Test
    void deveListarTransferencias() {
        logger.info("[TESTE] Iniciando teste: deveListarTransferencias");
        try {
            when(transferRepository.findAll()).thenReturn(List.of(new Transfer(), new Transfer()));
            List<Transfer> lista = transferService.getAllTransfers();
            assertEquals(2, lista.size());
            logger.info("[SUCESSO] Lista de transferências retornada corretamente.");
        } catch(Exception e) {
            logger.error("[ERRO] Falha durante teste de listagem: {}", e.getMessage());
            throw e;
        }
    }

    @Test
    void deveLancarExcecaoQuandoUsuarioNaoEncontrado() {
        logger.info("[TESTE] Iniciando teste: deveLancarExcecaoQuandoUsuarioNaoEncontrado");
        TransferDTO dto = new TransferDTO();
        dto.setSourceAccount("111");
        dto.setDestinationAccount("222");
        dto.setAmount(new BigDecimal("100.00"));
        dto.setTransferDate(LocalDate.now());
        when(userRepository.findById(anyLong())).thenReturn(Optional.empty());
        Exception e = assertThrows(IllegalArgumentException.class, () -> transferService.scheduleTransfer(dto, "404"));
        logger.info("[RESULTADO] Exceção lançada como esperado: {}", e.getMessage());
    }

    @Test
    void deveLancarExcecaoQuandoTaxaNaoAplicavel() {
        logger.info("[TESTE] Iniciando teste: deveLancarExcecaoQuandoTaxaNaoAplicavel");
        TransferDTO dto = new TransferDTO();
        dto.setSourceAccount("111");
        dto.setDestinationAccount("222");
        dto.setAmount(new BigDecimal("100.00"));
        dto.setTransferDate(LocalDate.now().plusDays(80));
        Long userId = 1L;
        when(userRepository.findById(userId)).thenReturn(Optional.of(new User()));
        Exception e = assertThrows(IllegalArgumentException.class, () -> transferService.scheduleTransfer(dto, userId.toString()));
        logger.info("[RESULTADO] Exceção lançada como esperado: {}", e.getMessage());
    }
}
