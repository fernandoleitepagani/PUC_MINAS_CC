# Como rodar o projeto

## Pré-requisitos

- [Node.js](https://nodejs.org/) LTS instalado (o npm já vem junto).

Confira:

```bash
node -v
npm -v
```

## npm, package.json e npx

- **npm**: instala as dependências e executa os comandos do projeto.
- **package.json**: arquivo de configuração com os scripts, as dependências e as dependências de desenvolvimento.
- **npx**: executa um pacote sem instalá-lo globalmente. Neste projeto não é necessário, pois `json-server` e `serve` já estão instalados.

Scripts disponíveis:

| Comando | O que faz |
|---|---|
| `npm start` | Inicia API e front-end juntos |
| `npm run dev` | O mesmo que `npm start` |
| `npm run api` | Inicia apenas a API na porta 3001 |
| `npm run front` | Inicia apenas o front-end na porta 3000 |

## Como rodar

Na raiz do projeto (onde está o `package.json`):

```bash
npm install
npm start
```

Acesse:

- **Front-end:** http://localhost:3000
- **API:** http://localhost:3001

Para parar, pressione `Ctrl+C`.

Alternativa, em dois terminais:

```bash
npm run api
```

```bash
npm run front
```

> Não abra os HTMLs direto pelo navegador (`file://`). O projeto usa módulos JavaScript e `fetch`, então precisa ser servido por HTTP.

## Onde ficam as páginas

O front-end fica em `codigo/public/`.

```text
codigo/public/
├── index.html
├── home.html
├── about.html
├── assets/
│   ├── css/
│   └── js/
└── modulos/
    ├── agenda/
    ├── cadastro-convenios/
    ├── consultas/
    ├── horarios-disponiveis/
    ├── lembretes/
    ├── login/
    ├── pacientes/
    ├── permissoes/
    ├── prontuarios/
    └── relatorio-convenios/
```

Cada pasta dentro de `modulos/` tem um `index.html`.

| Página | URL |
|---|---|
| Inicial | http://localhost:3000/ |
| Minha conta | http://localhost:3000/home.html |
| Sobre nós | http://localhost:3000/about.html |
| Agenda | http://localhost:3000/modulos/agenda/index.html |
| Convênios | http://localhost:3000/modulos/cadastro-convenios/index.html |
| Consultas | http://localhost:3000/modulos/consultas/index.html |
| Horários disponíveis | http://localhost:3000/modulos/horarios-disponiveis/index.html |
| Lembretes | http://localhost:3000/modulos/lembretes/index.html |
| Login | http://localhost:3000/modulos/login/index.html |
| Pacientes | http://localhost:3000/modulos/pacientes/index.html |
| Permissões | http://localhost:3000/modulos/permissoes/index.html |
| Prontuários | http://localhost:3000/modulos/prontuarios/index.html |
| Relatório de convênios | http://localhost:3000/modulos/relatorio-convenios/index.html |

## Onde ficam os dados do db

Os dados ficam em `codigo/db/db.json` e são servidos pela API:

```text
http://localhost:3001/pacientes
http://localhost:3001/consultas
http://localhost:3001/lembretes
```

As telas acessam essas rotas por meio de `codigo/public/assets/js/common.js`.

## Problemas comuns

- **Dados não carregam:** a API não está rodando. Use `npm start` ou `npm run api`.
- **Porta ocupada:** encerre o processo que usa a porta 3000 ou 3001 e tente novamente.
- **Página sem estilo:** confirme que está em `http://localhost:3000`, não em `file://`.
- **`npm start` falha:** execute `npm install` na raiz do projeto antes.
