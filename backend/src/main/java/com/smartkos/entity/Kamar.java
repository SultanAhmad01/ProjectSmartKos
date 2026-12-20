package com.smartkos.entity;

import java.util.ArrayList;

public abstract class Kamar {
    // Attributs privés comme spécifié dans le tableau
    private String nomorKamar;
    private int kapasitas;
    private double hargaDasar;
    private boolean statusTerisi;
    private ArrayList<String> daftarFasilitas;

    // Constructeur
    public Kamar(String nomorKamar, int kapasitas, double hargaDasar, boolean statusTerisi) {
        this.nomorKamar = nomorKamar;
        this.kapasitas = kapasitas;
        this.hargaDasar = hargaDasar;
        this.statusTerisi = statusTerisi;
        this.daftarFasilitas = new ArrayList<>(); // Initialisation de la liste
    }

    // Méthode concrète
    public void tambahFasilitas(Fasilitas f) {
        this.daftarFasilitas.add(f.getNamaBarang());
    }

    // Méthode abstraite (qui sera redéfinie par les classes enfants)
    public abstract double hitungTotalHargaSewa();
    
    
    // Helper Getter
    public double getTotalHargaSewa() {
        return hitungTotalHargaSewa();
    }
    public String getTipeKamar() {
        return (this instanceof KamarVIP) ? "VIP" : "REGULER";
    }


    // --- Getters et Setters (lengkap) ---
    public int getKapasitas() {
        return kapasitas;
    }

    public void setKapasitas(Integer kapasitas) {
        this.kapasitas = kapasitas;
    }

    public String getNomorKamar() {
        return nomorKamar;
    }

    public void setNomorKamar(String nomorKamar) {
        this.nomorKamar = nomorKamar;
    }

    public double getHargaDasar() {
        return hargaDasar;
    }

    public void setHargaDasar(double hargaDasar) {
        this.hargaDasar = hargaDasar;
    }

    public boolean isStatusTerisi() {
        return statusTerisi;
    }

    public void setStatusTerisi(boolean statusTerisi) {
        this.statusTerisi = statusTerisi;
    }

    public ArrayList<String> getDaftarFasilitas() {
        return daftarFasilitas;
    }

    public void setDaftarFasilitas(ArrayList<String> daftarFasilitas) {
        this.daftarFasilitas = daftarFasilitas;
    }
}