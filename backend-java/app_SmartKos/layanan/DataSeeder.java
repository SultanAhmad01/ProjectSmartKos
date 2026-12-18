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
                "USR-001", "Bapak Hendra", "081234567890",
                "admin", "admin123",
                "Kos Melati Indah", "Jl. Veteran No. 45, Gresik", "BRI - 002101009876501");

        PenghuniKos penghuni1 = new PenghuniKos(
                "USR-002", "Rizky Pratama", "085711223344",
                "rizky", "rizky123",
                "3525011205040001", "Mahasiswa", "081399887766 (Ibu Siti)");

        PenghuniKos penghuni2 = new PenghuniKos(
                "USR-003", "Nadia Putri", "082144556677",
                "nadia", "nadia123",
                "3525025508050002", "Mahasiswa", "081277665544 (Bapak Budi)");

        service.tambahUser(pemilik);
        service.tambahUser(penghuni1);
        service.tambahUser(penghuni2);

        KamarReguler kamarA1 = new KamarReguler("A-01", 650000.0, false, 50000.0);
        kamarA1.tambahFasilitas(new Fasilitas("FAS-01", "Kasur Single Bed", "Baik", 1));
        kamarA1.tambahFasilitas(new Fasilitas("FAS-02", "Lemari Pakaian 2 Pintu", "Baik", 1));
        kamarA1.tambahFasilitas(new Fasilitas("FAS-03", "Kipas Angin Dinding", "Baik", 1));

        KamarReguler kamarA2 = new KamarReguler("A-02", 650000.0, false, 50000.0);
        kamarA2.tambahFasilitas(new Fasilitas("FAS-04", "Kasur Single Bed", "Baik", 1));
        kamarA2.tambahFasilitas(new Fasilitas("FAS-05", "Meja Belajar & Kursi", "Baik", 1));

        KamarVIP kamarB1 = new KamarVIP("B-01", 1100000.0, false, 150000.0, 50000.0);
        kamarB1.tambahFasilitas(new Fasilitas("FAS-06", "Springbed Queen Size", "Baru", 1));
        kamarB1.tambahFasilitas(new Fasilitas("FAS-07", "AC 1/2 PK", "Baik", 1));
        kamarB1.tambahFasilitas(new Fasilitas("FAS-08", "Water Heater Kamar Mandi Dalam", "Baik", 1));

        service.tambahKamar(kamarA1);
        service.tambahKamar(kamarA2);
        service.tambahKamar(kamarB1);

        service.buatKontrakBaru("KTR-001", penghuni1, kamarA1, "2026-11-01", 6);

        Tagihan tagihan1 = new Tagihan("TGH-001", "November 2026", kamarA1.hitungTotalHargaSewa(), 0.0, true);
        Tagihan tagihan2 = new Tagihan("TGH-002", "Desember 2026", kamarA1.hitungTotalHargaSewa(), 25000.0, false);
        service.tambahTagihan(tagihan1);
        service.tambahTagihan(tagihan2);

        Keluhan keluhan1 = new Keluhan("KLH-001", penghuni1, "A-01", "Keran air di kamar mandi luar agak menetes.",
                "Menunggu Perbaikan");
        service.tambahKeluhan(keluhan1);
    }

    public KosService getService() {
        return service;
    }

    public void setService(KosService service) {
        this.service = service;
    }
}
