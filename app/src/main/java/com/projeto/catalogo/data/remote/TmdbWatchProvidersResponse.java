package com.projeto.catalogo.data.remote;

import com.google.gson.annotations.SerializedName;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;

public class TmdbWatchProvidersResponse {

    private Map<String, RegionProviders> results;

    public RegionProviders getBR() {
        if (results != null && results.containsKey("BR")) {
            return results.get("BR");
        }
        return null;
    }

    public static class RegionProviders {
        private List<TmdbProvider> flatrate;
        private List<TmdbProvider> rent;
        private List<TmdbProvider> buy;

        public List<TmdbProvider> getFlatrate() {
            return flatrate != null ? flatrate : new ArrayList<>();
        }

        public List<TmdbProvider> getRent() {
            return rent != null ? rent : new ArrayList<>();
        }

        public List<TmdbProvider> getBuy() {
            return buy != null ? buy : new ArrayList<>();
        }

        public List<TmdbProvider> getTodosUnicos() {
            List<TmdbProvider> todos = new ArrayList<>();
            SetIds ids = new SetIds();

            if (flatrate != null) {
                for (TmdbProvider p : flatrate) {
                    if (ids.add(p.getProviderId())) todos.add(p);
                }
            }
            if (rent != null) {
                for (TmdbProvider p : rent) {
                    if (ids.add(p.getProviderId())) todos.add(p);
                }
            }
            if (buy != null) {
                for (TmdbProvider p : buy) {
                    if (ids.add(p.getProviderId())) todos.add(p);
                }
            }
            return todos;
        }
    }

    private static class SetIds extends HashSet<Integer> {
    }
}
