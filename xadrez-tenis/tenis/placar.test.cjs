const test = require('node:test');
const assert = require('node:assert/strict');
const { pontuacao } = require('./placar');

test('game simples, iguais, vantagem e fechamento por dois pontos', () => {
    assert.deepEqual(pontuacao([0, 0]).placar, ['0', '0']);
    assert.deepEqual(pontuacao([2, 1]).placar, ['30', '15']);
    assert.equal(pontuacao([4, 2]).terminou, true);
    assert.equal(pontuacao([3, 3]).status, '40 iguais.');
    assert.deepEqual(pontuacao([3, 4]).placar, ['40', 'Vantagem']);
    assert.equal(pontuacao([4, 4]).terminou, false);
    assert.equal(pontuacao([4, 6]).status, 'Game do jogador B.');
});
