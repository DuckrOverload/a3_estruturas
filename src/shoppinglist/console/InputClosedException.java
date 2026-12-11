package shoppinglist.console;

public class InputClosedException extends RuntimeException {

    public InputClosedException() {
        super("A entrada de dados foi encerrada.");
    }
}
