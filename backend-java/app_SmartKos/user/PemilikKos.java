package app_SmartKos.user;

import app_SmartKos.pembayaran.Tagihan;

public class PemilikKos extends User {
    private String namaKos, alamatKos, rekeningTujuan;

    public PemilikKos(
            String idUser, String nama, String noHp, String username, String password,
            String namaKos, String alamatKos, String rekeningTujuan) {
        super(idUser, nama, noHp, username, password);
        setNamaKos(namaKos);
        setAlamatKos(alamatKos);
        setRekeningTujuan(rekeningTujuan);
    }

    /*
     * Getter
     */
    public String getNamaKos() {
        return this.namaKos;
    }

    public String getAlamatKos() {
        return this.alamatKos;
    }

    public String getRekeningTujuan() {
        return this.rekeningTujuan;
    }

    /*
     * Setter
     */
    public void setNamaKos(String namaKos) {
        if (namaKos == null || namaKos.isBlank()) {
            throw new IllegalArgumentException("Nama Kos tidak boleh kosong!");
        }
        this.namaKos = namaKos;
    }

    public void setAlamatKos(String alamatKos) {
        if (alamatKos == null || alamatKos.isBlank()) {
            throw new IllegalArgumentException("Alamat Kos tidak boleh kosong!");
        }
        this.alamatKos = alamatKos;
    }

    public void setRekeningTujuan(String rekeningTujuan) {
        if (rekeningTujuan == null || rekeningTujuan.isBlank()) {
            throw new IllegalArgumentException("Rekening Tujuan tidak boleh kosong!");
        }
        this.rekeningTujuan = rekeningTujuan;
    }

    /*
     * Metode Lain (Sudah Override)
     */
    @Override
    public String getInfoProfil() {
        return super.getInfoProfil() + "\n" +
                String.format(
                        "%-16s: %.100s\n" +
                                "%-16s: %.100s\n" +
                                "%-16s: %.20s",

                        "Nama Kos", this.namaKos,
                        "Alamat Kos", this.alamatKos,
                        "Rekening Tujuan", this.rekeningTujuan);
    }

    @Override
    public void tampilkanMenu() {
        System.out.println("==========================================");
        System.out.println("           DASHBOARD PEMILIK KOS          ");
        System.out.println("     " + this.namaKos + " (" + getNama() + ")");
        System.out.println("==========================================");
        System.out.println("1. Lihat Profil Pemilik");
        System.out.println("2. Cek Daftar Kamar & Status Hunian");
        System.out.println("3. Validasi Pembayaran Penghuni");
        System.out.println("4. Lihat & Update Keluhan Penghuni");
        System.out.println("5. Cetak Laporan Keuangan");
        System.out.println("0. Logout");
        System.out.println("==========================================");
    }

    /*
     * Metode Lain (Hanya Untuk "PemilikKos"!)
     */
    public void validasiPembayaran() {
        System.out.println("[--VALIDASI--] Pemilik Kos: " + getNama()
                + " akan/sedang memverifikasi transfer ke rekening: " + this.rekeningTujuan);
    }

    // menggunakan objek dari "tagihan" (Overloading)
    public void validasiPembayaran(Tagihan tagihan) {
        if (tagihan == null) {
            throw new IllegalArgumentException("Data Tagihan tidak dapat ditemukan!");
        }
        if (tagihan.isStatusLunas()) {
            System.out.println("[--INFO--] Tagihan: " + tagihan.getIdTagihan() + " sudah LUNAS terbayarkan");
        } else {
            tagihan.setStatusLunas(true);
            System.out.println("[--SUKSES--] Tagihan: " + tagihan.getIdTagihan() + " (" + tagihan.getBulanTagihan()
                    + ") Berhasil LUNAS dibayarkan ke rekening: " + this.rekeningTujuan);
        }
    }
}