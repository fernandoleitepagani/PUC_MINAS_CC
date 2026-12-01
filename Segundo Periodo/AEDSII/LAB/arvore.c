#include <stdio.h>
#include <stdlib.h>

typedef struct No{
  int valor_no;
  struct No *esq;
  struct No *dir;
}No;

typedef struct Arvore{ No *raiz; }Arvore;

void start(Arvore *arvore){ arvore -> raiz=NULL; }
No *novo_no(int i){
  No *novo_no = (No *)malloc(sizeof(No));
  novo_no -> valor_no = i;
  novo_no -> esq = NULL;
  novo_no -> dir = NULL;
  return novo_no;
}

No *inserir_rec(int x, No *i){
  if(i==NULL)i=novo_no(x);
  else if(x>i->valor_no)i->dir = inserir_rec(x, i->dir);
  else if(x>i->valor_no)i->esq = inserir_rec(x, i->esq);
  // else //erro
  return i;
}
void inserir(int x, Arvore *arvore){ arvore->raiz = inserir_rec(x,arvore->raiz); }

int contador_folhas_rec(No *i){
  int x=0;
  if (i==NULL) x=0;
  else if(i->dir==NULL && i->esq==NULL) x = 1;
  return x + contador_folhas_rec(i->dir) + contador_folhas_rec(i->esq);
}
int contador_folhas(No *i){ return contador_folhas_rec(i); }

int contador_filhos_rec(No *i){
  int um_filho;
  if (i==NULL) um_filho=0;
  else if (i->dir!=NULL && i->esq==NULL || i->dir==NULL && i->esq!=NULL) um_filho++;
  return um_filho + contador_filhos_rec(i->dir) + contador_filhos_rec(i->esq);
}
int contador_filhos(No *i){ return contador_filhos_rec(i); }  


int contador_doisfilhos_rec(No *i){
  int dois_filho;
  if (i==NULL) dois_filho=0;
  else if (i->dir != NULL && i->esq !=NULL) dois_filho++;
  return dois_filho + contador_doisfilhos_rec(i->dir) + contador_doisfilhos_rec(i->esq);
}
int contador_doisfilhos(No *i){ return contador_doisfilhos_rec(i); }  



int pesquisa_rec(No *i, int num){
  if (i->valor_no > num){ if (pesquisa_rec(i->esq, num)){ printf("%d ", i->valor_no); return 1; } }
  else if (i->valor_no == num){ return 1; }
  else { if (pesquisa_rec(i->dir, num)){ printf("%d ", i->valor_no); return 1; } }
  return 0;
}
void pesquisa(No *i, int num){ if (i!=NULL)pesquisa_rec(i, num);}
  


int isEspelho(No *i, No *j){
  if ((i!=NULL && j==NULL) || (j!=NULL && i==NULL)) return 0;
  else if (i==NULL && j==NULL) return 1;
  else if (i->valor_no != j->valor_no )return 0;
  else return isEspelho(i->esq,j->dir) && isEspelho(i->dir,j->esq);
}

