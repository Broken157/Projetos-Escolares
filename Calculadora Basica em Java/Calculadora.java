import java.util.Scanner;
import java.util.List;
import java.util.ArrayList;

public class Calculadora {
    private static List<String> historico = new ArrayList<>();

    private static Long ultimoResultado;

    public static int calcular(int x, int y, String operacao) {
        return Calculos.calcular(x, y, operacao);
    }

    public static int leia(String mensagem, Scanner ler) {
        System.out.println(mensagem);
        while (ler.hasNext()) {
            if (ler.hasNextInt()) return ler.nextInt();
            if (ler.next().equalsIgnoreCase("ultimo")) {
                if (ultimoResultado != null) {
                    try {
                        return Math.toIntExact(ultimoResultado);
                    } catch (ArithmeticException erro) {
                        System.out.println("O último resultado não cabe em um operando inteiro.");
                    }
                } else {
                    System.out.println("Ainda não há um resultado para reutilizar.");
                }
            } else {
                System.out.println("Entrada inválida. Digite um número inteiro ou 'ultimo':");
            }
        }
        throw new java.util.NoSuchElementException();
    }

    public static void doisParametros(String operacao, Scanner ler) {
        int n1 = leia("Digite um valor: ", ler);
        int n2 = leia("Digite outro valor: ", ler);
        registrar(n1 + " " + operacao + " " + n2, calcular(n1, n2, operacao));
    }

    public static void main(String[] arg) {
        Scanner ler = new Scanner(System.in);
        String opcao;
        historico.clear();
        ultimoResultado = null;

        do {
            System.out.println("=======================================================");
            System.out.println("Bem vindo!! O que deseja?");
            System.out.println("");
            System.out.println("1 - Somar");
            System.out.println("2 - Subtrair");
            System.out.println("3 - Multiplicar");
            System.out.println("4 - Dividir");
            System.out.println("5 - Fatorial");
            System.out.println("6 - Soma dos intervalos");
            System.out.println("0 - Histórico");
            System.out.println("Digite 'sair' para encerrar");
            System.out.println("=======================================================");

            if (!ler.hasNext()) break;
            opcao = ler.next();

            try {
                switch (opcao) {
                    case "1":
                        doisParametros("+", ler);
                        break;
                    case "2":
                        doisParametros("-", ler);
                        break;
                    case "3":
                        doisParametros("*", ler);
                        break;
                    case "4":
                        doisParametros("/", ler);
                        break;
                    case "5":
                        int i = leia("Digite um número para calcular o fatorial:", ler);

                        registrar(i + "!", Calculos.fatorial(i));
                        break;

                    case "6":
                        int inicio = leia("Início do intervalo:", ler);
                        int fim = leia("Fim do intervalo:", ler);

                        registrar("Soma de " + inicio + " a " + fim, Calculos.somarIntervalo(inicio, fim));
                        break;

                    case "0":
                        verHistorico();
                        break;

                    case "sair":
                    case "Sair":
                    case "SAIR":
                        System.out.println("Programa encerrado!");
                        break;

                    default:
                        System.out.println("Opção inválida. Tente novamente.");
                        break;
                }
            } catch (ArithmeticException | IllegalArgumentException erro) {
                String mensagem = erro.getMessage().equals("integer overflow")
                        ? "Resultado fora do limite de int." : erro.getMessage();
                System.out.println("Erro: " + mensagem);
                adicionarAoHistorico("Erro: " + mensagem);
            } catch (java.util.NoSuchElementException entradaEncerrada) {
                break;
            }

        } while (!opcao.equalsIgnoreCase("sair"));

        ler.close();
    }

    private static void registrar(String expressao, long resultado) {
        ultimoResultado = resultado;
        String linha = expressao + " = " + resultado;
        System.out.println(linha);
        adicionarAoHistorico(linha);
    }

    private static void adicionarAoHistorico(String operacao) {
        historico.add(operacao);
    }

    private static void verHistorico() {
        System.out.println("Histórico de operações:");
        if (historico.isEmpty()) {
            System.out.println("Nenhuma operação realizada ainda.");
            return;
        }

        for (String operacao : historico) {
            System.out.println(operacao);
        }
    }
}
