package com.matheus.transfer.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

import javax.validation.constraints.DecimalMin;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull; 

@Data
public class TransferDTO {

    private Long userId;
    @NotNull(message = "Conta de origem não pode ser nula")
    @NotBlank(message = "Conta de origem não pode ser vazia")
    private String sourceAccount = "XXXXXXXXXX";
    
    @NotNull(message = "Conta de destino não pode ser nula")
    @NotBlank(message = "Conta de destino não pode ser vazia")
    private String destinationAccount = "XXXXXXXXXX";
    
    @NotNull(message = "Valor da transferência não pode ser nulo")
    @DecimalMin(value = "0.01", inclusive = true, message = "Valor da transferência não pode ser menor que 0.01")
    private BigDecimal amount;
    
    @NotNull(message = "Data da transferência não pode ser nula")
    private LocalDate transferDate;
}
