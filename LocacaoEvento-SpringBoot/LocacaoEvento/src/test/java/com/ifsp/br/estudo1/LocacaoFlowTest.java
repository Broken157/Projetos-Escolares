package com.ifsp.br.estudo1;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
class LocacaoFlowTest {
    @Autowired
    WebApplicationContext context;

    @Test
    void opensFormAndCalculatesQuote() throws Exception {
        var mvc = MockMvcBuilders.webAppContextSetup(context).build();
        mvc.perform(get("/locacao"))
                .andExpect(status().isOk())
                .andExpect(view().name("locacao"));
        mvc.perform(post("/resultados")
                        .param("txtNome", "Cliente de exemplo")
                        .param("txtConvidados", "51")
                        .param("txtHoras", "2")
                        .param("txtValorH", "750"))
                .andExpect(status().isOk())
                .andExpect(view().name("resultados"))
                .andExpect(model().attribute("ValorBase", 1500.0))
                .andExpect(model().attribute("ValorFinal", 1425.0))
                .andExpect(model().attribute("TipoE", "Evento Médio"));
    }

    @Test
    void validaOrcamentoComCentavosEExibeErroDeEntrada() throws Exception {
        var mvc = MockMvcBuilders.webAppContextSetup(context).build();
        mvc.perform(get("/api/orcamento")
                .param("convidados", "151").param("horas", "1").param("valorHora", "3000,99"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total").value(2640.87))
                .andExpect(jsonPath("$.percentual").value(12))
                .andExpect(jsonPath("$.categoria").value("Evento Grande"));
        mvc.perform(get("/api/orcamento")
                .param("convidados", "0").param("horas", "1").param("valorHora", "900"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensagem").exists());
        mvc.perform(post("/resultados")
                .param("txtNome", "Pessoa de teste").param("txtConvidados", "25")
                .param("txtHoras", "0").param("txtValorH", "20.50"))
                .andExpect(status().isOk())
                .andExpect(view().name("locacao"))
                .andExpect(model().attribute("horas", "0"))
                .andExpect(model().attributeExists("erro"));
    }

    @Test
    void calculaPlanejamentoComServicosOpcionais() throws Exception {
        var mvc = MockMvcBuilders.webAppContextSetup(context).build();
        var rota = "/api/orcamento/planejamento";
        mvc.perform(get(rota).param("espaco", "terraco").param("convidados", "80").param("horas", "4"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total").value(1710.00))
                .andExpect(jsonPath("$.servicos").isEmpty());
        mvc.perform(get(rota).param("espaco", "terraco").param("convidados", "80").param("horas", "4")
                        .param("servicos", "som"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total").value(2030.00))
                .andExpect(jsonPath("$.servicos[0].quantidade").value(1));
        mvc.perform(get(rota).param("espaco", "terraco").param("convidados", "80").param("horas", "4")
                        .param("servicos", "desconhecido"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensagem").exists());
    }
}
