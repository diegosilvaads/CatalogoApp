# Meu Catálogo — Rede Social de Filmes (Android / Java)

Rede social cinematográfica e catálogo pessoal de filmes e séries: busca na API do TMDB, lista pessoal, perfis de usuários com estatísticas, feed social comunitário e sistema de seguidores, tudo utilizando Room (SQLite).

**Arquitetura:** MVVM + Repository — `model` (entidades Room: `ItemSalvo`, `Usuario`, `Seguidor`, `Postagem`), `data` (Room + Retrofit + Repositories), `ui` (Activities, Fragments, Adapters), `util`.

## Funcionalidades da Rede Social
1. **Perfil do Usuário:** Nome, e-mail, biografia editável, estatísticas de filmes assistidos, favoritos, seguidores e seguindo.
2. **Feed Social Comunitário:** Publicação de resenhas e opiniões com avaliação e vínculo a filmes/séries.
3. **Interação com a Comunidade:** Visualização do perfil de outros membros e sistema de **Seguir / Deixar de Seguir**.
4. **Autenticação Local (Room):** Cadastro e login local persistente via `SharedPreferences`.

## Como rodar

### 1. Chave do TMDB
1. No arquivo `local.properties` (raiz do projeto), adicione:
   ```
   TMDB_API_KEY=sua_chave_aqui
   ```

### 2. Executar
- Abra o projeto no Android Studio, sincronize com o Gradle e execute no emulador ou dispositivo físico.
