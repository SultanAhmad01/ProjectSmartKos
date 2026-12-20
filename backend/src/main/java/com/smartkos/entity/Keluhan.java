package com.smartkos.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "keluhan")
public class Keluhan {
    @Id
    @Column(name = "id_keluhan", length = 40)
    private String idKeluhan;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "id_pelapor", nullable = false)
    private PenghuniKos pelapor;

    @Column(name = "nomor_kamar", nullable = false, length = 20)
    private String nomorKamar;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String deskripsi;

    @Column(name = "status_perbaikan", nullable = false, length = 60)
    private String statusPerbaikan;

    protected Keluhan() {
    }

    public Keluhan(String idKeluhan, PenghuniKos pelapor, String nomorKamar,
            String deskripsi, String statusPerbaikan) {
        this.idKeluhan = idKeluhan;
        this.pelapor = pelapor;
        this.nomorKamar = nomorKamar;
        this.deskripsi = deskripsi;
        this.statusPerbaikan = statusPerbaikan;
    }

    public void updateStatus(String statusBaru) {
        if (statusBaru == null || statusBaru.isBlank()) {
            throw new IllegalArgumentException("Status keluhan wajib diisi.");
        }
        this.statusPerbaikan = statusBaru;
    }

    public String getRingkasanKeluhan() {
        return "ID Keluhan: " + idKeluhan + "\nPelapor: "
                + (pelapor == null ? "-" : pelapor.getNik())
                + "\nNomor Kamar: " + nomorKamar
                + "\nDeskripsi: " + deskripsi
                + "\nStatus: " + statusPerbaikan;
    }

    public String getIdKeluhan() { return idKeluhan; }
    public void setIdKeluhan(String value) { idKeluhan = value; }
    public PenghuniKos getPelapor() { return pelapor; }
    public void setPelapor(PenghuniKos value) { pelapor = value; }
    public String getNomorKamar() { return nomorKamar; }
    public void setNomorKamar(String value) { nomorKamar = value; }
    public String getDeskripsi() { return deskripsi; }
    public void setDeskripsi(String value) { deskripsi = value; }
    public String getStatusPerbaikan() { return statusPerbaikan; }
    public void setStatusPerbaikan(String value) { statusPerbaikan = value; }
}
