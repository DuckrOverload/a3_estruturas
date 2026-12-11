package listacompras.dominio;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class Product {

    private static final int CASAS_DECIMAIS_MOEDA = 2;
    private static final int CASAS_DECIMAIS_QUANTIDADE = 3;

    private String nome;
    private String categoria;
    private String unidade;
    private BigDecimal quantidadeDesejada;
    private BigDecimal precoEstimadoUnitario;
    private BigDecimal quantidadeComprada = BigDecimal.ZERO;
    private BigDecimal valorGasto = BigDecimal.ZERO.setScale(CASAS_DECIMAIS_MOEDA);

    Product(String nome, String categoria, String unidade, BigDecimal quantidadeDesejada, BigDecimal precoEstimadoUnitario) {
        validarQuantidadeDesejada(quantidadeDesejada);
        validarPreco(precoEstimadoUnitario, "estimado");
        this.nome = nome;
        this.categoria = categoria;
        this.unidade = unidade;
        this.quantidadeDesejada = normalizarQuantidade(quantidadeDesejada);
        this.precoEstimadoUnitario = normalizarPreco(precoEstimadoUnitario);
    }

    public String getNome() {
        return nome;
    }

    public String getCategoria() {
        return categoria;
    }

    public String getUnidade() {
        return unidade;
    }

    public BigDecimal getQuantidadeDesejada() {
        return quantidadeDesejada;
    }

    public BigDecimal getPrecoEstimadoUnitario() {
        return precoEstimadoUnitario;
    }

    public BigDecimal getQuantidadeComprada() {
        return quantidadeComprada;
    }

    public BigDecimal getQuantidadeRestante() {
        return quantidadeDesejada.subtract(quantidadeComprada);
    }

    public BigDecimal getValorGasto() {
        return valorGasto;
    }

    public BigDecimal getValorEstimadoDoComprado() {
        return arredondarMoeda(quantidadeComprada.multiply(precoEstimadoUnitario));
    }

    public BigDecimal getValorEstimadoPendente() {
        return arredondarMoeda(getQuantidadeRestante().multiply(precoEstimadoUnitario));
    }

    public BigDecimal getValorEstimadoTotal() {
        return getValorEstimadoDoComprado().add(getValorEstimadoPendente());
    }

    public BigDecimal getDiferencaEntreEstimadoEGasto() {
        return getValorEstimadoDoComprado().subtract(valorGasto);
    }

    public ProductStatus getStatus() {
        if (quantidadeComprada.signum() == 0) {
            return ProductStatus.PENDENTE;
        }
        if (quantidadeComprada.compareTo(quantidadeDesejada) >= 0) {
            return ProductStatus.COMPRADO;
        }
        return ProductStatus.PARCIAL;
    }

    void registrarCompra(BigDecimal quantidade, BigDecimal precoUnitarioPago) {
        if (getStatus() == ProductStatus.COMPRADO) {
            throw new ValidationException("O produto \"" + nome + "\" já foi totalmente comprado.");
        }
        if (quantidade == null || quantidade.signum() <= 0) {
            throw new ValidationException("A quantidade comprada deve ser maior que zero.");
        }
        validarCasasDecimais(quantidade, CASAS_DECIMAIS_QUANTIDADE, "A quantidade");
        if (quantidade.compareTo(getQuantidadeRestante()) > 0) {
            throw new ValidationException("A quantidade comprada (" + quantidade.stripTrailingZeros().toPlainString()
                    + ") excede a quantidade restante (" + getQuantidadeRestante().stripTrailingZeros().toPlainString() + ").");
        }
        validarPreco(precoUnitarioPago, "pago");
        quantidadeComprada = normalizarQuantidade(quantidadeComprada.add(quantidade));
        valorGasto = valorGasto.add(arredondarMoeda(quantidade.multiply(precoUnitarioPago)));
    }

    void alterar(String novoNome, String novaCategoria, String novaUnidade, BigDecimal novaQuantidadeDesejada, BigDecimal novoPrecoEstimado) {
        validarQuantidadeDesejada(novaQuantidadeDesejada);
        if (novaQuantidadeDesejada.compareTo(quantidadeComprada) < 0) {
            throw new ValidationException("A quantidade desejada não pode ser menor que a quantidade já comprada ("
                    + quantidadeComprada.stripTrailingZeros().toPlainString() + ").");
        }
        validarPreco(novoPrecoEstimado, "estimado");
        nome = novoNome;
        categoria = novaCategoria;
        unidade = novaUnidade;
        quantidadeDesejada = normalizarQuantidade(novaQuantidadeDesejada);
        precoEstimadoUnitario = normalizarPreco(novoPrecoEstimado);
    }

    private static void validarQuantidadeDesejada(BigDecimal quantidade) {
        if (quantidade == null || quantidade.signum() <= 0) {
            throw new ValidationException("A quantidade desejada deve ser maior que zero.");
        }
        validarCasasDecimais(quantidade, CASAS_DECIMAIS_QUANTIDADE, "A quantidade");
    }

    private static void validarPreco(BigDecimal preco, String tipo) {
        if (preco == null || preco.signum() < 0) {
            throw new ValidationException("O preço " + tipo + " não pode ser negativo.");
        }
        validarCasasDecimais(preco, CASAS_DECIMAIS_MOEDA, "O preço " + tipo);
    }

    private static void validarCasasDecimais(BigDecimal valor, int maximo, String descricao) {
        if (valor.stripTrailingZeros().scale() > maximo) {
            throw new ValidationException(descricao + " aceita no máximo " + maximo + " casas decimais.");
        }
    }

    private static BigDecimal normalizarQuantidade(BigDecimal quantidade) {
        BigDecimal semZeros = quantidade.stripTrailingZeros();
        return semZeros.scale() < 0 ? semZeros.setScale(0) : semZeros;
    }

    private static BigDecimal normalizarPreco(BigDecimal preco) {
        return preco.setScale(CASAS_DECIMAIS_MOEDA, RoundingMode.UNNECESSARY);
    }

    private static BigDecimal arredondarMoeda(BigDecimal valor) {
        return valor.setScale(CASAS_DECIMAIS_MOEDA, RoundingMode.HALF_UP);
    }
}
