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

/* Tabela hash direta de tamanho 31 com area de reserva de tamanho 19. */
class Hash {
  private Veiculo[] tabela;
  private int tamTab, tamReserva, reservaUsada;

  /* Cria a tabela com todas as posicoes vazias. */
  public Hash() {
    tamTab = 31;
    tamReserva = 19;
    reservaUsada = 0;
    tabela = new Veiculo[tamTab + tamReserva];
    for (int i = 0; i < tamTab + tamReserva; i++) tabela[i] = null;
  }

  /* Funcao de transformacao: soma dos codigos ASCII do modelo mod tamTab. */
  private int h(String modelo) {
    int soma = 0;
    for (int i = 0; i < modelo.length(); i++) soma += modelo.charAt(i);
    return soma % tamTab;
  }

  /* Insere na posicao da hash ou, se houver colisao, na proxima posicao livre da reserva.
   * Se a reserva estiver cheia, imprime o modelo. */
  public void inserir(Veiculo v) {
    int pos = h(v.getModelo());
    if (tabela[pos] == null) {
      tabela[pos] = v;
    } else if (reservaUsada < tamReserva) {
      tabela[tamTab + reservaUsada] = v;
      reservaUsada++;
    } else {
      System.out.println(v.getModelo());
    }
  }

  /* Procura o modelo na posicao da hash e depois na reserva. Retorna a posicao ou -1. */
  public int pesquisar(String modelo) {
    int pos = h(modelo);
    if (tabela[pos] != null && tabela[pos].getModelo().equals(modelo)) return pos;
    for (int i = 0; i < reservaUsada; i++) {
      if (tabela[tamTab + i].getModelo().equals(modelo)) return tamTab + i;
    }
    return -1;
  }

  /* Retorna o veiculo da posicao informada. */
  public Veiculo get(int pos) {
    return tabela[pos];
  }
}

/* Classe principal da questao Tabela Hash Direta com Reserva. */
public class HashReserva {
  /* Insere os veiculos dos ids lidos e, para cada modelo ate FIM,
   * imprime a posicao e o veiculo, ou -1. */
  public static void main(String[] args) throws Exception {
    Veiculo[] veiculos = reader.readCSV("/tmp/veiculos.csv");
    Scanner sc = new Scanner(System.in);
    Hash hash = new Hash();

    int id = Integer.parseInt(sc.nextLine());
    while (id != -1) {
      Veiculo v = reader.buscar(veiculos, id);
      if (v != null) hash.inserir(v);
      id = Integer.parseInt(sc.nextLine());
    }

    String modelo = sc.nextLine();
    while (!modelo.equals("FIM")) {
      int pos = hash.pesquisar(modelo);
      if (pos == -1) System.out.println("-1");
      else System.out.println(pos + " " + hash.get(pos).formatVeiculo());
      modelo = sc.nextLine();
    }

    sc.close();
  }
}
