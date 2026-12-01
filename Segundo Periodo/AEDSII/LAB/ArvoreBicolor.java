import java.util.Scanner;

class No {
  int elemento;
  boolean cor;
  No esq, dir;

  No(int elemento, boolean cor) {
    this.elemento = elemento;
    this.cor = cor;
  }
}

public class ArvoreBicolor {
  private No raiz;

  private No rotacaoDir(No no) {
    No noEsq = no.esq;
    no.esq = noEsq.dir;
    noEsq.dir = no;
    return noEsq;
  }

  private No rotacaoEsq(No no) {
    No noDir = no.dir;
    no.dir = noDir.esq;
    noDir.esq = no;
    return noDir;
  }

  private No rotacaoDirEsq(No no) {
    no.dir = rotacaoDir(no.dir);
    return rotacaoEsq(no);
  }

  private No rotacaoEsqDir(No no) {
    no.esq = rotacaoEsq(no.esq);
    return rotacaoDir(no);
  }

  private void balancear(No bisavo, No avo, No pai, No i) {
    if (pai.cor) {
      if (pai.elemento > avo.elemento) {
        if (i.elemento > pai.elemento) avo = rotacaoEsq(avo);
        else avo = rotacaoDirEsq(avo);
      } else {
        if (i.elemento < pai.elemento) avo = rotacaoDir(avo);
        else avo = rotacaoEsqDir(avo);
      }
      if (bisavo == null) raiz = avo;
      else if (avo.elemento < bisavo.elemento) bisavo.esq = avo;
      else bisavo.dir = avo;
      avo.cor = false;
      avo.esq.cor = true;
      avo.dir.cor = true;
    }
  }

  private void inserir(int x, No bisavo, No avo, No pai, No i) {
    if (i == null) {
      if (x < pai.elemento) i = pai.esq = new No(x, true);
      else i = pai.dir = new No(x, true);
      if (pai.cor) balancear(bisavo, avo, pai, i);
    } else {
      if (i.esq != null && i.dir != null && i.esq.cor && i.dir.cor) {
        i.cor = true;
        i.esq.cor = false;
        i.dir.cor = false;
        if (i == raiz) i.cor = false;
        else if (pai.cor) balancear(bisavo, avo, pai, i);
      }
      if (x < i.elemento) inserir(x, avo, pai, i, i.esq);
      else if (x > i.elemento) inserir(x, avo, pai, i, i.dir);
    }
  }

  private boolean existe(int x) {
    No i = raiz;
    while (i != null) {
      if (x == i.elemento) return true;
      i = x < i.elemento ? i.esq : i.dir;
    }
    return false;
  }

  public void inserir(int x) {
    if (existe(x)) return;
    if (raiz == null) {
      raiz = new No(x, false);
    } else {
      inserir(x, null, null, null, raiz);
    }
    raiz.cor = false;
  }

  private void caminharCentral(No i, StringBuilder sb) {
    if (i != null) {
      caminharCentral(i.esq, sb);
      if (sb.length() > 0) sb.append(' ');
      sb.append(i.elemento).append("(cor=").append(i.cor ? 1 : 0).append(')');
      caminharCentral(i.dir, sb);
    }
  }

  public String caminharCentral() {
    StringBuilder sb = new StringBuilder();
    caminharCentral(raiz, sb);
    return sb.toString();
  }

  public static void main(String[] args) {
    Scanner sc = new Scanner(System.in);
    while (sc.hasNextInt()) {
      int n = sc.nextInt();
      ArvoreBicolor arvore = new ArvoreBicolor();
      for (int k = 0; k < n && sc.hasNextInt(); k++) arvore.inserir(sc.nextInt());
      System.out.println(arvore.caminharCentral());
    }
    sc.close();
  }
}
