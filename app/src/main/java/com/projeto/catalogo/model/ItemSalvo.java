package com.projeto.catalogo.model;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.Index;
import androidx.room.PrimaryKey;

import java.io.Serializable;

/**
 * Título (filme, série ou jogo) salvo na lista de um usuário.
 * Também é usado como modelo de exibição para resultados das APIs (id = 0, status = null).
 * A combinação (userId, tmdbId, tipo) é única: não há títulos duplicados por usuário.
 */
@Entity(tableName = "itens",
        indices = {@Index(value = {"userId", "tmdbId", "tipo"}, unique = true)})
public class ItemSalvo implements Serializable {

    public static final String TIPO_FILME = "movie";
    public static final String TIPO_SERIE = "tv";
    public static final String TIPO_JOGO = "game";

    @PrimaryKey(autoGenerate = true)
    private long id;

    @NonNull
    private String userId = "";
    private int tmdbId;
    private String tipo;
    private String titulo;
    private String posterUrl;
    private String sinopse;
    private String ano;
    private double notaTmdb;

    private String status;       // FAVORITO, QUERO_VER, ASSISTIDO (null se ainda não salvo)
    private float notaPessoal;   // 0 a 10
    private String comentario;
    private String tagSensacao;  // Reação emocional no Termômetro (ex: "🤯 Explodiu a cabeça")
    private String vistoComQuem; // Diário Afetivo: nome ou ID do amigo
    private String vistoOnde;    // Diário Afetivo: Casa, Cinema, Co-op, Viagem
    private long dataAdicao;

    public ItemSalvo() {
    }

    public String getTipoRotulo() {
        if (TIPO_JOGO.equals(tipo)) return "Jogo";
        if (TIPO_SERIE.equals(tipo)) return "Série";
        return "Filme";
    }

    public boolean estaSalvo() {
        return id != 0 && status != null;
    }

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    @NonNull
    public String getUserId() { return userId; }
    public void setUserId(@NonNull String userId) { this.userId = userId; }

    public int getTmdbId() { return tmdbId; }
    public void setTmdbId(int tmdbId) { this.tmdbId = tmdbId; }

    public String getTipo() { return tipo; }
    public void setTipo(String tipo) { this.tipo = tipo; }

    public String getTitulo() { return titulo; }
    public void setTitulo(String titulo) { this.titulo = titulo; }

    public String getPosterUrl() { return posterUrl; }
    public void setPosterUrl(String posterUrl) { this.posterUrl = posterUrl; }

    public String getSinopse() { return sinopse; }
    public void setSinopse(String sinopse) { this.sinopse = sinopse; }

    public String getAno() { return ano; }
    public void setAno(String ano) { this.ano = ano; }

    public double getNotaTmdb() { return notaTmdb; }
    public void setNotaTmdb(double notaTmdb) { this.notaTmdb = notaTmdb; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public float getNotaPessoal() { return notaPessoal; }
    public void setNotaPessoal(float notaPessoal) { this.notaPessoal = notaPessoal; }

    public String getComentario() { return comentario; }
    public void setComentario(String comentario) { this.comentario = comentario; }

    public String getTagSensacao() { return tagSensacao; }
    public void setTagSensacao(String tagSensacao) { this.tagSensacao = tagSensacao; }

    public String getVistoComQuem() { return vistoComQuem; }
    public void setVistoComQuem(String vistoComQuem) { this.vistoComQuem = vistoComQuem; }

    public String getVistoOnde() { return vistoOnde; }
    public void setVistoOnde(String vistoOnde) { this.vistoOnde = vistoOnde; }

    public long getDataAdicao() { return dataAdicao; }
    public void setDataAdicao(long dataAdicao) { this.dataAdicao = dataAdicao; }
}
