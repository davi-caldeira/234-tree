public class Arvore234 {
    // ============================
    // Configuração da Árvore 2-3-4
    // ============================
    // Grau mínimo t = 2 → até 3 chaves por nó e até 4 filhos por nó
    private static final int GRAU_MINIMO = 2;
    private static final int MAX_CHAVES = 3;     // 2*t - 1 = 3
    private static final int MAX_FILHOS = 4;     // 2*t     = 4

    // ============================
    // Nó da Árvore
    // ============================
    private static final class No {
        int[] chaves = new int[MAX_CHAVES];   // não usamos .length (apenas constante)
        No[] filhos  = new No[MAX_FILHOS];    // não usamos .length (apenas constante)
        int totalChaves = 0;                  // quantas posições do vetor chaves estão em uso
        boolean folha = true;                 // true se for folha; false se tiver filhos
    }

    private No raiz = new No();

    // ============================
    // BUSCA
    // ============================
    public boolean contem(int chave) {
        return buscar(raiz, chave);
    }

    // Busca recursiva: varre as chaves do nó e desce no filho adequado
    private boolean buscar(No no, int chave) {
        int i = 0;
        while (i < no.totalChaves && chave > no.chaves[i]) i++;
        if (i < no.totalChaves && chave == no.chaves[i]) return true;
        if (no.folha) return false;
        return buscar(no.filhos[i], chave);
    }

    // ============================
    // INSERÇÃO (Top-Down)
    // ============================
    public void inserir(int chave) {
        // Guard simples para não inserir duplicadas na demo (opcional)
        if (contem(chave)) return;

        No r = raiz;
        if (r.totalChaves == MAX_CHAVES) {
            // Raiz cheia: cria nova raiz e divide o filho antigo
            No novaRaiz = new No();
            novaRaiz.folha = false;
            novaRaiz.filhos[0] = r;
            raiz = novaRaiz;
            dividirFilho(novaRaiz, 0);
            inserirNaoCheio(novaRaiz, chave);
        } else {
            inserirNaoCheio(r, chave);
        }
    }

    // Insere em nó não-cheio; se for interno e o filho de destino estiver cheio, divide antes de descer
    private void inserirNaoCheio(No no, int chave) {
        int i = no.totalChaves - 1;

        if (no.folha) {
            // Desloca para abrir espaço e insere ordenado
            while (i >= 0 && chave < no.chaves[i]) {
                no.chaves[i + 1] = no.chaves[i];
                i--;
            }
            no.chaves[i + 1] = chave;
            no.totalChaves++;
        } else {
            // Encontra filho para descer
            while (i >= 0 && chave < no.chaves[i]) i--;
            i++;
            // Se o filho está cheio, divide antes de descer
            if (no.filhos[i].totalChaves == MAX_CHAVES) {
                dividirFilho(no, i);
                // após dividir, decida se desce para a direita
                if (chave > no.chaves[i]) i++;
            }
            inserirNaoCheio(no.filhos[i], chave);
        }
    }

    // Divide o filho cheio no.filhos[i] em dois nós e promove a mediana para 'no'
    private void dividirFilho(No no, int i) {
        No y = no.filhos[i];       // filho cheio (tem 3 chaves)
        No z = new No();
        z.folha = y.folha;

        // Guardar a mediana ANTES de ajustar contadores
        int mediana = y.chaves[1];

        // Copiar parte direita de y para z (a maior chave)
        z.chaves[0] = y.chaves[2];
        z.totalChaves = 1;

        // Se não for folha, redistribuir os filhos do lado direito
        if (!y.folha) {
            z.filhos[0] = y.filhos[2];
            z.filhos[1] = y.filhos[3];
        }

        // y fica apenas com a menor chave
        y.totalChaves = 1;

        // Abrir espaço em 'no' para o novo filho 'z'
        for (int j = no.totalChaves; j >= i + 1; j--) no.filhos[j + 1] = no.filhos[j];
        no.filhos[i + 1] = z;

        // Abrir espaço em 'no' para inserir a mediana
        for (int j = no.totalChaves - 1; j >= i; j--) no.chaves[j + 1] = no.chaves[j];
        no.chaves[i] = mediana;
        no.totalChaves++;
    }

    // ============================
    // REMOÇÃO (Top-Down)
    // ============================
    public void remover(int chave) {
        if (!contem(chave)) return;
        removerInterno(raiz, chave);
        // Se a raiz esvaziar e tiver um único filho, desce a raiz (compacta altura)
        if (raiz.totalChaves == 0 && !raiz.folha) raiz = raiz.filhos[0];
    }

    private void removerInterno(No no, int chave) {
        int idx = indiceDaChave(no, chave);

        if (idx < no.totalChaves && no.chaves[idx] == chave) {
            // Chave encontrada no nó
            if (no.folha) {
                removerDeFolha(no, idx);
            } else {
                removerDeInterno(no, idx);
            }
        } else {
            // Chave não está neste nó
            if (no.folha) return; // terminou (não achou)

            boolean noBordaDireita = (idx == no.totalChaves);

            // Antes de descer, garantir que o filho de destino não esteja "fraco" (com 1 chave)
            if (no.filhos[idx].totalChaves == GRAU_MINIMO - 1) {
                reforcarFilho(no, idx);
            }

            // Após reforçar, a estrutura pode ter mudado (merge)
            if (noBordaDireita && idx > no.totalChaves) {
                removerInterno(no.filhos[idx - 1], chave);
            } else {
                removerInterno(no.filhos[idx], chave);
            }
        }
    }

    // Retorna o índice da primeira chave >= 'chave' no nó
    private int indiceDaChave(No no, int chave) {
        int idx = 0;
        while (idx < no.totalChaves && no.chaves[idx] < chave) idx++;
        return idx;
    }

    // Caso A: remover chave diretamente de uma folha
    private void removerDeFolha(No no, int idx) {
        for (int i = idx + 1; i < no.totalChaves; i++) no.chaves[i - 1] = no.chaves[i];
        no.totalChaves--;
    }

    // Caso B: remover chave de nó interno (usa predecessor/sucessor ou merge)
    private void removerDeInterno(No no, int idx) {
        int chave = no.chaves[idx];
        No filhoEsq = no.filhos[idx];
        No filhoDir = no.filhos[idx + 1];

        // Se o filho esquerdo tem pelo menos 2 chaves, substitui pela predecessora
        if (filhoEsq.totalChaves >= GRAU_MINIMO) {
            int pred = obterPredecessor(filhoEsq);
            no.chaves[idx] = pred;
            removerInterno(filhoEsq, pred);
        }
        // Senão, se o direito tem pelo menos 2 chaves, substitui pela sucessora
        else if (filhoDir.totalChaves >= GRAU_MINIMO) {
            int succ = obterSucessor(filhoDir);
            no.chaves[idx] = succ;
            removerInterno(filhoDir, succ);
        }
        // Senão, faz merge do filho esquerdo + chave do pai + filho direito
        else {
            mesclar(no, idx);
            removerInterno(filhoEsq, chave);
        }
    }

    // Maior chave da subárvore (vai sempre à direita até folha)
    private int obterPredecessor(No no) {
        No atual = no;
        while (!atual.folha) atual = atual.filhos[atual.totalChaves]; // filho mais à direita
        return atual.chaves[atual.totalChaves - 1];
    }

    // Menor chave da subárvore (vai sempre à esquerda até folha)
    private int obterSucessor(No no) {
        No atual = no;
        while (!atual.folha) atual = atual.filhos[0]; // filho mais à esquerda
        return atual.chaves[0];
    }

    // Reforça o filho 'idx' antes de descer: empresta do irmão ou mescla
    private void reforcarFilho(No pai, int idx) {
        // Empresta do irmão esquerdo?
        if (idx > 0 && pai.filhos[idx - 1].totalChaves >= GRAU_MINIMO) {
            emprestarDoEsquerdo(pai, idx);
        }
        // Senão, empresta do irmão direito?
        else if (idx < pai.totalChaves && pai.filhos[idx + 1].totalChaves >= GRAU_MINIMO) {
            emprestarDoDireito(pai, idx);
        }
        // Senão, mescla com um dos irmãos
        else {
            if (idx < pai.totalChaves) {
                mesclar(pai, idx);
            } else {
                mesclar(pai, idx - 1);
            }
        }
    }

    // Borrow do irmão à esquerda (emprestarDoAnterior)
    private void emprestarDoEsquerdo(No pai, int idx) {
        No filho = pai.filhos[idx];
        No irmao = pai.filhos[idx - 1];

        // Abre espaço em 'filho' na frente
        for (int i = filho.totalChaves - 1; i >= 0; i--) filho.chaves[i + 1] = filho.chaves[i];
        if (!filho.folha) {
            for (int i = filho.totalChaves; i >= 0; i--) filho.filhos[i + 1] = filho.filhos[i];
        }

        // Chave separadora do pai desce para o filho[0]
        filho.chaves[0] = pai.chaves[idx - 1];
        if (!filho.folha) filho.filhos[0] = irmao.filhos[irmao.totalChaves];

        // Maior chave do irmão sobe para o pai
        pai.chaves[idx - 1] = irmao.chaves[irmao.totalChaves - 1];

        irmao.totalChaves--;
        filho.totalChaves++;
    }

    // Borrow do irmão à direita (emprestarDoProximo)
    private void emprestarDoDireito(No pai, int idx) {
        No filho = pai.filhos[idx];
        No irmao = pai.filhos[idx + 1];

        // Chave separadora do pai vai para o fim de 'filho'
        filho.chaves[filho.totalChaves] = pai.chaves[idx];
        if (!filho.folha) filho.filhos[filho.totalChaves + 1] = irmao.filhos[0];

        // Menor chave do irmão sobe ao pai
        pai.chaves[idx] = irmao.chaves[0];

        // Fecha buraco no irmão
        for (int i = 1; i < irmao.totalChaves; i++) irmao.chaves[i - 1] = irmao.chaves[i];
        if (!irmao.folha) {
            for (int i = 1; i <= irmao.totalChaves; i++) irmao.filhos[i - 1] = irmao.filhos[i];
        }

        irmao.totalChaves--;
        filho.totalChaves++;
    }

    // Merge: filho_esq + chave_do_pai + filho_dir → dentro do filho_esq
    private void mesclar(No pai, int idxChavePai) {
        No esquerdo = pai.filhos[idxChavePai];
        No direito  = pai.filhos[idxChavePai + 1];

        // Chave separadora do pai desce para o fim do esquerdo
        esquerdo.chaves[esquerdo.totalChaves] = pai.chaves[idxChavePai];
        esquerdo.totalChaves++;

        // Copiar chaves do direito para o esquerdo
        int base = esquerdo.totalChaves;
        for (int i = 0; i < direito.totalChaves; i++) {
            esquerdo.chaves[base + i] = direito.chaves[i];
        }

        // Copiar ponteiros de filhos do direito para o esquerdo (se não folha)
        if (!esquerdo.folha) {
            for (int i = 0; i <= direito.totalChaves; i++) {
                esquerdo.filhos[base + i] = direito.filhos[i];
            }
        }

        esquerdo.totalChaves += direito.totalChaves;

        // Compactar o pai (remover chave e ponteiro direito)
        for (int i = idxChavePai + 1; i < pai.totalChaves; i++) pai.chaves[i - 1] = pai.chaves[i];
        for (int i = idxChavePai + 2; i <= pai.totalChaves; i++) pai.filhos[i - 1] = pai.filhos[i];
        pai.totalChaves--;
    }

    // ============================
    // IMPRESSÃO (por níveis)
    // ============================
    public void imprimir() {
        imprimirRec(raiz, 0);
        System.out.println();
    }

    private void imprimirRec(No no, int profundidade) {
        // Cada linha representa um nível; mostramos (k1,k2,k3)
        for (int d = 0; d < profundidade; d++) System.out.print("  ");
        System.out.print("(");
        for (int i = 0; i < no.totalChaves; i++) {
            System.out.print(no.chaves[i]);
            if (i + 1 < no.totalChaves) System.out.print(",");
        }
        System.out.println(")");
        if (!no.folha) {
            for (int i = 0; i <= no.totalChaves; i++) {
                imprimirRec(no.filhos[i], profundidade + 1);
            }
        }
    }

    // ============================
    // DEMONSTRAÇÃO
    // ============================
    public static void main(String[] args) {
        Arvore234 arvore = new Arvore234();

        // 1) Inserções base (mostram splits naturalmente)
        int[] insercoesBase = {10, 20, 5, 6, 12, 30, 7, 17};
        for (int i = 0; i < 8; i++) arvore.inserir(insercoesBase[i]);

        System.out.println("Após inserções base:");
        arvore.imprimir();

        // 2) Buscas (hit/miss)
        int[] consultas = {6, 15, 17};
        for (int i = 0; i < 3; i++) {
            boolean achou = arvore.contem(consultas[i]);
            System.out.println("Busca " + consultas[i] + ": " + (achou ? "encontrado" : "não encontrado"));
        }

        // 3) Remoções base (algumas chaves podem não existir; o método ignora)
        int[] remocoesBase = {6, 13, 7, 4, 2, 16};
        for (int i = 0; i < 6; i++) {
            arvore.remover(remocoesBase[i]);
            System.out.println("Após remover " + remocoesBase[i] + ":");
            arvore.imprimir();
        }

        // 4) Sequência extra para apresentação AO VIVO:
        int[] extras = {40, 50, 60, 70, 80, 90, 100};
        for (int i = 0; i < 7; i++) arvore.inserir(extras[i]);
        System.out.println("Após inserir extras:");
        arvore.imprimir();

        // Forçar borrow da esquerda
        arvore.remover(50);
        System.out.println("Após remover 50 (tende a emprestar do irmão esquerdo):");
        arvore.imprimir();

        // Forçar borrow da direita
        arvore.remover(60);
        System.out.println("Após remover 60 (tende a emprestar do irmão direito):");
        arvore.imprimir();

        // Forçar merge
        arvore.remover(40);
        System.out.println("Após remover 40 (tende a mesclar):");
        arvore.imprimir();

        arvore.remover(30);
        System.out.println("Após remover 30 (reforça mesclagens):");
        arvore.imprimir();

        // Remoção em nó interno (usa predecessor/sucessor/merge)
        arvore.remover(20);
        System.out.println("Após remover 20 (nó interno):");
        arvore.imprimir();
    }
}
