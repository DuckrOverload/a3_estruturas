package listacompras.dominio;

import java.math.BigDecimal;
import java.text.Normalizer;
import java.util.Locale;
import listacompras.estruturas.ArvoreAVL;
import listacompras.estruturas.ListaDuplamenteEncadeada;

public class ListaDeCompras {

    private static final String CATEGORIA_PADRAO = "Geral";
    private static final String UNIDADE_PADRAO = "un";

    private static final class Registro {
        private final Produto produto;
        private StatusProduto status;
        private ListaDuplamenteEncadeada.No<Registro> noNaListaDeStatus;

        private Registro(Produto produto) {
            this.produto = produto;
        }
    }

    private final ArvoreAVL<Registro> produtosPorNome = new ArvoreAVL<>();
    private final ListaDuplamenteEncadeada<Registro> pendentes = new ListaDuplamenteEncadeada<>();
    private final ListaDuplamenteEncadeada<Registro> parciais = new ListaDuplamenteEncadeada<>();
    private final ListaDuplamenteEncadeada<Registro> comprados = new ListaDuplamenteEncadeada<>();

    public Produto cadastrar(String nome, String categoria, String unidade, BigDecimal quantidadeDesejada, BigDecimal precoEstimadoUnitario) {
        String nomeTratado = tratarNome(nome);
        String chave = gerarChave(nomeTratado);
        if (produtosPorNome.contem(chave)) {
            throw new ErroDeValidacao("Já existe um produto cadastrado com o nome \"" + produtosPorNome.buscar(chave).produto.getNome() + "\".");
        }
        Produto produto = new Produto(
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

    public Produto buscar(String nome) {
        Registro registro = buscarRegistro(nome);
        return registro == null ? null : registro.produto;
    }

    public ListaDuplamenteEncadeada<Produto> localizarPorInicioDoNome(String inicioDoNome) {
        if (inicioDoNome == null || inicioDoNome.isBlank()) {
            throw new ErroDeValidacao("Informe ao menos um caractere para localizar produtos.");
        }
        ListaDuplamenteEncadeada<Produto> resultado = new ListaDuplamenteEncadeada<>();
        produtosPorNome.percorrerPorPrefixo(gerarChave(inicioDoNome), registro -> resultado.inserirNoFim(registro.produto));
        return resultado;
    }

    public ListaDuplamenteEncadeada<Produto> listarTodos() {
        ListaDuplamenteEncadeada<Produto> resultado = new ListaDuplamenteEncadeada<>();
        produtosPorNome.percorrerEmOrdem(registro -> resultado.inserirNoFim(registro.produto));
        return resultado;
    }

    public ListaDuplamenteEncadeada<Produto> listarPendentes() {
        ListaDuplamenteEncadeada<Produto> resultado = new ListaDuplamenteEncadeada<>();
        copiarProdutos(pendentes, resultado);
        copiarProdutos(parciais, resultado);
        return resultado;
    }

    public ListaDuplamenteEncadeada<Produto> listarAdquiridos() {
        ListaDuplamenteEncadeada<Produto> resultado = new ListaDuplamenteEncadeada<>();
        copiarProdutos(comprados, resultado);
        copiarProdutos(parciais, resultado);
        return resultado;
    }

    public Produto registrarCompra(String nome, BigDecimal quantidade, BigDecimal precoUnitarioPago) {
        Registro registro = obterRegistro(nome);
        registro.produto.registrarCompra(quantidade, precoUnitarioPago);
        atualizarListaDeStatus(registro);
        return registro.produto;
    }

    public Produto registrarCompraTotal(String nome, BigDecimal precoUnitarioPago) {
        Registro registro = obterRegistro(nome);
        registro.produto.registrarCompra(registro.produto.getQuantidadeRestante(), precoUnitarioPago);
        atualizarListaDeStatus(registro);
        return registro.produto;
    }

    public Produto alterar(String nomeAtual, String novoNome, String novaCategoria, String novaUnidade,
                           BigDecimal novaQuantidadeDesejada, BigDecimal novoPrecoEstimado) {
        Registro registro = obterRegistro(nomeAtual);
        Produto produto = registro.produto;
        String nomeFinal = novoNome == null || novoNome.isBlank() ? produto.getNome() : tratarNome(novoNome);
        String chaveAtual = gerarChave(produto.getNome());
        String chaveNova = gerarChave(nomeFinal);
        boolean chaveMudou = !chaveAtual.equals(chaveNova);
        if (chaveMudou && produtosPorNome.contem(chaveNova)) {
            throw new ErroDeValidacao("Já existe um produto cadastrado com o nome \"" + produtosPorNome.buscar(chaveNova).produto.getNome() + "\".");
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

    public Produto remover(String nome) {
        Registro registro = obterRegistro(nome);
        produtosPorNome.remover(gerarChave(registro.produto.getNome()));
        listaDoStatus(registro.status).remover(registro.noNaListaDeStatus);
        registro.noNaListaDeStatus = null;
        registro.status = null;
        return registro.produto;
    }

    public ResumoFinanceiro gerarResumo() {
        BigDecimal estimadoDoComprado = BigDecimal.ZERO;
        BigDecimal gasto = BigDecimal.ZERO;
        BigDecimal estimadoPendente = BigDecimal.ZERO;
        for (Produto produto : listarTodos()) {
            estimadoDoComprado = estimadoDoComprado.add(produto.getValorEstimadoDoComprado());
            gasto = gasto.add(produto.getValorGasto());
            estimadoPendente = estimadoPendente.add(produto.getValorEstimadoPendente());
        }
        return new ResumoFinanceiro(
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
            throw new ErroDeValidacao("Produto \"" + (nome == null ? "" : nome.trim()) + "\" não encontrado.");
        }
        return registro;
    }

    private void atualizarListaDeStatus(Registro registro) {
        StatusProduto novoStatus = registro.produto.getStatus();
        if (registro.noNaListaDeStatus != null && registro.status == novoStatus) {
            return;
        }
        if (registro.noNaListaDeStatus != null) {
            listaDoStatus(registro.status).remover(registro.noNaListaDeStatus);
        }
        registro.status = novoStatus;
        registro.noNaListaDeStatus = listaDoStatus(novoStatus).inserirNoFim(registro);
    }

    private ListaDuplamenteEncadeada<Registro> listaDoStatus(StatusProduto status) {
        return switch (status) {
            case PENDENTE -> pendentes;
            case PARCIAL -> parciais;
            case COMPRADO -> comprados;
        };
    }

    private static void copiarProdutos(ListaDuplamenteEncadeada<Registro> origem, ListaDuplamenteEncadeada<Produto> destino) {
        for (Registro registro : origem) {
            destino.inserirNoFim(registro.produto);
        }
    }

    private static String tratarNome(String nome) {
        if (nome == null || nome.isBlank()) {
            throw new ErroDeValidacao("O nome do produto é obrigatório.");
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
