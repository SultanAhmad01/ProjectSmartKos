package app_SmartKos.user;

import app_SmartKos.kontrak.Keluhan;

public class PenghuniKos extends User {
    private String nik, pekerjaan, kontakDarurat;

    public PenghuniKos(
            String idUser, String nama, String noHp, String username, String password,
            String nik, String pekerjaan, String kontakDarurat) {
        super(idUser, nama, noHp, username, password);
        setNik(nik);
        setPekerjaan(pekerjaan);
        setKontakDarurat(kontakDarurat);
    }

    /*
     * Getter
     */

    public String getNik() {
        return this.nik;
    }

    public String getNamaPenghuni() {
        return super.getNama();
    }

    public String getPekerjaan() {
        return this.pekerjaan;
    }

    public String getKontakDarurat() {
        return this.kontakDarurat;
    }

    /*
     * Setter
     */
    public void setNik(String nik) {
        if (nik == null || nik.isBlank()) {
            throw new IllegalArgumentException("Nomor Induk Keluarga tidak boleh kosong!");
        }
        if (!nik.matches("\\d{16}")) {
            throw new IllegalArgumentException(
                    "Nomor Induk Keluarga hanya boleh berisikan angka hingga 16 digit umumnya!");
        }
        this.nik = nik;
    }

    public void setPekerjaan(String pekerjaan) {
        if (pekerjaan == null || pekerjaan.isBlank()) {
            throw new IllegalArgumentException(
                    "Pekerjaan tidak boleh kosong! (Jika memang belum ada, maka bisa di isi Freelance)");
        }
        this.pekerjaan = pekerjaan;
    }

    public void setKontakDarurat(String kontakDarurat) {
        if (kontakDarurat == null || kontakDarurat.isBlank()) {
            throw new IllegalArgumentException("Kontak Darurat tidak boleh kosong!");
        }
        this.kontakDarurat = kontakDarurat;
    }

    /*
     * Metode Lain (Sudah Override)
     */
    @Override
    public String getInfoProfil() {
        return super.getInfoProfil() + "\n" +
                String.format(
                        "%-16s: %.20s\n" +
                                "%-16s: %.100s\n" +
                                "%-16s: %.30s",

                        "NIK", this.nik,
                        "Pekerjaan", this.pekerjaan,
                        "Kontak Darurat", this.kontakDarurat);
    }

    @Override
    public void tampilkanMenu() {
        System.out.println("==========================================");
        System.out.println("          DASHBOARD PENGHUNI KOS          ");
        System.out.println("  Halo, " + getNama());
        System.out.println("==========================================");
        System.out.println("1. Lihat Profil Penghuni");
        System.out.println("2. Cek Kamar Kosong & Ajukan Sewa");
        System.out.println("3. Lihat & Bayar Tagihan Bulanan");
        System.out.println("4. Ajukan Keluhan Fasilitas");
        System.out.println("5. Cek Status Keluhan Saya");
        System.out.println("0. Logout");
        System.out.println("==========================================");
    }

    /*
     * Metode Lain (Khusus Untuk "PenghuniKos"!)
     */
    public void ajukanKeluhan() {
        System.out.println("[--KELUHAN--] Penghuni Kos: " + getNama() + " (ID: " + getIDUser()
                + ") mengajukan laporan keluhan fasilitas.");
    }

    // menggunakan objek dari "keluhan" (Overloading)
    public Keluhan ajukanKeluhan(String idKeluhan, String nomorKamar, String deskripsi) {
        if (nomorKamar == null || nomorKamar.isBlank() || deskripsi == null || deskripsi.isBlank()) {
            throw new IllegalArgumentException("Nomor Kamar dan Deskripsi keluhan tidak boleh kosong!");
        }
        Keluhan keluhanBaru = new Keluhan(idKeluhan, this, nomorKamar, deskripsi, "Menunggu");
        System.out.println("[--SUKSES--] Keluhan: " + idKeluhan + " untuk Kamar: " + nomorKamar
                + " Berhasil DIBUAT oleh " + getNama());
        return keluhanBaru;
    }

}
