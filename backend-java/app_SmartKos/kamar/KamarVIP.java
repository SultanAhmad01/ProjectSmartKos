package app_SmartKos.kamar;

public class KamarVIP extends Kamar {
    private double biayaListrikAC;
    private double biayaWiFiPrioritas;

    // Constructeur
    public KamarVIP(String nomorKamar, double hargaDasar, boolean statusTerisi, double biayaListrikAC,
            double biayaWiFiPrioritas) {
        super(nomorKamar, hargaDasar, statusTerisi);
        this.biayaListrikAC = biayaListrikAC;
        this.biayaWiFiPrioritas = biayaWiFiPrioritas;
    }

    // Redéfinition (Override) de la méthode abstraite
    @Override
    public double hitungTotalHargaSewa() {
        return getHargaDasar() + this.biayaListrikAC + this.biayaWiFiPrioritas;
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
}