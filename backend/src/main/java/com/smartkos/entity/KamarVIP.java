package com.smartkos.entity;

public class KamarVIP extends Kamar {
    private double biayaListrikAC;
    private double biayaWiFiPrioritas;
    private double biayaAir;
    private double biayaLaundry;

    // Constructeur
    public KamarVIP(String nomorKamar, int kapasitas, double hargaDasar, boolean statusTerisi,
            double biayaListrikAC, double biayaWiFiPrioritas, double biayaAir, double biayaLaundry) {
        super(nomorKamar, kapasitas, hargaDasar, statusTerisi);
        this.biayaListrikAC = biayaListrikAC;
        this.biayaWiFiPrioritas = biayaWiFiPrioritas;
        this.biayaAir = biayaAir;
        this.biayaLaundry = biayaLaundry;
    }

    // Overloaded constructor for default values
    public KamarVIP(String nomorKamar, int kapasitas, double biayaListrikAC, double biayaWiFiPrioritas, double biayaAir,
            double biayaLaundry) {
        this(nomorKamar, kapasitas, 1100000.0, false, biayaListrikAC, biayaWiFiPrioritas, biayaAir, biayaLaundry);
    }

    public KamarVIP(String nomorKamar, int kapasitas, boolean statusTerisi) {
        this(nomorKamar, kapasitas, 1100000.0, statusTerisi, 150000.0, 50000.0, 30000.0, 20000.0);
    }

    public KamarVIP(String nomorKamar, int kapasitas) {
        this(nomorKamar, kapasitas, 1100000.0, false, 150000.0, 50000.0, 30000.0, 20000.0);
    }

    // Redéfinition (Override) de la méthode abstraite
    @Override
    public double hitungTotalHargaSewa() {
        if (this.getKapasitas() < 1) {
            System.out.println("Kapasitas tidak valid alias kamar dengan kapasitas di bawah 1 tidak bisa ditempati");
            return -1;
        }

        double totalBiayaEkstra = this.biayaListrikAC + this.biayaWiFiPrioritas + this.biayaAir + this.biayaLaundry;
        double totalBiayaDasar = this.getHargaDasar() * this.getKapasitas();

        if (this.getKapasitas() == 1) {
            return totalBiayaDasar + totalBiayaEkstra;
        }
        return (totalBiayaDasar * 0.75) + totalBiayaEkstra;
    }

    // --- Getters et Setters ---
    public double getBiayaListrikAC() {
        return biayaListrikAC;
    }

    public void setBiayaListrikAC(double biayaListrikAC) {
        this.biayaListrikAC = biayaListrikAC;
    }

    public double getBiayaWiFiPrioritas() {
        return biayaWiFiPrioritas;
    }

    public void setBiayaWiFiPrioritas(double biayaWiFiPrioritas) {
        this.biayaWiFiPrioritas = biayaWiFiPrioritas;
    }

    public double getBiayaAir() {
        return biayaAir;
    }

    public void setBiayaAir(double biayaAir) {
        this.biayaAir = biayaAir;
    }

    public double getBiayaLaundry() {
        return biayaLaundry;
    }

    public void setBiayaLaundry(double biayaLaundry) {
        this.biayaLaundry = biayaLaundry;
    }
}