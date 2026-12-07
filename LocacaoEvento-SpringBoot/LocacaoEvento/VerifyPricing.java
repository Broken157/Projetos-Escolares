import com.ifsp.br.estudo1.model.Evento;

class VerifyPricing {
    public static void main(String[] args) {
        int[] prices = {1000, 1001, 3000, 3001};
        double[] rates = {0, .05, .05, .12};
        int[] guests = {50, 51, 150, 151};
        Evento event = new Evento();
        for (int i = 0; i < prices.length; i++) {
            event.setHoras(1);
            event.setValorH(prices[i]);
            event.setConvidados(guests[i]);
            String size = new String[]{"Pequeno", "Médio", "Médio", "Grande"}[i];
            if (!event.tipoEvento().equals("Evento " + size)
                    || Math.abs(event.calcularValorFinal() - prices[i] * (1 - rates[i])) > .001) {
                throw new AssertionError("Unexpected result at case " + i);
            }
            System.out.printf("%d guests, base %d, final %.2f%n", guests[i], prices[i], event.getValorFinal());
        }
    }
}
