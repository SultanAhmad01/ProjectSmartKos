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
            System.out.println("                 SMART KOS               ");
            System.out.println("========================================");
            System.out.println("1. Login");
            System.out.println("2. Lihat Daftar Kamar Kosong");
            System.out.println("0. Keluar Program");
            System.out.print("Pilih menu: ");
            String pilihan = scanner.nextLine();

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
                    System.out.println("Pilihan tidak valid!, silakan coba lagi.");
            }
        }
        scanner.close();
    }

    private static void prosesLogin() {
        System.out.print("\nUsername : ");
        String username = scanner.nextLine();
        System.out.print("Password : ");
        String password = scanner.nextLine();

        User userLogin = kosService.autentikasi(username, password);
        if (userLogin == null) {
            System.out.println("[!] Login gagal. Username atau password salah.");
            return;
        }

        System.out.println("\nSelamat datang, " + userLogin.getNama() + "!");
        userLogin.tampilkanMenu();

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

    public static void menuPemilik(PemilikKos pemilik) {
        boolean aktif = true;
        while (aktif) {
            System.out.println("\n--- MENU PEMILIK KOS (" + pemilik.getNamaKos() + ") ---");
            System.out.println("1. Lihat Semua Kamar & Status");
            System.out.println("2. Lihat Laporan Keuangan (Ringkas)");
            System.out.println("3. Lihat Laporan Tagihan (Filter Status)");
            System.out.println("4. Lihat & Update Status Keluhan");
            System.out.println("0. Logout");
            System.out.print("Pilih menu: ");
            String pilih = scanner.nextLine();

            switch (pilih) {
                case "1":
                    for (Kamar k : kosService.getListKamar()) {
                        String status = k.isStatusTerisi() ? "Terisi" : "Kosong";
                        String tipe = (k instanceof KamarVIP) ? "VIP" : "Reguler";
                        System.out.printf("Kamar %s (%s) - %s | Harga: Rp %,.2f%n",
                                k.getNomorKamar(), tipe, status, k.hitungTotalHargaSewa());
                    }
                    break;
                case "2":
                    laporan.hitungRekapBulanan(kosService.getListTagihan(), kosService.getListKamar());
                    System.out.println(laporan.cetakLaporanRingkas());
                    break;
                case "3":
                    laporan.hitungRekapBulanan(kosService.getListTagihan(), kosService.getListKamar());
                    System.out.print("Masukkan filter status (LUNAS / BELUM LUNAS): ");
                    String filter = scanner.nextLine();
                    System.out.println(laporan.cetakLaporanRingkas(filter));
                    break;
                case "4":
                    for (Keluhan klh : kosService.getListKeluhan()) {
                        System.out.println(klh.getRingkasanKeluhan());
                    }
                    if (!kosService.getListKeluhan().isEmpty()) {
                        System.out.print("Masukkan ID Keluhan untuk diselesaikan (atau Enter untuk batal): ");
                        String idKlh = scanner.nextLine();
                        for (Keluhan klh : kosService.getListKeluhan()) {
                            if (klh.getIdKeluhan().equalsIgnoreCase(idKlh)) {
                                klh.updateStatus("Selesai Diperbaiki");
                                System.out.println("Status keluhan berhasil diperbarui!");
                            }
                        }
                    }
                    break;
                case "0":
                    aktif = false;
                    break;
                default:
                    System.out.println("Pilihan tidak valid.");
            }
        }
    }

    public static void menuPenghuni(PenghuniKos penghuni) {
        boolean aktif = true;
        while (aktif) {
            System.out.println("\n--- MENU PENGHUNI KOS (" + penghuni.getNama() + ") ---");
            System.out.println("1. Sewa Kamar Baru");
            System.out.println("2. Bayar Tagihan Sewa");
            System.out.println("3. Ajukan Keluhan Fasilitas");
            System.out.println("0. Logout");
            System.out.print("Pilih menu: ");
            String pilih = scanner.nextLine();

            switch (pilih) {
                case "1":
                    tampilkanKamarKosong();
                    System.out.print("Masukkan Nomor Kamar yang ingin disewa: ");
                    String noKamar = scanner.nextLine();
                    Kamar kamarDipilih = kosService.cariKamarByNomor(noKamar);
                    if (kamarDipilih != null && !kamarDipilih.isStatusTerisi()) {
                        System.out.print("Durasi sewa (bulan): ");
                        int durasi = Integer.parseInt(scanner.nextLine());
                        String idKontrak = "KTR-00" + (kosService.getListKontrak().size() + 1);
                        KontrakSewa kontrak = kosService.buatKontrakBaru(idKontrak, penghuni, kamarDipilih,
                                "2026-12-01", durasi);
                        if (kontrak != null) {
                            String idTagihan = "TGH-00" + (kosService.getListTagihan().size() + 1);
                            Tagihan tagihanBaru = new Tagihan(idTagihan, "Desember 2026",
                                    kamarDipilih.hitungTotalHargaSewa(), 0.0, false);
                            kosService.tambahTagihan(tagihanBaru);
                            System.out.println(
                                    "Berhasil menyewa kamar " + noKamar + "! Tagihan " + idTagihan + " telah dibuat.");
                        }
                    } else {
                        System.out.println("[!] Kamar tidak ditemukan atau sudah terisi.");
                    }
                    break;
                case "2":
                    System.out.println("\n--- DAFTAR TAGIHAN BELUM LUNAS ---");
                    for (Tagihan t : kosService.getListTagihan()) {
                        if (!t.isStatusLunas()) {
                            System.out.printf("- %s (%s) | Total: Rp %,.2f%n",
                                    t.getIdTagihan(), t.getBulanTagihan(), t.hitungTotal());
                        }
                    }
                    System.out.print("Masukkan ID Tagihan yang akan dibayar: ");
                    String idTgh = scanner.nextLine();
                    for (Tagihan t : kosService.getListTagihan()) {
                        if (t.getIdTagihan().equalsIgnoreCase(idTgh) && !t.isStatusLunas()) {
                            System.out.print("Punya kode promo diskon? Masukkan nominal diskon (0 jika tidak ada): ");
                            double diskon = Double.parseDouble(scanner.nextLine());
                            double totalHarusBayar = (diskon > 0) ? t.hitungTotal(diskon) : t.hitungTotal();
                            System.out.printf("Total yang harus dibayar: Rp %,.2f%n", totalHarusBayar);

                            System.out.print("Metode pembayaran (Transfer / Tunai): ");
                            String metode = scanner.nextLine();
                            System.out.print("Masukkan nominal pembayaran: ");
                            double bayar = Double.parseDouble(scanner.nextLine());

                            TransaksiPembayaran trx = new TransaksiPembayaran(
                                    "TRX-" + System.currentTimeMillis() % 10000, t, "2026-12-01", metode);
                            if (trx.prosesBayar(bayar)) {
                                System.out.println(trx.cetakStruk());
                            } else {
                                System.out.println("[!] Nominal pembayaran kurang dari total tagihan.");
                            }
                        }
                    }
                    break;
                case "3":
                    System.out.print("Nomor Kamar Anda: ");
                    String kmr = scanner.nextLine();
                    System.out.print("Deskripsi Keluhan: ");
                    String desc = scanner.nextLine();
                    String idKlh = "KLH-00" + (kosService.getListKeluhan().size() + 1);
                    Keluhan keluhanBaru = new Keluhan(idKlh, penghuni, kmr, desc, "Menunggu Perbaikan");
                    kosService.tambahKeluhan(keluhanBaru);
                    penghuni.ajukanKeluhan();
                    System.out.println("Keluhan berhasil dikirim dengan ID: " + idKlh);
                    break;
                case "0":
                    aktif = false;
                    break;
                default:
                    System.out.println("Pilihan tidak valid.");
            }
        }
    }
}
