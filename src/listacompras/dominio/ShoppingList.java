package listacompras.dominio;

import java.math.BigDecimal;
import java.text.Normalizer;
import java.util.Locale;
import listacompras.estruturas.AvlTree;
import listacompras.estruturas.DoublyLinkedList;

public class ShoppingList {

    private static final String CATEGORIA_PADRAO = "Geral";
    private static final String UNIDADE_PADRAO = "un";

    private static final class Registro {
        private final Product produto;
        private ProductStatus status;
        private DoublyLinkedList.No<Registro> noNaListaDeStatus;

        private Registro(Product produto) {
            this.produto = produto;
        }
    }

    private final AvlTree<Registro> produtosPorNome = new AvlTree<>();
    private final DoublyLinkedList<Registro> pendentes = new DoublyLinkedList<>();
    private final DoublyLinkedList<Registro> parciais = new DoublyLinkedList<>();
    private final DoublyLinkedList<Registro> comprados = new DoublyLinkedList<>();

    public Product cadastrar(String nome, String categoria, String unidade, BigDecimal quantidadeDesejada, BigDecimal precoEstimadoUnitario) {
        String nomeTratado = tratarNome(nome);
        String chave = gerarChave(nomeTratado);
        if (produtosPorNome.contem(chave)) {
            throw new ValidationException("Já existe um produto cadastrado com o nome \"" + produtosPorNome.buscar(chave).produto.getNome() + "\".");
        }
        Product produto = new Product(
                nomeTratado,
                textoOuPadrao(categoria, CATEGORIA_PADRAO),
                textoOuPadrao(unidade, UNIDADE_PADRAO),
                quantidadeDesejada,
                precoEstimadoUnitario);
        Registro registro = new Registro(produto);
        produtosPorNome.inserir(chave, registro);
        atualizarListaDeStatus(registro);
        return produto;
    }

    public Product buscar(String nome) {
        Registro registro = buscarRegistro(nome);
        return registro == null ? null : registro.produto;
    }

    public DoublyLinkedList<Product> localizarPorInicioDoNome(String inicioDoNome) {
        if (inicioDoNome == null || inicioDoNome.isBlank()) {
            throw new ValidationException("Informe ao menos um caractere para localizar produtos.");
        }
        DoublyLinkedList<Product> resultado = new DoublyLinkedList<>();
        produtosPorNome.percorrerPorPrefixo(gerarChave(inicioDoNome), registro -> resultado.inserirNoFim(registro.produto));
        return resultado;
    }

    public DoublyLinkedList<Product> listarTodos() {
        DoublyLinkedList<Product> resultado = new DoublyLinkedList<>();
        produtosPorNome.percorrerEmOrdem(registro -> resultado.inserirNoFim(registro.produto));
        return resultado;
    }

    public DoublyLinkedList<Product> listarPendentes() {
        DoublyLinkedList<Product> resultado = new DoublyLinkedList<>();
        copiarProdutos(pendentes, resultado);
        copiarProdutos(parciais, resultado);
        return resultado;
    }

    public DoublyLinkedList<Product> listarAdquiridos() {
        DoublyLinkedList<Product> resultado = new DoublyLinkedList<>();
        copiarProdutos(comprados, resultado);
        copiarProdutos(parciais, resultado);
        return resultado;
    }

    public Product registrarCompra(String nome, BigDecimal quantidade, BigDecimal precoUnitarioPago) {
        Registro registro = obterRegistro(nome);
        registro.produto.registrarCompra(quantidade, precoUnitarioPago);
        atualizarListaDeStatus(registro);
        return registro.produto;
    }

    public Product registrarCompraTotal(String nome, BigDecimal precoUnitarioPago) {
        Registro registro = obterRegistro(nome);
        registro.produto.registrarCompra(registro.produto.getQuantidadeRestante(), precoUnitarioPago);
        atualizarListaDeStatus(registro);
        return registro.produto;
    }

    public Product alterar(String nomeAtual, String novoNome, String novaCategoria, String novaUnidade,
                           BigDecimal novaQuantidadeDesejada, BigDecimal novoPrecoEstimado) {
        Registro registro = obterRegistro(nomeAtual);
        Product produto = registro.produto;
        String nomeFinal = novoNome == null || novoNome.isBlank() ? produto.getNome() : tratarNome(novoNome);
        String chaveAtual = gerarChave(produto.getNome());
        String chaveNova = gerarChave(nomeFinal);
        boolean chaveMudou = !chaveAtual.equals(chaveNova);
        if (chaveMudou && produtosPorNome.contem(chaveNova)) {
            throw new ValidationException("Já existe um produto cadastrado com o nome \"" + produtosPorNome.buscar(chaveNova).produto.getNome() + "\".");
        }
        produto.alterar(
                nomeFinal,
                textoOuPadrao(novaCategoria, produto.getCategoria()),
                textoOuPadrao(novaUnidade, produto.getUnidade()),
                novaQuantidadeDesejada == null ? produto.getQuantidadeDesejada() : novaQuantidadeDesejada,
                novoPrecoEstimado == null ? produto.getPrecoEstimadoUnitario() : novoPrecoEstimado);
        if (chaveMudou) {
            produtosPorNome.remover(chaveAtual);
            produtosPorNome.inserir(chaveNova, registro);
        }
        atualizarListaDeStatus(registro);
        return produto;
    }

    public Product remover(String nome) {
        Registro registro = obterRegistro(nome);
        produtosPorNome.remover(gerarChave(registro.produto.getNome()));
        listaDoStatus(registro.status).remover(registro.noNaListaDeStatus);
        registro.noNaListaDeStatus = null;
        registro.status = null;
        return registro.produto;
    }

    public FinancialSummary gerarResumo() {
        BigDecimal estimadoDoComprado = BigDecimal.ZERO;
        BigDecimal gasto = BigDecimal.ZERO;
        BigDecimal estimadoPendente = BigDecimal.ZERO;
        for (Product produto : listarTodos()) {
            estimadoDoComprado = estimadoDoComprado.add(produto.getValorEstimadoDoComprado());
            gasto = gasto.add(produto.getValorGasto());
            estimadoPendente = estimadoPendente.add(produto.getValorEstimadoPendente());
        }
        return new FinancialSummary(
                pendentes.getTamanho(),
                parciais.getTamanho(),
                comprados.getTamanho(),
                estimadoDoComprado.add(estimadoPendente).setScale(2),
                estimadoDoComprado.setScale(2),
                gasto.setScale(2),
                estimadoPendente.setScale(2));
    }

    public int getQuantidadeDeProdutos() {
        return produtosPorNome.getTamanho();
    }

    public int getAlturaDaArvore() {
        return produtosPorNome.getAltura();
    }

    public boolean estaVazia() {
        return produtosPorNome.estaVazia();
    }

    private Registro buscarRegistro(String nome) {
        if (nome == null || nome.isBlank()) {
            return null;
        }
        return produtosPorNome.buscar(gerarChave(nome));
    }

    private Registro obterRegistro(String nome) {
        Registro registro = buscarRegistro(nome);
        if (registro == null) {
            throw new ValidationException("Produto \"" + (nome == null ? "" : nome.trim()) + "\" não encontrado.");
        }
        return registro;
    }

    private void atualizarListaDeStatus(Registro registro) {
        ProductStatus novoStatus = registro.produto.getStatus();
        if (registro.noNaListaDeStatus != null && registro.status == novoStatus) {
            return;
        }
        if (registro.noNaListaDeStatus != null) {
            listaDoStatus(registro.status).remover(registro.noNaListaDeStatus);
        }
        registro.status = novoStatus;
        registro.noNaListaDeStatus = listaDoStatus(novoStatus).inserirNoFim(registro);
    }

    private DoublyLinkedList<Registro> listaDoStatus(ProductStatus status) {
        return switch (status) {
            case PENDENTE -> pendentes;
            case PARCIAL -> parciais;
            case COMPRADO -> comprados;
        };
    }

    private static void copiarProdutos(DoublyLinkedList<Registro> origem, DoublyLinkedList<Product> destino) {
        for (Registro registro : origem) {
            destino.inserirNoFim(registro.produto);
        }
    }

    private static String tratarNome(String nome) {
        if (nome == null || nome.isBlank()) {
            throw new ValidationException("O nome do produto é obrigatório.");
        }
        return nome.trim().replaceAll("\\s+", " ");
    }

    private static String textoOuPadrao(String texto, String padrao) {
        return texto == null || texto.isBlank() ? padrao : texto.trim().replaceAll("\\s+", " ");
    }

    static String gerarChave(String texto) {
        String semAcentos = Normalizer.normalize(texto.trim(), Normalizer.Form.NFD).replaceAll("\\p{M}", "");
        return semAcentos.replaceAll("\\s+", " ").toLowerCase(Locale.ROOT);
    }
}
