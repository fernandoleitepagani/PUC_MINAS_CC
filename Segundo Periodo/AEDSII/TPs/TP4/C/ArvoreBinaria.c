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

/* No da arvore binaria, que guarda um veiculo. */
typedef struct No {
  Veiculo v;
  struct No* esq;
  struct No* dir;
} No;

/* Cria um no sem filhos com o veiculo recebido. */
No* novoNo(Veiculo v) {
  No* no = (No*) malloc(sizeof(No));
  no->v = v;
  no->esq = NULL;
  no->dir = NULL;
  return no;
}

/* Insere o veiculo pela chave modelo. Chaves repetidas nao sao inseridas. */
No* inserir(No* i, Veiculo v) {
  if (i == NULL) {
    i = novoNo(v);
  } else if (strcmp(v.modelo, i->v.modelo) < 0) {
    i->esq = inserir(i->esq, v);
  } else if (strcmp(v.modelo, i->v.modelo) > 0) {
    i->dir = inserir(i->dir, v);
  }
  return i;
}

/* Pesquisa o modelo imprimindo o caminho percorrido. Retorna 1 se encontrar. */
int pesquisar(No* i, char* modelo) {
  if (i == NULL) return 0;
  if (strcmp(modelo, i->v.modelo) == 0) return 1;
  if (strcmp(modelo, i->v.modelo) < 0) {
    printf("esq ");
    return pesquisar(i->esq, modelo);
  }
  printf("dir ");
  return pesquisar(i->dir, modelo);
}

/* Imprime os veiculos da arvore em ordem (caminhamento central). */
void caminharCentral(No* i) {
  if (i != NULL) {
    caminharCentral(i->esq);
    imprimirVeiculo(&i->v);
    caminharCentral(i->dir);
  }
}

/* Libera a memoria de todos os nos da arvore. */
void liberar(No* i) {
  if (i != NULL) {
    liberar(i->esq);
    liberar(i->dir);
    free(i);
  }
}

/* Insere os veiculos dos ids lidos, pesquisa os modelos ate FIM e
 * imprime a arvore em ordem. */
int main() {
  int n;
  Veiculo* veiculos = readCSV(ARQUIVO_CSV, &n);
  No* raiz = NULL;
  int id;

  while (scanf("%d", &id) == 1 && id != -1) {
    int pos = searchID(veiculos, n, id);
    if (pos != -1) raiz = inserir(raiz, veiculos[pos]);
  }

  char modelo[100];
  while (scanf(" %[^\n]", modelo) == 1 && strcmp(modelo, "FIM") != 0) {
    printf("raiz ");
    printf(pesquisar(raiz, modelo) ? "SIM\n" : "NAO\n");
  }

  caminharCentral(raiz);
  liberar(raiz);
  free(veiculos);
  return 0;
}
