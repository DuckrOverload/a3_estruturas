package listacompras.console;

import java.io.PrintStream;
import java.math.BigDecimal;
import java.util.Locale;
import listacompras.dominio.ValidationException;
import listacompras.dominio.ShoppingList;
import listacompras.dominio.Product;
import listacompras.dominio.FinancialSummary;
import listacompras.dominio.ProductStatus;
import listacompras.estruturas.DoublyLinkedList;

public class Menu {

    private static final int LARGURA = 104;
    private static final String FORMATO_GERAL = "%-22s %-12s %16s %12s %12s %12s  %-9s%n";
    private static final String FORMATO_PENDENTES = "%-22s %-12s %16s %12s %14s  %-9s%n";
    private static final String FORMATO_ADQUIRIDOS = "%-22s %-12s %16s %16s %12s %12s%n";
    private static final String FORMATO_DETALHE = "  %-27s %s%n";

    private final ShoppingList lista;
    private final InputReader entrada;
    private final PrintStream saida;

    public Menu(ShoppingList lista, InputReader entrada, PrintStream saida) {
        this.lista = lista;
        this.entrada = entrada;
        this.saida = saida;
    }

    public void executar() {
        exibirCabecalho();
        boolean continuar = true;
        while (continuar) {
            exibirOpcoes();
            try {
                int opcao = entrada.lerInteiro("Escolha uma opção: ");
                saida.println();
                continuar = processar(opcao);
            } catch (ValidationException e) {
                saida.println("Erro: " + e.getMessage());
            } catch (InputClosedException e) {
                continuar = false;
            }
        }
        saida.println("Sistema encerrado. Os dados da lista foram descartados da memória.");
    }

    private boolean processar(int opcao) {
        switch (opcao) {
            case 1 -> cadastrarProduto();
            case 2 -> listarTodos();
            case 3 -> consultarProduto();
            case 4 -> localizarProdutos();
            case 5 -> registrarCompra();
            case 6 -> alterarProduto();
            case 7 -> removerProduto();
            case 8 -> listarPendentes();
            case 9 -> listarAdquiridos();
            case 10 -> exibirResumo();
            case 11 -> carregarDadosDeExemplo();
            case 0 -> {
                return false;
            }
            default -> saida.println("Opção inválida.");
        }
        return true;
    }

    private void exibirCabecalho() {
        saida.println(Formatter.repetir('=', LARGURA));
        saida.println("  SISTEMA DE LISTA DE COMPRAS DE SUPERMERCADO");
        saida.println(Formatter.repetir('=', LARGURA));
    }

    private void exibirOpcoes() {
        saida.println();
        saida.println(Formatter.repetir('-', LARGURA));
        saida.printf("  Produtos na lista: %d%n", lista.getQuantidadeDeProdutos());
        saida.println(Formatter.repetir('-', LARGURA));
        saida.println("   1 - Cadastrar produto");
        saida.println("   2 - Listar todos os produtos (ordem alfabética)");
        saida.println("   3 - Consultar produto pelo nome");
        saida.println("   4 - Localizar produtos pelo início do nome");
        saida.println("   5 - Registrar compra (total ou parcial)");
        saida.println("   6 - Alterar produto");
        saida.println("   7 - Remover produto");
        saida.println("   8 - Listar produtos pendentes");
        saida.println("   9 - Listar produtos adquiridos");
        saida.println("  10 - Resumo de valores estimados e gastos");
        saida.println("  11 - Carregar dados de exemplo");
        saida.println("   0 - Sair");
        saida.println(Formatter.repetir('-', LARGURA));
    }

    private void cadastrarProduto() {
        exibirTitulo("Cadastro de produto");
        String nome = entrada.lerTextoObrigatorio("Nome: ");
        if (lista.buscar(nome) != null) {
            saida.println("Já existe um produto com esse nome na lista.");
            return;
        }
        String categoria = entrada.lerTextoOpcional("Categoria [Geral]: ");
        String unidade = entrada.lerTextoOpcional("Unidade de medida (un, kg, L, pct...) [un]: ");
        BigDecimal quantidade = entrada.lerDecimal("Quantidade desejada: ");
        BigDecimal preco = entrada.lerDecimal("Preço estimado por unidade (R$): ");
        Product produto = lista.cadastrar(nome, categoria, unidade, quantidade, preco);
        saida.println();
        saida.println("Produto cadastrado com sucesso.");
        exibirDetalhes(produto);
    }

    private void listarTodos() {
        exibirTitulo("Todos os produtos (ordem alfabética)");
        DoublyLinkedList<Product> produtos = lista.listarTodos();
        if (produtos.estaVazia()) {
            saida.println("A lista de compras está vazia.");
            return;
        }
        exibirTabelaGeral(produtos);
        FinancialSummary resumo = lista.gerarResumo();
        saida.printf(FORMATO_GERAL, "TOTAL", "", "", "",
                Formatter.moeda(resumo.valorEstimadoTotal()), Formatter.moeda(resumo.valorGasto()), "");
    }

    private void consultarProduto() {
        exibirTitulo("Consulta de produto");
        Product produto = selecionarProduto();
        if (produto != null) {
            exibirDetalhes(produto);
        }
    }

    private void localizarProdutos() {
        exibirTitulo("Localizar produtos pelo início do nome");
        String inicio = entrada.lerTextoObrigatorio("Início do nome: ");
        DoublyLinkedList<Product> encontrados = lista.localizarPorInicioDoNome(inicio);
        if (encontrados.estaVazia()) {
            saida.printf("Nenhum produto começa com \"%s\".%n", inicio);
            return;
        }
        saida.printf("%d produto(s) encontrado(s):%n%n", encontrados.getTamanho());
        exibirTabelaGeral(encontrados);
    }

    private void registrarCompra() {
        exibirTitulo("Registro de compra");
        Product produto = selecionarProduto();
        if (produto == null) {
            return;
        }
        if (produto.getStatus() == ProductStatus.COMPRADO) {
            saida.printf("O produto \"%s\" já foi totalmente comprado.%n", produto.getNome());
            return;
        }
        exibirDetalhes(produto);
        saida.println();
        boolean compraTotal = lerTipoDeCompra();
        BigDecimal quantidade = null;
        if (!compraTotal) {
            quantidade = entrada.lerDecimal("Quantidade comprada (restante: "
                    + Formatter.quantidade(produto.getQuantidadeRestante(), produto.getUnidade()) + "): ");
        }
        BigDecimal preco = entrada.lerDecimalOpcional("Preço unitário pago [Enter = "
                + Formatter.moeda(produto.getPrecoEstimadoUnitario()) + "]: ");
        if (preco == null) {
            preco = produto.getPrecoEstimadoUnitario();
        }
        if (compraTotal) {
            lista.registrarCompraTotal(produto.getNome(), preco);
        } else {
            lista.registrarCompra(produto.getNome(), quantidade, preco);
        }
        saida.println();
        saida.printf("Compra registrada. Situação atual: %s.%n", produto.getStatus().getDescricao());
        exibirDetalhes(produto);
    }

    private boolean lerTipoDeCompra() {
        while (true) {
            String resposta = entrada.lerLinha("Compra [T]otal ou [P]arcial? ").toLowerCase(Locale.ROOT);
            if (resposta.equals("t") || resposta.equals("total")) {
                return true;
            }
            if (resposta.equals("p") || resposta.equals("parcial")) {
                return false;
            }
            saida.println("  Responda com T ou P.");
        }
    }

    private void alterarProduto() {
        exibirTitulo("Alteração de produto");
        Product produto = selecionarProduto();
        if (produto == null) {
            return;
        }
        exibirDetalhes(produto);
        saida.println();
        saida.println("Pressione Enter para manter o valor atual.");
        String nome = entrada.lerTextoOpcional("Nome [" + produto.getNome() + "]: ");
        String categoria = entrada.lerTextoOpcional("Categoria [" + produto.getCategoria() + "]: ");
        String unidade = entrada.lerTextoOpcional("Unidade [" + produto.getUnidade() + "]: ");
        BigDecimal quantidade = entrada.lerDecimalOpcional("Quantidade desejada ["
                + Formatter.quantidade(produto.getQuantidadeDesejada()) + "]: ");
        BigDecimal preco = entrada.lerDecimalOpcional("Preço estimado por unidade ["
                + Formatter.moeda(produto.getPrecoEstimadoUnitario()) + "]: ");
        lista.alterar(produto.getNome(), nome, categoria, unidade, quantidade, preco);
        saida.println();
        saida.println("Produto atualizado com sucesso.");
        exibirDetalhes(produto);
    }

    private void removerProduto() {
        exibirTitulo("Remoção de produto");
        Product produto = selecionarProduto();
        if (produto == null) {
            return;
        }
        exibirDetalhes(produto);
        saida.println();
        if (produto.getValorGasto().signum() > 0) {
            saida.printf("Atenção: o valor já gasto com este produto (%s) deixará de ser contabilizado.%n",
                    Formatter.moeda(produto.getValorGasto()));
        }
        if (entrada.confirmar("Confirma a remoção de \"" + produto.getNome() + "\"?")) {
            lista.remover(produto.getNome());
            saida.println("Produto removido.");
        } else {
            saida.println("Remoção cancelada.");
        }
    }

    private void listarPendentes() {
        exibirTitulo("Produtos pendentes");
        DoublyLinkedList<Product> produtos = lista.listarPendentes();
        if (produtos.estaVazia()) {
            saida.println("Não há produtos pendentes.");
            return;
        }
        saida.printf(FORMATO_PENDENTES, "Produto", "Categoria", "Falta comprar", "Preço est.", "Est. pendente", "Situação");
        saida.println(Formatter.repetir('-', LARGURA));
        for (Product produto : produtos) {
            saida.printf(FORMATO_PENDENTES,
                    Formatter.limitar(produto.getNome(), 22),
                    Formatter.limitar(produto.getCategoria(), 12),
                    Formatter.quantidade(produto.getQuantidadeRestante(), produto.getUnidade()),
                    Formatter.moeda(produto.getPrecoEstimadoUnitario()),
                    Formatter.moeda(produto.getValorEstimadoPendente()),
                    produto.getStatus().getDescricao());
        }
        saida.println(Formatter.repetir('-', LARGURA));
        FinancialSummary resumo = lista.gerarResumo();
        saida.printf(FORMATO_PENDENTES, "TOTAL", "", "", "", Formatter.moeda(resumo.valorEstimadoPendente()), "");
    }

    private void listarAdquiridos() {
        exibirTitulo("Produtos adquiridos");
        DoublyLinkedList<Product> produtos = lista.listarAdquiridos();
        if (produtos.estaVazia()) {
            saida.println("Nenhum produto foi adquirido ainda.");
            return;
        }
        saida.printf(FORMATO_ADQUIRIDOS, "Produto", "Categoria", "Comprado", "Est. comprado", "Gasto", "Diferença");
        saida.println(Formatter.repetir('-', LARGURA));
        for (Product produto : produtos) {
            String quantidade = Formatter.quantidade(produto.getQuantidadeComprada()) + "/"
                    + Formatter.quantidade(produto.getQuantidadeDesejada(), produto.getUnidade());
            saida.printf(FORMATO_ADQUIRIDOS,
                    Formatter.limitar(produto.getNome(), 22),
                    Formatter.limitar(produto.getCategoria(), 12),
                    quantidade,
                    Formatter.moeda(produto.getValorEstimadoDoComprado()),
                    Formatter.moeda(produto.getValorGasto()),
                    Formatter.moeda(produto.getDiferencaEntreEstimadoEGasto()));
        }
        saida.println(Formatter.repetir('-', LARGURA));
        FinancialSummary resumo = lista.gerarResumo();
        saida.printf(FORMATO_ADQUIRIDOS, "TOTAL", "", "",
                Formatter.moeda(resumo.valorEstimadoDoComprado()),
                Formatter.moeda(resumo.valorGasto()),
                Formatter.moeda(resumo.diferencaEntreEstimadoEGasto()));
        saida.println();
        saida.println("Diferença positiva indica economia; negativa indica gasto acima do estimado.");
    }

    private void exibirResumo() {
        exibirTitulo("Resumo de valores");
        FinancialSummary resumo = lista.gerarResumo();
        saida.printf(FORMATO_DETALHE, "Produtos cadastrados:", resumo.quantidadeTotal());
        saida.printf(FORMATO_DETALHE, "  Pendentes:", resumo.quantidadePendentes());
        saida.printf(FORMATO_DETALHE, "  Comprados parcialmente:", resumo.quantidadeParciais());
        saida.printf(FORMATO_DETALHE, "  Comprados totalmente:", resumo.quantidadeComprados());
        saida.println();
        saida.printf(FORMATO_DETALHE, "Valor estimado da lista:", Formatter.moeda(resumo.valorEstimadoTotal()));
        saida.printf(FORMATO_DETALHE, "Estimado do já comprado:", Formatter.moeda(resumo.valorEstimadoDoComprado()));
        saida.printf(FORMATO_DETALHE, "Valor efetivamente gasto:", Formatter.moeda(resumo.valorGasto()));
        saida.printf(FORMATO_DETALHE, "Estimado ainda pendente:", Formatter.moeda(resumo.valorEstimadoPendente()));
        saida.printf(FORMATO_DETALHE, "Previsão de gasto final:", Formatter.moeda(resumo.previsaoDeGastoFinal()));
        saida.println();
        BigDecimal diferenca = resumo.diferencaEntreEstimadoEGasto();
        if (diferenca.signum() > 0) {
            saida.printf("  Economia em relação ao estimado: %s%n", Formatter.moeda(diferenca));
        } else if (diferenca.signum() < 0) {
            saida.printf("  Gasto acima do estimado: %s%n", Formatter.moeda(diferenca.negate()));
        } else {
            saida.println("  Gasto igual ao estimado até o momento.");
        }
    }

    private void carregarDadosDeExemplo() {
        exibirTitulo("Dados de exemplo");
        int cadastrados = SampleData.carregar(lista);
        if (cadastrados == 0) {
            saida.println("Os produtos de exemplo já estão na lista.");
        } else {
            saida.printf("%d produto(s) de exemplo cadastrado(s), alguns já com compras registradas.%n", cadastrados);
        }
    }

    private Product selecionarProduto() {
        String nome = entrada.lerTextoObrigatorio("Nome do produto: ");
        Product produto = lista.buscar(nome);
        if (produto != null) {
            return produto;
        }
        DoublyLinkedList<Product> sugestoes = lista.localizarPorInicioDoNome(nome);
        if (sugestoes.estaVazia()) {
            saida.printf("Produto \"%s\" não encontrado.%n", nome);
            return null;
        }
        if (sugestoes.getTamanho() == 1) {
            Product sugestao = sugestoes.getPrimeiro();
            return entrada.confirmar("Você quis dizer \"" + sugestao.getNome() + "\"?") ? sugestao : null;
        }
        saida.printf("Produto \"%s\" não encontrado. Produtos que começam com esse nome:%n", nome);
        for (Product sugestao : sugestoes) {
            saida.println("  - " + sugestao.getNome());
        }
        saida.println("Repita a operação informando o nome completo.");
        return null;
    }

    private void exibirTabelaGeral(DoublyLinkedList<Product> produtos) {
        saida.printf(FORMATO_GERAL, "Produto", "Categoria", "Comprado/Total", "Preço est.", "Est. total", "Gasto", "Situação");
        saida.println(Formatter.repetir('-', LARGURA));
        for (Product produto : produtos) {
            String quantidade = Formatter.quantidade(produto.getQuantidadeComprada()) + "/"
                    + Formatter.quantidade(produto.getQuantidadeDesejada(), produto.getUnidade());
            saida.printf(FORMATO_GERAL,
                    Formatter.limitar(produto.getNome(), 22),
                    Formatter.limitar(produto.getCategoria(), 12),
                    quantidade,
                    Formatter.moeda(produto.getPrecoEstimadoUnitario()),
                    Formatter.moeda(produto.getValorEstimadoTotal()),
                    Formatter.moeda(produto.getValorGasto()),
                    produto.getStatus().getDescricao());
        }
        saida.println(Formatter.repetir('-', LARGURA));
    }

    private void exibirDetalhes(Product produto) {
        saida.printf(FORMATO_DETALHE, "Produto:", produto.getNome());
        saida.printf(FORMATO_DETALHE, "Categoria:", produto.getCategoria());
        saida.printf(FORMATO_DETALHE, "Quantidade desejada:", Formatter.quantidade(produto.getQuantidadeDesejada(), produto.getUnidade()));
        saida.printf(FORMATO_DETALHE, "Quantidade comprada:", Formatter.quantidade(produto.getQuantidadeComprada(), produto.getUnidade()));
        saida.printf(FORMATO_DETALHE, "Quantidade restante:", Formatter.quantidade(produto.getQuantidadeRestante(), produto.getUnidade()));
        saida.printf(FORMATO_DETALHE, "Preço estimado unitário:", Formatter.moeda(produto.getPrecoEstimadoUnitario()));
        saida.printf(FORMATO_DETALHE, "Valor estimado total:", Formatter.moeda(produto.getValorEstimadoTotal()));
        saida.printf(FORMATO_DETALHE, "Valor estimado pendente:", Formatter.moeda(produto.getValorEstimadoPendente()));
        saida.printf(FORMATO_DETALHE, "Valor gasto:", Formatter.moeda(produto.getValorGasto()));
        saida.printf(FORMATO_DETALHE, "Situação:", produto.getStatus().getDescricao());
    }

    private void exibirTitulo(String titulo) {
        saida.println(">> " + titulo.toUpperCase(Locale.ROOT));
        saida.println();
    }
}
