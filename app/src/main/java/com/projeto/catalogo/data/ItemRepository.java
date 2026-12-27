package com.projeto.catalogo.data;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;

import androidx.lifecycle.LiveData;

import com.projeto.catalogo.BuildConfig;
import com.projeto.catalogo.data.local.AppDatabase;
import com.projeto.catalogo.data.local.ItemDao;
import com.projeto.catalogo.data.remote.TmdbApi;
import com.projeto.catalogo.data.remote.TmdbClient;
import com.projeto.catalogo.data.remote.TmdbDetalhesResponse;
import com.projeto.catalogo.data.remote.TmdbResponse;
import com.projeto.catalogo.data.remote.TmdbResult;
import com.projeto.catalogo.data.remote.TmdbVideoResponse;
import com.projeto.catalogo.data.remote.TmdbVideoResult;
import com.projeto.catalogo.data.remote.rawg.RawgClient;
import com.projeto.catalogo.data.remote.rawg.RawgGameResult;
import com.projeto.catalogo.data.remote.rawg.RawgResponse;
import com.projeto.catalogo.model.ItemSalvo;
import com.projeto.catalogo.model.StatusItem;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * Ponto único de acesso aos dados: APIs do TMDB, RAWG (remoto) e Room (local).
 * Aplica as regras de negócio de persistência (sem duplicatas, nota entre 0 e 10, etc.).
 */
public class ItemRepository {

    private static final String IDIOMA = "pt-BR";
    private static volatile ItemRepository instancia;

    private final ItemDao dao;
    private final TmdbApi api;
    private final ExecutorService io = Executors.newSingleThreadExecutor();
    private final Handler main = new Handler(Looper.getMainLooper());

    public interface Resultado<T> {
        void onSucesso(T dado);

        void onErro(String mensagem);
    }

    private ItemRepository(Context context) {
        this.dao = AppDatabase.getInstance(context).itemDao();
        this.api = TmdbClient.getApi();
    }

    public static ItemRepository getInstance(Context context) {
        if (instancia == null) {
            synchronized (ItemRepository.class) {
                if (instancia == null) {
                    instancia = new ItemRepository(context.getApplicationContext());
                }
            }
        }
        return instancia;
    }

    // ---------------------------------------------------------------- API (TMDB & RAWG)

    public void emAlta(Resultado<List<ItemSalvo>> resultado) {
        if (!chaveConfigurada(resultado)) return;
        api.emAlta(BuildConfig.TMDB_API_KEY, IDIOMA).enqueue(callback(resultado));
    }

    public void jogosEmAlta(Resultado<List<ItemSalvo>> resultado) {
        RawgClient.getApi().jogosEmAlta(RawgClient.RAWG_KEY, "-added", 20)
                .enqueue(new Callback<RawgResponse>() {
                    @Override
                    public void onResponse(Call<RawgResponse> call, Response<RawgResponse> response) {
                        if (response.isSuccessful() && response.body() != null && response.body().getResults() != null && !response.body().getResults().isEmpty()) {
                            List<ItemSalvo> itens = new ArrayList<>();
                            for (RawgGameResult g : response.body().getResults()) {
                                itens.add(g.paraItemSalvo());
                            }
                            resultado.onSucesso(itens);
                        } else {
                            resultado.onSucesso(obterJogosEmDestaqueFallback());
                        }
                    }

                    @Override
                    public void onFailure(Call<RawgResponse> call, Throwable t) {
                        resultado.onSucesso(obterJogosEmDestaqueFallback());
                    }
                });
    }

    public void buscarFilmesPorGenero(String generoId, Resultado<List<ItemSalvo>> resultado) {
        if (!chaveConfigurada(resultado)) return;
        api.descobrirFilmesPorGenero(BuildConfig.TMDB_API_KEY, IDIOMA, generoId, "popularity.desc")
                .enqueue(callback(resultado));
    }

    public void buscarSeriesPorGenero(String generoId, Resultado<List<ItemSalvo>> resultado) {
        if (!chaveConfigurada(resultado)) return;
        api.descobrirSeriesPorGenero(BuildConfig.TMDB_API_KEY, IDIOMA, generoId, "popularity.desc")
                .enqueue(callback(resultado));
    }

    public void buscarJogosPorGenero(String generoSlug, Resultado<List<ItemSalvo>> resultado) {
        RawgClient.getApi().jogosPorGenero(generoSlug, RawgClient.RAWG_KEY, 20)
                .enqueue(new Callback<RawgResponse>() {
                    @Override
                    public void onResponse(Call<RawgResponse> call, Response<RawgResponse> response) {
                        if (response.isSuccessful() && response.body() != null && response.body().getResults() != null && !response.body().getResults().isEmpty()) {
                            List<ItemSalvo> itens = new ArrayList<>();
                            for (RawgGameResult g : response.body().getResults()) {
                                itens.add(g.paraItemSalvo());
                            }
                            resultado.onSucesso(itens);
                        } else {
                            resultado.onSucesso(obterJogosEmDestaqueFallback());
                        }
                    }

                    @Override
                    public void onFailure(Call<RawgResponse> call, Throwable t) {
                        resultado.onSucesso(obterJogosEmDestaqueFallback());
                    }
                });
    }

    private List<ItemSalvo> obterJogosEmDestaqueFallback() {
        List<ItemSalvo> lista = new ArrayList<>();

        ItemSalvo g1 = new ItemSalvo();
        g1.setTmdbId(3328);
        g1.setTipo(ItemSalvo.TIPO_JOGO);
        g1.setTitulo("The Witcher 3: Wild Hunt");
        g1.setAno("2015");
        g1.setNotaTmdb(9.6);
        g1.setPosterUrl("https://media.rawg.io/media/games/618/618c47b6e369d6438156d01be2f249ff.jpg");
        g1.setSinopse("Você é Geralt de Rívia, um caçador de monstros mercenário em busca de Ciri no vasto mundo aberto do Continente.");
        lista.add(g1);

        ItemSalvo g2 = new ItemSalvo();
        g2.setTmdbId(3498);
        g2.setTipo(ItemSalvo.TIPO_JOGO);
        g2.setTitulo("Grand Theft Auto V");
        g2.setAno("2013");
        g2.setNotaTmdb(9.4);
        g2.setPosterUrl("https://media.rawg.io/media/games/20a/20a575a24c8c4713a3072292f7637841.jpg");
        g2.setSinopse("Explore o mundo aberto de Los Santos com Michael, Franklin e Trevor realizando assaltos espetaculares.");
        lista.add(g2);

        ItemSalvo g3 = new ItemSalvo();
        g3.setTmdbId(52860);
        g3.setTipo(ItemSalvo.TIPO_JOGO);
        g3.setTitulo("Elden Ring");
        g3.setAno("2022");
        g3.setNotaTmdb(9.5);
        g3.setPosterUrl("https://media.rawg.io/media/games/b29/b294fdd866dcdb643e7ed378a5de289d.jpg");
        g3.setSinopse("RPG de ação épico no vasto mundo das Terras Intermédias criado por Hidetaka Miyazaki e George R. R. Martin.");
        lista.add(g3);

        ItemSalvo g4 = new ItemSalvo();
        g4.setTmdbId(28);
        g4.setTipo(ItemSalvo.TIPO_JOGO);
        g4.setTitulo("Red Dead Redemption 2");
        g4.setAno("2018");
        g4.setNotaTmdb(9.7);
        g4.setPosterUrl("https://media.rawg.io/media/games/511/51182186f813d7d850da4e2f928f092f.jpg");
        g4.setSinopse("Arthur Morgan e a gangue Van der Linde fogem pela América no fim da era dos pistoleiros do Velho Oeste.");
        lista.add(g4);

        ItemSalvo g5 = new ItemSalvo();
        g5.setTmdbId(41494);
        g5.setTipo(ItemSalvo.TIPO_JOGO);
        g5.setTitulo("Cyberpunk 2077");
        g5.setAno("2020");
        g5.setNotaTmdb(8.8);
        g5.setPosterUrl("https://media.rawg.io/media/games/7cf/7cfc92f88923862a93df70540a021f42.jpg");
        g5.setSinopse("Um RPG de ação em mundo aberto ambientado em Night City, uma megalópole obcecada por poder, glamour e cibernética.");
        lista.add(g5);

        return lista;
    }

    public void buscarJogos(String texto, Resultado<List<ItemSalvo>> resultado) {
        RawgClient.getApi().buscarJogos(texto, RawgClient.RAWG_KEY, 20)
                .enqueue(new Callback<RawgResponse>() {
                    @Override
                    public void onResponse(Call<RawgResponse> call, Response<RawgResponse> response) {
                        if (response.isSuccessful() && response.body() != null && response.body().getResults() != null && !response.body().getResults().isEmpty()) {
                            List<ItemSalvo> itens = new ArrayList<>();
                            for (RawgGameResult g : response.body().getResults()) {
                                itens.add(g.paraItemSalvo());
                            }
                            resultado.onSucesso(itens);
                        } else {
                            resultado.onSucesso(obterJogosEmDestaqueFallback());
                        }
                    }

                    @Override
                    public void onFailure(Call<RawgResponse> call, Throwable t) {
                        resultado.onSucesso(obterJogosEmDestaqueFallback());
                    }
                });
    }

    public void buscar(String texto, Resultado<List<ItemSalvo>> resultado) {
        if (!chaveConfigurada(resultado)) return;
        api.buscar(texto, BuildConfig.TMDB_API_KEY, IDIOMA).enqueue(callback(resultado));
    }

    public void descobrirFilmesPorProvedores(String provedoresIds, Resultado<List<ItemSalvo>> resultado) {
        if (!chaveConfigurada(resultado)) return;
        String provedoresParam = (provedoresIds == null || provedoresIds.isEmpty()) ? null : provedoresIds;
        api.descobrirFilmes(BuildConfig.TMDB_API_KEY, IDIOMA, "BR", provedoresParam, "popularity.desc")
                .enqueue(callback(resultado));
    }

    public void buscarDetalhesCompletos(int tmdbId, String tipo, Resultado<TmdbDetalhesResponse> resultado) {
        if (!chaveConfigurada(resultado)) return;
        String append = "videos,credits,watch/providers";
        Call<TmdbDetalhesResponse> call = ItemSalvo.TIPO_SERIE.equals(tipo)
                ? api.buscarDetalhesSerie(tmdbId, BuildConfig.TMDB_API_KEY, IDIOMA, append)
                : api.buscarDetalhesFilme(tmdbId, BuildConfig.TMDB_API_KEY, IDIOMA, append);

        call.enqueue(new Callback<TmdbDetalhesResponse>() {
            @Override
            public void onResponse(Call<TmdbDetalhesResponse> call, Response<TmdbDetalhesResponse> resposta) {
                if (resposta.isSuccessful() && resposta.body() != null) {
                    resultado.onSucesso(resposta.body());
                } else {
                    resultado.onErro("Não foi possível carregar detalhes do título.");
                }
            }

            @Override
            public void onFailure(Call<TmdbDetalhesResponse> call, Throwable t) {
                resultado.onErro("Erro de conexão ao carregar detalhes.");
            }
        });
    }

    public void buscarRecomendados(String userId, Resultado<List<ItemSalvo>> resultado) {
        if (!chaveConfigurada(resultado)) return;

        io.execute(() -> {
            try {
                List<ItemSalvo> salvosFavoritos = dao.buscarTodosPorStatus(userId, StatusItem.FAVORITO);
                List<ItemSalvo> salvosAssistidos = dao.buscarTodosPorStatus(userId, StatusItem.ASSISTIDO);

                List<ItemSalvo> baseParaRecomendacao = new ArrayList<>(salvosFavoritos);
                for (ItemSalvo item : salvosAssistidos) {
                    if (!contemItem(baseParaRecomendacao, item.getTmdbId())) {
                        baseParaRecomendacao.add(item);
                    }
                }

                if (baseParaRecomendacao.isEmpty()) {
                    // Sem histórico ainda -> busca em alta
                    main.post(() -> emAlta(resultado));
                    return;
                }

                // Pega os últimos 3 títulos salvos como semente
                int totalBase = baseParaRecomendacao.size();
                List<ItemSalvo> sementes = baseParaRecomendacao.subList(Math.max(0, totalBase - 3), totalBase);

                Set<Integer> idsJaSalvos = new HashSet<>();
                for (ItemSalvo item : baseParaRecomendacao) {
                    idsJaSalvos.add(item.getTmdbId());
                }

                List<ItemSalvo> recomendadosFinais = new ArrayList<>();

                for (ItemSalvo semente : sementes) {
                    Call<TmdbResponse> call = ItemSalvo.TIPO_SERIE.equals(semente.getTipo())
                            ? api.buscarRecomendacoesSerie(semente.getTmdbId(), BuildConfig.TMDB_API_KEY, IDIOMA)
                            : api.buscarRecomendacoesFilme(semente.getTmdbId(), BuildConfig.TMDB_API_KEY, IDIOMA);

                    try {
                        Response<TmdbResponse> response = call.execute();
                        if (response.isSuccessful() && response.body() != null) {
                            List<ItemSalvo> convertidos = converter(response.body());
                            for (ItemSalvo r : convertidos) {
                                if (!idsJaSalvos.contains(r.getTmdbId()) && !contemItem(recomendadosFinais, r.getTmdbId())) {
                                    recomendadosFinais.add(r);
                                    if (recomendadosFinais.size() >= 10) break;
                                }
                            }
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                    if (recomendadosFinais.size() >= 10) break;
                }

                main.post(() -> {
                    if (!recomendadosFinais.isEmpty()) {
                        resultado.onSucesso(recomendadosFinais);
                    } else {
                        emAlta(resultado);
                    }
                });

            } catch (Exception e) {
                main.post(() -> resultado.onErro("Não foi possível carregar recomendações."));
            }
        });
    }

    private boolean contemItem(List<ItemSalvo> lista, int tmdbId) {
        for (ItemSalvo item : lista) {
            if (item.getTmdbId() == tmdbId) return true;
        }
        return false;
    }

    public void buscarTrailerKey(int tmdbId, String tipo, Resultado<String> resultado) {
        if (!chaveConfigurada(resultado)) return;
        Call<TmdbVideoResponse> call = ItemSalvo.TIPO_SERIE.equals(tipo)
                ? api.buscarVideosSerie(tmdbId, BuildConfig.TMDB_API_KEY, IDIOMA)
                : api.buscarVideosFilme(tmdbId, BuildConfig.TMDB_API_KEY, IDIOMA);

        call.enqueue(new Callback<TmdbVideoResponse>() {
            @Override
            public void onResponse(Call<TmdbVideoResponse> call, Response<TmdbVideoResponse> resposta) {
                if (resposta.isSuccessful() && resposta.body() != null && resposta.body().getResults() != null) {
                    for (TmdbVideoResult v : resposta.body().getResults()) {
                        if ("YouTube".equalsIgnoreCase(v.getSite()) &&
                                ("Trailer".equalsIgnoreCase(v.getType()) || "Teaser".equalsIgnoreCase(v.getType()))) {
                            resultado.onSucesso(v.getKey());
                            return;
                        }
                    }
                    for (TmdbVideoResult v : resposta.body().getResults()) {
                        if ("YouTube".equalsIgnoreCase(v.getSite()) && v.getKey() != null) {
                            resultado.onSucesso(v.getKey());
                            return;
                        }
                    }
                }
                resultado.onErro("Nenhum trailer disponível.");
            }

            @Override
            public void onFailure(Call<TmdbVideoResponse> call, Throwable t) {
                resultado.onErro("Erro ao carregar o trailer.");
            }
        });
    }

    private boolean chaveConfigurada(Resultado<?> resultado) {
        if (BuildConfig.TMDB_API_KEY == null || BuildConfig.TMDB_API_KEY.isEmpty()) {
            resultado.onErro("Chave do TMDB não configurada. Adicione TMDB_API_KEY ao local.properties.");
            return false;
        }
        return true;
    }

    private Callback<TmdbResponse> callback(Resultado<List<ItemSalvo>> resultado) {
        return new Callback<TmdbResponse>() {
            @Override
            public void onResponse(Call<TmdbResponse> call, Response<TmdbResponse> resposta) {
                if (resposta.isSuccessful() && resposta.body() != null) {
                    resultado.onSucesso(converter(resposta.body()));
                } else if (resposta.code() == 401) {
                    resultado.onErro("Chave da API do TMDB inválida.");
                } else {
                    resultado.onErro("Erro ao consultar a API (código " + resposta.code() + ").");
                }
            }

            @Override
            public void onFailure(Call<TmdbResponse> call, Throwable t) {
                resultado.onErro("Sem conexão com a internet. Sua lista salva continua disponível.");
            }
        };
    }

    private List<ItemSalvo> converter(TmdbResponse resposta) {
        List<ItemSalvo> itens = new ArrayList<>();
        if (resposta.getResults() != null) {
            for (TmdbResult r : resposta.getResults()) {
                if (r.ehFilmeOuSerie()) {
                    itens.add(r.paraItem());
                }
            }
        }
        return itens;
    }

    // ---------------------------------------------------------------- Room (CRUD)

    /** READ: lista reativa dos itens do usuário em determinado status. */
    public LiveData<List<ItemSalvo>> listarPorStatus(String userId, String status) {
        return dao.listarPorStatus(userId, status);
    }

    /** READ: busca um título já salvo pelo usuário (retorna null se não existir). */
    public void buscarSalvo(String userId, int tmdbId, String tipo, Resultado<ItemSalvo> resultado) {
        io.execute(() -> {
            try {
                ItemSalvo salvo = dao.buscar(userId, tmdbId, tipo);
                main.post(() -> resultado.onSucesso(salvo));
            } catch (Exception e) {
                main.post(() -> resultado.onErro("Erro ao ler o banco de dados."));
            }
        });
    }

    /** CREATE / UPDATE: grava o item respeitando as regras de negócio. */
    public void salvar(ItemSalvo item, Resultado<ItemSalvo> resultado) {
        if (item.getUserId().isEmpty()) {
            resultado.onErro("Usuário não autenticado.");
            return;
        }
        if (!StatusItem.valido(item.getStatus())) {
            resultado.onErro("Status inválido.");
            return;
        }
        if (item.getNotaPessoal() < 0 || item.getNotaPessoal() > 10) {
            resultado.onErro("A nota deve estar entre 0 e 10.");
            return;
        }
        io.execute(() -> {
            try {
                if (item.getId() == 0) {
                    // Regra: um título só pode ser salvo uma vez por usuário
                    ItemSalvo existente = dao.buscar(item.getUserId(), item.getTmdbId(), item.getTipo());
                    if (existente != null) {
                        item.setId(existente.getId());
                        item.setDataAdicao(existente.getDataAdicao());
                    }
                }
                if (item.getId() == 0) {
                    item.setDataAdicao(System.currentTimeMillis());
                    item.setId(dao.inserir(item));
                } else {
                    dao.atualizar(item);
                }
                main.post(() -> resultado.onSucesso(item));
            } catch (Exception e) {
                main.post(() -> resultado.onErro("Não foi possível salvar: " + e.getMessage()));
            }
        });
    }

    /** DELETE: remove o item da lista do usuário. */
    public void remover(ItemSalvo item, Runnable aoConcluir) {
        io.execute(() -> {
            dao.remover(item);
            main.post(aoConcluir);
        });
    }
}
