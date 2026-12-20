package app_SmartKos;

import java.util.ArrayList;
import java.util.Scanner;

import app_SmartKos.user.*;
import app_SmartKos.kamar.*;
import app_SmartKos.pembayaran.*;
import app_SmartKos.kontrak.*;
import app_SmartKos.layanan.*;

public class Main {
    private static Scanner scanner = new Scanner(System.in);
    private static KosService kosService = new KosService();
    private static LaporanKeuangan laporan = new LaporanKeuangan("Desember 2026");

    public static void main(String[] args) {
        DataSeeder seeder = new DataSeeder(kosService);
        seeder.inisialisasiDataAwal();

        boolean berjalan = true;
        while (berjalan) {
            System.out.println("\n========================================");
            System.out.println("                 SMART KOS              ");
            System.out.println("========================================");
            System.out.println("1. Login");
            System.out.println("2. Lihat Daftar Kamar Kosong");
            System.out.println("0. Keluar Program");
            System.out.print("Pilih menu: ");
            String pilihan = scanner.nextLine().trim();

            switch (pilihan) {
                case "1":
                    prosesLogin();
                    break;
                case "2":
                    tampilkanKamarKosong();
                    break;
                case "0":
                    berjalan = false;
                    System.out.println("Terima kasih telah menggunakan SmartKos.");
                    break;
                default:
                    System.out.println("[!] Pilihan tidak valid, silakan coba lagi.");
            }
        }
        scanner.close();
    }

    private static void prosesLogin() {
        System.out.print("\nUsername : ");
        String username = scanner.nextLine().trim();
        System.out.print("Password : ");
        String password = scanner.nextLine();

        User userLogin = kosService.autentikasi(username, password);
        if (userLogin == null) {
            System.out.println("[!] Login gagal. Username atau password salah.");
            return;
        }

        System.out.println("\nSelamat datang, " + userLogin.getNama() + "!");

        if (userLogin instanceof PemilikKos) {
            menuPemilik((PemilikKos) userLogin);
        } else if (userLogin instanceof PenghuniKos) {
            menuPenghuni((PenghuniKos) userLogin);
        }
    }

    private static void tampilkanKamarKosong() {
        ArrayList<Kamar> kosong = kosService.cariKamarKosong();
        System.out.println("\n--- DAFTAR KAMAR TERSEDIA ---");
        if (kosong.isEmpty()) {
            System.out.println("Semua kamar saat ini sudah terisi.");
            return;
        }
        for (Kamar k : kosong) {
            String tipe = (k instanceof KamarVIP) ? "VIP" : "Reguler";
            System.out.printf("- Kamar %s [%s] | Total Harga/Bulan: Rp %,.2f%n",
                    k.getNomorKamar(), tipe, k.hitungTotalHargaSewa());
        }
    }

    private static ArrayList<Kamar> getKamarAktifPenghuni(PenghuniKos penghuni) {
        ArrayList<Kamar> kamarAktif = new ArrayList<>();
        for (KontrakSewa kontrak : kosService.getListKontrak()) {
            if (kontrak.isAktif()
                    && kontrak.getPenghuni() != null
                    && kontrak.getKamar() != null
                    && kontrak.getPenghuni().getIDUser().equals(penghuni.getIDUser())) {
                if (!kamarAktif.contains(kontrak.getKamar())) {
                    kamarAktif.add(kontrak.getKamar());
                }
            }
        }
        return kamarAktif;
    }

    public static void menuPemilik(PemilikKos pemilik) {
        boolean aktif = true;
        while (aktif) {
            System.out.println();
            pemilik.tampilkanMenu();
            System.out.print("Pilih menu: ");

            switch (scanner.nextLine().trim()) {
                case "1": // Lihat Profil Pemilik
                    System.out.println("\n--- PROFIL PEMILIK KOS ---");
                    System.out.println(pemilik.getInfoProfil());
                    break;

                case "2": // Cek Daftar Kamar & Status Hunian
                    System.out.println("\n--- DAFTAR SEMUA KAMAR ---");
                    if (kosService.getListKamar().isEmpty()) {
                        System.out.println("Belum ada data kamar.");
                    } else {
                        for (Kamar k : kosService.getListKamar()) {
                            String status = k.isStatusTerisi() ? "Terisi" : "Kosong";
                            String tipe = (k instanceof KamarVIP) ? "VIP" : "Reguler";
                            System.out.printf("Kamar %s (%s) - %s | Harga: Rp %,.2f%n",
                                    k.getNomorKamar(), tipe, status, k.hitungTotalHargaSewa());
                        }
                    }
                    break;

                case "3": // Validasi Pembayaran Penghuni
                    System.out.println("\n--- DAFTAR TAGIHAN PENGHUNI ---");
                    if (kosService.getListTagihan().isEmpty()) {
                        System.out.println("Belum ada data tagihan.");
                        break;
                    }

                    // Menampilkan ID Tagihan, NIK Penghuni, Bulan, Total, dan Status
                    System.out.printf("%-12s %-18s %-15s %-18s %-12s%n",
                            "ID Tagihan", "NIK Penghuni", "Bulan", "Total Tagihan", "Status");
                    for (Tagihan tgh : kosService.getListTagihan()) {
                        String nikText = (tgh.getNikPenghuni() != null) ? tgh.getNikPenghuni() : "-";
                        String statusText = tgh.isStatusLunas() ? "LUNAS" : "BELUM LUNAS";
                        System.out.printf("%-12s %-18s %-15s Rp %,-15.2f %-12s%n",
                                tgh.getIdTagihan(), nikText, tgh.getBulanTagihan(),
                                tgh.hitungTotal(), statusText);
                    }

                    System.out.print("Masukkan ID Tagihan untuk divalidasi (atau Enter untuk batal): ");
                    String pilihanBox3 = scanner.nextLine().trim();
                    if (pilihanBox3.isEmpty()) {
                        break;
                    }

                    Tagihan targetTagihan = null;
                    for (Tagihan tgh : kosService.getListTagihan()) {
                        if (tgh.getIdTagihan().equalsIgnoreCase(pilihanBox3)) {
                            targetTagihan = tgh;
                            break;
                        }
                    }

                    if (targetTagihan != null) {
                        pemilik.validasiPembayaran();
                        try {
                            pemilik.validasiPembayaran(targetTagihan);
                        } catch (IllegalArgumentException e) {
                            System.out.println("[!] " + e.getMessage());
                        }
                    } else {
                        System.out.println("[!] ID Tagihan '" + pilihanBox3 + "' tidak ditemukan.");
                    }
                    break;

                case "4": // Lihat & Update Keluhan Penghuni
                    System.out.println("\n--- DAFTAR KELUHAN PENGHUNI ---");
                    if (kosService.getListKeluhan().isEmpty()) {
                        System.out.println("Belum ada keluhan masuk.");
                        break;
                    }

                    for (Keluhan klh : kosService.getListKeluhan()) {
                        System.out.println(klh.getRingkasanKeluhan());
                    }

                    System.out.print("Masukkan ID Keluhan untuk diselesaikan (atau Enter untuk batal): ");
                    String idKlh = scanner.nextLine().trim();
                    if (idKlh.isEmpty()) {
                        break;
                    }

                    boolean keluhanDitemukan = false;
                    for (Keluhan klh : kosService.getListKeluhan()) {
                        if (klh.getIdKeluhan().equalsIgnoreCase(idKlh)) {
                            klh.updateStatus("Selesai Diperbaiki");
                            System.out.println("Status keluhan berhasil diperbarui!");
                            keluhanDitemukan = true;
                            break;
                        }
                    }
                    if (!keluhanDitemukan) {
                        System.out.println("[!] ID Keluhan '" + idKlh + "' tidak ditemukan.");
                    }
                    break;

                case "5": // Cetak Laporan Keuangan
                    System.out.println("\nPilihan Laporan:");
                    System.out.println("1. Ringkas");
                    System.out.println("2. Filter Status");
                    System.out.println("3. Detail");
                    System.out.print("Pilih jenis laporan (1 / 2 / 3): ");
                    String pilihanBox5 = scanner.nextLine().trim();

                    laporan.hitungRekapBulanan(kosService.getListTagihan(), kosService.getListKamar());

                    if (pilihanBox5.equals("2")
                            || pilihanBox5.equalsIgnoreCase("Filter Status")
                            || pilihanBox5.equalsIgnoreCase("Filter")) {
                        System.out.print("Masukkan filter status (LUNAS / BELUM LUNAS): ");
                        String filter = scanner.nextLine().trim();
                        if (filter.equalsIgnoreCase("LUNAS")) {
                            System.out.println(laporan.cetakLaporanRingkas("LUNAS"));
                        } else if (filter.equalsIgnoreCase("BELUM LUNAS") || filter.equalsIgnoreCase("BELUM")) {
                            System.out.println(laporan.cetakLaporanRingkas("BELUM LUNAS"));
                        } else {
                            System.out.println("[!] Filter tidak dikenal. Gunakan LUNAS atau BELUM LUNAS.");
                        }
                    } else if (pilihanBox5.equals("1") || pilihanBox5.equalsIgnoreCase("Ringkas")) {
                        System.out.println(laporan.cetakLaporanRingkas());
                    } else if (pilihanBox5.equals("3") || pilihanBox5.equalsIgnoreCase("Detail")) {
                        System.out.println(laporan.cetakLaporanDetail());
                    } else {
                        System.out.println("[!] Pilihan laporan tidak valid.");
                    }
                    break;

                case "0":
                    System.out.println("Berhasil logout dari akun Pemilik Kos.");
                    aktif = false;
                    break;

                default:
                    System.out.println("[!] Pilihan tidak valid.");
            }
        }
    }

    public static void menuPenghuni(PenghuniKos penghuni) {
        boolean aktif = true;
        while (aktif) {
            System.out.println();
            penghuni.tampilkanMenu();
            System.out.print("Pilih menu: ");

            switch (scanner.nextLine().trim()) {
                case "1": // Lihat Profil Penghuni
                    System.out.println("\n--- PROFIL PENGHUNI KOS ---");
                    System.out.println(penghuni.getInfoProfil());
                    break;

                case "2": // Cek Kamar Kosong & Ajukan Sewa
                    tampilkanKamarKosong();
                    if (kosService.cariKamarKosong().isEmpty()) {
                        break;
                    }

                    System.out.print("Masukkan Nomor Kamar yang ingin disewa (atau Enter untuk batal): ");
                    String noKamar = scanner.nextLine().trim();
                    if (noKamar.isEmpty()) {
                        break;
                    }

                    Kamar kamarDipilih = kosService.cariKamarByNomor(noKamar);
                    if (kamarDipilih != null && !kamarDipilih.isStatusTerisi()) {
                        System.out.print("Durasi sewa (bulan): ");
                        int durasi;
                        try {
                            durasi = Integer.parseInt(scanner.nextLine().trim());
                            if (durasi <= 0) {
                                System.out.println("[!] Durasi sewa harus lebih dari 0 bulan.");
                                break;
                            }
                        } catch (NumberFormatException e) {
                            System.out.println("[!] Input durasi harus berupa angka bulat.");
                            break;
                        }

                        String idKontrak = "KTR-00" + (kosService.getListKontrak().size() + 1);
                        KontrakSewa kontrak = kosService.buatKontrakBaru(
                                idKontrak, penghuni, kamarDipilih, "2026-12-01", durasi);
                        if (kontrak != null) {
                            String idTagihan = "TGH-00" + (kosService.getListTagihan().size() + 1);
                            // Menggunakan konstruktor 6 parameter baru dengan penghuni.getNik()
                            Tagihan tagihanBaru = new Tagihan(
                                    idTagihan,
                                    penghuni.getNik(),
                                    penghuni.getNamaPenghuni(),
                                    "Desember 2026",
                                    kamarDipilih.hitungTotalHargaSewa(),
                                    0.0,
                                    false);
                            kosService.tambahTagihan(tagihanBaru);
                            System.out.println(
                                    "Berhasil menyewa kamar " + noKamar + "! Tagihan " + idTagihan + " telah dibuat.");
                        }
                    } else {
                        System.out.println("[!] Kamar tidak ditemukan atau sudah terisi.");
                    }
                    break;

                case "3": // Lihat & Bayar Tagihan Bulanan (khusus milik penghuni yang sedang login)
                    System.out.println("\n--- DAFTAR TAGIHAN SAYA (BELUM LUNAS) ---");
                    boolean adaBelumLunas = false;
                    for (Tagihan t : kosService.getListTagihan()) {
                        boolean milikPenghuni = t.getNikPenghuni() != null
                                && t.getNikPenghuni().equals(penghuni.getNik());
                        if (milikPenghuni && !t.isStatusLunas()) {
                            adaBelumLunas = true;
                            System.out.printf("- %s (%s) | Total: Rp %,.2f%n",
                                    t.getIdTagihan(), t.getBulanTagihan(), t.hitungTotal());
                        }
                    }

                    if (!adaBelumLunas) {
                        System.out.println("Anda tidak memiliki tagihan yang belum lunas.");
                        break;
                    }

                    System.out.print("Masukkan ID Tagihan yang akan dibayar (atau Enter untuk batal): ");
                    String idTgh = scanner.nextLine().trim();
                    if (idTgh.isEmpty()) {
                        break;
                    }

                    boolean tagihanDitemukan = false;
                    for (Tagihan t : kosService.getListTagihan()) {
                        boolean milikPenghuni = t.getNikPenghuni() != null
                                && t.getNikPenghuni().equals(penghuni.getNik());
                        if (milikPenghuni && t.getIdTagihan().equalsIgnoreCase(idTgh) && !t.isStatusLunas()) {
                            tagihanDitemukan = true;
                            try {
                                System.out
                                        .print("Punya kode promo diskon? Masukkan nominal diskon (0 jika tidak ada): ");
                                double diskon = Double.parseDouble(scanner.nextLine().trim());
                                if (diskon < 0) {
                                    System.out.println("[!] Nominal diskon tidak boleh negatif.");
                                    break;
                                }
                                double totalHarusBayar = (diskon > 0) ? t.hitungTotal(diskon) : t.hitungTotal();
                                System.out.printf("Total yang harus dibayar: Rp %,.2f%n", totalHarusBayar);

                                System.out.print("Metode pembayaran (Transfer / Tunai): ");
                                String metode = scanner.nextLine().trim();
                                System.out.print("Masukkan nominal pembayaran: ");
                                double bayar = Double.parseDouble(scanner.nextLine().trim());

                                TransaksiPembayaran trx = new TransaksiPembayaran(
                                        "TRX-" + (System.currentTimeMillis() % 10000), t, "2026-12-01", metode);
                                if (trx.prosesBayar(bayar)) {
                                    System.out.println(trx.cetakStruk());
                                } else {
                                    System.out.println("[!] Nominal pembayaran kurang dari total tagihan.");
                                }
                            } catch (NumberFormatException e) {
                                System.out.println("[!] Nominal diskon dan pembayaran harus berupa angka.");
                            }
                            break;
                        }
                    }
                    if (!tagihanDitemukan) {
                        System.out.println("[!] ID Tagihan tidak ditemukan, bukan milik Anda, atau sudah lunas.");
                    }
                    break;

                case "4": // Ajukan Keluhan Fasilitas (Deteksi Otomatis / Dropdown Kamar Aktif)
                    System.out.println("\n--- AJUKAN KELUHAN FASILITAS ---");
                    ArrayList<Kamar> kamarMilikPenghuni = getKamarAktifPenghuni(penghuni);

                    if (kamarMilikPenghuni.isEmpty()) {
                        System.out.println("[!] Anda belum memiliki kontrak sewa kamar yang aktif.");
                        System.out.println("    Silakan sewa kamar terlebih dahulu sebelum mengajukan keluhan.");
                        break;
                    }

                    String kmr;
                    if (kamarMilikPenghuni.size() == 1) {
                        // Deteksi langsung jika penghuni hanya menyewa 1 kamar
                        Kamar kamarSatu = kamarMilikPenghuni.get(0);
                        kmr = kamarSatu.getNomorKamar();
                        String tipe = (kamarSatu instanceof KamarVIP) ? "VIP" : "Reguler";
                        System.out.println("Kamar terdeteksi otomatis: Kamar " + kmr + " [" + tipe + "]");
                    } else {
                        // Tampilan mirip dropdown jika penghuni menyewa lebih dari 1 kamar
                        System.out.println("Pilih kamar aktif Anda yang mengalami kendala:");
                        for (int i = 0; i < kamarMilikPenghuni.size(); i++) {
                            Kamar k = kamarMilikPenghuni.get(i);
                            String tipe = (k instanceof KamarVIP) ? "VIP" : "Reguler";
                            System.out.printf("%d. Kamar %s [%s]%n", (i + 1), k.getNomorKamar(), tipe);
                        }
                        System.out.println("0. Batal");
                        System.out.print("Pilih nomor (1-" + kamarMilikPenghuni.size() + "): ");

                        int indeksPilihan;
                        try {
                            indeksPilihan = Integer.parseInt(scanner.nextLine().trim());
                        } catch (NumberFormatException e) {
                            System.out.println("[!] Pilihan kamar harus berupa angka.");
                            break;
                        }

                        if (indeksPilihan == 0) {
                            break;
                        }
                        if (indeksPilihan < 1 || indeksPilihan > kamarMilikPenghuni.size()) {
                            System.out.println("[!] Nomor pilihan kamar di luar jangkauan.");
                            break;
                        }
                        kmr = kamarMilikPenghuni.get(indeksPilihan - 1).getNomorKamar();
                    }

                    System.out.print("Deskripsi Keluhan (atau Enter untuk batal): ");
                    String desc = scanner.nextLine().trim();
                    if (desc.isEmpty()) {
                        System.out.println("Pengajuan keluhan dibatalkan.");
                        break;
                    }

                    String idKlh = "KLH-00" + (kosService.getListKeluhan().size() + 1);
                    try {
                        // Validasi & pembuatan objek Keluhan dilakukan dulu sebelum mencetak log
                        Keluhan keluhanBaru = penghuni.ajukanKeluhan(idKlh, kmr, desc);
                        penghuni.ajukanKeluhan();
                        kosService.tambahKeluhan(keluhanBaru);
                    } catch (IllegalArgumentException e) {
                        System.out.println("[!] " + e.getMessage());
                    }
                    break;

                case "5": // Cek Status Keluhan Saya
                    System.out.println("\n--- STATUS KELUHAN SAYA ---");
                    boolean adaKeluhanSaya = false;
                    for (Keluhan klh : kosService.getListKeluhan()) {
                        if (klh.getPelapor() != null
                                && klh.getPelapor().getIDUser().equals(penghuni.getIDUser())) {
                            System.out.println(klh.getRingkasanKeluhan());
                            adaKeluhanSaya = true;
                        }
                    }
                    if (!adaKeluhanSaya) {
                        System.out.println("Anda belum pernah mengajukan keluhan.");
                    }
                    break;

                case "0":
                    System.out.println("Berhasil logout dari akun Penghuni Kos.");
                    aktif = false;
                    break;

                default:
                    System.out.println("[!] Pilihan tidak valid.");
            }
        }
    }
}