package com.smartkos.entity;

import java.util.ArrayList;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;

@Entity
@Table(name = "kamar")
@Inheritance(strategy = InheritanceType.JOINED)
@DiscriminatorColumn(name = "tipe_kamar", discriminatorType = DiscriminatorType.STRING, length = 20)
public abstract class Kamar {
    @Id
    @Column(name = "nomor_kamar", length = 20)
    private String nomorKamar;

    @Column(nullable = false)
    private int kapasitas;

    @Column(name = "harga_dasar", nullable = false)
    private double hargaDasar;

    @Column(name = "status_terisi", nullable = false)
    private boolean statusTerisi;

    @OneToMany(mappedBy = "kamar", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    @OrderBy("kodeFasilitas ASC")
    private List<Fasilitas> daftarFasilitas = new ArrayList<>();

    protected Kamar() {
    }

    protected Kamar(String nomorKamar, int kapasitas, double hargaDasar, boolean statusTerisi) {
        this.nomorKamar = nomorKamar;
        this.kapasitas = kapasitas;
        this.hargaDasar = hargaDasar;
        this.statusTerisi = statusTerisi;
    }

    public void tambahFasilitas(Fasilitas fasilitas) {
        if (fasilitas == null) return;
        fasilitas.setKamar(this);
        daftarFasilitas.add(fasilitas);
    }

    public abstract double hitungTotalHargaSewa();

    public double getTotalHargaSewa() {
        return hitungTotalHargaSewa();
    }

    @JsonProperty("tipeKamar")
    public String getTipeKamar() {
        return this instanceof KamarVIP ? "VIP" : "REGULER";
    }

    public String getNomorKamar() { return nomorKamar; }
    public void setNomorKamar(String nomorKamar) { this.nomorKamar = nomorKamar; }

    public int getKapasitas() { return kapasitas; }
    public void setKapasitas(Integer kapasitas) { this.kapasitas = kapasitas == null ? 1 : kapasitas; }

    public double getHargaDasar() { return hargaDasar; }
    public void setHargaDasar(double hargaDasar) { this.hargaDasar = hargaDasar; }

    public boolean isStatusTerisi() { return statusTerisi; }
    public void setStatusTerisi(boolean statusTerisi) { this.statusTerisi = statusTerisi; }

    public List<Fasilitas> getDaftarFasilitas() { return daftarFasilitas; }
    public void setDaftarFasilitas(List<Fasilitas> daftarFasilitas) {
        this.daftarFasilitas.clear();
        if (daftarFasilitas != null) {
            daftarFasilitas.forEach(this::tambahFasilitas);
        }
    }
}
