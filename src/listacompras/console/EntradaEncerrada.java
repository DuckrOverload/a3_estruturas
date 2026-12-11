package listacompras.console;

public class EntradaEncerrada extends RuntimeException {

    public EntradaEncerrada() {
        super("A entrada de dados foi encerrada.");
    }
}
