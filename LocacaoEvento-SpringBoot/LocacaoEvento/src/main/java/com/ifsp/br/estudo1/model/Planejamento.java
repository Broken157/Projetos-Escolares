
package com.ifsp.br.estudo1.model;

import java.math.BigDecimal;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;

public record Planejamento(Espaco espaco, Orcamento locacao, List<Item> servicos,
                          BigDecimal total, int convidadosExcedentes) {
    public record Espaco(String id, String nome, BigDecimal valorHora, int capacidade) {}
    public record Item(String id, String nome, int quantidade, BigDecimal valorUnitario, BigDecimal total) {}
    private enum Unidade { EVENTO, HORA, PESSOA }
    private record Servico(String nome, Unidade unidade, BigDecimal preco) {}

    private static final Map<String, Espaco> ESPACOS = Map.of(
            "terraco", new Espaco("terraco", "Terraço", BigDecimal.valueOf(450), 100),
            "salao", new Espaco("salao", "Salão", BigDecimal.valueOf(580), 220),
            "jardim", new Espaco("jardim", "Jardim", BigDecimal.valueOf(360), 65));

    private static final Map<String, Servico> SERVICOS = Map.of(
            "som", new Servico("Som e microfones", Unidade.EVENTO, BigDecimal.valueOf(320)),
            "luz", new Servico("Iluminação de ambiente", Unidade.HORA, BigDecimal.valueOf(95)),
            "cafe", new Servico("Coffee break", Unidade.PESSOA, BigDecimal.valueOf(26)),
            "limpeza", new Servico("Limpeza pós-evento", Unidade.EVENTO, BigDecimal.valueOf(180)));

    public static Planejamento calcular(String idEspaco, int convidados, int horas, List<String> idsServicos) {
        var espaco = ESPACOS.get(idEspaco);
        if (espaco == null) throw new IllegalArgumentException("Escolha um espaço disponível no catálogo.");
        var locacao = Orcamento.calcular(convidados, horas, espaco.valorHora());
        var itens = new LinkedHashSet<>(idsServicos).stream().map(id -> {
            var servico = SERVICOS.get(id);
            if (servico == null) throw new IllegalArgumentException("Serviço fora do catálogo.");
            int quantidade = switch (servico.unidade()) {
                case EVENTO -> 1;
                case HORA -> horas;
                case PESSOA -> convidados;
            };
            return new Item(id, servico.nome(), quantidade, servico.preco(),
                    servico.preco().multiply(BigDecimal.valueOf(quantidade)));
        }).toList();
        var total = itens.stream().map(Item::total).reduce(locacao.total(), BigDecimal::add);
        return new Planejamento(espaco, locacao, itens, total, Math.max(0, convidados - espaco.capacidade()));
    }
}
