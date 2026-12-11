package shoppinglist.domain;

public class ValidationException extends RuntimeException {

    public ValidationException(String mensagem) {
        super(mensagem);
    }
}
