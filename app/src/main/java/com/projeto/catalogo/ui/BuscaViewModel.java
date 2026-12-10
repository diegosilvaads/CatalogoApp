package com.projeto.catalogo.ui;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.projeto.catalogo.R;
import com.projeto.catalogo.data.ItemRepository;
import com.projeto.catalogo.model.ItemSalvo;

import java.util.ArrayList;
import java.util.List;

public class BuscaViewModel extends AndroidViewModel {

    private final ItemRepository repositorio;
    private final MutableLiveData<List<ItemSalvo>> resultados = new MutableLiveData<>(new ArrayList<>());
    private final MutableLiveData<List<ItemSalvo>> recomendados = new MutableLiveData<>(new ArrayList<>());
    private final MutableLiveData<Boolean> carregando = new MutableLiveData<>(false);
    private final MutableLiveData<String> mensagem = new MutableLiveData<>(null);
    private final MutableLiveData<String> tituloSecao = new MutableLiveData<>();

    public BuscaViewModel(@NonNull Application application) {
        super(application);
        repositorio = ItemRepository.getInstance(application);
        carregarEmAlta();
    }

    public LiveData<List<ItemSalvo>> getResultados() { return resultados; }
    public LiveData<List<ItemSalvo>> getRecomendados() { return recomendados; }
    public LiveData<Boolean> getCarregando() { return carregando; }
    public LiveData<String> getMensagem() { return mensagem; }
    public LiveData<String> getTituloSecao() { return tituloSecao; }

    public void carregarEmAlta() {
        tituloSecao.setValue(getApplication().getString(R.string.secao_em_alta));
        executar(null);
    }

    public void carregarRecomendados(String userId) {
        if (userId == null || userId.isEmpty()) return;
        repositorio.buscarRecomendados(userId, new ItemRepository.Resultado<List<ItemSalvo>>() {
            @Override
            public void onSucesso(List<ItemSalvo> dado) {
                recomendados.setValue(dado);
            }

            @Override
            public void onErro(String mensagem) {
                // Silencioso ou fallback
            }
        });
    }

    public void buscar(String texto) {
        String termo = texto == null ? "" : texto.trim();
        if (termo.isEmpty()) {
            carregarEmAlta();
            return;
        }
        tituloSecao.setValue(getApplication().getString(R.string.secao_resultados));
        executar(termo);
    }

    private void executar(String termo) {
        carregando.setValue(true);
        mensagem.setValue(null);
        ItemRepository.Resultado<List<ItemSalvo>> callback = new ItemRepository.Resultado<List<ItemSalvo>>() {
            @Override
            public void onSucesso(List<ItemSalvo> dado) {
                carregando.setValue(false);
                resultados.setValue(dado);
                mensagem.setValue(dado.isEmpty() ? "Nenhum resultado encontrado." : null);
            }

            @Override
            public void onErro(String erro) {
                carregando.setValue(false);
                resultados.setValue(new ArrayList<>());
                mensagem.setValue(erro);
            }
        };
        if (termo == null) {
            repositorio.emAlta(callback);
        } else {
            repositorio.buscar(termo, callback);
        }
    }
}
