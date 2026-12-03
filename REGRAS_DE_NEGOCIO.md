# Meu Catálogo — Regras de Negócio da Rede Social

Aplicativo Android (Java) para buscar filmes e séries na API do TMDB, organizar uma lista pessoal e interagir em uma rede social de cineastas.

**Integrantes:** 
Diego da Silva dos Santos
Valdeir Almeida Gomes

## Autenticação (Room / SQLite)
1. O acesso ao app exige login local (E-mail e Senha) com cadastro armazenado via Room no banco SQLite local.
2. Usuário já autenticado é levado direto à tela principal; ao sair (menu "Sair"), a sessão é encerrada.

## Busca (API TMDB)
3. A tela inicial exibe os títulos "em alta na semana".
4. A busca retorna apenas filmes e séries (pessoas e outros tipos são descartados).
5. Se a busca for enviada vazia, o app volta a exibir os títulos em alta.
6. Sem internet ou com erro na API, o app informa o problema; a lista salva continua acessível (Room).

## Lista Pessoal (Room / SQLite)
7. Cada título salvo possui um status: **Favorito**, **Quero ver** ou **Assistido** (um por título).
8. Cada usuário enxerga somente os itens que salvou (filtro por `userId`).
9. Um título (identificado por `tmdbId` + tipo) só pode ser salvo **uma vez por usuário**; salvar de novo atualiza o registro existente.
10. A nota pessoal e o comentário só podem ser preenchidos quando o status for **Assistido**. A nota vai de **0 a 10** (passo de 1 ponto, via 5 estrelas com meio ponto).
11. O comentário é opcional e limitado a 500 caracteres.
12. Operações CRUD: **Create** (salvar), **Read** (listar por status e buscar item), **Update** (alterar status, nota e comentário), **Delete** (remover da lista, com confirmação).
13. Alterar o status para "Assistido" move o item para a aba Assistidos.

## Rede Social e Perfis
14. **Perfil do Usuário:** Apresenta nome, e-mail, biografia editável, contagem de assistidos, favoritos, seguidores e seguindo.
15. **Feed Social:** Publicações comunitárias sobre cinema com texto, nota opcional e vínculo a títulos.
16. **Seguidores:** Permite seguir outros membros da comunidade e acompanhar suas atividades.

## Créditos
Dados e imagens fornecidos pelo TMDB. Este produto usa a API do TMDB, mas não é endossado nem certificado pelo TMDB.
