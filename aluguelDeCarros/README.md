# Aluguel de carros

O formulário original desta pasta registra vendas em MySQL. O fluxo de locação acrescentado em `reservas/` demonstra uma reserva com frota fictícia e SQLite. A página inicial oferece acesso aos dois fluxos quando a alteração é aplicada ao repositório completo.

## Executar a reserva

Abra um terminal em `reservas/`. Use PHP 8 ou superior com `pdo_sqlite` habilitado.

```powershell
php teste.php
php -S 127.0.0.1:8080 -t public
```

Acesse `http://127.0.0.1:8080/`. Escolha o Compacto A e confirme de 10 a 12 de maio de 2030. Tente reservar o mesmo veículo de 11 a 13 de maio. O servidor responde HTTP 409. Uma retirada em 12 de maio pode ser confirmada, pois o período inclui a retirada e exclui a devolução.

A regra é aplicada por veículo, com consulta e inserção na mesma transação. O arquivo SQLite da demonstração fica no diretório temporário do sistema, fora da raiz pública. É possível apontar para outro arquivo com a variável `RESERVAS_DB`. O teste cobre persistência em duas conexões, sobreposição, períodos contíguos, independência por veículo e datas inválidas.

A agenda mostra os períodos registrados em ordem de retirada. [Simular a reserva no navegador](https://broken157.github.io/demonstracoes-projetos/aluguel-carros/).
