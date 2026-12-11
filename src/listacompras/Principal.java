package listacompras;

import java.nio.charset.StandardCharsets;
import java.util.Scanner;
import listacompras.console.Entrada;
import listacompras.console.Menu;
import listacompras.dominio.ListaDeCompras;

public class Principal {

    public static void main(String[] args) {
        Scanner leitor = new Scanner(System.in, StandardCharsets.UTF_8);
        Entrada entrada = new Entrada(leitor, System.out);
        Menu menu = new Menu(new ListaDeCompras(), entrada, System.out);
        menu.executar();
    }
}
