package com.smartkos.entity;

public class KamarReguler extends Kamar {
    private double biayaKebersihan;
    private double biayaAir;
    private double biayaWifiReguler;

    // Constructeur
    public KamarReguler(String nomorKamar, int kapasitas, double hargaDasar, boolean statusTerisi,
            double biayaKebersihan,
            double biayaAir, double biayaWifiReguler) {
        super(nomorKamar, kapasitas, hargaDasar, statusTerisi);
        this.biayaKebersihan = biayaKebersihan;
        this.biayaAir = biayaAir;
        this.biayaWifiReguler = biayaWifiReguler;
    }

    // Overloaded constructor for default values
    public KamarReguler(String nomorKamar, double biayaKebersihan, double biayaAir, double biayaWifiReguler) {
        this(nomorKamar, 1, 1100000.0, false, biayaKebersihan, biayaAir, biayaWifiReguler);
    }

    public KamarReguler(String nomorKamar, boolean statusTerisi) {
        this(nomorKamar, 1, 1100000.0, statusTerisi, 50000.0, 30000.0, 20000.0);
    }

    public KamarReguler(String nomorKamar) {
        this(nomorKamar, 1, 1100000.0, false, 50000.0, 30000.0, 20000.0);
    }

    // Redéfinition (Override) de la méthode abstraite
    @Override
    public double hitungTotalHargaSewa() {
        if (this.getKapasitas() < 1) {
            System.out.println("Kapasitas tidak valid alias kamar dengan kapasitas di bawah 1 tidak bisa ditempati");
            return -1;
        }

        double totalBiayaEkstra = this.biayaKebersihan + this.biayaAir + this.biayaWifiReguler;
        double totalBiayaDasar = this.getHargaDasar() * this.getKapasitas();

        if (this.getKapasitas() == 1) {
            return totalBiayaDasar + totalBiayaEkstra;
        }
        return (totalBiayaDasar * 0.75) + totalBiayaEkstra;
    }

    // --- Getter et Setter ---
    public double getBiayaKebersihan() {
        return biayaKebersihan;
    }

    public void setBiayaKebersihan(double biayaKebersihan) {
        this.biayaKebersihan = biayaKebersihan;
    }

    public double getBiayaAir() {
        return biayaAir;
    }

    public void setBiayaAir(double biayaAir) {
        this.biayaAir = biayaAir;
    }

    public double getBiayaWifiReguler() {
        return biayaWifiReguler;
    }

    public void setBiayaWifiReguler(double biayaWifiReguler) {
        this.biayaWifiReguler = biayaWifiReguler;
    }
}