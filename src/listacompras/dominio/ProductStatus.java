package listacompras.dominio;

public enum ProductStatus {
    PENDENTE("Pendente"),
    PARCIAL("Parcial"),
    COMPRADO("Comprado");

    private final String descricao;

    ProductStatus(String descricao) {
        this.descricao = descricao;
    }

    public String getDescricao() {
        return descricao;
    }
}
