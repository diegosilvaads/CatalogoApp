package com.projeto.catalogo.model;

import java.io.Serializable;

/** Modelo representando um cinema para exibição no Mapa Interativo e BottomSheet. */
public class Cinema implements Serializable {

    private String id;
    private String nome;
    private String endereco;
    private double latitude;
    private double longitude;
    private double distanciaKm;
    private double nota;
    private boolean abertoAgora;
    private String telefone;
    private String website;

    public Cinema() {
    }

    public Cinema(String id, String nome, String endereco, double latitude, double longitude, double nota, boolean abertoAgora) {
        this.id = id;
        this.nome = nome;
        this.endereco = endereco;
        this.latitude = latitude;
        this.longitude = longitude;
        this.nota = nota;
        this.abertoAgora = abertoAgora;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getEndereco() {
        return endereco;
    }

    public void setEndereco(String endereco) {
        this.endereco = endereco;
    }

    public double getLatitude() {
        return latitude;
    }

    public void setLatitude(double latitude) {
        this.latitude = latitude;
    }

    public double getLongitude() {
        return longitude;
    }

    public void setLongitude(double longitude) {
        this.longitude = longitude;
    }

    public double getDistanciaKm() {
        return distanciaKm;
    }

    public void setDistanciaKm(double distanciaKm) {
        this.distanciaKm = distanciaKm;
    }

    public double getNota() {
        return nota;
    }

    public void setNota(double nota) {
        this.nota = nota;
    }

    public boolean isAbertoAgora() {
        return abertoAgora;
    }

    public void setAbertoAgora(boolean abertoAgora) {
        this.abertoAgora = abertoAgora;
    }

    public String getTelefone() {
        return telefone;
    }

    public void setTelefone(String telefone) {
        this.telefone = telefone;
    }

    public String getWebsite() {
        return website;
    }

    public void setWebsite(String website) {
        this.website = website;
    }
}
