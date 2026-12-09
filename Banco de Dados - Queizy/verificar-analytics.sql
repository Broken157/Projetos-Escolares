USE queizy;

DELIMITER $$
DROP PROCEDURE IF EXISTS verificar_queizy_analytics$$
CREATE PROCEDURE verificar_queizy_analytics()
BEGIN
    DECLARE estoque_antes INT;
    DECLARE rejeitada BOOLEAN DEFAULT FALSE;
    DECLARE produto_teste INT;
    DECLARE compra_teste INT;
    DECLARE cliente_teste INT;
    DECLARE funcionario_teste INT;
    DECLARE prox_item INT;
    DECLARE total_antes DECIMAL(14,2);
    DECLARE count_antes BIGINT;
    DECLARE EXIT HANDLER FOR SQLEXCEPTION
    BEGIN
        ROLLBACK;
        RESIGNAL;
    END;

    IF (SELECT COUNT(*) FROM vw_queizy_conciliacao) <> (SELECT COUNT(*) FROM compra) THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'A conciliação perdeu ou duplicou compras.';
    END IF;
    IF (SELECT COALESCE(SUM(faturamento), 0) FROM vw_queizy_vendas_mensais)
        <> (SELECT COALESCE(SUM(valorTotalCompra), 0) FROM compra WHERE finalizada = TRUE) THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'O faturamento mensal não fecha.';
    END IF;
    IF (SELECT COALESCE(SUM(total_itens), 0) FROM vw_queizy_vendas_categoria)
        <> (SELECT COALESCE(SUM(i.valorTotal), 0) FROM itemCompra i JOIN compra c USING(idCompra) WHERE c.finalizada = TRUE) THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'A soma por categoria não fecha.';
    END IF;

    START TRANSACTION;
    SELECT idProduto, quantidade INTO produto_teste, estoque_antes FROM produto
        ORDER BY idProduto LIMIT 1;
    SELECT MAX(idCompra)+1, MIN(idCliente), MIN(idFuncionario) INTO compra_teste, cliente_teste, funcionario_teste FROM compra;
    SELECT COALESCE(MAX(idItemCompra), 0)+1 INTO prox_item FROM itemCompra;
    SELECT COALESCE(SUM(faturamento), 0), COALESCE(SUM(compras), 0) INTO total_antes, count_antes FROM vw_queizy_vendas_mensais;
    INSERT INTO compra (idCompra,idCliente,idFuncionario,dataCompra,valorTotalCompra,formaPagamento,finalizada)
        VALUES (compra_teste,cliente_teste,funcionario_teste,'2026-03-10',999,'TESTE',FALSE);
    IF (SELECT COALESCE(SUM(faturamento), 0) FROM vw_queizy_vendas_mensais) <> total_antes
        OR (SELECT COALESCE(SUM(compras), 0) FROM vw_queizy_vendas_mensais) <> count_antes THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Uma compra em aberto alterou os indicadores.';
    END IF;
    IF (SELECT diferenca FROM vw_queizy_conciliacao WHERE idCompra = compra_teste) <> 999 THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Uma compra sem itens ficou invisível na conciliação.';
    END IF;
    BEGIN
        DECLARE CONTINUE HANDLER FOR SQLSTATE '45000' SET rejeitada = TRUE;
        INSERT INTO itemCompra (idItemCompra,idProduto,idCompra,quantidade,valorTotal)
            VALUES (prox_item,produto_teste,compra_teste,estoque_antes+1,0);
    END;
    IF NOT rejeitada OR (SELECT quantidade FROM produto WHERE idProduto = produto_teste) <> estoque_antes THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'A tentativa acima do estoque deveria ser rejeitada.';
    END IF;
    ROLLBACK;
    SELECT 'OK: conciliação, agregações, compra em aberto e estoque' AS resultado;
END$$
DELIMITER ;

CALL verificar_queizy_analytics();
DROP PROCEDURE verificar_queizy_analytics;
