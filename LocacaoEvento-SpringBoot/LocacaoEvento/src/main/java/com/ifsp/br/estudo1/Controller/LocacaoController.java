package com.ifsp.br.estudo1.Controller;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;

import com.ifsp.br.estudo1.model.Orcamento;
import com.ifsp.br.estudo1.model.Planejamento;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

@Controller
public class LocacaoController {
    @GetMapping("/locacao")
    public String exibirFormulario() {
        return "locacao";
    }

    @PostMapping("/resultados")
    public String locacao(@RequestParam String txtNome, @RequestParam String txtConvidados,
                          @RequestParam String txtHoras, @RequestParam String txtValorH, Model model) {
        model.addAttribute("nome", txtNome);
        model.addAttribute("convidados", txtConvidados);
        model.addAttribute("horas", txtHoras);
        model.addAttribute("valorHora", txtValorH);
        try {
            var nome = txtNome.trim();
            if (nome.isEmpty() || nome.length() > 120) {
                throw new IllegalArgumentException("Informe um nome com até 120 caracteres.");
            }
            var cotacao = cotar(txtConvidados, txtHoras, txtValorH);
            var moeda = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("pt-BR"));
            model.addAttribute("nome", nome);
            model.addAttribute("QuantidadeConvidados", cotacao.convidados());
            model.addAttribute("ValorBase", cotacao.valorBase().doubleValue());
            model.addAttribute("desconto", (double) cotacao.percentual());
            model.addAttribute("ValorFinal", cotacao.total().doubleValue());
            model.addAttribute("TipoE", cotacao.categoria());
            model.addAttribute("baseFormatada", moeda.format(cotacao.valorBase()));
            model.addAttribute("descontoFormatado", moeda.format(cotacao.desconto()));
            model.addAttribute("totalFormatado", moeda.format(cotacao.total()));
            return "resultados";
        } catch (IllegalArgumentException erro) {
            model.addAttribute("erro", erro.getMessage());
            return "locacao";
        }
    }

    @GetMapping("/api/orcamento")
    @ResponseBody
    public ResponseEntity<?> orcamento(@RequestParam String convidados, @RequestParam String horas,
                                      @RequestParam String valorHora) {
        try {
            return ResponseEntity.ok(cotar(convidados, horas, valorHora));
        } catch (IllegalArgumentException erro) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new ErroOrcamento(erro.getMessage()));
        }
    }

    @GetMapping("/api/orcamento/planejamento")
    @ResponseBody
    public ResponseEntity<?> planejamento(@RequestParam String espaco, @RequestParam int convidados,
                                         @RequestParam int horas,
                                         @RequestParam(defaultValue = "") List<String> servicos) {
        try {
            return ResponseEntity.ok(Planejamento.calcular(espaco, convidados, horas, servicos));
        } catch (IllegalArgumentException erro) {
            return ResponseEntity.badRequest().body(new ErroOrcamento(erro.getMessage()));
        }
    }

    private static Orcamento cotar(String convidados, String horas, String valorHora) {
        try {
            var valor = valorHora.trim();
            if (!valor.matches("[0-9]{1,6}(?:[.,][0-9]{1,2})?")) {
                throw new NumberFormatException();
            }
            return Orcamento.calcular(Integer.parseInt(convidados.trim()), Integer.parseInt(horas.trim()),
                    new BigDecimal(valor.replace(',', '.')));
        } catch (NumberFormatException erro) {
            throw new IllegalArgumentException("Use convidados e horas inteiros e um valor por hora com até duas casas decimais.");
        }
    }

    private record ErroOrcamento(String mensagem) {}
}
