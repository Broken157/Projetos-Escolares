'use strict';
function pontuacao(pontos) {
    const maior = Math.max(...pontos);
    const menor = Math.min(...pontos);
    const lado = pontos.indexOf(maior);
    const jogador = ['A', 'B'][lado];
    if (maior >= 4 && maior - menor >= 2) {
        return { placar: pontos.map((_, i) => i === lado ? 'Game' : '—'), status: 'Game do jogador ' + jogador + '.', terminou: true };
    }
    if (menor >= 3) {
        return maior === menor
            ? { placar: ['40', '40'], status: '40 iguais.', terminou: false }
            : { placar: pontos.map(p => p === maior ? 'Vantagem' : '40'), status: 'Vantagem do jogador ' + jogador + '.', terminou: false };
    }
    return { placar: pontos.map(p => ['0', '15', '30', '40'][p]), status: 'Game em andamento.', terminou: false };
}

if (typeof module === 'object') module.exports = { pontuacao };
if (typeof document !== 'undefined') {
    const points = [0, 0];
    const buttons = document.querySelectorAll('[data-side]');
    const render = () => {
        const { placar, status, terminou } = pontuacao(points);
        document.getElementById('scoreA').textContent = placar[0];
        document.getElementById('scoreB').textContent = placar[1];
        document.getElementById('scoreStatus').textContent = status;
        for (const button of buttons) button.disabled = terminou;
    };
    for (const button of buttons) {
        button.addEventListener('click', () => { points[Number(button.dataset.side)]++; render(); });
    }
    document.getElementById('resetGame').addEventListener('click', () => { points.fill(0); render(); });
}
