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

typedef struct Celula {
    Item item;
    struct Celula *prox;
} Celula;

Celula *tabela[TAM];

void init() {
    for (int i = 0; i < TAM; i++)
        tabela[i] = NULL;
}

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

void imprimir(int pos, Celula *c) {
    //c >>> HOW A FOUND ITEM IS PRINTED: keep ONE on
    //c position key value
    printf("%d %s %d\n", pos, c->item.chave, c->item.valor);
    //c position key
    //printf("%d %s\n", pos, c->item.chave);
    //c only the position
    //printf("%d\n", pos);
    //c only the value
    //printf("%d\n", c->item.valor);
}

void inserir(Item item) {
    Celula **p = &tabela[hash(item.chave)];

    //c on = insert at the END of the list, off = insert at the START
    while (*p != NULL) p = &(*p)->prox;
    Celula *nova = malloc(sizeof(Celula));
    nova->item = item;
    nova->prox = *p;
    *p = nova;
}

void pesquisar(char *chave) {
    int pos = hash(chave);

    for (Celula *c = tabela[pos]; c != NULL; c = c->prox) {
        if (strcmp(c->item.chave, chave) == 0) {
            imprimir(pos, c);
            return;
        }
    }
    //c not found: edit "-1"
    printf("-1\n");
}

void remover(char *chave) {
    Celula **p = &tabela[hash(chave)];

    while (*p != NULL && strcmp((*p)->item.chave, chave) != 0) p = &(*p)->prox;
    if (*p != NULL) {
        Celula *velha = *p;
        *p = velha->prox;
        free(velha);
    }
}

void liberar() {
    for (int i = 0; i < TAM; i++) {
        while (tabela[i] != NULL) {
            Celula *c = tabela[i];
            tabela[i] = c->prox;
            free(c);
        }
    }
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
    liberar();
    return 0;
}
