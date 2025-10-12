package com.matheus.transfer;

import com.matheus.transfer.enums.TaxRule;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import static org.junit.jupiter.api.Assertions.*;

class TaxRuleTest {
    private static final Logger logger = LogManager.getLogger(TaxRuleTest.class);

    @Test
    void calcularTaxaMesmoDia() {
        logger.info("[TESTE] calcularTaxaMesmoDia");
        BigDecimal taxa = TaxRule.calculateTax(0, new BigDecimal("100.00"));
        assertEquals(new BigDecimal("3.00"), taxa.setScale(2));
        logger.info("[SUCESSO] Taxa dia 0, valor R$100 => R$3.00");
    }

    @Test
    void calcularTaxa1a10Dias() {
        logger.info("[TESTE] calcularTaxa1a10Dias");
        BigDecimal taxa = TaxRule.calculateTax(5, new BigDecimal("100.00"));
        assertEquals(new BigDecimal("12.00"), taxa.setScale(2));
        logger.info("[SUCESSO] Taxa entre 1 e 10 dias, valor R$100 => R$12.00");
    }

    @Test
    void calcularTaxa11a20Dias() {
        logger.info("[TESTE] calcularTaxa11a20Dias");
        BigDecimal taxa = TaxRule.calculateTax(15, new BigDecimal("200.00"));
        assertEquals(new BigDecimal("16.40"), taxa.setScale(2));
        logger.info("[SUCESSO] Taxa entre 11 e 20 dias, valor R$200 => R$16.40");
    }

    @Test
    void calcularTaxa21a30Dias() {
        logger.info("[TESTE] calcularTaxa21a30Dias");
        BigDecimal taxa = TaxRule.calculateTax(25, new BigDecimal("100.00"));
        assertEquals(new BigDecimal("6.90"), taxa.setScale(2));
        logger.info("[SUCESSO] Taxa entre 21 e 30 dias, valor R$100 => R$6.90");
    }

    @Test
    void calcularTaxa31a40Dias() {
        logger.info("[TESTE] calcularTaxa31a40Dias");
        BigDecimal taxa = TaxRule.calculateTax(33, new BigDecimal("250.00"));
        assertEquals(new BigDecimal("11.75"), taxa.setScale(2));
        logger.info("[SUCESSO] Taxa entre 31 e 40 dias, valor R$250 => R$11.75");
    }

    @Test
    void calcularTaxa41a50Dias() {
        logger.info("[TESTE] calcularTaxa41a50Dias");
        BigDecimal taxa = TaxRule.calculateTax(45, new BigDecimal("400.00"));
        assertEquals(new BigDecimal("6.80"), taxa.setScale(2));
        logger.info("[SUCESSO] Taxa entre 41 e 50 dias, valor R$400 => R$6.80");
    }

    @Test
    void deveFalharSeNaoHaTaxaAplicavel() {
        logger.info("[TESTE] deveFalharSeNaoHaTaxaAplicavel");
        Exception ex = assertThrows(IllegalArgumentException.class, () -> {
            TaxRule.calculateTax(80, new BigDecimal("100.00"));
        });
        logger.info("[RESULTADO] Exceção lançada como esperado: {}", ex.getMessage());
    }
}
