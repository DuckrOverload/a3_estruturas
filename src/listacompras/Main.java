package listacompras;

import java.nio.charset.StandardCharsets;
import java.util.Scanner;
import listacompras.console.InputReader;
import listacompras.console.Menu;
import listacompras.dominio.ShoppingList;

public class Main {

    public static void main(String[] args) {
        Scanner leitor = new Scanner(System.in, StandardCharsets.UTF_8);
        InputReader entrada = new InputReader(leitor, System.out);
        Menu menu = new Menu(new ShoppingList(), entrada, System.out);
        menu.executar();
    }
}
