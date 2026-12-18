package app_SmartKos.kamar;

public class KamarReguler extends Kamar {
    private double biayaKebersihan;

    // Constructeur
    public KamarReguler(String nomorKamar, double hargaDasar, boolean statusTerisi, double biayaKebersihan) {
        super(nomorKamar, hargaDasar, statusTerisi);
        this.biayaKebersihan = biayaKebersihan;
    }

    // Redéfinition (Override) de la méthode abstraite
    @Override
    public double hitungTotalHargaSewa() {
        return getHargaDasar() + this.biayaKebersihan;
    }

    // --- Getter et Setter ---
    public double getBiayaKebersihan() {
        return biayaKebersihan;
    }

    public void setBiayaKebersihan(double biayaKebersihan) {
        this.biayaKebersihan = biayaKebersihan;
    }
}