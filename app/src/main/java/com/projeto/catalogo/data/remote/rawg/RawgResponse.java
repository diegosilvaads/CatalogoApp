package com.projeto.catalogo.data.remote.rawg;

import java.util.List;

public class RawgResponse {

    private int count;
    private List<RawgGameResult> results;

    public int getCount() {
        return count;
    }

    public List<RawgGameResult> getResults() {
        return results;
    }
}
