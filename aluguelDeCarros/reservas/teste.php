<?php
declare(strict_types=1);
require __DIR__ . '/Reservas.php';

$arquivo = tempnam(sys_get_temp_dir(), 'reservas-');
if ($arquivo === false) throw new RuntimeException('Arquivo de teste indisponível.');
try {
    $primeiraConexao = new Reservas($arquivo);
    $segundaConexao = new Reservas($arquivo);
    if ($primeiraConexao->reservar('compacto', '2030-05-10', '2030-05-12') !== 1) {
        throw new RuntimeException('A primeira reserva não foi gravada.');
    }
    try {
        $segundaConexao->reservar('compacto', '2030-05-11', '2030-05-13');
        throw new RuntimeException('O período sobreposto foi aceito.');
    } catch (ConflitoDeReserva) {
        // A segunda conexão deve observar a reserva e rejeitar a sobreposição.
    }
    if ($segundaConexao->reservar('compacto', '2030-05-12', '2030-05-13') !== 2) {
        throw new RuntimeException('O limite de devolução deve permitir nova retirada.');
    }
    if ($primeiraConexao->reservar('sedan', '2030-05-11', '2030-05-13') !== 3) {
        throw new RuntimeException('Uma reserva de outro veículo deve ser independente.');
    }
    try {
        $primeiraConexao->reservar('sedan', '2030-02-30', '2030-03-04');
        throw new RuntimeException('Uma data inexistente foi aceita.');
    } catch (InvalidArgumentException) {
        // Datas normalizadas implicitamente devem ser rejeitadas.
    }
    $lista = $segundaConexao->listar();
    if (array_column($lista, 'id') !== [1, 3, 2] || count($lista) !== 3) {
        throw new RuntimeException('A agenda deve incluir apenas reservas aceitas, em ordem de retirada.');
    }
    echo "6 verificações passaram.\n";
} finally {
    unset($primeiraConexao, $segundaConexao);
    unlink($arquivo);
}
