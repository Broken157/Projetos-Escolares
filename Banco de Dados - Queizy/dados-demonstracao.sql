USE queizy;

-- Opcional. Execute uma vez após a carga original, em um banco descartável.
-- As compras abaixo usam referências dos dados de teste já existentes.
START TRANSACTION;
INSERT INTO compra (idCompra,idCliente,idFuncionario,dataCompra,valorTotalCompra,formaPagamento,finalizada)
VALUES
    (101,1,1,'2026-05-11',38.50,'PIX',TRUE),
    (102,2,1,'2026-05-20',58.70,'CARTAO',TRUE),
    (103,1,1,'2026-06-03',24.90,'PIX',TRUE),
    (104,2,1,'2026-06-07',58.60,'CARTAO',TRUE),
    (105,1,1,'2026-06-20',99.90,'PIX',FALSE);
INSERT INTO itemCompra (idItemCompra,idProduto,idCompra,quantidade,valorTotal)
VALUES
    (101,1,101,1,19.50),
    (102,2,101,2,19.00),
    (103,2,102,3,28.50),
    (104,3,102,2,30.20),
    (105,1,103,1,24.90),
    (106,2,104,2,21.00),
    (107,3,104,2,37.60),
    (108,2,105,1,10.50);
COMMIT;
