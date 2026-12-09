package com.ifsp.br.estudo1;

import java.math.BigDecimal;

import com.ifsp.br.estudo1.model.Orcamento;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class OrcamentoTest {
    @Test
    void aplicaFaixasLegadasComCentavos() {
        assertEquals("1000.00", Orcamento.calcular(50, 1, new BigDecimal("1000")).total().toPlainString());
        assertEquals("950.01", Orcamento.calcular(51, 1, new BigDecimal("1000.01")).total().toPlainString());
        assertEquals("2850.00", Orcamento.calcular(150, 1, new BigDecimal("3000")).total().toPlainString());
        var quote = Orcamento.calcular(151, 1, new BigDecimal("3000.99"));
        assertEquals("360.12", quote.desconto().toPlainString());
        assertEquals("2640.87", quote.total().toPlainString());
        assertEquals("Evento Grande", quote.categoria());
    }

    @Test
    void rejeitaFaixasInvalidas() {
        assertThrows(IllegalArgumentException.class, () -> Orcamento.calcular(0, 1, BigDecimal.TEN));
        assertThrows(IllegalArgumentException.class, () -> Orcamento.calcular(1, 169, BigDecimal.TEN));
        assertThrows(IllegalArgumentException.class,
                () -> Orcamento.calcular(1, 1, new BigDecimal("10.001")));
    }
}
