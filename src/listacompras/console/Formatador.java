package listacompras.console;

import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.text.NumberFormat;
import java.util.Locale;

public final class Formatador {

    private static final Locale BRASIL = Locale.of("pt", "BR");

    private Formatador() {
    }

    public static String moeda(BigDecimal valor) {
        NumberFormat formato = NumberFormat.getCurrencyInstance(BRASIL);
        return formato.format(valor).replace(' ', ' ');
    }

    public static String quantidade(BigDecimal valor) {
        DecimalFormat formato = new DecimalFormat("#,##0.###", DecimalFormatSymbols.getInstance(BRASIL));
        return formato.format(valor);
    }

    public static String quantidade(BigDecimal valor, String unidade) {
        return quantidade(valor) + " " + unidade;
    }

    public static String limitar(String texto, int tamanhoMaximo) {
        if (texto.length() <= tamanhoMaximo) {
            return texto;
        }
        return texto.substring(0, tamanhoMaximo - 1) + "…";
    }

    public static String repetir(char caractere, int vezes) {
        return String.valueOf(caractere).repeat(vezes);
    }
}
