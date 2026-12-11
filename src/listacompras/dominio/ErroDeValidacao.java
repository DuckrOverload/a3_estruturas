package listacompras.dominio;

public class ErroDeValidacao extends RuntimeException {

    public ErroDeValidacao(String mensagem) {
        super(mensagem);
    }
}
