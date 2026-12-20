package app_SmartKos.layanan;

import app_SmartKos.user.*;
import app_SmartKos.kamar.*;
import app_SmartKos.pembayaran.*;
import app_SmartKos.kontrak.*;

public class DataSeeder {
        private KosService service;

        public DataSeeder(KosService service) {
                this.service = service;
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

                service.tambahUser(pemilik);
                service.tambahUser(penghuni1);
                service.tambahUser(penghuni2);
                service.tambahUser(penghuni3);

                KamarReguler kamarA1 = new KamarReguler(
                                "A-01",
                                true);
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
                service.tambahKamar(kamarA1);
                service.tambahKamar(kamarA2);
                service.tambahKamar(kamarB1);
                service.tambahKamar(kamarB2);

                service.buatKontrakBaru("KTR-001", penghuni1, kamarA1, "2026-11-01", 6);
                service.buatKontrakBaru("KTR-002", penghuni2, kamarA2, "2026-11-15", 12);
                service.buatKontrakBaru("KTR-003", penghuni3, kamarB2, "2026-12-01", 6);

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

                service.tambahTagihan(tagihan1);
                service.tambahTagihan(tagihan2);
                service.tambahTagihan(tagihan3);
                service.tambahTagihan(tagihan4);
                service.tambahTagihan(tagihan5);
                service.tambahTagihan(tagihan6);

                Keluhan keluhan1 = new Keluhan("KLH-001", penghuni1, "A-01",
                                "Keran air di kamar mandi luar agak menetes.",
                                "Menunggu Penanganan");
                service.tambahKeluhan(keluhan1);
        }

        public KosService getService() {
                return service;
        }

        public void setService(KosService service) {
                this.service = service;
        }
}
