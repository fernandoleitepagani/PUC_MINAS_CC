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

typedef struct {
    char chave[50]; //c
    int valor; //c
} Item;

Item tabela[TAM];

void init() {
    for (int i = 0; i < TAM; i++)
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

//c >>> REHASH FORMULA (use the same key type as above): keep ONE on
//c text key: ASCII sum
int rehash(char *chave) { return (somaASCII(chave) + 1) % TAM; }
//c integer key
//int rehash(char *chave) { return (abs(atoi(chave)) + 1) % TAM; }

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

    if (!vazio(pos)) pos = rehash(item.chave);
    if (vazio(pos)) {
        tabela[pos] = item;
        return;
    }
    //c item didn't fit: edit, or comment out to print nothing
    printf("%s\n", item.chave);
}

int localizar(char *chave) {
    int pos = hash(chave);

    if (strcmp(tabela[pos].chave, chave) == 0) return pos;
    pos = rehash(chave);
    if (strcmp(tabela[pos].chave, chave) == 0) return pos;
    return -1;
}

void pesquisar(char *chave) {
    int pos = localizar(chave);

    //c not found: edit "-1"
    if (pos == -1) printf("-1\n");
    else imprimir(pos);
}

void remover(char *chave) {
    int pos = localizar(chave);

    if (pos != -1) tabela[pos].chave[0] = '\0';
}

int main() {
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
