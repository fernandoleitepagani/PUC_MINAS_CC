import java.util.LinkedList;
import java.util.Queue;
import java.util.Scanner;

//c class name must match the file name
public class AVLPrimeiraRotacao {

    static class No {
        int chave;
        int nvl;
        No esq;
        No dir;

        No(int chave) {
            this.chave = chave;
            this.nvl = 1;
            this.esq = null;
            this.dir = null;
        }
    }

    static class ArvoreBinaria {
        No topo = null;
        int atual;
        String resp = "NENHUM";

        int nivelDe(No p) {
            if (p == null) {
                return 0;
            }
            return p.nvl;
        }

        void recalcularNivel(No p) {
            p.nvl = 1 + Math.max(nivelDe(p.esq), nivelDe(p.dir));
        }

        int calcularFb(No p) {
            return nivelDe(p.dir) - nivelDe(p.esq);
        }

        String montarTexto(No p) {
            //c >>> HOW EACH NODE IS PRINTED: keep ONE on
            //c element(level)(fb=factor)
            return p.chave + "(" + p.nvl + ")(fb=" + calcularFb(p) + ")";
            //c element(level)
            //return p.chave + "(" + p.nvl + ")";
            //c element(fb=factor)
            //return p.chave + "(fb=" + calcularFb(p) + ")";
            //c only the element
            //return p.chave + "";
        }

        void adicionar(int num) {
            topo = adicionar(num, topo);
        }

        No adicionar(int num, No p) {
            if (p == null) {
                return new No(num);
            }
            if (num < p.chave) {
                p.esq = adicionar(num, p.esq);
            } else if (num > p.chave) {
                p.dir = adicionar(num, p.dir);
            }
            return ajustar(p);
        }

        void excluir(int num) {
            topo = excluir(num, topo);
        }

        No excluir(int num, No p) {
            if (p == null) {
                return null;
            }

            if (num < p.chave) {
                p.esq = excluir(num, p.esq);
            } else if (num > p.chave) {
                p.dir = excluir(num, p.dir);
            } else if (p.dir == null) {
                p = p.esq;
            } else if (p.esq == null) {
                p = p.dir;
            } else {
                p.esq = substituirPeloMaior(p, p.esq);
            }

            if (p == null) {
                return null;
            }
            return ajustar(p);
        }

        No substituirPeloMaior(No p, No q) {
            if (q.dir == null) {
                p.chave = q.chave;
                return q.esq;
            }
            q.dir = substituirPeloMaior(p, q.dir);
            return ajustar(q);
        }

        No ajustar(No p) {
            int fator = calcularFb(p);

            //c names of the rotations and sign of the factor: edit
            if (resp.equals("NENHUM") && fator == 2) {
                resp = atual + " " + p.chave + " 2 " + (calcularFb(p.dir) == -1 ? "DIREITA-ESQUERDA" : "ESQUERDA");
            }
            if (resp.equals("NENHUM") && fator == -2) {
                resp = atual + " " + p.chave + " -2 " + (calcularFb(p.esq) == 1 ? "ESQUERDA-DIREITA" : "DIREITA");
            }

            if (fator == 2) {
                if (calcularFb(p.dir) == -1) {
                    p.dir = girarDir(p.dir);
                }
                return girarEsq(p);
            }

            if (fator == -2) {
                if (calcularFb(p.esq) == 1) {
                    p.esq = girarEsq(p.esq);
                }
                return girarDir(p);
            }

            recalcularNivel(p);
            return p;
        }

        No girarDir(No base) {
            No novo = base.esq;
            base.esq = novo.dir;
            novo.dir = base;
            recalcularNivel(base);
            recalcularNivel(novo);
            return novo;
        }

        No girarEsq(No base) {
            No novo = base.dir;
            base.dir = novo.esq;
            novo.esq = base;
            recalcularNivel(base);
            recalcularNivel(novo);
            return novo;
        }

        String emOrdem() {
            StringBuilder saida = new StringBuilder();
            emOrdem(topo, saida);
            return saida.toString().trim();
        }

        void emOrdem(No p, StringBuilder saida) {
            if (p == null) {
                return;
            }
            emOrdem(p.esq, saida);
            saida.append(montarTexto(p) + " ");
            emOrdem(p.dir, saida);
        }

        String preOrdem() {
            StringBuilder saida = new StringBuilder();
            preOrdem(topo, saida);
            return saida.toString().trim();
        }

        void preOrdem(No p, StringBuilder saida) {
            if (p == null) {
                return;
            }
            saida.append(montarTexto(p) + " ");
            preOrdem(p.esq, saida);
            preOrdem(p.dir, saida);
        }

        String posOrdem() {
            StringBuilder saida = new StringBuilder();
            posOrdem(topo, saida);
            return saida.toString().trim();
        }

        void posOrdem(No p, StringBuilder saida) {
            if (p == null) {
                return;
            }
            posOrdem(p.esq, saida);
            posOrdem(p.dir, saida);
            saida.append(montarTexto(p) + " ");
        }

        String porNivel() {
            StringBuilder saida = new StringBuilder();
            Queue<No> espera = new LinkedList<>();
            if (topo != null) {
                espera.add(topo);
            }
            while (!espera.isEmpty()) {
                No p = espera.remove();
                saida.append(montarTexto(p) + " ");
                if (p.esq != null) {
                    espera.add(p.esq);
                }
                if (p.dir != null) {
                    espera.add(p.dir);
                }
            }
            return saida.toString().trim();
        }

        boolean buscar(int num) {
            No p = topo;
            while (p != null) {
                if (num == p.chave) {
                    return true;
                }
                if (num < p.chave) {
                    p = p.esq;
                } else {
                    p = p.dir;
                }
            }
            return false;
        }

        String buscarCaminho(int num) {
            //c text of the search path: edit "raiz", "esq", "dir", "SIM", "NAO" below
            String trajeto = "raiz";
            No p = topo;
            while (p != null) {
                if (num == p.chave) {
                    return trajeto + " SIM";
                }
                if (num < p.chave) {
                    trajeto = trajeto + " esq";
                    p = p.esq;
                } else {
                    trajeto = trajeto + " dir";
                    p = p.dir;
                }
            }
            return trajeto + " NAO";
        }

        int contarNiveis() {
            return nivelDe(topo);
        }

        int contarNos() {
            return contarNos(topo);
        }

        int contarNos(No p) {
            if (p == null) {
                return 0;
            }
            return 1 + contarNos(p.esq) + contarNos(p.dir);
        }

        int minimo() {
            if (topo == null) {
                return -1;
            }
            No p = topo;
            while (p.esq != null) {
                p = p.esq;
            }
            return p.chave;
        }

        int maximo() {
            if (topo == null) {
                return -1;
            }
            No p = topo;
            while (p.dir != null) {
                p = p.dir;
            }
            return p.chave;
        }

        void desenhar() {
            desenhar(topo, 0);
        }

        void desenhar(No p, int nvl) {
            if (p == null) {
                return;
            }
            desenhar(p.dir, nvl + 1);
            System.out.println("    ".repeat(nvl) + montarTexto(p));
            desenhar(p.esq, nvl + 1);
        }

    }

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);

        while (sc.hasNextInt()) {
            ArvoreBinaria av = new ArvoreBinaria();

            //c >>> READING THE CASE: keep ONE on
            //c N, then N numbers
            for (int t = sc.nextInt(); t > 0; t--) { av.atual = sc.nextInt(); av.adicionar(av.atual); }
            //c numbers until -1
            //for (int x = sc.nextInt(); x != -1; x = sc.nextInt()) av.adicionar(x);

            //c >>> REMOVAL: turn on if asked (M, then M numbers to remove)
            //for (int t = sc.nextInt(); t > 0; t--) av.excluir(sc.nextInt());

            //c >>> WHAT TO PRINT: turn on every line the exercise asks for, turn off the rest
            //c in-order
            //System.out.println(av.emOrdem());
            //c first rotation, or NENHUM
            System.out.println(av.resp);
            //c pre-order
            //System.out.println(av.preOrdem());
            //c post-order
            //System.out.println(av.posOrdem());
            //c level by level
            //System.out.println(av.porNivel());
            //c read one number X, print the search path
            //System.out.println(av.buscarCaminho(sc.nextInt()));
            //c read one number X, print SIM or NAO
            //System.out.println(av.buscar(sc.nextInt()) ? "SIM" : "NAO");
            //c read M, then M numbers, print each search path
            //for (int t = sc.nextInt(); t > 0; t--) System.out.println(av.buscarCaminho(sc.nextInt()));
            //c number of levels
            //System.out.println(av.contarNiveis());
            //c number of nodes
            //System.out.println(av.contarNos());
            //c smallest
            //System.out.println(av.minimo());
            //c largest
            //System.out.println(av.maximo());
            //c debug only: draw the tree
            //av.desenhar();
        }

        sc.close();
    }
}
