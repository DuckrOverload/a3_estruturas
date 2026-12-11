# Sistema de Lista de Compras de Supermercado

Avaliação A3 — Estruturas de Dados e Análise de Algoritmos.

Sistema em modo texto (Java) para gerenciar uma única lista de compras em memória: cadastro, consulta, localização, alteração e remoção de produtos, registro de compras totais ou parciais e apresentação dos valores estimados e gastos.

## Como executar

Requisito: JDK 21 ou superior.

| Ação | Linux/macOS | Windows |
|---|---|---|
| Compilar | `./compilar.sh` | `compilar.bat` |
| Executar | `./executar.sh` | `executar.bat` |
| Rodar os testes | `./testar.sh` | `testar.bat` |

Na apresentação, a opção **11 – Carregar dados de exemplo** preenche a lista com 10 produtos, alguns já comprados total ou parcialmente.

## Funcionalidades

| Opção | Funcionalidade | Estrutura utilizada |
|---|---|---|
| 1 | Cadastrar produto (nome, categoria, unidade, quantidade, preço estimado) | Árvore AVL + lista de pendentes |
| 2 | Listar todos os produtos em ordem alfabética | Percurso em ordem na AVL |
| 3 | Consultar produto pelo nome exato (ignora acentos e maiúsculas) | Busca na AVL |
| 4 | Localizar produtos pelo início do nome (ex.: "lei" → Leite condensado, Leite integral) | Busca por prefixo com poda na AVL |
| 5 | Registrar compra total ou parcial, com preço pago | AVL + troca de lista de situação |
| 6 | Alterar nome, categoria, unidade, quantidade ou preço estimado | AVL (troca de chave) + listas |
| 7 | Remover produto | AVL + lista de situação |
| 8 | Listar pendentes (o que falta comprar e quanto deve custar) | Listas de pendentes e parciais |
| 9 | Listar adquiridos (estimado × gasto e economia por item) | Listas de comprados e parciais |
| 10 | Resumo: estimado total, gasto, pendente, economia e previsão final | Percurso na AVL e tamanho das listas |

## Estruturas de dados escolhidas

Todas as estruturas foram implementadas pela equipe no pacote `listacompras.estruturas`. Não usamos vetores, matrizes nem coleções prontas do Java (`ArrayList`, `HashMap`, `TreeMap`...).

### 1. Árvore AVL (`ArvoreAVL`) — índice principal dos produtos

É uma árvore binária de busca autobalanceada. A chave é o nome normalizado do produto (sem acentos, em minúsculas e sem espaços repetidos), e o valor é o registro do produto.

**Por que escolhemos a AVL:**

- **Consulta pelo nome em O(log n).** A operação mais usada no sistema é localizar um produto pelo nome: consultar, comprar, alterar e remover começam por ela.
- **Impede nomes duplicados.** Antes de inserir, a árvore verifica se a chave já existe. Como a chave é normalizada, "Feijão" e "feijao" são o mesmo produto.
- **Listagem em ordem alfabética sem ordenar.** O percurso em ordem (esquerda → raiz → direita) já entrega os produtos ordenados em O(n). Uma lista encadeada exigiria ordenar, em O(n log n), a cada listagem.
- **Busca por início do nome.** Em uma árvore de busca, as chaves que começam com o mesmo prefixo ficam agrupadas. O percurso por prefixo descarta as subárvores que não podem conter o prefixo, custando O(log n + k), onde k é a quantidade de resultados.
- **Balanceamento garantido.** Uma árvore binária de busca comum se degenera em lista quando os nomes são cadastrados em ordem alfabética, e as operações passam a custar O(n). A AVL faz rotações (simples e duplas) a cada inserção e remoção, mantendo a altura em O(log n). Nos testes, 1023 chaves inseridas em ordem crescente resultam em altura 10, que é o mínimo possível.

### 2. Lista Duplamente Encadeada (`ListaDuplamenteEncadeada`) — situação das compras

O sistema mantém três listas, uma para cada situação do produto:

- **pendentes:** nada foi comprado ainda;
- **parciais:** parte da quantidade foi comprada;
- **comprados:** a quantidade desejada foi totalmente comprada.

Cada registro guarda uma referência ao seu próprio nó dentro da lista em que está.

**Por que escolhemos a lista duplamente encadeada:**

- **Troca de situação em O(1).** Quando uma compra muda a situação de um produto, o nó é retirado da lista atual e inserido no fim da nova. Com os ponteiros `anterior` e `proximo`, a remoção de um nó conhecido não exige percorrer a lista. Em uma lista simplesmente encadeada, seria preciso procurar o nó anterior, em O(n).
- **Listagens de pendentes e adquiridos em O(k).** Só os produtos da situação pedida são percorridos, sem passar pelo restante da lista.
- **Contagem por situação em O(1).** Cada lista guarda o próprio tamanho, que alimenta o resumo diretamente.
- **Crescimento dinâmico.** Não há tamanho máximo definido previamente, ao contrário de um vetor.
- **Ordem de chegada.** Os produtos aparecem em cada lista na ordem em que entraram naquela situação (por exemplo, a ordem em que foram comprados).

A mesma lista também serve de retorno das consultas (listagens e buscas por prefixo), pois implementa `Iterable` e pode ser percorrida com `for`.

### Como as estruturas trabalham juntas

```
                 ArvoreAVL<Registro>  (chave = nome normalizado)
                         [leite integral]
                        /                \
               [cafe]                       [sabao em po]
              /      \                     /             \
       [arroz]   [feijao carioca]   [pao de forma]     [tomate]
          │            │                  │                 │
          ▼            ▼                  ▼                 ▼
   Registro { produto, status, nó na lista de situação }
          │
          ├── pendentes: Pão de forma ⇄ Sabão em pó ⇄ ...
          ├── parciais:  Leite integral ⇄ Café ⇄ ...
          └── comprados: Arroz ⇄ Banana prata ⇄ ...
```

A árvore responde **"onde está o produto X?"** e **"quais produtos existem, em ordem?"**. As listas respondem **"o que ainda falta comprar?"** e **"o que já foi comprado?"**. Toda alteração passa pela classe `ListaDeCompras`, que atualiza as duas estruturas na mesma operação, mantendo os dados sempre consistentes.

### Complexidade das operações (n = nº de produtos, k = nº de resultados)

| Operação | Complexidade |
|---|---|
| Cadastrar | O(log n) |
| Consultar pelo nome | O(log n) |
| Localizar pelo início do nome | O(log n + k) |
| Registrar compra (com troca de situação) | O(log n) |
| Alterar (inclusive renomear) | O(log n) |
| Remover | O(log n) |
| Listar todos em ordem alfabética | O(n) |
| Listar pendentes / adquiridos | O(k) |
| Resumo de valores | O(n) |

## Decisões de implementação

- **Valores com `BigDecimal`.** O tipo `double` acumula erros de arredondamento (0,1 + 0,2 ≠ 0,3). Preços aceitam até 2 casas decimais e quantidades até 3, o que permite itens a granel como 1,5 kg. Cada compra é arredondada para centavos ao ser somada ao valor gasto.
- **Compra parcial.** A compra registra a quantidade e o preço unitário efetivamente pago (por padrão, o preço estimado). O sistema não aceita comprar mais do que a quantidade restante nem registrar compra de um produto já concluído.
- **Situação calculada.** A situação (pendente, parcial ou comprado) é calculada a partir das quantidades e reposicionada nas listas após cada compra ou alteração. Por exemplo, aumentar a quantidade desejada de um item já comprado faz ele voltar para "parcial".
- **Alterações atômicas.** Todas as validações acontecem antes de qualquer modificação. Se algo for inválido (nome já existente, quantidade menor que a já comprada, preço negativo), nada é alterado.
- **Renomear** remove a chave antiga da AVL e insere a nova, reaproveitando o mesmo registro e o mesmo nó da lista de situação.
- **Nome normalizado como chave.** Evita duplicidades por diferença de acentos ou maiúsculas e torna a busca mais tolerante ao que o usuário digita. O nome original continua sendo exibido como foi digitado.
- **Sugestões na busca.** Se o nome digitado não existir, o sistema usa a busca por prefixo para sugerir produtos parecidos.
- **Resumo financeiro:**
  - *Estimado da lista* = soma de (quantidade desejada × preço estimado)
  - *Estimado do já comprado* = soma de (quantidade comprada × preço estimado)
  - *Gasto* = soma de (quantidade comprada × preço pago)
  - *Economia* = estimado do já comprado − gasto
  - *Previsão final* = gasto + estimado ainda pendente
- **Somente memória.** Nada é salvo em arquivo ou banco de dados; os dados são descartados ao sair, como pede o enunciado.

## Organização do código

```
src/listacompras/
├── Principal.java                    ponto de entrada
├── estruturas/
│   ├── ArvoreAVL.java                árvore AVL com chave String
│   └── ListaDuplamenteEncadeada.java lista com remoção de nó em O(1)
├── dominio/
│   ├── ListaDeCompras.java           regras do sistema; integra AVL e listas
│   ├── Produto.java                  dados e cálculos de cada item
│   ├── StatusProduto.java            pendente, parcial, comprado
│   ├── ResumoFinanceiro.java         totais da lista
│   └── ErroDeValidacao.java
└── console/
    ├── Menu.java                     interface de texto
    ├── Entrada.java                  leitura e validação do teclado
    ├── Formatador.java               moeda e quantidades no padrão brasileiro
    ├── DadosDeExemplo.java           carga para demonstração
    └── EntradaEncerrada.java
teste/listacompras/
└── TestesListaDeCompras.java         60 verificações automáticas
```
