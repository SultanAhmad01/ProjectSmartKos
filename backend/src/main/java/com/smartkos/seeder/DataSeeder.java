package com.smartkos.seeder;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import com.smartkos.entity.*;
import com.smartkos.service.KosService;


@Component 
public class DataSeeder implements CommandLineRunner{
        private KosService kosService;

        public DataSeeder(KosService kosService) {
                this.kosService = kosService;
        }

        @Override 
        public void run(String... args) throws Exception {
                inisialisasiDataAwal();
        }
        public void inisialisasiDataAwal() {
                PemilikKos pemilik = new PemilikKos(
                                "USR-S-001", "Bapak Hendra", "081234567890",
                                "admin", "admin123",
                                "Kos Melati Indah", "Jl. Veteran No. 45, Gresik", "BRI - 002101009876501");

                PenghuniKos penghuni1 = new PenghuniKos(
                                "USR-001", "Rizky Pratama", "085711223344",
                                "rizky", "rizky123",
                                "3525011205040001", "Mahasiswa", "081399887766 (Ibu Siti)");

                PenghuniKos penghuni2 = new PenghuniKos(
                                "USR-002", "Nadia Putri", "082144556677",
                                "nadia", "nadia123",
                                "3525025508050002", "Mahasiswa", "081277665544 (Bapak Budi)");

                PenghuniKos penghuni3 = new PenghuniKos(
                                "USR-003", "Dimas Prasetyo", "081234567890",
                                "dimas", "dimas123",
                                "3525031506060003", "Mahasiswa", "081355667788 (Ibu Rina)");

                kosService.tambahUser(pemilik);
                kosService.tambahUser(penghuni1);
                kosService.tambahUser(penghuni2);
                kosService.tambahUser(penghuni3);

                KamarReguler kamarA1 = new KamarReguler(
                                "A-01",
                                false);
                kamarA1.tambahFasilitas(new Fasilitas("FAS-01", "Kasur Single Bed"));
                kamarA1.tambahFasilitas(new Fasilitas("FAS-02", "Lemari Pakaian 2 Pintu"));
                kamarA1.tambahFasilitas(new Fasilitas("FAS-03", "Kipas Angin Dinding"));

                KamarReguler kamarA2 = new KamarReguler(
                                "A-02",
                                false);
                kamarA2.tambahFasilitas(new Fasilitas("FAS-04", "Kasur Single Bed"));
                kamarA2.tambahFasilitas(new Fasilitas("FAS-05", "Meja Belajar & Kursi"));
                kamarA2.tambahFasilitas(new Fasilitas("FAS-06", "Kipas Angin Dinding"));

                KamarVIP kamarB1 = new KamarVIP(
                                "B-01",
                                2);
                kamarB1.tambahFasilitas(new Fasilitas("FAS-06", "Springbed Queen Size"));
                kamarB1.tambahFasilitas(new Fasilitas("FAS-07", "AC 1/2 PK"));
                kamarB1.tambahFasilitas(new Fasilitas("FAS-08", "Water Heater Kamar Mandi Dalam"));

                KamarVIP kamarB2 = new KamarVIP(
                                "B-02",
                                2);
                kamarB2.tambahFasilitas(new Fasilitas("FAS-09", "Springbed King Size"));
                kamarB2.tambahFasilitas(new Fasilitas("FAS-10", "AC 1 PK"));
                kamarB2.tambahFasilitas(new Fasilitas("FAS-11", "Water Heater Kamar Mandi Dalam"));

                KamarVIP kamarB3 = new KamarVIP(
                                "B-03",
                                1);
                kamarB3.tambahFasilitas(new Fasilitas("FAS-12", "Springbed Single Premium"));
                kamarB3.tambahFasilitas(new Fasilitas("FAS-13", "AC 1/2 PK"));
                kamarB3.tambahFasilitas(new Fasilitas("FAS-14", "Water Heater"));

                KamarVIP kamarB4 = new KamarVIP(
                                "B-04",
                                3);
                kamarB4.tambahFasilitas(new Fasilitas("FAS-15", "Bunk Bed + Single Bed"));
                kamarB4.tambahFasilitas(new Fasilitas("FAS-16", "AC 1.5 PK"));
                kamarB4.tambahFasilitas(new Fasilitas("FAS-17", "Kulkas Mini"));

                kosService.tambahKamar(kamarA1);
                kosService.tambahKamar(kamarA2);
                kosService.tambahKamar(kamarB1);
                kosService.tambahKamar(kamarB2);
                kosService.tambahKamar(kamarB3);
                kosService.tambahKamar(kamarB4);

                kosService.buatKontrakBaru("KTR-001", penghuni1, kamarA1, "2026-11-01", 6);
                kosService.buatKontrakBaru("KTR-002", penghuni2, kamarA2, "2026-11-15", 12);
                kosService.buatKontrakBaru("KTR-003", penghuni3, kamarB2, "2026-12-01", 6);

                Tagihan tagihan1 = new Tagihan("TGH-001", penghuni1.getNamaPenghuni(), penghuni1.getNik(),
                                "November 2026", kamarA1.hitungTotalHargaSewa(),
                                0.0, true);
                Tagihan tagihan2 = new Tagihan("TGH-002", penghuni1.getNamaPenghuni(), penghuni1.getNik(),
                                "Desember 2026", kamarA1.hitungTotalHargaSewa(),
                                25000.0, false);
                Tagihan tagihan3 = new Tagihan("TGH-003", penghuni2.getNamaPenghuni(), penghuni2.getNik(),
                                "November 2026", kamarA2.hitungTotalHargaSewa(),
                                0.0, true);
                Tagihan tagihan4 = new Tagihan("TGH-004", penghuni2.getNamaPenghuni(), penghuni2.getNik(),
                                "Desember 2026", kamarA2.hitungTotalHargaSewa(),
                                0.0, false);
                Tagihan tagihan5 = new Tagihan("TGH-005", penghuni3.getNamaPenghuni(), penghuni3.getNik(),
                                "November 2026", kamarB2.hitungTotalHargaSewa(),
                                0.0, false);
                Tagihan tagihan6 = new Tagihan("TGH-006", penghuni3.getNamaPenghuni(), penghuni3.getNik(),
                                "Desember 2026", kamarB2.hitungTotalHargaSewa(),
                                0.0, false);

                kosService.tambahTagihan(tagihan1);
                kosService.tambahTagihan(tagihan2);
                kosService.tambahTagihan(tagihan3);
                kosService.tambahTagihan(tagihan4);
                kosService.tambahTagihan(tagihan5);
                kosService.tambahTagihan(tagihan6);

                Keluhan keluhan1 = new Keluhan("KLH-001", penghuni1, "A-01",
                                "Keran air di kamar mandi luar agak menetes.",
                                "Menunggu Penanganan");
                kosService.tambahKeluhan(keluhan1);
        }

        public KosService getService() {
                return kosService;
        }

        public void setService(KosService service) {
                this.kosService = service;
        }
}
