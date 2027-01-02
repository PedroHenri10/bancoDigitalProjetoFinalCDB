package br.com.cdb.bancoDigitalProjetoFinalCDB.util;

import br.com.cdb.bancoDigitalProjetoFinalCDB.exception.DadosInvalidosException;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class MoneyTest {
    @Test
    void roundsToTwoFractionDigitsUsingHalfUp() {
        assertEquals(new BigDecimal("1.01"), Money.normalize(new BigDecimal("1.005"), "valor"));
        assertEquals(new BigDecimal("1.00"), Money.normalize(new BigDecimal("1"), "valor"));
    }

    @Test
    void rejectsAmountsThatRoundToZeroAndAmountsOutsideDatabasePrecision() {
        assertThrows(DadosInvalidosException.class,
                () -> Money.positive(new BigDecimal("0.001"), "valor"));
        assertThrows(DadosInvalidosException.class,
                () -> Money.normalize(new BigDecimal("100000000000000000.00"), "valor"));
    }
}
