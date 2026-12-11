package listacompras.dominio;

public enum StatusProduto {
    PENDENTE("Pendente"),
    PARCIAL("Parcial"),
    COMPRADO("Comprado");

    private final String descricao;

    StatusProduto(String descricao) {
        this.descricao = descricao;
    }

    public String getDescricao() {
        return descricao;
    }
}
