package listacompras.console;

import java.math.BigDecimal;
import listacompras.dominio.ErroDeValidacao;
import listacompras.dominio.ListaDeCompras;

public final class DadosDeExemplo {

    private DadosDeExemplo() {
    }

    public static int carregar(ListaDeCompras lista) {
        int cadastrados = 0;
        cadastrados += cadastrar(lista, "Arroz", "Mercearia", "pct", "2", "24.90", "2", "22.90");
        cadastrados += cadastrar(lista, "Feijão carioca", "Mercearia", "pct", "3", "8.49", null, null);
        cadastrados += cadastrar(lista, "Leite integral", "Laticínios", "L", "12", "5.29", "6", "5.49");
        cadastrados += cadastrar(lista, "Leite condensado", "Laticínios", "un", "2", "6.99", null, null);
        cadastrados += cadastrar(lista, "Banana prata", "Hortifrúti", "kg", "1.5", "6.90", "1.5", "6.50");
        cadastrados += cadastrar(lista, "Tomate", "Hortifrúti", "kg", "1", "8.99", null, null);
        cadastrados += cadastrar(lista, "Café", "Mercearia", "pct", "2", "18.50", "1", "18.50");
        cadastrados += cadastrar(lista, "Detergente", "Limpeza", "un", "4", "2.79", "4", "2.59");
        cadastrados += cadastrar(lista, "Sabão em pó", "Limpeza", "cx", "1", "21.90", null, null);
        cadastrados += cadastrar(lista, "Pão de forma", "Padaria", "un", "2", "9.49", null, null);
        return cadastrados;
    }

    private static int cadastrar(ListaDeCompras lista, String nome, String categoria, String unidade,
                                 String quantidade, String preco, String quantidadeComprada, String precoPago) {
        try {
            lista.cadastrar(nome, categoria, unidade, new BigDecimal(quantidade), new BigDecimal(preco));
        } catch (ErroDeValidacao e) {
            return 0;
        }
        if (quantidadeComprada != null) {
            lista.registrarCompra(nome, new BigDecimal(quantidadeComprada), new BigDecimal(precoPago));
        }
        return 1;
    }
}
