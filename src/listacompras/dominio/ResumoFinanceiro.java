package listacompras.dominio;

import java.math.BigDecimal;

public record ResumoFinanceiro(
        int quantidadePendentes,
        int quantidadeParciais,
        int quantidadeComprados,
        BigDecimal valorEstimadoTotal,
        BigDecimal valorEstimadoDoComprado,
        BigDecimal valorGasto,
        BigDecimal valorEstimadoPendente) {

    public int quantidadeTotal() {
        return quantidadePendentes + quantidadeParciais + quantidadeComprados;
    }

    public BigDecimal diferencaEntreEstimadoEGasto() {
        return valorEstimadoDoComprado.subtract(valorGasto);
    }

    public BigDecimal previsaoDeGastoFinal() {
        return valorGasto.add(valorEstimadoPendente);
    }
}
