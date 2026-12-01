import java.io.File;
import java.util.Scanner;

/* Data de registro do veiculo. */
class Data {
  private int ano, mes, dia;

  /* Construtor: recebe ano, mes e dia. */
  public Data(int ano, int mes, int dia) {
    this.ano = ano;
    this.mes = mes;
    this.dia = dia;
  }

  /* getters */
  public int getAno() { return ano; }
  public int getMes() { return mes; }
  public int getDia() { return dia; }

  /* Converte "AAAA-MM-DD" para Data. */
  public static Data convertData(String s) {
    String[] p = s.split("-");
    return new Data(Integer.parseInt(p[0]), Integer.parseInt(p[1]), Integer.parseInt(p[2]));
  }

  /* Retorna a data no formato DD/MM/AAAA. */
  public String format() {
    return String.format("%02d/%02d/%04d", dia, mes, ano);
  }
}

/* Veiculo do dataset. */
class Veiculo {
  private int id, ano, cilindros;
  private double cilindrada, consumoCidade, consumoEstrada, co2;
  private String marca, modelo, categoria, transmissao, tracao;
  private String[] combustivel;
  private boolean turbo;
  private Data dataRegistro;

  /* Construtor: recebe todos os atributos do veiculo. */
  public Veiculo(int id, String marca, String modelo, int ano, String categoria,
                 String[] combustivel, int cilindros, double cilindrada,
                 String transmissao, String tracao,
                 double consumoCidade, double consumoEstrada, double co2,
                 boolean turbo, Data dataRegistro) {
    this.id = id;
    this.marca = marca;
    this.modelo = modelo;
    this.ano = ano;
    this.categoria = categoria;
    this.combustivel = combustivel;
    this.cilindros = cilindros;
    this.cilindrada = cilindrada;
    this.transmissao = transmissao;
    this.tracao = tracao;
    this.consumoCidade = consumoCidade;
    this.consumoEstrada = consumoEstrada;
    this.co2 = co2;
    this.turbo = turbo;
    this.dataRegistro = dataRegistro;
  }

  /* getters */
  public int getId() { return id; }
  public String getMarca() { return marca; }
  public String getModelo() { return modelo; }
  public int getAno() { return ano; }
  public String getCategoria() { return categoria; }
  public String[] getCombustivel() { return combustivel; }
  public int getCilindros() { return cilindros; }
  public double getCilindrada() { return cilindrada; }
  public String getTransmissao() { return transmissao; }
  public String getTracao() { return tracao; }
  public double getConsumoCidade() { return consumoCidade; }
  public double getConsumoEstrada() { return consumoEstrada; }
  public double getCo2() { return co2; }
  public boolean isTurbo() { return turbo; }
  public Data getDataRegistro() { return dataRegistro; }

  /* Cria um Veiculo a partir de uma linha do CSV. */
  public static Veiculo createVeiculo(String s) {
    String[] c = s.split(",");
    return new Veiculo(
      Integer.parseInt(c[0]), c[1], c[2],
      Integer.parseInt(c[3]), c[4], c[5].split(";"),
      Integer.parseInt(c[6]), Double.parseDouble(c[7]),
      c[8], c[9],
      Double.parseDouble(c[10]), Double.parseDouble(c[11]), Double.parseDouble(c[12]),
      Boolean.parseBoolean(c[13]), Data.convertData(c[14]));
  }

  /* Retorna o veiculo no formato do enunciado. */
  public String formatVeiculo() {
    String comb = "";
    for (int i = 0; i < combustivel.length; i++) {
      if (i > 0) comb += ",";
      comb += combustivel[i];
    }
    String turboStr = turbo ? "true" : "false";
    return String.format(
      "[%d ## %s ## %s ## %d ## %s ## [%s] ## %d ## %.1f ## %s ## %s ## %.2f ## %.2f ## %.1f ## %s ## %s]",
      id, marca, modelo, ano, categoria, comb,
      cilindros, cilindrada, transmissao, tracao,
      consumoCidade, consumoEstrada, co2, turboStr, dataRegistro.format());
  }
}

/* Leitura do CSV e pesquisa por id. */
class reader {
  /* Le o arquivo CSV e devolve o vetor de veiculos ja preenchido. */
  public static Veiculo[] readCSV(String caminho) throws Exception {
    Veiculo[] v = new Veiculo[1000];
    int n = 0;
    Scanner sc = new Scanner(new File(caminho));
    sc.nextLine();
    while (sc.hasNextLine()) {
      String linha = sc.nextLine();
      if (linha.length() > 0) {
        if (n == v.length) {
          Veiculo[] maior = new Veiculo[v.length * 2];
          for (int i = 0; i < n; i++) maior[i] = v[i];
          v = maior;
        }
        v[n++] = Veiculo.createVeiculo(linha);
      }
    }
    sc.close();
    Veiculo[] resp = new Veiculo[n];
    for (int i = 0; i < n; i++) resp[i] = v[i];
    return resp;
  }

  /* Pesquisa sequencial por id. Retorna null se nao encontrar. */
  public static Veiculo buscar(Veiculo[] v, int id) {
    for (int i = 0; i < v.length; i++) {
      if (v[i].getId() == id) return v[i];
    }
    return null;
  }
}

/* No da arvore, que guarda um veiculo. */
class No {
  public Veiculo elemento;
  public No esq, dir;

  /* Cria um no sem filhos com o veiculo recebido. */
  public No(Veiculo elemento) {
    this.elemento = elemento;
    this.esq = null;
    this.dir = null;
  }
}

/* Arvore binaria de pesquisa com chave modelo. */
class Arvore {
  private No raiz;

  /* Cria uma arvore vazia. */
  public Arvore() {
    raiz = null;
  }

  /* Insere o veiculo a partir da raiz. */
  public void inserir(Veiculo v) {
    raiz = inserir(v, raiz);
  }

  /* Insere o veiculo pela chave modelo. Chaves repetidas nao sao inseridas. */
  private No inserir(Veiculo v, No i) {
    if (i == null) {
      i = new No(v);
    } else if (v.getModelo().compareTo(i.elemento.getModelo()) < 0) {
      i.esq = inserir(v, i.esq);
    } else if (v.getModelo().compareTo(i.elemento.getModelo()) > 0) {
      i.dir = inserir(v, i.dir);
    }
    return i;
  }

  /* Pesquisa o modelo a partir da raiz, imprimindo o caminho. */
  public boolean pesquisar(String modelo) {
    System.out.print("raiz ");
    return pesquisar(modelo, raiz);
  }

  /* Pesquisa recursiva que imprime esq ou dir a cada passo. Retorna true se encontrar. */
  private boolean pesquisar(String modelo, No i) {
    if (i == null) return false;
    if (modelo.compareTo(i.elemento.getModelo()) == 0) return true;
    if (modelo.compareTo(i.elemento.getModelo()) < 0) {
      System.out.print("esq ");
      return pesquisar(modelo, i.esq);
    }
    System.out.print("dir ");
    return pesquisar(modelo, i.dir);
  }

  /* Imprime os veiculos em ordem a partir da raiz. */
  public void caminharCentral() {
    caminharCentral(raiz);
  }

  /* Caminhamento central recursivo. */
  private void caminharCentral(No i) {
    if (i != null) {
      caminharCentral(i.esq);
      System.out.println(i.elemento.formatVeiculo());
      caminharCentral(i.dir);
    }
  }
}

/* Classe principal da questao Arvore Binaria. */
public class ArvoreBinaria {
  /* Insere os veiculos dos ids lidos, pesquisa os modelos ate FIM e
   * imprime a arvore em ordem. */
  public static void main(String[] args) throws Exception {
    Veiculo[] veiculos = reader.readCSV("/tmp/veiculos.csv");
    Scanner sc = new Scanner(System.in);
    Arvore arvore = new Arvore();

    int id = Integer.parseInt(sc.nextLine());
    while (id != -1) {
      Veiculo v = reader.buscar(veiculos, id);
      if (v != null) arvore.inserir(v);
      id = Integer.parseInt(sc.nextLine());
    }

    String modelo = sc.nextLine();
    while (!modelo.equals("FIM")) {
      if (arvore.pesquisar(modelo)) System.out.println("SIM");
      else System.out.println("NAO");
      modelo = sc.nextLine();
    }
    arvore.caminharCentral();
    sc.close();
  }
}
