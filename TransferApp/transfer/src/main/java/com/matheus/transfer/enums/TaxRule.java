package com.matheus.transfer.enums;

import java.math.BigDecimal;
//import java.math.RoundingMode;
import java.util.Arrays;
import java.util.function.Function;

/**
 * Regras de taxação para transferências.
 */
public enum TaxRule {
    /**
     * Taxa para transferências no mesmo dia (0 dias).
     */
    SAME_DAY(0, 0, amount -> new BigDecimal("3.00")),
    /**
     * Taxa para transferências de 1 a 10 dias.
     */
    UP_TO_10_DAYS(1, 10, amount -> new BigDecimal("12.00")),
    /**
     * Taxa para transferências de 11 a 20 dias.
     */
    UP_TO_20_DAYS(11, 20, amount -> amount.multiply(new BigDecimal("0.082"))),
    /**
     * Taxa para transferências de 21 a 30 dias.
     */
    UP_TO_30_DAYS(21, 30, amount -> amount.multiply(new BigDecimal("0.069"))),
    /**
     * Taxa para transferências de 31 a 40 dias.
     */
    UP_TO_40_DAYS(31, 40, amount -> amount.multiply(new BigDecimal("0.047"))),
    /**
     * Taxa para transferências de 41 a 50 dias.
     */
    UP_TO_50_DAYS(41, 50, amount -> amount.multiply(new BigDecimal("0.017")));

    //private static final int SCALE = 2;
    //private static final RoundingMode ROUNDING = RoundingMode.HALF_UP;
    private final int minDays;
    private final int maxDays;
    private final Function<BigDecimal, BigDecimal> taxCalculation;

    TaxRule(int minDays, int maxDays, Function<BigDecimal, BigDecimal> taxCalculation) {
        this.minDays = minDays;
        this.maxDays = maxDays;
        this.taxCalculation = taxCalculation;
    }

    /**
     * Calcula a taxa para uma transferência.
     * @param days O número de dias até a transferência.
     * @param amount O valor da transferência.
     * @return A taxa calculada.
     */
    public static BigDecimal calculateTax(long days, BigDecimal amount) {
        return Arrays.stream(values())
                .filter(rule -> days >= rule.minDays && days <= rule.maxDays)
                .findFirst()
                .map(rule -> rule.taxCalculation.apply(amount))
                .orElseThrow(() -> new IllegalArgumentException("No applicable tax for the selected transfer date."));
    }
}
