package listacompras.estruturas;

import java.util.function.Consumer;

public class ArvoreAVL<V> {

    private static final class No<V> {
        private String chave;
        private V valor;
        private int altura = 1;
        private No<V> esquerda;
        private No<V> direita;

        private No(String chave, V valor) {
            this.chave = chave;
            this.valor = valor;
        }
    }

    private No<V> raiz;
    private int tamanho;

    public boolean inserir(String chave, V valor) {
        validarChave(chave);
        if (buscarNo(chave) != null) {
            return false;
        }
        raiz = inserir(raiz, chave, valor);
        tamanho++;
        return true;
    }

    public V buscar(String chave) {
        validarChave(chave);
        No<V> no = buscarNo(chave);
        return no == null ? null : no.valor;
    }

    public boolean contem(String chave) {
        validarChave(chave);
        return buscarNo(chave) != null;
    }

    public V remover(String chave) {
        validarChave(chave);
        No<V> no = buscarNo(chave);
        if (no == null) {
            return null;
        }
        V valor = no.valor;
        raiz = remover(raiz, chave);
        tamanho--;
        return valor;
    }

    public void percorrerEmOrdem(Consumer<V> acao) {
        percorrerEmOrdem(raiz, acao);
    }

    public void percorrerPorPrefixo(String prefixo, Consumer<V> acao) {
        validarChave(prefixo);
        percorrerPorPrefixo(raiz, prefixo, acao);
    }

    public int getTamanho() {
        return tamanho;
    }

    public boolean estaVazia() {
        return tamanho == 0;
    }

    public int getAltura() {
        return altura(raiz);
    }

    private void validarChave(String chave) {
        if (chave == null) {
            throw new IllegalArgumentException("A chave não pode ser nula.");
        }
    }

    private No<V> buscarNo(String chave) {
        No<V> atual = raiz;
        while (atual != null) {
            int comparacao = chave.compareTo(atual.chave);
            if (comparacao == 0) {
                return atual;
            }
            atual = comparacao < 0 ? atual.esquerda : atual.direita;
        }
        return null;
    }

    private No<V> inserir(No<V> no, String chave, V valor) {
        if (no == null) {
            return new No<>(chave, valor);
        }
        if (chave.compareTo(no.chave) < 0) {
            no.esquerda = inserir(no.esquerda, chave, valor);
        } else {
            no.direita = inserir(no.direita, chave, valor);
        }
        return balancear(no);
    }

    private No<V> remover(No<V> no, String chave) {
        if (no == null) {
            return null;
        }
        int comparacao = chave.compareTo(no.chave);
        if (comparacao < 0) {
            no.esquerda = remover(no.esquerda, chave);
        } else if (comparacao > 0) {
            no.direita = remover(no.direita, chave);
        } else {
            if (no.esquerda == null) {
                return no.direita;
            }
            if (no.direita == null) {
                return no.esquerda;
            }
            No<V> sucessor = menor(no.direita);
            no.chave = sucessor.chave;
            no.valor = sucessor.valor;
            no.direita = remover(no.direita, sucessor.chave);
        }
        return balancear(no);
    }

    private No<V> menor(No<V> no) {
        No<V> atual = no;
        while (atual.esquerda != null) {
            atual = atual.esquerda;
        }
        return atual;
    }

    private void percorrerEmOrdem(No<V> no, Consumer<V> acao) {
        if (no == null) {
            return;
        }
        percorrerEmOrdem(no.esquerda, acao);
        acao.accept(no.valor);
        percorrerEmOrdem(no.direita, acao);
    }

    private void percorrerPorPrefixo(No<V> no, String prefixo, Consumer<V> acao) {
        if (no == null) {
            return;
        }
        if (no.chave.startsWith(prefixo)) {
            percorrerPorPrefixo(no.esquerda, prefixo, acao);
            acao.accept(no.valor);
            percorrerPorPrefixo(no.direita, prefixo, acao);
        } else if (no.chave.compareTo(prefixo) < 0) {
            percorrerPorPrefixo(no.direita, prefixo, acao);
        } else {
            percorrerPorPrefixo(no.esquerda, prefixo, acao);
        }
    }

    private int altura(No<V> no) {
        return no == null ? 0 : no.altura;
    }

    private int fatorDeBalanceamento(No<V> no) {
        return altura(no.esquerda) - altura(no.direita);
    }

    private void atualizarAltura(No<V> no) {
        no.altura = 1 + Math.max(altura(no.esquerda), altura(no.direita));
    }

    private No<V> rotacionarDireita(No<V> no) {
        No<V> novaRaiz = no.esquerda;
        no.esquerda = novaRaiz.direita;
        novaRaiz.direita = no;
        atualizarAltura(no);
        atualizarAltura(novaRaiz);
        return novaRaiz;
    }

    private No<V> rotacionarEsquerda(No<V> no) {
        No<V> novaRaiz = no.direita;
        no.direita = novaRaiz.esquerda;
        novaRaiz.esquerda = no;
        atualizarAltura(no);
        atualizarAltura(novaRaiz);
        return novaRaiz;
    }

    private No<V> balancear(No<V> no) {
        atualizarAltura(no);
        int fator = fatorDeBalanceamento(no);
        if (fator > 1) {
            if (fatorDeBalanceamento(no.esquerda) < 0) {
                no.esquerda = rotacionarEsquerda(no.esquerda);
            }
            return rotacionarDireita(no);
        }
        if (fator < -1) {
            if (fatorDeBalanceamento(no.direita) > 0) {
                no.direita = rotacionarDireita(no.direita);
            }
            return rotacionarEsquerda(no);
        }
        return no;
    }
}
