package shoppinglist.console;

import java.io.PrintStream;
import java.math.BigDecimal;
import java.util.Locale;
import java.util.Scanner;

public class InputReader {

    private final Scanner leitor;
    private final PrintStream saida;

    public InputReader(Scanner leitor, PrintStream saida) {
        this.leitor = leitor;
        this.saida = saida;
    }

    public String lerLinha(String rotulo) {
        saida.print(rotulo);
        saida.flush();
        if (!leitor.hasNextLine()) {
            saida.println();
            throw new InputClosedException();
        }
        return leitor.nextLine().trim();
    }

    public String lerTextoObrigatorio(String rotulo) {
        while (true) {
            String texto = lerLinha(rotulo);
            if (!texto.isEmpty()) {
                return texto;
            }
            saida.println("  Este campo é obrigatório.");
        }
    }

    public String lerTextoOpcional(String rotulo) {
        String texto = lerLinha(rotulo);
        return texto.isEmpty() ? null : texto;
    }

    public int lerInteiro(String rotulo) {
        while (true) {
            String texto = lerLinha(rotulo);
            try {
                return Integer.parseInt(texto);
            } catch (NumberFormatException e) {
                saida.println("  Digite um número inteiro válido.");
            }
        }
    }

    public BigDecimal lerDecimal(String rotulo) {
        while (true) {
            BigDecimal valor = lerDecimalOpcional(rotulo);
            if (valor != null) {
                return valor;
            }
            saida.println("  Este campo é obrigatório.");
        }
    }

    public BigDecimal lerDecimalOpcional(String rotulo) {
        while (true) {
            String texto = lerLinha(rotulo);
            if (texto.isEmpty()) {
                return null;
            }
            try {
                return converterDecimal(texto);
            } catch (NumberFormatException e) {
                saida.println("  Digite um número válido (ex.: 2 ou 4,99).");
            }
        }
    }

    public boolean confirmar(String rotulo) {
        while (true) {
            String resposta = lerLinha(rotulo + " (s/n): ").toLowerCase(Locale.ROOT);
            if (resposta.equals("s") || resposta.equals("sim")) {
                return true;
            }
            if (resposta.equals("n") || resposta.equals("nao") || resposta.equals("não")) {
                return false;
            }
            saida.println("  Responda com s ou n.");
        }
    }

    static BigDecimal converterDecimal(String texto) {
        String limpo = texto.replace("R$", "").replace(" ", "");
        if (limpo.contains(",")) {
            limpo = limpo.replace(".", "").replace(",", ".");
        }
        return new BigDecimal(limpo);
    }
}
