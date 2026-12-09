USE queizy;

-- Uma linha por compra, inclusive compras sem itens. Totais monetários vêm de DECIMAL.
CREATE OR REPLACE VIEW vw_queizy_conciliacao AS
SELECT c.idCompra, c.dataCompra, c.finalizada, c.formaPagamento,
       c.valorTotalCompra AS total_registrado,
       COALESCE(SUM(i.valorTotal), 0.00) AS total_itens,
       c.valorTotalCompra - COALESCE(SUM(i.valorTotal), 0.00) AS diferenca
FROM compra c
LEFT JOIN itemCompra i ON i.idCompra = c.idCompra
GROUP BY c.idCompra, c.dataCompra, c.finalizada, c.formaPagamento, c.valorTotalCompra;

-- Tíquete médio a partir das compras finalizadas. Diferenças de conciliação permanecem visíveis.
CREATE OR REPLACE VIEW vw_queizy_vendas_mensais AS
SELECT DATE_FORMAT(dataCompra, '%Y-%m') AS mes,
       COUNT(*) AS compras, SUM(total_registrado) AS faturamento,
       ROUND(AVG(total_registrado), 2) AS ticket_medio,
       SUM(CASE WHEN diferenca <> 0 THEN 1 ELSE 0 END) AS divergencias
FROM vw_queizy_conciliacao
WHERE finalizada = TRUE
GROUP BY DATE_FORMAT(dataCompra, '%Y-%m');

-- O recorte de categoria usa o valor histórico gravado no item, não o preço atual do produto.
CREATE OR REPLACE VIEW vw_queizy_vendas_categoria AS
SELECT DATE_FORMAT(c.dataCompra, '%Y-%m') AS mes, g.idCategoria, g.nome AS categoria,
       COUNT(DISTINCT c.idCompra) AS compras, SUM(i.quantidade) AS unidades,
       SUM(i.valorTotal) AS total_itens
FROM compra c
JOIN itemCompra i ON i.idCompra = c.idCompra
JOIN produto p ON p.idProduto = i.idProduto
JOIN categoria g ON g.idCategoria = p.idCategoria
WHERE c.finalizada = TRUE
GROUP BY DATE_FORMAT(c.dataCompra, '%Y-%m'), g.idCategoria, g.nome;
