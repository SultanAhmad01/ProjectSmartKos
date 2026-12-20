package com.smartkos.entity;

public class Tagihan {
    private String idTagihan;
    private String namaPenghuni;
    private String nikPenghuni;
    private String bulanTagihan;
    private double nominal;
    private double denda;
    private boolean statusLunas;

    public Tagihan() {
    }

    public Tagihan(String idTagihan, String namaPenghuni, String nikPenghuni, String bulanTagihan, double nominal,
            double denda,
            boolean statusLunas) {
        this.idTagihan = idTagihan;
        this.namaPenghuni = namaPenghuni;
        this.nikPenghuni = nikPenghuni;
        this.bulanTagihan = bulanTagihan;
        this.nominal = nominal;
        this.denda = denda;
        this.statusLunas = statusLunas;
    }

    // Overloading 1: hitung total tanpa diskon
    public double hitungTotal() {
        return nominal + denda;
    }

    // Overloading 2: hitung total dengan potongan diskon
    public double hitungTotal(double diskon) {
        double total = (nominal + denda) - diskon;
        return Math.max(total, 0.0);
    }

    
    // Helper Getter
    public double getTotalTagihan() {
        return hitungTotal();
    }


    // Getter & Setter
    public String getIdTagihan() {
        return idTagihan;
    }

    public void setIdTagihan(String idTagihan) {
        this.idTagihan = idTagihan;
    }

    public String getNamaPenghuni() {
        return namaPenghuni;
    }

    public void setNamaPenghuni(String namaPenghuni) {
        this.namaPenghuni = namaPenghuni;
    }

    public String getNikPenghuni() {
        return nikPenghuni;
    }

    public void setNikPenghuni(String nikPenghuni) {
        this.nikPenghuni = nikPenghuni;
    }

    public String getBulanTagihan() {
        return bulanTagihan;
    }

    public void setBulanTagihan(String bulanTagihan) {
        this.bulanTagihan = bulanTagihan;
    }

    public double getNominal() {
        return nominal;
    }

    public void setNominal(double nominal) {
        this.nominal = nominal;
    }

    public double getDenda() {
        return denda;
    }

    public void setDenda(double denda) {
        this.denda = denda;
    }

    public boolean isStatusLunas() {
        return statusLunas;
    }

    public void setStatusLunas(boolean statusLunas) {
        this.statusLunas = statusLunas;
    }
}