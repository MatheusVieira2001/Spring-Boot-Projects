package com.matheus.transfer.controller;

import com.matheus.transfer.dto.TransferDTO;
import com.matheus.transfer.entity.Transfer;
import com.matheus.transfer.service.TransferService;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.validation.annotation.Validated;
import javax.validation.Valid;
import io.swagger.v3.oas.annotations.responses.ApiResponse;

/**
 * Controlador para operações de transferência.
 */
@Validated
@Tag(name = "Transferências", description = "Operações de agendamento e cálculo de taxas de transferências")
@RestController
@RequestMapping("/transfers")
public class TransferController {

    private static final Logger LOGGER = LogManager.getLogger(TransferController.class);

    private final TransferService transferService;

    public TransferController(TransferService transferService) {
        this.transferService = transferService;
    }

    /**
     * Agenda uma nova transferência.
     * @param transferDTO O DTO da transferência.
     * @param principal O principal do usuário autenticado.
     * @return A transferência agendada.
     */
    @Operation(summary = "Agendar nova transferência", description = "Realiza o agendamento de uma nova transferência entre contas, calculando e aplicando a taxa conforme a regra do negócio.",
            responses = {
                @ApiResponse(responseCode = "201", description = "Transferência agendada com sucesso"),
                @ApiResponse(responseCode = "400", description = "Parâmetros inválidos ou erro de negócio")
            })
    @PostMapping
    public ResponseEntity<?> scheduleTransfer(@Valid @RequestBody TransferDTO transferDTO, Principal principal) {
        LOGGER.info("Received request to schedule transfer for user {}", principal.getName());
        try {
            Transfer transfer = transferService.scheduleTransfer(transferDTO, principal.getName());
            LOGGER.info("Transfer scheduled successfully with id {}", transfer.getId());
            return ResponseEntity.status(org.springframework.http.HttpStatus.CREATED).body(transfer);
        } catch (IllegalArgumentException e) {
            LOGGER.error("Error scheduling transfer: {}", e.getMessage());
            return ResponseEntity.badRequest().body(java.util.Map.of("error", e.getMessage()));
        }
    }

    /**
     * Retorna todas as transferências.
     * @return Uma lista de todas as transferências.
     */
    @Operation(summary = "Listar transferências", description = "Retorna todas as transferências cadastradas no sistema.",
            responses = {
                @ApiResponse(responseCode = "200", description = "Lista retornada"),
                @ApiResponse(responseCode = "204", description = "Nenhuma transferência encontrada")
            })
    @GetMapping
    public ResponseEntity<List<Transfer>> getAllTransfers() {
        LOGGER.info("Received request to get all transfers");
        var result = transferService.getAllTransfers();
        if (result == null || result.isEmpty()) {
            LOGGER.info("No transfers found");
            return ResponseEntity.noContent().build();
        }
        LOGGER.info("Found {} transfers", result.size());
        return ResponseEntity.ok(result);
    }

    /**
     * Calcula a taxa de uma transferência.
     * @param transferDTO O DTO da transferência.
     * @return A taxa calculada.
     */
    @Operation(summary = "Calcular taxa da transferência", description = "Calcula a taxa (fee) de uma transferência sem efetivar o agendamento.",
            responses = {
                @ApiResponse(responseCode = "200", description = "Taxa calculada"),
                @ApiResponse(responseCode = "400", description = "Dados inválidos para cálculo de taxa")
            })
    @PostMapping("/calculate-fee")
    public ResponseEntity<?> calculateFee(@Valid @RequestBody TransferDTO transferDTO) {
        LOGGER.info("Received request to calculate fee for transfer");
        try {
            java.math.BigDecimal fee = transferService.calculateFee(transferDTO);
            LOGGER.info("Calculated fee: {}", fee);
            return ResponseEntity.ok(fee);
        } catch (IllegalArgumentException e) {
            LOGGER.error("Error calculating fee: {}", e.getMessage());
            return ResponseEntity.badRequest().body(java.util.Map.of("error", e.getMessage()));
        }
    }
}
