package com.smartkos.entity;

public class Keluhan {

    // Atribut (Encapsulation)
    private String idKeluhan;
    private PenghuniKos pelapor;
    private String nomorKamar;
    private String deskripsi;
    private String statusPerbaikan;

    // Constructor
    public Keluhan(
            String idKeluhan,
            PenghuniKos pelapor,
            String nomorKamar,
            String deskripsi,
            String statusPerbaikan) {

        this.idKeluhan = idKeluhan;
        this.pelapor = pelapor;
        this.nomorKamar = nomorKamar;
        this.deskripsi = deskripsi;
        this.statusPerbaikan = statusPerbaikan;
    }

    // Memperbarui status keluhan
    public void updateStatus(String statusBaru) {
        this.statusPerbaikan = statusBaru;
    }

    // Menampilkan ringkasan keluhan
    public String getRingkasanKeluhan() {
        String nikPelapor = (pelapor != null) ? pelapor.getNik() : "-";
        return "ID Keluhan      : " + idKeluhan +
                "\nPelapor         : " + nikPelapor +
                "\nNomor Kamar     : " + nomorKamar +
                "\nDeskripsi       : " + deskripsi +
                "\nStatus Perbaikan: " + statusPerbaikan + "\n";
    }

    // Getter dan Setter
    public String getIdKeluhan() {
        return idKeluhan;
    }

    public void setIdKeluhan(String idKeluhan) {
        this.idKeluhan = idKeluhan;
    }

    public PenghuniKos getPelapor() {
        return pelapor;
    }

    public void setPelapor(PenghuniKos pelapor) {
        this.pelapor = pelapor;
    }

    public String getNomorKamar() {
        return nomorKamar;
    }

    public void setNomorKamar(String nomorKamar) {
        this.nomorKamar = nomorKamar;
    }

    public String getDeskripsi() {
        return deskripsi;
    }

    public void setDeskripsi(String deskripsi) {
        this.deskripsi = deskripsi;
    }

    public String getStatusPerbaikan() {
        return statusPerbaikan;
    }

    public void setStatusPerbaikan(String statusPerbaikan) {
        this.statusPerbaikan = statusPerbaikan;
    }
}
