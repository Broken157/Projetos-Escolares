final class Calculos {
    private Calculos() {}

    static int calcular(int x, int y, String operacao) {
        return switch (operacao) {
            case "+" -> Math.addExact(x, y);
            case "-" -> Math.subtractExact(x, y);
            case "*" -> Math.multiplyExact(x, y);
            case "/" -> dividir(x, y);
            default -> throw new IllegalArgumentException("Operação inválida.");
        };
    }

    private static int dividir(int x, int y) {
        if (y == 0) throw new ArithmeticException("Divisão por zero.");
        if (x == Integer.MIN_VALUE && y == -1) {
            throw new ArithmeticException("Resultado fora do limite de int.");
        }
        return x / y;
    }

    static long fatorial(int numero) {
        if (numero < 0 || numero > 20) {
            throw new IllegalArgumentException("Informe um inteiro de 0 a 20 para o fatorial.");
        }
        long resultado = 1;
        for (int fator = 2; fator <= numero; fator++) resultado *= fator;
        return resultado;
    }

    static int somarIntervalo(int inicio, int fim) {
        long menor = Math.min(inicio, fim);
        long maior = Math.max(inicio, fim);
        long quantidade = maior - menor + 1;
        long extremos = menor + maior;
        long soma = quantidade % 2 == 0 ? (quantidade / 2) * extremos : quantidade * (extremos / 2);
        return Math.toIntExact(soma);
    }
}
