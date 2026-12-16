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
                        if (response.isSuccessful() && response.body() != null && response.body().getResults() != null) {
                            List<ItemSalvo> itens = new ArrayList<>();
                            for (RawgGameResult g : response.body().getResults()) {
                                itens.add(g.paraItemSalvo());
                            }
                            resultado.onSucesso(itens);
                        } else {
                            resultado.onErro("Erro ao carregar jogos da RAWG API.");
                        }
                    }

                    @Override
                    public void onFailure(Call<RawgResponse> call, Throwable t) {
                        resultado.onErro("Sem conexão para carregar jogos.");
                    }
                });
    }

    public void buscarJogos(String texto, Resultado<List<ItemSalvo>> resultado) {
        RawgClient.getApi().buscarJogos(texto, RawgClient.RAWG_KEY, 20)
                .enqueue(new Callback<RawgResponse>() {
                    @Override
                    public void onResponse(Call<RawgResponse> call, Response<RawgResponse> response) {
                        if (response.isSuccessful() && response.body() != null && response.body().getResults() != null) {
                            List<ItemSalvo> itens = new ArrayList<>();
                            for (RawgGameResult g : response.body().getResults()) {
                                itens.add(g.paraItemSalvo());
                            }
                            resultado.onSucesso(itens);
                        } else {
                            resultado.onErro("Nenhum jogo encontrado.");
                        }
                    }

                    @Override
                    public void onFailure(Call<RawgResponse> call, Throwable t) {
                        resultado.onErro("Erro ao buscar jogos.");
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
