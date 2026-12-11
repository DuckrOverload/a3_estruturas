package listacompras;

import java.math.BigDecimal;
import listacompras.dominio.ErroDeValidacao;
import listacompras.dominio.ListaDeCompras;
import listacompras.dominio.Produto;
import listacompras.dominio.ResumoFinanceiro;
import listacompras.dominio.StatusProduto;
import listacompras.estruturas.ArvoreAVL;
import listacompras.estruturas.ListaDuplamenteEncadeada;

public class TestesListaDeCompras {

    private static int aprovados;
    private static int reprovados;

    public static void main(String[] args) {
        testarArvoreBalanceadaComInsercoesOrdenadas();
        testarArvoreRemocaoEOrdem();
        testarArvoreBuscaPorPrefixo();
        testarListaDuplamenteEncadeada();
        testarCadastroEDuplicidade();
        testarCompraParcialETotal();
        testarValidacoesDeCompra();
        testarAlteracaoDeProduto();
        testarRemocaoDeProduto();
        testarResumoFinanceiro();
        testarLocalizacaoPorInicioDoNome();

        System.out.printf("%nTestes aprovados: %d | reprovados: %d%n", aprovados, reprovados);
        if (reprovados > 0) {
            System.exit(1);
        }
    }

    private static void testarArvoreBalanceadaComInsercoesOrdenadas() {
        ArvoreAVL<Integer> arvore = new ArvoreAVL<>();
        for (int i = 0; i < 1023; i++) {
            arvore.inserir(String.format("%05d", i), i);
        }
        verificar(arvore.getTamanho() == 1023, "árvore contém 1023 elementos");
        verificar(arvore.getAltura() == 10, "árvore AVL com 1023 inserções ordenadas tem altura 10");
        verificar(!arvore.inserir("00010", 99), "árvore rejeita chave duplicada");
        verificar(arvore.buscar("00500") == 500, "árvore encontra chave existente");
        verificar(arvore.buscar("99999") == null, "árvore retorna nulo para chave inexistente");
    }

    private static void testarArvoreRemocaoEOrdem() {
        ArvoreAVL<String> arvore = new ArvoreAVL<>();
        for (int i = 0; i < 200; i++) {
            arvore.inserir(String.format("%03d", (i * 37) % 200), "v" + i);
        }
        for (int i = 0; i < 200; i += 2) {
            arvore.remover(String.format("%03d", i));
        }
        verificar(arvore.getTamanho() == 100, "árvore mantém tamanho correto após remoções");
        verificar(arvore.getAltura() <= 9, "árvore permanece balanceada após remoções");
        ListaDuplamenteEncadeada<String> chaves = new ListaDuplamenteEncadeada<>();
        for (int i = 0; i < 200; i++) {
            String chave = String.format("%03d", i);
            if (arvore.contem(chave)) {
                chaves.inserirNoFim(chave);
            }
        }
        verificar(chaves.getTamanho() == 100 && chaves.getPrimeiro().equals("001") && chaves.getUltimo().equals("199"),
                "árvore contém apenas as chaves ímpares");
        verificar(arvore.remover("000") == null, "remover chave inexistente retorna nulo");
    }

    private static void testarArvoreBuscaPorPrefixo() {
        ArvoreAVL<String> arvore = new ArvoreAVL<>();
        arvore.inserir("leite integral", "Leite integral");
        arvore.inserir("arroz", "Arroz");
        arvore.inserir("leite condensado", "Leite condensado");
        arvore.inserir("lentilha", "Lentilha");
        arvore.inserir("leitelho", "Leitelho");
        arvore.inserir("macarrao", "Macarrão");
        ListaDuplamenteEncadeada<String> resultado = new ListaDuplamenteEncadeada<>();
        arvore.percorrerPorPrefixo("leite", resultado::inserirNoFim);
        verificar(resultado.getTamanho() == 3, "busca por prefixo encontra 3 itens");
        verificar(resultado.getPrimeiro().equals("Leite condensado") && resultado.getUltimo().equals("Leitelho"),
                "busca por prefixo retorna em ordem alfabética");
    }

    private static void testarListaDuplamenteEncadeada() {
        ListaDuplamenteEncadeada<String> lista = new ListaDuplamenteEncadeada<>();
        ListaDuplamenteEncadeada.No<String> a = lista.inserirNoFim("A");
        ListaDuplamenteEncadeada.No<String> b = lista.inserirNoFim("B");
        ListaDuplamenteEncadeada.No<String> c = lista.inserirNoFim("C");
        lista.remover(b);
        verificar(lista.getTamanho() == 2 && lista.getPrimeiro().equals("A") && lista.getUltimo().equals("C"),
                "lista remove nó do meio");
        lista.remover(a);
        lista.remover(c);
        verificar(lista.estaVazia(), "lista fica vazia após remover todos os nós");
        boolean lancou = false;
        try {
            lista.remover(b);
        } catch (IllegalArgumentException e) {
            lancou = true;
        }
        verificar(lancou, "lista rejeita nó que não lhe pertence");
    }

    private static void testarCadastroEDuplicidade() {
        ListaDeCompras lista = new ListaDeCompras();
        Produto produto = lista.cadastrar("  Feijão   Carioca ", null, null, dec("2"), dec("8.49"));
        verificar(produto.getNome().equals("Feijão Carioca"), "nome é normalizado nos espaços");
        verificar(produto.getCategoria().equals("Geral") && produto.getUnidade().equals("un"), "categoria e unidade padrão");
        verificar(lista.buscar("feijao carioca") == produto, "busca ignora acentos e maiúsculas");
        verificar(lancaErro(() -> lista.cadastrar("FEIJÃO CARIOCA", null, null, dec("1"), dec("1"))),
                "cadastro rejeita nome duplicado");
        verificar(lancaErro(() -> lista.cadastrar("Arroz", null, null, dec("0"), dec("1"))),
                "cadastro rejeita quantidade zero");
        verificar(lancaErro(() -> lista.cadastrar("Arroz", null, null, dec("1"), dec("-1"))),
                "cadastro rejeita preço negativo");
        verificar(lancaErro(() -> lista.cadastrar("Arroz", null, null, dec("1"), dec("1.999"))),
                "cadastro rejeita preço com mais de 2 casas");
        verificar(lancaErro(() -> lista.cadastrar(" ", null, null, dec("1"), dec("1"))),
                "cadastro rejeita nome vazio");
        verificar(lista.getQuantidadeDeProdutos() == 1, "cadastros inválidos não alteram a lista");
    }

    private static void testarCompraParcialETotal() {
        ListaDeCompras lista = new ListaDeCompras();
        lista.cadastrar("Leite", "Laticínios", "L", dec("12"), dec("5.29"));
        Produto leite = lista.registrarCompra("leite", dec("5"), dec("5.49"));
        verificar(leite.getStatus() == StatusProduto.PARCIAL, "compra parcial deixa status parcial");
        verificar(leite.getQuantidadeRestante().compareTo(dec("7")) == 0, "restante após compra parcial");
        verificar(leite.getValorGasto().compareTo(dec("27.45")) == 0, "valor gasto da compra parcial");
        verificar(contem(lista.listarPendentes(), leite) && contem(lista.listarAdquiridos(), leite),
                "produto parcial aparece em pendentes e adquiridos");
        lista.registrarCompraTotal("Leite", dec("5.00"));
        verificar(leite.getStatus() == StatusProduto.COMPRADO, "compra total conclui o produto");
        verificar(leite.getValorGasto().compareTo(dec("62.45")) == 0, "valor gasto acumula compras");
        verificar(!contem(lista.listarPendentes(), leite) && contem(lista.listarAdquiridos(), leite),
                "produto comprado sai dos pendentes");
    }

    private static void testarValidacoesDeCompra() {
        ListaDeCompras lista = new ListaDeCompras();
        lista.cadastrar("Banana", "Hortifrúti", "kg", dec("1.5"), dec("6.90"));
        verificar(lancaErro(() -> lista.registrarCompra("Banana", dec("2"), dec("6.90"))),
                "compra rejeita quantidade maior que a restante");
        verificar(lancaErro(() -> lista.registrarCompra("Banana", dec("0"), dec("6.90"))),
                "compra rejeita quantidade zero");
        verificar(lancaErro(() -> lista.registrarCompra("Banana", dec("1"), dec("-2"))),
                "compra rejeita preço negativo");
        verificar(lancaErro(() -> lista.registrarCompra("Uva", dec("1"), dec("2"))),
                "compra rejeita produto inexistente");
        Produto banana = lista.buscar("banana");
        verificar(banana.getQuantidadeComprada().signum() == 0 && banana.getValorGasto().signum() == 0,
                "compras inválidas não alteram o produto");
        lista.registrarCompraTotal("Banana", dec("6.50"));
        verificar(banana.getValorGasto().compareTo(dec("9.75")) == 0, "compra fracionada calcula 1,5 x 6,50");
        verificar(lancaErro(() -> lista.registrarCompraTotal("Banana", dec("6.50"))),
                "compra rejeita produto já totalmente comprado");
    }

    private static void testarAlteracaoDeProduto() {
        ListaDeCompras lista = new ListaDeCompras();
        lista.cadastrar("Cafe", "Mercearia", "pct", dec("2"), dec("18.50"));
        lista.cadastrar("Açúcar", "Mercearia", "kg", dec("1"), dec("4.99"));
        lista.registrarCompra("Cafe", dec("2"), dec("18.50"));
        Produto cafe = lista.alterar("cafe", "Café torrado", null, null, dec("3"), null);
        verificar(lista.buscar("cafe") == null && lista.buscar("café torrado") == cafe, "renomear atualiza a árvore");
        verificar(cafe.getStatus() == StatusProduto.PARCIAL, "aumentar quantidade volta o status para parcial");
        verificar(contem(lista.listarPendentes(), cafe), "produto alterado volta para os pendentes");
        verificar(lancaErro(() -> lista.alterar("Café torrado", null, null, null, dec("1"), null)),
                "alteração rejeita quantidade menor que a comprada");
        verificar(lancaErro(() -> lista.alterar("Café torrado", "acucar", null, null, null, null)),
                "alteração rejeita nome de outro produto");
        verificar(cafe.getNome().equals("Café torrado") && cafe.getQuantidadeDesejada().compareTo(dec("3")) == 0,
                "alterações inválidas não modificam o produto");
        lista.alterar("café torrado", "CAFÉ TORRADO", null, null, null, null);
        verificar(cafe.getNome().equals("CAFÉ TORRADO") && lista.getQuantidadeDeProdutos() == 2,
                "alterar apenas maiúsculas mantém o mesmo registro");
    }

    private static void testarRemocaoDeProduto() {
        ListaDeCompras lista = new ListaDeCompras();
        lista.cadastrar("Tomate", null, "kg", dec("1"), dec("8.99"));
        lista.cadastrar("Detergente", null, null, dec("4"), dec("2.79"));
        lista.registrarCompra("Detergente", dec("4"), dec("2.59"));
        lista.remover("detergente");
        verificar(lista.buscar("Detergente") == null, "produto removido não é mais encontrado");
        verificar(lista.listarAdquiridos().estaVazia(), "produto removido sai da lista de adquiridos");
        verificar(lista.gerarResumo().valorGasto().signum() == 0, "remoção atualiza o valor gasto");
        verificar(lancaErro(() -> lista.remover("Detergente")), "remoção rejeita produto inexistente");
    }

    private static void testarResumoFinanceiro() {
        ListaDeCompras lista = new ListaDeCompras();
        lista.cadastrar("Arroz", null, null, dec("2"), dec("24.90"));
        lista.cadastrar("Feijão", null, null, dec("3"), dec("8.49"));
        lista.cadastrar("Café", null, null, dec("2"), dec("18.50"));
        lista.registrarCompra("Arroz", dec("2"), dec("22.90"));
        lista.registrarCompra("Café", dec("1"), dec("19.00"));
        ResumoFinanceiro resumo = lista.gerarResumo();
        verificar(resumo.quantidadeTotal() == 3, "resumo conta todos os produtos");
        verificar(resumo.quantidadePendentes() == 1 && resumo.quantidadeParciais() == 1 && resumo.quantidadeComprados() == 1,
                "resumo conta produtos por situação");
        verificar(resumo.valorEstimadoTotal().compareTo(dec("112.27")) == 0, "valor estimado total");
        verificar(resumo.valorEstimadoDoComprado().compareTo(dec("68.30")) == 0, "valor estimado do comprado");
        verificar(resumo.valorGasto().compareTo(dec("64.80")) == 0, "valor gasto total");
        verificar(resumo.valorEstimadoPendente().compareTo(dec("43.97")) == 0, "valor estimado pendente");
        verificar(resumo.diferencaEntreEstimadoEGasto().compareTo(dec("3.50")) == 0, "economia em relação ao estimado");
        verificar(resumo.previsaoDeGastoFinal().compareTo(dec("108.77")) == 0, "previsão de gasto final");
    }

    private static void testarLocalizacaoPorInicioDoNome() {
        ListaDeCompras lista = new ListaDeCompras();
        lista.cadastrar("Leite integral", null, null, dec("1"), dec("5"));
        lista.cadastrar("Leite condensado", null, null, dec("1"), dec("7"));
        lista.cadastrar("Limão", null, null, dec("1"), dec("3"));
        ListaDuplamenteEncadeada<Produto> encontrados = lista.localizarPorInicioDoNome("LEI");
        verificar(encontrados.getTamanho() == 2, "localização por início do nome encontra 2 produtos");
        verificar(encontrados.getPrimeiro().getNome().equals("Leite condensado"), "localização retorna em ordem alfabética");
        verificar(lista.localizarPorInicioDoNome("limao").getTamanho() == 1, "localização ignora acentos");
        verificar(lista.localizarPorInicioDoNome("x").estaVazia(), "localização sem resultados");
    }

    private static boolean contem(ListaDuplamenteEncadeada<Produto> produtos, Produto procurado) {
        for (Produto produto : produtos) {
            if (produto == procurado) {
                return true;
            }
        }
        return false;
    }

    private static boolean lancaErro(Runnable acao) {
        try {
            acao.run();
            return false;
        } catch (ErroDeValidacao e) {
            return true;
        }
    }

    private static BigDecimal dec(String valor) {
        return new BigDecimal(valor);
    }

    private static void verificar(boolean condicao, String descricao) {
        if (condicao) {
            aprovados++;
            System.out.println("[OK]    " + descricao);
        } else {
            reprovados++;
            System.out.println("[FALHA] " + descricao);
        }
    }
}
