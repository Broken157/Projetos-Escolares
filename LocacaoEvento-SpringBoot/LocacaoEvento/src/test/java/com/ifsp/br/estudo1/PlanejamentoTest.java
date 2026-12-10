
package com.ifsp.br.estudo1;

import com.ifsp.br.estudo1.model.Planejamento;
import org.junit.jupiter.api.Test;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class PlanejamentoTest {
    @Test
    void reproduzOCenarioPadraoDoSite() {
        var cenario = Planejamento.calcular("terraco", 80, 4, List.of("som"));
        assertEquals("2030.00", cenario.total().toPlainString());
        assertEquals("90.00", cenario.locacao().desconto().toPlainString());
        assertEquals(0, cenario.convidadosExcedentes());
    }

    @Test
    void cobraServicosPorUnidadeESinalizaCapacidadeSemDuplicar() {
        var cenario = Planejamento.calcular("jardim", 70, 4, List.of("cafe", "luz", "cafe"));
        assertEquals(2, cenario.servicos().size());
        assertEquals(70, cenario.servicos().get(0).quantidade());
        assertEquals("3568.00", cenario.total().toPlainString());
        assertEquals(5, cenario.convidadosExcedentes());
    }

    @Test
    void rejeitaCatalogoInvalido() {
        assertThrows(IllegalArgumentException.class, () -> Planejamento.calcular("desconhecido", 80, 4, List.of()));
        assertThrows(IllegalArgumentException.class, () -> Planejamento.calcular("terraco", 80, 4, List.of("desconhecido")));
    }
}
