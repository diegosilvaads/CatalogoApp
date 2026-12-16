package com.projeto.catalogo.data.remote.rawg;

import com.google.gson.annotations.SerializedName;
import com.projeto.catalogo.model.ItemSalvo;

import java.util.List;

public class RawgGameResult {

    private int id;
    private String name;

    @SerializedName("background_image")
    private String backgroundImage;

    private String released;
    private double rating;
    private int metacritic;
    private int playtime;

    private List<PlatformWrapper> platforms;

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getBackgroundImage() {
        return backgroundImage;
    }

    public String getReleased() {
        return released;
    }

    public double getRating() {
        return rating;
    }

    public int getMetacritic() {
        return metacritic;
    }

    public int getPlaytime() {
        return playtime;
    }

    public String getAno() {
        if (released != null && released.length() >= 4) {
            return released.substring(0, 4);
        }
        return "";
    }

    public ItemSalvo paraItemSalvo() {
        ItemSalvo item = new ItemSalvo();
        item.setTmdbId(id);
        item.setTipo(ItemSalvo.TIPO_JOGO);
        item.setTitulo(name != null ? name : "");
        item.setPosterUrl(backgroundImage != null ? backgroundImage : "");
        item.setAno(getAno());
        item.setNotaTmdb(rating * 2.0); // RAWG é de 0 a 5 -> converte para 0 a 10
        item.setSinopse("Jogo listado na RAWG Video Games Database. Metacritic: " + (metacritic > 0 ? metacritic : "N/A") + ". Tempo estimado: " + (playtime > 0 ? playtime + " horas" : "N/A"));
        return item;
    }

    public static class PlatformWrapper {
        private Platform platform;

        public Platform getPlatform() {
            return platform;
        }
    }

    public static class Platform {
        private int id;
        private String name;

        public String getName() {
            return name;
        }
    }
}
