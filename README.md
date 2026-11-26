# Meu Catálogo (Android / Java)

Catálogo de filmes e séries: busca na API do TMDB, lista pessoal e autenticação local de usuários salvas com Room (SQLite).

**Arquitetura:** MVVM + Repository — `model` (entidades Room: `ItemSalvo` e `Usuario`), `data` (Room + Retrofit + Repository), `ui` (Activities, Fragments, ViewModel, Adapter), `util`.

## Como rodar

### 1. Chave do TMDB
1. Crie conta em https://www.themoviedb.org e gere uma chave em *Configurações → API* (v3 auth).
2. No arquivo `local.properties` (raiz do projeto), acrescente:
   ```
   TMDB_API_KEY=sua_chave_aqui
   ```

### 2. Autenticação Local (Room)
- O aplicativo utiliza cadastro e login de usuários salvos localmente via Room (SQLite).
- Na primeira execução, acesse **Criar nova conta** para registrar seu nome, e-mail e senha.
- A sessão fica salva no aparelho e você pode encerrá-la a qualquer momento pelo menu **Sair**.

### 3. Executar
- Abra a pasta no Android Studio, aguarde o *Gradle Sync* e execute no emulador ou dispositivo físico.
