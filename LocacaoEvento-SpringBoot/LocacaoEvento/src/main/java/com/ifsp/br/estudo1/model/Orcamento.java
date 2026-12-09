package com.ifsp.br.estudo1.model;

import java.math.BigDecimal;
import java.math.RoundingMode;

public record Orcamento(int convidados, int horas, BigDecimal valorHora, BigDecimal valorBase,
                        int percentual, BigDecimal desconto, BigDecimal total, String categoria) {
    public static Orcamento calcular(int convidados, int horas, BigDecimal valorHora) {
        if (convidados < 1 || convidados > 10_000) {
            throw new IllegalArgumentException("Informe de 1 a 10.000 convidados.");
        }
        if (horas < 1 || horas > 168) {
            throw new IllegalArgumentException("Informe de 1 a 168 horas.");
        }
        if (valorHora == null || valorHora.signum() <= 0
                || valorHora.stripTrailingZeros().scale() > 2
                || valorHora.compareTo(new BigDecimal("100000")) > 0) {
            throw new IllegalArgumentException("Informe um valor por hora entre R$ 0,01 e R$ 100.000,00.");
        }
        var hora = valorHora.setScale(2, RoundingMode.UNNECESSARY);
        var base = hora.multiply(BigDecimal.valueOf(horas));
        int taxa = faixa(base);
        var desconto = base.multiply(BigDecimal.valueOf(taxa, 2)).setScale(2, RoundingMode.HALF_UP);
        return new Orcamento(convidados, horas, hora, base, taxa, desconto, base.subtract(desconto),
                classificar(convidados));
    }

    static int faixa(BigDecimal base) {
        if (base.compareTo(BigDecimal.valueOf(1000)) <= 0) return 0;
        if (base.compareTo(BigDecimal.valueOf(3000)) <= 0) return 5;
        return 12;
    }

    static String classificar(int convidados) {
        if (convidados <= 50) return "Evento Pequeno";
        if (convidados <= 150) return "Evento Médio";
        return "Evento Grande";
    }
}
