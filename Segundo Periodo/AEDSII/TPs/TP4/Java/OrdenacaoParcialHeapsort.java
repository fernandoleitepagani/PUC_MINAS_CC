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

/* Classe que implementa o heapsort parcial. */
class Heapsort {
  /* Retorna true se a for maior que b (co2 e, no empate, transmissao). */
  public static boolean maior(Veiculo a, Veiculo b) {
    if (a.getCo2() > b.getCo2()) return true;
    if (a.getCo2() < b.getCo2()) return false;
    return a.getTransmissao().compareTo(b.getTransmissao()) > 0;
  }

  /* Troca dois veiculos de posicao no vetor. */
  private static void trocar(Veiculo[] v, int i, int j) {
    Veiculo temp = v[i];
    v[i] = v[j];
    v[j] = temp;
  }

  /* Sobe um elemento ate restaurar a propriedade do heap maximo. */
  private static void subir(Veiculo[] v, int i) {
    while (i > 0 && maior(v[i], v[(i - 1) / 2])) {
      trocar(v, i, (i - 1) / 2);
      i = (i - 1) / 2;
    }
  }

  /* Restaura a propriedade de heap no no i, considerando n elementos. */
  private static void descer(Veiculo[] v, int n, int i) {
    int maior = i;
    int esq = 2 * i + 1;
    int dir = 2 * i + 2;
    if (esq < n && maior(v[esq], v[maior])) maior = esq;
    if (dir < n && maior(v[dir], v[maior])) maior = dir;
    if (maior != i) {
      trocar(v, i, maior);
      descer(v, n, maior);
    }
  }

  /* Monta um heap maximo com os k primeiros, troca a raiz por cada elemento
   * menor do restante e, no final, ordena o heap. */
  public static void heapsortParcial(Veiculo[] v, int n, int k) {
    if (k > n) k = n;
    for (int i = 1; i < k; i++) {
      subir(v, i);
    }
    for (int i = k; i < n; i++) {
      if (maior(v[0], v[i])) {
        trocar(v, 0, i);
        descer(v, k, 0);
      }
    }
    for (int i = k - 1; i > 0; i--) {
      trocar(v, 0, i);
      descer(v, i, 0);
    }
  }
}

/* Classe principal: le os ids, ordena parcialmente e imprime os 10 primeiros. */
public class OrdenacaoParcialHeapsort {
  /* Le os ids ate -1, ordena parcialmente por co2 e imprime a saida. */
  public static void main(String[] args) throws Exception {
    Veiculo[] veiculos = reader.readCSV("/tmp/veiculos.csv");
    Scanner sc = new Scanner(System.in);

    Veiculo[] selecionados = new Veiculo[veiculos.length];
    int m = 0;
    int id = Integer.parseInt(sc.nextLine());
    while (id != -1) {
      Veiculo v = reader.buscar(veiculos, id);
      if (v != null) selecionados[m++] = v;
      id = Integer.parseInt(sc.nextLine());
    }

    int k = 10;
    Heapsort.heapsortParcial(selecionados, m, k);
    for (int i = 0; i < k && i < m; i++) {
      System.out.println(selecionados[i].formatVeiculo());
    }
    sc.close();
  }
}
