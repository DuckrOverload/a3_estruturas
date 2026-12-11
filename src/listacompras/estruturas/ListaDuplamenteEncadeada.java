package listacompras.estruturas;

import java.util.Iterator;
import java.util.NoSuchElementException;

public class ListaDuplamenteEncadeada<T> implements Iterable<T> {

    public static final class No<T> {
        private final T valor;
        private No<T> anterior;
        private No<T> proximo;
        private ListaDuplamenteEncadeada<T> lista;

        private No(T valor, ListaDuplamenteEncadeada<T> lista) {
            this.valor = valor;
            this.lista = lista;
        }

        public T getValor() {
            return valor;
        }
    }

    private No<T> inicio;
    private No<T> fim;
    private int tamanho;

    public No<T> inserirNoFim(T valor) {
        No<T> novo = new No<>(valor, this);
        if (fim == null) {
            inicio = novo;
        } else {
            novo.anterior = fim;
            fim.proximo = novo;
        }
        fim = novo;
        tamanho++;
        return novo;
    }

    public T remover(No<T> no) {
        if (no == null || no.lista != this) {
            throw new IllegalArgumentException("O nó informado não pertence a esta lista.");
        }
        if (no.anterior == null) {
            inicio = no.proximo;
        } else {
            no.anterior.proximo = no.proximo;
        }
        if (no.proximo == null) {
            fim = no.anterior;
        } else {
            no.proximo.anterior = no.anterior;
        }
        no.anterior = null;
        no.proximo = null;
        no.lista = null;
        tamanho--;
        return no.valor;
    }

    public T getPrimeiro() {
        if (inicio == null) {
            throw new NoSuchElementException("A lista está vazia.");
        }
        return inicio.valor;
    }

    public T getUltimo() {
        if (fim == null) {
            throw new NoSuchElementException("A lista está vazia.");
        }
        return fim.valor;
    }

    public int getTamanho() {
        return tamanho;
    }

    public boolean estaVazia() {
        return tamanho == 0;
    }

    @Override
    public Iterator<T> iterator() {
        return new Iterator<>() {
            private No<T> atual = inicio;

            @Override
            public boolean hasNext() {
                return atual != null;
            }

            @Override
            public T next() {
                if (atual == null) {
                    throw new NoSuchElementException();
                }
                T valor = atual.valor;
                atual = atual.proximo;
                return valor;
            }
        };
    }
}
