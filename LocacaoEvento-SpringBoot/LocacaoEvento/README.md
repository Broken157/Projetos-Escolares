# Simulador de locação de eventos

Aplicação Spring Boot e Thymeleaf para estimar locações, com preço por hora, duração, número de convidados e desconto. O serviço calcula valores com `BigDecimal` e arredonda o desconto para centavos.

| Total base | Desconto |
| --- | --- |
| Até R$ 1.000,00 | 0% |
| Acima de R$ 1.000,00 até R$ 3.000,00 | 5% |
| Acima de R$ 3.000,00 | 12% |

Até 50 convidados a categoria é Pequeno. De 51 a 150, Médio. A partir de 151, Grande.

## Executar

Com Java 17 ou superior, use `./mvnw spring-boot:run` e abra `http://localhost:8080/locacao`. No Windows, use `mvnw.cmd`. O formulário exibe o erro e preserva os dados preenchidos quando um valor está fora da faixa.

```text
GET /api/orcamento?convidados=80&horas=4&valorHora=450.00
```

O resultado desse exemplo é R$ 1.800,00 de base, 5% de desconto e R$ 1.710,00 de total. A API usa as mesmas regras do formulário e responde HTTP 400 com mensagem para entradas inválidas. Execute `./mvnw test` para verificar as faixas e os fluxos HTTP.

[Experimente a versão gratuita no navegador](https://broken157.github.io/demonstracoes-projetos/simulador-locacao/).

## Planejamento de eventos

O site Estúdio de Eventos permite escolher espaço, detalhar serviços, salvar cenários e comparar valores. O catálogo é fictício, com serviços cobrados por evento, hora ou pessoa. A capacidade aparece como aviso e o desconto incide sobre o espaço.

A API Spring oferece o mesmo catálogo e o mesmo cálculo em GET /api/orcamento/planejamento?espaco=terraco&convidados=80&horas=4&servicos=som. O cenário de referência retorna R$ 2.030,00.

[Abrir Estúdio de Eventos](https://broken157.github.io/demonstracoes-projetos/simulador-locacao/).
