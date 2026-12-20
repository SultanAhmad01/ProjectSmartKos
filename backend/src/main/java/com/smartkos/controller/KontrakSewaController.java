package com.smartkos.controller;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.smartkos.entity.Kamar;
import com.smartkos.entity.KontrakSewa;
import com.smartkos.entity.PenghuniKos;
import com.smartkos.entity.Tagihan;
import com.smartkos.service.KosService;

@RestController
@RequestMapping("/api/kontrak")
public class KontrakSewaController {

    private final KosService kosService;

    public KontrakSewaController(KosService kosService) {
        this.kosService = kosService;
    }

    public record CreateKontrakRequest(
            String nikPenghuni,
            String nomorKamar,
            String tanggalMulai,
            int durasiBulan,
            String bulanTagihan) {}

    @GetMapping
    public List<KontrakSewa> getAllKontrak() {
        return kosService.getListKontrak();
    }

    @GetMapping("/penghuni/{nik}/kamar-aktif")
    public List<Kamar> getKamarAktifPenghuni(@PathVariable String nik) {
        List<Kamar> kamarAktif = new ArrayList<>();
        for (KontrakSewa kontrak : kosService.getListKontrak()) {
            if (kontrak.isAktif()
                    && kontrak.getPenghuni() != null
                    && kontrak.getKamar() != null
                    && nik.equals(kontrak.getPenghuni().getNik())) {
                if (!kamarAktif.contains(kontrak.getKamar())) {
                    kamarAktif.add(kontrak.getKamar());
                }
            }
        }
        return kamarAktif;
    }

    @PostMapping
    public ResponseEntity<?> buatKontrak(@RequestBody CreateKontrakRequest req) {
        if (req.durasiBulan() <= 0) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", "Durasi sewa harus lebih dari 0 bulan"));
        }

        PenghuniKos penghuni = kosService.cariPenghuniByNik(req.nikPenghuni());
        if (penghuni == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", "Penghuni dengan NIK tersebut tidak ditemukan"));
        }

        Kamar kamar = kosService.cariKamarByNomor(req.nomorKamar());
        if (kamar == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", "Kamar tidak ditemukan"));
        }

        String tanggalMulai = (req.tanggalMulai() != null && !req.tanggalMulai().isBlank())
                ? req.tanggalMulai() : LocalDate.now().toString();
        String idKontrak = String.format("KTR-%03d", kosService.getListKontrak().size() + 1);

        KontrakSewa kontrak = kosService.buatKontrakBaru(
                idKontrak, penghuni, kamar, tanggalMulai, req.durasiBulan());

        if (kontrak == null) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", "Kamar " + req.nomorKamar() + " sudah terisi"));
        }

        // Auto-generate initial Tagihan (with fixed parameter order: namaPenghuni, then nikPenghuni)
        String idTagihan = String.format("TGH-%03d", kosService.getListTagihan().size() + 1);
        String bulanTagihan = (req.bulanTagihan() != null && !req.bulanTagihan().isBlank())
                ? req.bulanTagihan() : "Desember 2026";
        Tagihan tagihanBaru = new Tagihan(
                idTagihan,
                penghuni.getNamaPenghuni(),
                penghuni.getNik(),
                bulanTagihan,
                kamar.hitungTotalHargaSewa(),
                0.0,
                false);
        kosService.tambahTagihan(tagihanBaru);

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("kontrak", kontrak);
        response.put("tagihan", tagihanBaru);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PatchMapping("/{idKontrak}/akhiri")
    public ResponseEntity<?> akhiriKontrak(@PathVariable String idKontrak) {
        KontrakSewa kontrak = kosService.cariKontrakById(idKontrak);
        if (kontrak == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", "Kontrak tidak ditemukan"));
        }
        kontrak.akhiriKontrak();
        kontrak.getKamar().setStatusTerisi(false);
        return ResponseEntity.ok(kontrak);
    }
}
