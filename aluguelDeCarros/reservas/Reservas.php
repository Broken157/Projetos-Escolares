<?php
declare(strict_types=1);

final class ConflitoDeReserva extends RuntimeException {}

final class Reservas
{
    public const VEICULOS = ['compacto' => 'Compacto A', 'sedan' => 'Sedã B'];

    private PDO $banco;

    public function __construct(string $caminho)
    {
        $this->banco = new PDO('sqlite:' . $caminho, options: [PDO::ATTR_ERRMODE => PDO::ERRMODE_EXCEPTION]);
        $this->banco->exec('PRAGMA busy_timeout = 5000');
        $this->banco->exec(
            'CREATE TABLE IF NOT EXISTS reservas (
                id INTEGER PRIMARY KEY,
                veiculo TEXT NOT NULL,
                retirada TEXT NOT NULL,
                devolucao TEXT NOT NULL,
                CHECK (retirada < devolucao)
            )'
        );
        $this->banco->exec('CREATE INDEX IF NOT EXISTS periodo ON reservas (veiculo, retirada, devolucao)');
    }

    public function reservar(string $veiculo, string $retirada, string $devolucao): int
    {
        if (!isset(self::VEICULOS[$veiculo])) {
            throw new InvalidArgumentException('Escolha um veículo da lista.');
        }
        $inicio = self::data($retirada);
        $fim = self::data($devolucao);
        if ($inicio >= $fim) {
            throw new InvalidArgumentException('A devolução deve ser posterior à retirada.');
        }

        // BEGIN IMMEDIATE serializa a consulta e a gravação entre conexões.
        $this->banco->exec('BEGIN IMMEDIATE');
        try {
            $conflito = $this->banco->prepare(
                'SELECT 1 FROM reservas WHERE veiculo = ? AND retirada < ? AND devolucao > ? LIMIT 1'
            );
            $conflito->execute([$veiculo, $devolucao, $retirada]);
            if ($conflito->fetchColumn() !== false) {
                throw new ConflitoDeReserva('Este veículo já está reservado em parte do período escolhido.');
            }
            $inserir = $this->banco->prepare('INSERT INTO reservas (veiculo, retirada, devolucao) VALUES (?, ?, ?)');
            $inserir->execute([$veiculo, $retirada, $devolucao]);
            $id = (int) $this->banco->lastInsertId();
            $this->banco->exec('COMMIT');
            return $id;
        } catch (Throwable $erro) {
            $this->banco->exec('ROLLBACK');
            throw $erro;
        }
    }

    public function listar(): array
    {
        return $this->banco->query(
            'SELECT id, veiculo, retirada, devolucao FROM reservas ORDER BY retirada, id'
        )->fetchAll(PDO::FETCH_ASSOC);
    }

    private static function data(string $valor): DateTimeImmutable
    {
        $data = DateTimeImmutable::createFromFormat('!Y-m-d', $valor);
        if ($data === false || $data->format('Y-m-d') !== $valor || substr($valor, 0, 4) === '0000') {
            throw new InvalidArgumentException('Informe datas válidas de retirada e devolução.');
        }
        return $data;
    }
}
