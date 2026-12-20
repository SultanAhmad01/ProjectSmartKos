package com.smartkos.entity;

public class KontrakSewa {

    // Atribut (Encapsulation)
    private String idKontrak;
    private PenghuniKos penghuni;
    private Kamar kamar;
    private String tanggalMulai;
    private int durasiBulan;
    private boolean aktif;

    // Constructor
    public KontrakSewa(
            String idKontrak,
            PenghuniKos penghuni,
            Kamar kamar,
            String tanggalMulai,
            int durasiBulan,
            boolean aktif) {

        this.idKontrak = idKontrak;
        this.penghuni = penghuni;
        this.kamar = kamar;
        this.tanggalMulai = tanggalMulai;
        this.durasiBulan = durasiBulan;
        this.aktif = aktif;
    }

    // Menghitung estimasi total kontrak
    public double hitungEstimasiTotalKontrak() {
        return kamar.hitungTotalHargaSewa() * durasiBulan;
    }


    // Helper Getter
    public double getEstimasiTotalKontrak() {
        return hitungEstimasiTotalKontrak();
    }


    // Mengakhiri kontrak
    public void akhiriKontrak() {
        this.aktif = false;
    }

    // Getter dan Setter
    public String getIdKontrak() {
        return idKontrak;
    }

    public void setIdKontrak(String idKontrak) {
        this.idKontrak = idKontrak;
    }

    public PenghuniKos getPenghuni() {
        return penghuni;
    }

    public void setPenghuni(PenghuniKos penghuni) {
        this.penghuni = penghuni;
    }

    public Kamar getKamar() {
        return kamar;
    }

    public void setKamar(Kamar kamar) {
        this.kamar = kamar;
    }

    public String getTanggalMulai() {
        return tanggalMulai;
    }

    public void setTanggalMulai(String tanggalMulai) {
        this.tanggalMulai = tanggalMulai;
    }

    public int getDurasiBulan() {
        return durasiBulan;
    }

    public void setDurasiBulan(int durasiBulan) {
        this.durasiBulan = durasiBulan;
    }

    public boolean isAktif() {
        return aktif;
    }

    public void setAktif(boolean aktif) {
        this.aktif = aktif;
    }
}
