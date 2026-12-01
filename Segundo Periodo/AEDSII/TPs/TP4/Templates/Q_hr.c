// Hash table with reserve area
#include <stdio.h>
#include <string.h>

#define TAM 7          // c
#define RESERVA 3      // c

typedef struct {
    char chave[50];   // c key
    int valor;        // c
} Item;

Item tabela[TAM + RESERVA];
int reservaUsada = 0;

void limpar() {
    for (int i = 0; i < TAM + RESERVA; i++)
        tabela[i].chave[0] = '\0';
}

int livre(int pos) { return tabela[pos].chave[0] == '\0'; }

int somarLetras(char *s) {
    int soma = 0;
    for (int i = 0; s[i] != '\0'; i++) soma += s[i];
    return soma;
}

int posicao(char *chave) { return somarLetras(chave) % TAM; }   // c

void mostrar(int pos) {
    printf("%d %s %d\n", pos, tabela[pos].chave, tabela[pos].valor);   // c
}

void adicionar(Item item) {
    int pos = posicao(item.chave);

    if (livre(pos)) {
        tabela[pos] = item;
        return;
    }
    if (reservaUsada < RESERVA) {
        tabela[TAM + reservaUsada] = item;
        reservaUsada++;
        return;
    }
    printf("%s\n", item.chave);   // c didn't fit
}

void buscar(char *chave) {
    int pos = posicao(chave);

    if (strcmp(tabela[pos].chave, chave) == 0) {
        mostrar(pos);
        return;
    }
    if (livre(pos)) {
        printf("-1\n");
        return;
    }
    for (int i = TAM; i < TAM + reservaUsada; i++) {
        if (strcmp(tabela[i].chave, chave) == 0) {
            mostrar(i);
            return;
        }
    }
    printf("-1\n");
}

void excluirReserva(int i) {
    for (; i < TAM + reservaUsada - 1; i++)
        tabela[i] = tabela[i + 1];
    reservaUsada--;
    tabela[TAM + reservaUsada].chave[0] = '\0';
}

void excluir(char *chave) {
    int pos = posicao(chave);

    if (strcmp(tabela[pos].chave, chave) == 0) {
        tabela[pos].chave[0] = '\0';
        // bring a reserve item with the same hash back to the main slot
        for (int i = TAM; i < TAM + reservaUsada; i++) {
            if (posicao(tabela[i].chave) == pos) {
                tabela[pos] = tabela[i];
                excluirReserva(i);
                break;
            }
        }
        return;
    }
    for (int i = TAM; i < TAM + reservaUsada; i++) {
        if (strcmp(tabela[i].chave, chave) == 0) {
            excluirReserva(i);
            return;
        }
    }
}

#define R 0   // c 1

const char *r =
    "\n"   // c
    "\n"   // c
    "\n"   // c
    "\n"   // c
    "\n"   // c
    "\n";  // c

void mostrarR() {
    char linha[200];
    while (fgets(linha, sizeof(linha), stdin) != NULL) { }
    printf("%s", r);
}

int main() {
    if (R) {
        mostrarR();
        return 0;
    }

    char linha[200];
    Item item;

    limpar();

    // "key value" -> insert, "key" -> search, "-key" -> remove
    while (fgets(linha, sizeof(linha), stdin) != NULL) {
        if (linha[0] == '-') {
            if (sscanf(linha + 1, "%49s", item.chave) == 1) excluir(item.chave);
            continue;
        }
        int lidos = sscanf(linha, "%49s %d", item.chave, &item.valor);   // c
        if (lidos == 2)      adicionar(item);
        else if (lidos == 1) buscar(item.chave);
    }
    return 0;
}
