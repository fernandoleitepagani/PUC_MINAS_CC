import java.util.LinkedList;
import java.util.Queue;
import java.util.Scanner;

//c class name must match the file name
public class TemplateBicolor {

    static class No {
        int chave;
        boolean cor;
        No esq;
        No dir;

        No(int chave) {
            this.chave = chave;
            this.cor = true;
            this.esq = null;
            this.dir = null;
        }
    }

    static class ArvoreBicolor {
        No topo = null;

        boolean vermelho(No p) {
            return p != null && p.cor;
        }

        String montarTexto(No p) {
            //c >>> HOW EACH NODE IS PRINTED: keep ONE on
            //c element(color), V = red, P = black
            return p.chave + "(" + (p.cor ? "V" : "P") + ")";
            //c element(1 = red, 0 = black)
            //return p.chave + "(" + (p.cor ? 1 : 0) + ")";
            //c only the element
            //return p.chave + "";
        }

        void adicionar(int num) {
            if (buscar(num)) {
                return;
            }
            if (topo == null) {
                topo = new No(num);
            } else {
                adicionar(num, null, null, null, topo);
            }
            topo.cor = false;
        }

        void adicionar(int num, No bisavo, No avo, No pai, No p) {
            if (p == null) {
                p = new No(num);
                if (num < pai.chave) {
                    pai.esq = p;
                } else {
                    pai.dir = p;
                }
                if (pai.cor) {
                    ajustar(bisavo, avo, pai, p);
                }
                return;
            }
            if (vermelho(p.esq) && vermelho(p.dir)) {
                p.cor = true;
                p.esq.cor = false;
                p.dir.cor = false;
                if (p == topo) {
                    p.cor = false;
                } else if (pai.cor) {
                    ajustar(bisavo, avo, pai, p);
                }
            }
            adicionar(num, avo, pai, p, num < p.chave ? p.esq : p.dir);
        }

        void ajustar(No bisavo, No avo, No pai, No p) {
            No novo;
            if (pai.chave > avo.chave) {
                if (p.chave < pai.chave) {
                    avo.dir = girarDir(pai);
                }
                novo = girarEsq(avo);
            } else {
                if (p.chave > pai.chave) {
                    avo.esq = girarEsq(pai);
                }
                novo = girarDir(avo);
            }
            avo.cor = true;
            novo.cor = false;
            if (bisavo == null) {
                topo = novo;
            } else if (novo.chave < bisavo.chave) {
                bisavo.esq = novo;
            } else {
                bisavo.dir = novo;
            }
        }

        boolean pronto;

        void excluir(int num) {
            pronto = false;
            topo = excluir(num, topo);
            if (topo != null) {
                topo.cor = false;
            }
        }

        No excluir(int num, No p) {
            if (p == null) {
                pronto = true;
                return null;
            }
            boolean naEsq = num < p.chave;
            if (num == p.chave) {
                if (p.esq == null || p.dir == null) {
                    No resto = p.esq == null ? p.dir : p.esq;
                    pronto = p.cor || vermelho(resto);
                    if (resto != null && pronto) {
                        resto.cor = false;
                    }
                    return resto;
                }
                No q = p.esq;
                while (q.dir != null) {
                    q = q.dir;
                }
                p.chave = q.chave;
                num = q.chave;
                naEsq = true;
            }
            if (naEsq) {
                p.esq = excluir(num, p.esq);
            } else {
                p.dir = excluir(num, p.dir);
            }
            return pronto ? p : repor(p, naEsq);
        }

        No repor(No p, boolean naEsq) {
            No irmao = naEsq ? p.dir : p.esq;
            if (vermelho(irmao)) {
                No novo = naEsq ? girarEsq(p) : girarDir(p);
                novo.cor = false;
                p.cor = true;
                if (naEsq) {
                    novo.esq = repor(p, true);
                } else {
                    novo.dir = repor(p, false);
                }
                return novo;
            }
            if (!vermelho(irmao.esq) && !vermelho(irmao.dir)) {
                pronto = p.cor;
                p.cor = false;
                irmao.cor = true;
                return p;
            }
            if (naEsq && !vermelho(irmao.dir)) {
                p.dir = girarDir(irmao);
            } else if (!naEsq && !vermelho(irmao.esq)) {
                p.esq = girarEsq(irmao);
            }
            boolean cor = p.cor;
            No novo = naEsq ? girarEsq(p) : girarDir(p);
            novo.cor = cor;
            novo.esq.cor = false;
            novo.dir.cor = false;
            pronto = true;
            return novo;
        }

        No girarDir(No base) {
            No novo = base.esq;
            base.esq = novo.dir;
            novo.dir = base;
            return novo;
        }

        No girarEsq(No base) {
            No novo = base.dir;
            base.dir = novo.esq;
            novo.esq = base;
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
            return contarNiveis(topo);
        }

        int contarNiveis(No p) {
            if (p == null) {
                return 0;
            }
            return 1 + Math.max(contarNiveis(p.esq), contarNiveis(p.dir));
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
            ArvoreBicolor av = new ArvoreBicolor();

            //c >>> READING THE CASE: keep ONE on
            //c N, then N numbers
            for (int t = sc.nextInt(); t > 0; t--) av.adicionar(sc.nextInt());
            //c numbers until -1
            //for (int x = sc.nextInt(); x != -1; x = sc.nextInt()) av.adicionar(x);

            //c >>> REMOVAL: turn on if asked (M, then M numbers to remove)
            //for (int t = sc.nextInt(); t > 0; t--) av.excluir(sc.nextInt());

            //c >>> WHAT TO PRINT: turn on every line the exercise asks for, turn off the rest
            //c in-order
            System.out.println(av.emOrdem());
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
