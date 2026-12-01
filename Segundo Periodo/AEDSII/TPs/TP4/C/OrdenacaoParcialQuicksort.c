#include <stdio.h>
#include <stdlib.h>
#include <string.h>

#define MAX_COMBUSTIVEL 3
#define TAM_COMBUSTIVEL 20
#define ARQUIVO_CSV "/tmp/veiculos.csv"

/* Data de registro do veiculo. */
typedef struct {
  int ano, mes, dia;
} Data;

/* Estrutura que representa um veiculo do dataset. */
typedef struct {
  int id, ano, cilindros, numCombustivel, turbo;
  char marca[50], modelo[100], categoria[50];
  char combustivel[MAX_COMBUSTIVEL][TAM_COMBUSTIVEL];
  char transmissao[30], tracao[50];
  double cilindrada, consumoCidade, consumoEstrada, co2;
  Data dataRegistro;
} Veiculo;

/* Converte a data "AAAA-MM-DD" para Data. */
Data convertData(char* s) {
  Data d;
  sscanf(s, "%d-%d-%d", &d.ano, &d.mes, &d.dia);
  return d;
}

/* Cria um Veiculo a partir de uma linha do CSV. */
Veiculo createVeiculo(char* linha) {
  Veiculo v;
  char* campos[15];
  campos[0] = strtok(linha, ",\n");
  for (int i = 1; i < 15; i++) campos[i] = strtok(NULL, ",\n");

  sscanf(campos[0], "%d", &v.id);
  sprintf(v.marca, "%s", campos[1]);
  sprintf(v.modelo, "%s", campos[2]);
  sscanf(campos[3], "%d", &v.ano);
  sprintf(v.categoria, "%s", campos[4]);
  sscanf(campos[6], "%d", &v.cilindros);
  sscanf(campos[7], "%lf", &v.cilindrada);
  sprintf(v.transmissao, "%s", campos[8]);
  sprintf(v.tracao, "%s", campos[9]);
  sscanf(campos[10], "%lf", &v.consumoCidade);
  sscanf(campos[11], "%lf", &v.consumoEstrada);
  sscanf(campos[12], "%lf", &v.co2);
  v.turbo = (strcmp(campos[13], "true") == 0);
  v.dataRegistro = convertData(campos[14]);

  v.numCombustivel = 0;
  char* tipo = strtok(campos[5], ";");
  while (tipo != NULL && v.numCombustivel < MAX_COMBUSTIVEL) {
    sprintf(v.combustivel[v.numCombustivel], "%s", tipo);
    v.numCombustivel++;
    tipo = strtok(NULL, ";");
  }
  return v;
}

/* Escreve o veiculo no buffer, no formato do enunciado. */
void formatVeiculo(Veiculo* v, char* buffer) {
  int pos = sprintf(buffer, "[%d ## %s ## %s ## %d ## %s ## [", v->id, v->marca, v->modelo, v->ano, v->categoria);
  for (int i = 0; i < v->numCombustivel; i++) {
    if (i > 0) pos += sprintf(buffer + pos, ",");
    pos += sprintf(buffer + pos, "%s", v->combustivel[i]);
  }
  sprintf(buffer + pos, "] ## %d ## %.1f ## %s ## %s ## %.2f ## %.2f ## %.1f ## %s ## %02d/%02d/%04d]",
          v->cilindros, v->cilindrada, v->transmissao, v->tracao, v->consumoCidade, v->consumoEstrada, v->co2,
          v->turbo ? "true" : "false", v->dataRegistro.dia, v->dataRegistro.mes, v->dataRegistro.ano);
}

/* Imprime o veiculo formatado em uma linha. */
void imprimirVeiculo(Veiculo* v) {
  char buffer[1024];
  formatVeiculo(v, buffer);
  printf("%s\n", buffer);
}

/* Le o CSV e devolve o vetor de veiculos, com a quantidade em *n. */
Veiculo* readCSV(char* caminho, int* n) {
  FILE* f = fopen(caminho, "r");
  *n = 0;
  if (f == NULL) return NULL;

  char linha[1024];
  fgets(linha, sizeof(linha), f);

  int cap = 1000;
  Veiculo* veiculos = (Veiculo*) malloc(cap * sizeof(Veiculo));
  while (fgets(linha, sizeof(linha), f) != NULL) {
    if (linha[0] == '\n' || linha[0] == '\0') continue;
    if (*n == cap) {
      cap *= 2;
      veiculos = (Veiculo*) realloc(veiculos, cap * sizeof(Veiculo));
    }
    veiculos[*n] = createVeiculo(linha);
    (*n)++;
  }
  fclose(f);
  return veiculos;
}

/* Pesquisa sequencial por id. Retorna a posicao ou -1 se nao encontrar. */
int searchID(Veiculo* v, int n, int id) {
  int i = 0;
  while (i < n && v[i].id != id) i++;
  return i < n ? i : -1;
}

/* Compara consumo estrada e, no empate, marca. */
int comparar(Veiculo* a, Veiculo* b) {
  if (a->consumoEstrada < b->consumoEstrada) return -1;
  if (a->consumoEstrada > b->consumoEstrada) return 1;
  return strcmp(a->marca, b->marca);
}

/* Quicksort parcial: so ordena a parte direita se ela tiver posicoes menores que k. */
void quicksortParcial(Veiculo* v, int esq, int dir, int k) {
  int i = esq, j = dir;
  Veiculo pivo = v[(esq + dir) / 2];
  while (i <= j) {
    while (comparar(&v[i], &pivo) < 0) i++;
    while (comparar(&v[j], &pivo) > 0) j--;
    if (i <= j) {
      Veiculo temp = v[i];
      v[i] = v[j];
      v[j] = temp;
      i++;
      j--;
    }
  }
  if (esq < j) quicksortParcial(v, esq, j, k);
  if (i < k && i < dir) quicksortParcial(v, i, dir, k);
}

/* Le os ids, ordena parcialmente por consumo estrada e imprime os 10 primeiros.
 * A entrada termina quando o id -1 e lido. */
int main() {
  int n;
  Veiculo* veiculos = readCSV(ARQUIVO_CSV, &n);
  Veiculo* selecionados = (Veiculo*) malloc((n + 1) * sizeof(Veiculo));
  int m = 0;
  int id;

  while (scanf("%d", &id) == 1 && id != -1) {
    int pos = searchID(veiculos, n, id);
    if (pos != -1) selecionados[m++] = veiculos[pos];
  }

  int k = 10;
  if (m > 0) quicksortParcial(selecionados, 0, m - 1, k);
  for (int i = 0; i < k && i < m; i++) imprimirVeiculo(&selecionados[i]);

  free(selecionados);
  free(veiculos);
  return 0;
}
