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
}
