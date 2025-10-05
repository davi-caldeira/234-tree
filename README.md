# Árvores Multiway

**Foco:** Árvore 2‑3‑4 (B‑Tree, t=2)

**Equipe:** 1 pessoa • **Duração do vídeo:** até 10 min

**O que vou cobrir**

* Visão geral das principais árvores multiway
* Por que escolher 2‑3‑4
* Invariantes e estrutura do nó
* Inserção (top‑down) e *split*
* Busca
* Remoção (top‑down): *borrow/merge* e casos
* Custos e aplicações
* Roteiro de demo (passo a passo)

---

## Agenda

1. Panorama: B, B+, B\*, 2‑3, 2‑3‑4, Trie, Patrícia, R, R+, Quad
2. Escolha: 2‑3‑4 (B‑Tree t=2)
3. Estrutura e invariantes
4. Inserção (top‑down) + *split*
5. Busca
6. Remoção (top‑down): folha, interno, ​*borrow*​, *merge*
7. Complexidade e aplicações
8. Demo guiada e dicas de gravação

---

## Panorama rápido (1/3)

**B‑Tree**

* Multiway balanceada; nós com k chaves e k+1 filhos
* Altura baixa ⇒ `O(log n)` em busca/insere/remove
* Rebalance: *split/merge/borrow*

**B+‑Tree**

* Todas as chaves pesquisáveis nas ​**folhas**​; internos só roteiam
* Folhas em **lista** ⇒ *range scans* muito eficientes

​*​*B*​‑Tree*​\*

* Prefere redistribuição para manter alta ocupação (≈ 2/3)
* Melhor aproveitamento de páginas; código mais trabalhoso

---

## Panorama rápido (2/3)

**Árvore 2‑3**

* Nó com 1–2 chaves (2–3 filhos); didática para ensino; `O(log n)`

**Árvore 2‑3‑4**

* Nó com 1–3 chaves (2–4 filhos).
* É uma **B‑Tree** com grau mínimo ​**t=2**​.
* Inserção/remoção top‑down elegantes + casos claros de ​*split/borrow/merge*​.

**Trie** (Prefix)

* Caminha por caracteres; custo por comprimento **L** da chave
* Sem rebalance; ótima para dicionários/autocomplete

---

## Panorama rápido (3/3)

**Patrícia (Radix/Compressed Trie)**

* Trie comprimida (colapsa cadeias unárias)
* Menos memória; bom para roteamento IP

**R‑Tree**

* Multiway para retângulos MBR (dados espaciais)
* Usada em GIS/geoprocessamento

**R+‑Tree**

* Evita *overlap* em internos (replica retângulos); busca mais rápida

**Quad‑Tree**

* Particionamento 2D em quadrantes; comum em imagens/jogos/colisão

---

## Por que 2‑3‑4 (B‑Tree t=2)?

* Cobre ​**toda a rubrica**​: inserção, busca, remoção e rebalanceamento
* **Implementável sem libs** (apenas arrays fixos + contadores)
* ​**Didática**​: casos visíveis de *split/borrow/merge*
* ​**Prática**​: base de índices de **bancos de dados** e sistemas de arquivos

---

## Notação e legenda do diagrama

* Cada **nó** é mostrado como `(k1,k2,k3)` com chaves ordenadas
* Arestas descem para **filhos** (da esquerda para a direita)
* Exibimos **níveis** de cima (raiz) para baixo

> Os diagramas Mermaid abaixo são **estáticos** e representativos para explicar cada passo.

---

## Invariantes da 2‑3‑4

* Todas as **folhas** estão no **mesmo nível**
* Nó interno com `k` chaves tem **k+1 filhos**
* Fora a raiz, cada nó guarda entre **1 e 3 chaves** (aqui `t=2 → 2t−1 = 3`)
* Chaves em cada nó sempre **ordenadas**

---

## Estrutura de nó (conceito)

* `keys[3]`, `child[4]`, `keyCount`, `leaf`
* Sem `List/ArrayList` nem `.length`; **constantes** e **contadores**
* Ordem de chaves mantida por **deslocamentos** ao inserir/remover

---

## Inserção (top‑down): ideia

1. Se a **raiz** está cheia (3 chaves), cria nova raiz e **split** no topo
2. Para ​**descer**​: se o filho de destino está cheio, **split** antes de descer
3. Em ​**folha**​, desloca e insere em ordem

Benefício: evita voltar; lógica simples e iterativa

---

## Inserção – exemplo (sequência: 10, 20, 5)

**Após inserir 10 e 20:**

```mermaid
flowchart TB
    R["(10,20)"]
```

**Inserir 5 → raiz fica cheia (5,10,20) ainda válida (max=3)**

```mermaid
flowchart TB
    R["(5,10,20)"]
```

---

## Inserção – *split* da raiz (inserindo 6)

1. **Raiz cheia** → cria nova raiz e faz *split*
2. Mediana **10** sobe; filhos ficam `(5)` e `(20)`
3. Inserir **6** desce à esquerda `(5)` → vira `(5,6)`

```mermaid
flowchart TB
    R["(10)"]
    R --> L["(5,6)"]
    R --> R1["(20)"]
```

---

## Inserção – continuar (inserindo 12)

**Inserir 12** entra no filho da direita `(20)` → `(12,20)`

```mermaid
flowchart TB
    R["(10)"]
    R --> L["(5,6)"]
    R --> R1["(12,20)"]
```

> ​*Resumo*​: sempre que o **filho** de destino está ​**cheio**​, **split** antes de descer.

---

## Busca

* No nó, compara sequencialmente até encontrar a posição correta
* Se igual, ​**achou**​; se folha e não achou, **termina**
* Senão, **desce** para o filho correspondente

```mermaid
flowchart TB
    R["(10)"]
    R --> L["(5,6)"]
    R --> R1["(12,20)"]
    L --> L0["( )"]
    L --> L1["( )"]
    R1 --> R10["( )"]
    R1 --> R11["( )"]
```

> Altura pequena ⇒ `O(log n)`.

---

## Remoção (top‑down): ideia geral

* ​**Regra 0**​: antes de **descer** para um filho, garanta que ele tenha **≥ t** chaves (aqui, **≥ 2** é impossível por limite; então garantimos **≥ 1** e usamos *borrow/merge* ao chegar)
* ​**Caso A (folha)**​: remove e desloca
* ​**Caso B (interno)**​:
  * Se filho esquerdo tem ≥ t chaves → substitui por **predecessor**
  * Senão, se direito tem ≥ t → **sucessor**
  * Senão → **merge** dos dois filhos + chave do meio

> Na prática com t=2 (2‑3‑4), cuidamos para não descer em filho vazio; se o filho alvo tem ​**1 chave**​, tentamos ​**borrow**​; se não der, ​**merge**​.

---

## *Borrow* do irmão **esquerdo** (conceito)

​**Antes**​: filho do meio tem ​**1 chave**​; irmão esquerdo tem ​**≥2**​.
Pegamos uma chave do irmão **esquerdo** via pai.

```mermaid
flowchart TB
    P["(10,20)"]
    P --> A["(5,7)"]
    P --> B["(12)"]
    P --> C["(17,19)"]
```

​**Depois (borrowFromPrev)**​: a separadora **10** desce para `B`; a maior de `A` (​**7**​) sobe ao pai.

```mermaid
flowchart TB
    P["(7,20)"]
    P --> A["(5)"]
    P --> B["(10,12)"]
    P --> C["(17,19)"]
```

---

## *Borrow* do irmão **direito** (conceito)

​**Antes**​: filho do meio tem ​**1 chave**​; irmão direito tem ​**≥2**​.

```mermaid
flowchart TB
    P["(10,20)"]
    P --> A["(5,7)"]
    P --> B["(12)"]
    P --> C["(17,19,22)"]
```

​**Depois (borrowFromNext)**​: a separadora **20** desce para `B`; a menor de `C` (​**17**​) sobe ao pai.

```mermaid
flowchart TB
    P["(10,17)"]
    P --> A["(5,7)"]
    P --> B["(12,20)"]
    P --> C["(19,22)"]
```

---

## *Merge* (conceito)

​**Antes**​: filho do meio tem **1 chave** e irmãos **não podem emprestar** (ambos com 1).
Fazemos **merge** de `B + chave do pai + C` dentro de `B`.

```mermaid
flowchart TB
    P["(10,20)"]
    P --> A["(5)"]
    P --> B["(12)"]
    P --> C["(17)"]
```

​**Depois (merge)**​: `B` recebe a separadora **20** e as chaves de `C`; pai perde uma chave e um filho.

```mermaid
flowchart TB
    P["(10)"]
    P --> A["(5)"]
    P --> B["(12,20,17)"]
```

> Após o merge, reordena-se internamente `(12,17,20)`; se necessário, passos continuam abaixo.

---

## Remoção em **nó interno**

Se `k` está em nó interno:

1. Se filho **esquerdo** tem ≥2 chaves → substitui `k` pelo **predecessor** (maior da esquerda) e remove lá
2. Senão, se filho **direito** tem ≥2 → usa **sucessor**
3. Senão → **merge** e continua

```mermaid
flowchart TB
    R["(15)"]
    R --> L["(10,12)"]
    R --> D["(18,20)"]
```

> Remover ​**15**​: há predecessor (​**12**​) no filho esquerdo ⇒ substitui 15→12 e remove 12 na subárvore esquerda.

---

## Complexidade

* **Altura h** pequena por alta ramificação ⇒ `h = O(log_t n)`
* ​**Busca/Inserção/Remoção**​: `O(h) = O(log n)`
* Custos constantes por nó (varredura de até 3 chaves/4 ponteiros)

---

## Aplicações

* **Índices** de bancos de dados e sistemas de arquivos
* Acessos **randômicos** minimizados (bom para disco/SSD)
* **Range scans** eficientes (percorrer em ordem)

a---

## Apêndice: pseudo‑algoritmos (resumo)

**Inserção (top‑down)**

* Se raiz cheia → nova raiz + `splitChild(root)`
* Enquanto não for folha: se filho cheio → `splitChild`; desce
* Em folha: desloca e insere ordenado

**Remoção (top‑down)**

* Se chave no **nó folha** → remove e desloca
* Se chave no **nó interno** → pred/succ/merge conforme filhos
* Se não está no nó → antes de descer, **garante** filho “forte” (borrow/merge) e continua

---

## Apêndice: Diagrama completo após uma sequência

​**Sequência**​: 10,20,5,6,12,30,7,17 (representativo)

```mermaid
flowchart TB
    R["(10,20)"]
    R --> C0["(5,6,7)"]
    R --> C1["(12,17)"]
    R --> C2["(30)"]
```

> A forma exata pode variar levemente conforme a ordem de ​*splits*​, mas as **invariantes** permanecem.

