public class CalculosTest {
    public static void main(String[] args) {
        igual(11, Calculos.calcular(Calculos.calcular(3, 2, "*"), 5, "+"));
        igual(-2, Calculos.calcular(-7, 3, "/"));
        igual(0, Calculos.calcular(0, 1, "/"));
        igual(1, Calculos.fatorial(0));
        igual(2432902008176640000L, Calculos.fatorial(20));
        igual(6, Calculos.somarIntervalo(3, 1));
        igual(Integer.MIN_VALUE, Calculos.somarIntervalo(Integer.MIN_VALUE, Integer.MAX_VALUE));
        igual(Integer.MAX_VALUE, Calculos.somarIntervalo(Integer.MAX_VALUE, Integer.MAX_VALUE));
        falha(ArithmeticException.class, () -> Calculos.calcular(3, 0, "/"));
        falha(ArithmeticException.class, () -> Calculos.calcular(Integer.MIN_VALUE, -1, "/"));
        falha(ArithmeticException.class, () -> Calculos.calcular(Integer.MAX_VALUE, 1, "+"));
        falha(ArithmeticException.class, () -> Calculos.somarIntervalo(1, Integer.MAX_VALUE));
        falha(IllegalArgumentException.class, () -> Calculos.calcular(1, 2, "?"));
        falha(IllegalArgumentException.class, () -> Calculos.fatorial(-1));
        falha(IllegalArgumentException.class, () -> Calculos.fatorial(21));
        System.out.println("15 verificações passaram.");
    }

    private static void igual(long esperado, long atual) {
        if (esperado != atual) throw new AssertionError("Esperado " + esperado + ", obtido " + atual);
    }

    private static void falha(Class<? extends RuntimeException> tipo, Runnable acao) {
        try {
            acao.run();
        } catch (RuntimeException erro) {
            if (tipo.isInstance(erro)) return;
            throw erro;
        }
        throw new AssertionError("Esperava " + tipo.getSimpleName());
    }
}
