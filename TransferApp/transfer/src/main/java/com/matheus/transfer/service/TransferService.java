package com.matheus.transfer.service;

import com.matheus.transfer.dto.TransferDTO;
import com.matheus.transfer.entity.Transfer;
import com.matheus.transfer.entity.User;
import com.matheus.transfer.enums.TaxRule;
import com.matheus.transfer.repository.TransferRepository;
import com.matheus.transfer.repository.UserRepository;
import javax.validation.Valid;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

/**
 * Serviço para operações de transferência.
 */
@Service
public class TransferService {

    private static final Logger LOGGER = LogManager.getLogger(TransferService.class);

    private final TransferRepository transferRepository;
    private final UserRepository userRepository;

    public TransferService(TransferRepository transferRepository, UserRepository userRepository) {
        this.transferRepository = transferRepository;
        this.userRepository = userRepository;
    }

    /**
     * Agenda uma nova transferência.
     * @param transferDTO O DTO da transferência.
     * @param userId O ID do usuário que está agendando a transferência.
     * @return A transferência agendada.
     */
    public Transfer scheduleTransfer(@Valid TransferDTO transferDTO, String userId) {
        LOGGER.info("Scheduling transfer for user {}", userId);
        User user = userRepository.findById(Long.valueOf(userId))
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        long days = ChronoUnit.DAYS.between(LocalDate.now(), transferDTO.getTransferDate());
        BigDecimal tax = TaxRule.calculateTax(days, transferDTO.getAmount());

        Transfer transfer = new Transfer();
        transfer.setUser(user);
        transfer.setSourceAccount(transferDTO.getSourceAccount());
        transfer.setDestinationAccount(transferDTO.getDestinationAccount());
        transfer.setAmount(transferDTO.getAmount());
        transfer.setTransferDate(transferDTO.getTransferDate());
        transfer.setSchedulingDate(LocalDate.now());
        transfer.setTax(tax);

        Transfer savedTransfer = transferRepository.save(transfer);
        LOGGER.info("Transfer scheduled successfully with id {}", savedTransfer.getId());
        return savedTransfer;
    }

    /**
     * Retorna todas as transferências.
     * @return Uma lista de todas as transferências.
     */
    public List<Transfer> getAllTransfers() {
        LOGGER.info("Fetching all transfers");
        return transferRepository.findAll();
    }

    /**
     * Calcula a taxa de uma transferência.
     * @param transferDTO O DTO da transferência.
     * @return A taxa calculada.
     */
    public BigDecimal calculateFee(@Valid TransferDTO transferDTO) {
        LOGGER.info("Calculating fee for transfer");
        long days = ChronoUnit.DAYS.between(LocalDate.now(), transferDTO.getTransferDate());
        return TaxRule.calculateTax(days, transferDTO.getAmount());
    }
}
