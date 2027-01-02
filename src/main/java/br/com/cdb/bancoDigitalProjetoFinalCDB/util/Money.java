package br.com.cdb.bancoDigitalProjetoFinalCDB.util;

import br.com.cdb.bancoDigitalProjetoFinalCDB.exception.DadosInvalidosException;

import java.math.BigDecimal;
import java.math.RoundingMode;

public final class Money {
    public static final int SCALE = 2;
    public static final RoundingMode ROUNDING = RoundingMode.HALF_UP;
    public static final BigDecimal ZERO = BigDecimal.ZERO.setScale(SCALE, ROUNDING);

    private Money() {
    }

    public static BigDecimal normalize(BigDecimal value, String field) {
        if (value == null) {
            throw new DadosInvalidosException(field + " é obrigatório.");
        }
        BigDecimal normalized = value.setScale(SCALE, ROUNDING);
        if (normalized.precision() > 19) {
            throw new DadosInvalidosException(field + " excede o limite permitido.");
        }
        return normalized;
    }

    public static BigDecimal positive(BigDecimal value, String field) {
        BigDecimal normalized = normalize(value, field);
        if (normalized.signum() <= 0) {
            throw new DadosInvalidosException(field + " deve ser maior que zero.");
        }
        return normalized;
    }

    public static BigDecimal nonNegative(BigDecimal value, String field) {
        BigDecimal normalized = normalize(value, field);
        if (normalized.signum() < 0) {
            throw new DadosInvalidosException(field + " não pode ser negativo.");
        }
        return normalized;
    }
}
