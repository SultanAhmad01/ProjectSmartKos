package app_SmartKos.pembayaran;

public class TransaksiPembayaran implements IPembayaran {
    private String idTransaksi;
    private Tagihan tagihan;
    private String tanggalBayar;
    private String metodeBayar;

    public TransaksiPembayaran() {
    }

    public TransaksiPembayaran(String idTransaksi, Tagihan tagihan, String tanggalBayar, String metodeBayar) {
        this.idTransaksi = idTransaksi;
        this.tagihan = tagihan;
        this.tanggalBayar = tanggalBayar;
        this.metodeBayar = metodeBayar;
    }

    @Override
    public boolean prosesBayar(double jumlah) {
        if (tagihan == null) {
            return false;
        }
        double totalWajibBayar = tagihan.hitungTotal();
        if (jumlah >= totalWajibBayar) {
            tagihan.setStatusLunas(true);
            return true;
        }
        return false;
    }

    @Override
    public String cetakStruk() {
        String idTag = (tagihan != null) ? tagihan.getIdTagihan() : "-";
        String bulan = (tagihan != null) ? tagihan.getBulanTagihan() : "-";
        double total = (tagihan != null) ? tagihan.hitungTotal() : 0.0;
        String status = (tagihan != null && tagihan.isStatusLunas()) ? "LUNAS" : "BELUM LUNAS";

        return "=== STRUK PEMBAYARAN KOS ===\n"
                + "ID Transaksi : " + idTransaksi + "\n"
                + "Tanggal Bayar: " + tanggalBayar + "\n"
                + "Metode Bayar : " + metodeBayar + "\n"
                + "ID Tagihan   : " + idTag + "\n"
                + "Bulan        : " + bulan + "\n"
                + "Total Bayar  : Rp" + total + "\n"
                + "Status       : " + status;
    }

    // Getter & Setter
    public String getIdTransaksi() {
        return idTransaksi;
    }

    public void setIdTransaksi(String idTransaksi) {
        this.idTransaksi = idTransaksi;
    }

    public Tagihan getTagihan() {
        return tagihan;
    }

    public void setTagihan(Tagihan tagihan) {
        this.tagihan = tagihan;
    }

    public String getTanggalBayar() {
        return tanggalBayar;
    }

    public void setTanggalBayar(String tanggalBayar) {
        this.tanggalBayar = tanggalBayar;
    }

    public String getMetodeBayar() {
        return metodeBayar;
    }

    public void setMetodeBayar(String metodeBayar) {
        this.metodeBayar = metodeBayar;
    }
}