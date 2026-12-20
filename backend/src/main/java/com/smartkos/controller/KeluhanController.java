package com.smartkos.controller;

import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.smartkos.entity.Keluhan;
import com.smartkos.entity.PenghuniKos;
import com.smartkos.service.KosService;

@RestController
@RequestMapping("/api/keluhan")
public class KeluhanController {

    private final KosService kosService;

    public KeluhanController(KosService kosService) {
        this.kosService = kosService;
    }

    public record CreateKeluhanRequest(String nikPenghuni, String nomorKamar, String deskripsi) {}
    public record UpdateStatusRequest(String statusBaru) {}

    @GetMapping
    public List<Keluhan> getAllKeluhan() {
        return kosService.getListKeluhan();
    }

    @GetMapping("/penghuni/{nik}")
    public List<Keluhan> getKeluhanByPenghuni(@PathVariable String nik) {
        return kosService.getListKeluhan().stream()
                .filter(k -> k.getPelapor() != null && nik.equals(k.getPelapor().getNik()))
                .toList();
    }

    @PostMapping
    public ResponseEntity<?> ajukanKeluhan(@RequestBody CreateKeluhanRequest req) {
        PenghuniKos penghuni = kosService.cariPenghuniByNik(req.nikPenghuni());
        if (penghuni == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", "Penghuni tidak ditemukan"));
        }

        String idKeluhan = String.format("KLH-%03d", kosService.getListKeluhan().size() + 1);
        Keluhan keluhanBaru = penghuni.ajukanKeluhan(idKeluhan, req.nomorKamar(), req.deskripsi());
        kosService.tambahKeluhan(keluhanBaru);
        return ResponseEntity.status(HttpStatus.CREATED).body(keluhanBaru);
    }

    @PatchMapping("/{idKeluhan}/status")
    public ResponseEntity<?> updateStatus(
            @PathVariable String idKeluhan,
            @RequestBody UpdateStatusRequest req) {
        Keluhan keluhan = kosService.cariKeluhanById(idKeluhan);
        if (keluhan == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", "Keluhan tidak ditemukan"));
        }
        keluhan.updateStatus(req.statusBaru());
        return ResponseEntity.ok(keluhan);
    }
}
