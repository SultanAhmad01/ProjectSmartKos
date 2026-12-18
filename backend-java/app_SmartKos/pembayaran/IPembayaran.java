package app_SmartKos.pembayaran;

public interface IPembayaran {
    boolean prosesBayar(double jumlah);

    String cetakStruk();
}