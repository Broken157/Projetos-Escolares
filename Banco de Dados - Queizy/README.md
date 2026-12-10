# Queizy

Projeto acadêmico de modelagem relacional para uma loja. A base inclui compras, itens, produtos, estoque, clientes, funcionários, fornecedores e endereços. A camada analítica expõe agregações sem dados identificáveis.

| Visão | O que mede |
| --- | --- |
| `vw_queizy_conciliacao` | Total gravado por compra, soma de itens e diferença. Inclui compras sem itens. |
| `vw_queizy_vendas_mensais` | Compras finalizadas, faturamento, tíquete médio e divergências. |
| `vw_queizy_vendas_categoria` | Faturamento por item, unidades e compras por categoria. O número de compras de categorias diferentes pode contar a mesma compra. |

No cliente MySQL, carregue `queizy.sql` em uma instância de teste que ainda não tenha o banco `queizy`. Em seguida, execute `analytics.sql` e `verificar-analytics.sql` com `SOURCE`. As visões preservam as tabelas originais. O teste acrescenta dados dentro de uma transação e desfaz suas alterações.

```sql
SELECT * FROM vw_queizy_vendas_mensais ORDER BY mes;
SELECT * FROM vw_queizy_vendas_categoria ORDER BY mes, total_itens DESC;
SELECT idCompra, diferenca FROM vw_queizy_conciliacao WHERE diferenca <> 0;
```

[Abrir o painel de vendas e conciliação](https://broken157.github.io/demonstracoes-projetos/queizy/).

O painel usa um recorte das duas cargas SQL versionadas. Para reproduzir o JSON público com Python 3, sem instalar dependências, execute nesta pasta:

```sh
python exportar_painel.py pedidos.json
```

O arquivo inclui somente identificador do pedido, data, pagamento, situação, totais e itens. Os valores monetários são exportados em centavos. A revisão da diferença é mantida no navegador.
