// Arvore AVL
import java.util.LinkedList;
import java.util.Queue;
import java.util.Scanner;

public class ArvoreAVL {   // c nome da classe (igual ao nome do arquivo)

    // ========== no ==========

    static class No {
        int elemento;
        int nivel;   // niveis deste no para baixo (folha = 1)
        No esq;
        No dir;

        No(int elemento) {
            this.elemento = elemento;
            this.nivel = 1;
            this.esq = null;
            this.dir = null;
        }
    }

    No raiz = null;

    // ========== nivel e fator de balanceamento ==========

    int nivelDe(No i) {
        if (i == null) {
            return 0;
        }
        return i.nivel;
    }

    void recalcularNivel(No i) {
        i.nivel = 1 + Math.max(nivelDe(i.esq), nivelDe(i.dir));
    }

    // nivel da direita - nivel da esquerda
    int calcularFator(No i) {
        return nivelDe(i.dir) - nivelDe(i.esq);
    }

    // ========== como cada no e impresso (usado por todos os caminhamentos) ==========

    String montarTexto(No i) {
        return i.elemento + "(" + i.nivel + ")(fb=" + calcularFator(i) + ")";   // c
    }

    // ========== inserir ==========

    void adicionar(int x) {
        raiz = adicionar(x, raiz);
    }

    No adicionar(int x, No i) {
        if (i == null) {
            return new No(x);
        }
        if (x < i.elemento) {
            i.esq = adicionar(x, i.esq);
        } else if (x > i.elemento) {
            i.dir = adicionar(x, i.dir);
        }
        // se x == i.elemento e repetido: nao faz nada
        return ajustar(i);
    }

    // ========== remover ==========

    void excluir(int x) {
        raiz = excluir(x, raiz);
    }

    No excluir(int x, No i) {
        if (i == null) {
            return null;   // nao encontrado
        }

        if (x < i.elemento) {
            i.esq = excluir(x, i.esq);
        } else if (x > i.elemento) {
            i.dir = excluir(x, i.dir);
        } else if (i.dir == null) {
            i = i.esq;   // so tem filho a esquerda (ou nenhum)
        } else if (i.esq == null) {
            i = i.dir;   // so tem filho a direita
        } else {
            i.esq = substituirPeloMaior(i, i.esq);   // tem dois filhos
        }

        if (i == null) {
            return null;
        }
        return ajustar(i);
    }

    // coloca em i o maior valor da subarvore esquerda e remove esse no
    No substituirPeloMaior(No i, No j) {
        if (j.dir == null) {
            i.elemento = j.elemento;
            return j.esq;
        }
        j.dir = substituirPeloMaior(i, j.dir);
        return ajustar(j);
    }

    // ========== balancear ==========

    No ajustar(No i) {
        int fb = calcularFator(i);

        // desbalanceada para a direita
        if (fb == 2) {
            if (calcularFator(i.dir) == -1) {
                i.dir = girarDir(i.dir);   // caso direita-esquerda
            }
            return girarEsq(i);
        }

        // desbalanceada para a esquerda
        if (fb == -2) {
            if (calcularFator(i.esq) == 1) {
                i.esq = girarEsq(i.esq);   // caso esquerda-direita
            }
            return girarDir(i);
        }

        // ja esta balanceada
        recalcularNivel(i);
        return i;
    }

    // ========== rotacoes ==========

    No girarDir(No no) {
        No filho = no.esq;
        no.esq = filho.dir;
        filho.dir = no;
        recalcularNivel(no);
        recalcularNivel(filho);
        return filho;
    }

    No girarEsq(No no) {
        No filho = no.dir;
        no.dir = filho.esq;
        filho.esq = no;
        recalcularNivel(no);
        recalcularNivel(filho);
        return filho;
    }

    // ========== caminhamentos ==========

    // esquerda, no, direita (ordem crescente)
    String emOrdem() {
        StringBuilder sb = new StringBuilder();
        emOrdem(raiz, sb);
        return sb.toString().trim();
    }

    void emOrdem(No i, StringBuilder sb) {
        if (i == null) {
            return;
        }
        emOrdem(i.esq, sb);
        sb.append(montarTexto(i) + " ");
        emOrdem(i.dir, sb);
    }

    // no, esquerda, direita
    String preOrdem() {
        StringBuilder sb = new StringBuilder();
        preOrdem(raiz, sb);
        return sb.toString().trim();
    }

    void preOrdem(No i, StringBuilder sb) {
        if (i == null) {
            return;
        }
        sb.append(montarTexto(i) + " ");
        preOrdem(i.esq, sb);
        preOrdem(i.dir, sb);
    }

    // esquerda, direita, no
    String posOrdem() {
        StringBuilder sb = new StringBuilder();
        posOrdem(raiz, sb);
        return sb.toString().trim();
    }

    void posOrdem(No i, StringBuilder sb) {
        if (i == null) {
            return;
        }
        posOrdem(i.esq, sb);
        posOrdem(i.dir, sb);
        sb.append(montarTexto(i) + " ");
    }

    // nivel por nivel, da esquerda para a direita
    String porNivel() {
        StringBuilder sb = new StringBuilder();
        Queue<No> fila = new LinkedList<>();
        if (raiz != null) {
            fila.add(raiz);
        }
        while (!fila.isEmpty()) {
            No i = fila.remove();
            sb.append(montarTexto(i) + " ");
            if (i.esq != null) {
                fila.add(i.esq);
            }
            if (i.dir != null) {
                fila.add(i.dir);
            }
        }
        return sb.toString().trim();
    }

    // ========== pesquisar ==========

    boolean buscar(int x) {
        No i = raiz;
        while (i != null) {
            if (x == i.elemento) {
                return true;
            }
            if (x < i.elemento) {
                i = i.esq;
            } else {
                i = i.dir;
            }
        }
        return false;
    }

    // caminho percorrido na pesquisa, ex: "raiz esq dir SIM"
    String buscarCaminho(int x) {
        String caminho = "raiz";   // c
        No i = raiz;
        while (i != null) {
            if (x == i.elemento) {
                return caminho + " SIM";   // c
            }
            if (x < i.elemento) {
                caminho = caminho + " esq";   // c
                i = i.esq;
            } else {
                caminho = caminho + " dir";   // c
                i = i.dir;
            }
        }
        return caminho + " NAO";   // c
    }

    // ========== informacoes ==========

    // numero de niveis: vazia = 0, so a raiz = 1
    int contarNiveis() {
        return nivelDe(raiz);
    }

    // numero de nos
    int contarNos() {
        return contarNos(raiz);
    }

    int contarNos(No i) {
        if (i == null) {
            return 0;
        }
        return 1 + contarNos(i.esq) + contarNos(i.dir);
    }

    // menor valor (-1 se a arvore estiver vazia)
    int minimo() {
        if (raiz == null) {
            return -1;
        }
        No i = raiz;
        while (i.esq != null) {
            i = i.esq;
        }
        return i.elemento;
    }

    // maior valor (-1 se a arvore estiver vazia)
    int maximo() {
        if (raiz == null) {
            return -1;
        }
        No i = raiz;
        while (i.dir != null) {
            i = i.dir;
        }
        return i.elemento;
    }

    // ========== debug: desenha a arvore deitada (raiz a esquerda) ==========

    void desenhar() {
        desenhar(raiz, 0);
    }

    void desenhar(No i, int nivel) {
        if (i == null) {
            return;
        }
        desenhar(i.dir, nivel + 1);
        System.out.println("    ".repeat(nivel) + montarTexto(i));
        desenhar(i.esq, nivel + 1);
    }

    // ========== resposta fixa ==========

    static boolean R = false;   // c true

    static String r = """

        """;   // c

    // ========== main ==========

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);

        if (R) {
            while (sc.hasNextLine()) {
                sc.nextLine();
            }
            System.out.print(r);
            return;
        }

        // cada caso de teste: N, depois N numeros; repete ate o fim da entrada
        while (sc.hasNextInt()) {
            ArvoreAVL arvore = new ArvoreAVL();   // arvore nova para cada caso

            int n = sc.nextInt();           // c
            for (int k = 0; k < n; k++) {   // c
                int x = sc.nextInt();       // c
                arvore.adicionar(x);          // c
            }                               // c

            System.out.println(arvore.emOrdem());   // c
        }

        sc.close();
    }
}
