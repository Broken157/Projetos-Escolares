<?php
declare(strict_types=1);
require dirname(__DIR__) . '/Reservas.php';

session_start();
$_SESSION['csrf_reservas'] ??= bin2hex(random_bytes(32));
$token = $_SESSION['csrf_reservas'];
$mensagem = $_SESSION['reserva_confirmada'] ?? '';
unset($_SESSION['reserva_confirmada']);
$status = 200;
$caminho = getenv('RESERVAS_DB') ?: sys_get_temp_dir() . DIRECTORY_SEPARATOR
    . 'reservas-' . hash('sha256', __DIR__) . '.sqlite';

function campo(string $nome): string
{
    $valor = $_POST[$nome] ?? '';
    return is_string($valor) ? $valor : '';
}

function html(string $valor): string
{
    return htmlspecialchars($valor, ENT_QUOTES | ENT_SUBSTITUTE, 'UTF-8');
}

if ($_SERVER['REQUEST_METHOD'] === 'POST') {
    if (!hash_equals($token, campo('csrf'))) {
        $status = 403;
        $mensagem = 'Sessão expirada. Abra o formulário novamente.';
    } else {
        try {
            $id = (new Reservas($caminho))->reservar(campo('veiculo'), campo('retirada'), campo('devolucao'));
            $_SESSION['reserva_confirmada'] = 'Reserva ' . $id . ' confirmada.';
            header('Location: index.php', true, 303);
            exit;
        } catch (ConflitoDeReserva $erro) {
            $status = 409;
            $mensagem = $erro->getMessage();
        } catch (InvalidArgumentException $erro) {
            $status = 422;
            $mensagem = $erro->getMessage();
        } catch (PDOException) {
            $status = 503;
            $mensagem = 'Reserva indisponível no momento. Tente novamente.';
        }
    }
}
$reservas = [];
if (is_file($caminho)) {
    try {
        $reservas = (new Reservas($caminho))->listar();
    } catch (PDOException) {
        $status = 503;
        $mensagem = 'A agenda está indisponível no momento.';
    }
}
http_response_code($status);
?>
<!doctype html>
<html lang="pt-BR">
<head>
    <meta charset="utf-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Reserva de veículos</title>
    <style>
        body { margin: 2rem auto; width: min(35rem, 90vw); font: 1rem/1.55 system-ui, sans-serif; color: #182431; }
        form { display: grid; gap: 1rem; padding: 1.5rem; background: #edf2f6; border-radius: .75rem; }
        label { display: grid; gap: .25rem; font-weight: 600; }
        button, input, select { box-sizing: border-box; min-height: 2.75rem; padding: .45rem; font: inherit; width: 100%; }
        button { background: #173a55; color: white; border: 0; cursor: pointer; }
        :focus-visible { outline: 3px solid #985900; outline-offset: 3px; }
    </style>
</head>
<body>
<main>
    <h1>Reserva de veículos</h1>
    <p>Escolha um veículo e o período. A data de devolução pode ser a data de retirada de outra reserva.</p>
    <?php if ($mensagem !== ''): ?>
        <p role="<?= $status >= 400 ? 'alert' : 'status' ?>"><?= html($mensagem) ?></p>
    <?php endif; ?>
    <form method="post">
        <input type="hidden" name="csrf" value="<?= html($token) ?>">
        <label>Veículo
            <select name="veiculo" required>
                <option value="">Selecione</option>
                <?php foreach (Reservas::VEICULOS as $codigo => $nome): ?>
                    <option value="<?= html($codigo) ?>" <?= campo('veiculo') === $codigo ? 'selected' : '' ?>><?= html($nome) ?></option>
                <?php endforeach; ?>
            </select>
        </label>
        <label>Retirada <input name="retirada" type="date" value="<?= html(campo('retirada')) ?>" required></label>
        <label>Devolução <input name="devolucao" type="date" value="<?= html(campo('devolucao')) ?>" required></label>
        <button>Confirmar reserva</button>
    </form>
    <h2>Agenda de reservas</h2>
    <?php if (count($reservas) === 0): ?>
        <p>Nenhuma reserva cadastrada.</p>
    <?php else: ?>
        <ul>
            <?php foreach ($reservas as $reserva): ?>
                <li><?= html(Reservas::VEICULOS[$reserva['veiculo']] ?? $reserva['veiculo']) ?> ·
                    <?= html((new DateTimeImmutable($reserva['retirada']))->format('d/m/Y')) ?> a
                    <?= html((new DateTimeImmutable($reserva['devolucao']))->format('d/m/Y')) ?></li>
            <?php endforeach; ?>
        </ul>
    <?php endif; ?>
</main>
</body>
</html>
