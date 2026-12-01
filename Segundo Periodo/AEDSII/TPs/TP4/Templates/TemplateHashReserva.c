// Hash table with reserve area
#include <stdio.h>
#include <stdlib.h>
#include <string.h>

//c >>> INPUT FORMAT: edit the number
//c 1 = commands until EOF: "key value" inserts, "key" searches, "-key" removes
//c 2 = N, then N lines "key value" to insert; M, then M keys to search
//c 3 = lines "key value" until FIM, then keys to search until FIM
//c 4 = N, then N keys (no value) to insert; M, then M keys to search
#define ENTRADA 1

//c table size: edit
#define TAM 7
//c reserve size: edit
#define RESERVA 3

typedef struct {
    char chave[50];   // c key
    int valor;        // c
} Item;

Item tabela[TAM + RESERVA];
int reservaUsada = 0;

void init() {
    for (int i = 0; i < TAM + RESERVA; i++)
        tabela[i].chave[0] = '\0';
}

int vazio(int pos) { return tabela[pos].chave[0] == '\0'; }

int somaASCII(char *s) {
    int soma = 0;
    for (int i = 0; s[i] != '\0'; i++) soma += s[i];
    return soma;
}

//c >>> HASH FORMULA: keep ONE on
//c text key: ASCII sum
int hash(char *chave) { return somaASCII(chave) % TAM; }
//c integer key
//int hash(char *chave) { return abs(atoi(chave)) % TAM; }

void imprimir(int pos) {
    //c >>> HOW A FOUND ITEM IS PRINTED: keep ONE on
    //c position key value
    printf("%d %s %d\n", pos, tabela[pos].chave, tabela[pos].valor);
    //c position key
    //printf("%d %s\n", pos, tabela[pos].chave);
    //c only the position
    //printf("%d\n", pos);
    //c only the value
    //printf("%d\n", tabela[pos].valor);
}

void inserir(Item item) {
    int pos = hash(item.chave);

    if (vazio(pos)) {
        tabela[pos] = item;
        return;
    }
    if (reservaUsada < RESERVA) {
        tabela[TAM + reservaUsada] = item;
        reservaUsada++;
        return;
    }
    //c item didn't fit: edit, or comment out to print nothing
    printf("%s\n", item.chave);
}

void pesquisar(char *chave) {
    int pos = hash(chave);

    if (strcmp(tabela[pos].chave, chave) == 0) {
        imprimir(pos);
        return;
    }
    if (vazio(pos)) {
        //c not found: edit "-1"
        printf("-1\n");
        return;
    }
    for (int i = TAM; i < TAM + reservaUsada; i++) {
        if (strcmp(tabela[i].chave, chave) == 0) {
            imprimir(i);
            return;
        }
    }
    //c not found: edit "-1"
    printf("-1\n");
}

void removerReserva(int i) {
    for (; i < TAM + reservaUsada - 1; i++)
        tabela[i] = tabela[i + 1];
    reservaUsada--;
    tabela[TAM + reservaUsada].chave[0] = '\0';
}

void remover(char *chave) {
    int pos = hash(chave);

    if (strcmp(tabela[pos].chave, chave) == 0) {
        tabela[pos].chave[0] = '\0';
        // bring a reserve item with the same hash back to the main slot
        for (int i = TAM; i < TAM + reservaUsada; i++) {
            if (hash(tabela[i].chave) == pos) {
                tabela[pos] = tabela[i];
                removerReserva(i);
                break;
            }
        }
        return;
    }
    for (int i = TAM; i < TAM + reservaUsada; i++) {
        if (strcmp(tabela[i].chave, chave) == 0) {
            removerReserva(i);
            return;
        }
    }
}

//#define R 0   // c 1

//const char *r =
//    "\n"   // c
//    "\n"   // c
//    "\n"   // c
//    "\n"   // c
//    "\n"   // c
//    "\n";  // c

//void imprimirR() {
//    char linha[200];
//    while (fgets(linha, sizeof(linha), stdin) != NULL) { }
//    printf("%s", r);
//}

int main() {
//    if (R) {
//        imprimirR();
//        return 0;
//    }

    Item item;

    init();

    //c >>> INPUT FORMAT: edit the ENTRADA number at the top of the file
#if ENTRADA == 1
    char linha[200];
    while (fgets(linha, sizeof(linha), stdin) != NULL) {
        if (linha[0] == '-') {
            if (sscanf(linha + 1, "%49s", item.chave) == 1) remover(item.chave);
            continue;
        }
        int lidos = sscanf(linha, "%49s %d", item.chave, &item.valor);
        if (lidos == 2)      inserir(item);
        else if (lidos == 1) pesquisar(item.chave);
    }
#elif ENTRADA == 2
    int n, m;
    scanf("%d", &n);
    while (n-- > 0 && scanf("%49s %d", item.chave, &item.valor) == 2) inserir(item);
    scanf("%d", &m);
    while (m-- > 0 && scanf("%49s", item.chave) == 1) pesquisar(item.chave);
#elif ENTRADA == 3
    while (scanf("%49s", item.chave) == 1 && strcmp(item.chave, "FIM") != 0 && scanf("%d", &item.valor) == 1) inserir(item);
    while (scanf("%49s", item.chave) == 1 && strcmp(item.chave, "FIM") != 0) pesquisar(item.chave);
#elif ENTRADA == 4
    int n, m;
    item.valor = 0;
    scanf("%d", &n);
    while (n-- > 0 && scanf("%49s", item.chave) == 1) inserir(item);
    scanf("%d", &m);
    while (m-- > 0 && scanf("%49s", item.chave) == 1) pesquisar(item.chave);
#endif
    return 0;
}
