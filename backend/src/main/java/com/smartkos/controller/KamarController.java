package com.smartkos.controller;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.smartkos.entity.Fasilitas;
import com.smartkos.entity.Kamar;
import com.smartkos.entity.KamarReguler;
import com.smartkos.entity.KamarVIP;
import com.smartkos.service.KosService;

@RestController
@RequestMapping("/api/kamar")
public class KamarController {

    private final KosService kosService;

    public KamarController(KosService kosService) {
        this.kosService = kosService;
    }

    public record CreateKamarRequest(String tipe, String nomorKamar, Integer kapasitas) {}
    public record CreateFasilitasRequest(String kodeFasilitas, String namaBarang, String kondisi, Integer jumlah) {}

    @GetMapping
    public List<Kamar> getAllKamar(
            @RequestParam(required = false) String tipe,
            @RequestParam(required = false) String vipKapasitas) {
        return filterKamar(kosService.getListKamar(), tipe, vipKapasitas);
    }

    @GetMapping("/kosong")
    public List<Kamar> getKamarKosong(
            @RequestParam(required = false) String tipe,
            @RequestParam(required = false) String vipKapasitas) {
        return filterKamar(kosService.cariKamarKosong(), tipe, vipKapasitas);
    }

    private List<Kamar> filterKamar(List<Kamar> source, String tipe, String vipKapasitas) {
        boolean hasVipCapFilter = vipKapasitas != null && !vipKapasitas.isBlank();
        Set<String> capTokens = hasVipCapFilter
                ? Arrays.stream(vipKapasitas.split(","))
                        .map(String::trim)
                        .filter(s -> !s.isEmpty())
                        .collect(Collectors.toSet())
                : Set.of();

        return source.stream().filter(kamar -> {
            // 1. Filter by room type if specified
            if ("VIP".equalsIgnoreCase(tipe) && !(kamar instanceof KamarVIP)) {
                return false;
            }
            if ("REGULER".equalsIgnoreCase(tipe) && !(kamar instanceof KamarReguler)) {
                return false;
            }

            // 2. VIP-only multi-capacity filter (supports "1", "2", "3+", or exact numbers simultaneously)
            if (hasVipCapFilter) {
                if (!(kamar instanceof KamarVIP)) {
                    return false; // When filtering VIP capacities, show matching VIP rooms only
                }
                int cap = kamar.getKapasitas();
                return capTokens.stream().anyMatch(token -> {
                    if (token.endsWith("+")) {
                        try {
                            int minCap = Integer.parseInt(token.substring(0, token.length() - 1));
                            return cap >= minCap;
                        } catch (NumberFormatException e) {
                            return false;
                        }
                    }
                    try {
                        return cap == Integer.parseInt(token);
                    } catch (NumberFormatException e) {
                        return false;
                    }
                });
            }

            return true;
        }).toList();
    }

    @GetMapping("/{nomorKamar}")
    public ResponseEntity<?> getKamarByNomor(@PathVariable String nomorKamar) {
        Kamar kamar = kosService.cariKamarByNomor(nomorKamar);
        if (kamar == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", "Kamar " + nomorKamar + " tidak ditemukan"));
        }
        return ResponseEntity.ok(kamar);
    }

    @PostMapping
    public ResponseEntity<?> tambahKamar(@RequestBody CreateKamarRequest req) {
        if (req.nomorKamar() == null || req.nomorKamar().isBlank()) {
            return ResponseEntity.badRequest().body(Map.of("error", "Nomor kamar wajib diisi"));
        }
        if (kosService.cariKamarByNomor(req.nomorKamar()) != null) {
            return ResponseEntity.badRequest().body(Map.of("error", "Nomor kamar sudah terdaftar"));
        }

        boolean isVip = "VIP".equalsIgnoreCase(req.tipe());
        int kapasitas = isVip
                ? ((req.kapasitas() != null && req.kapasitas() > 0) ? req.kapasitas() : 1)
                : 1;

        Kamar kamarBaru = isVip
                ? new KamarVIP(req.nomorKamar(), kapasitas)
                : new KamarReguler(req.nomorKamar(), false);

        kosService.tambahKamar(kamarBaru);
        return ResponseEntity.status(HttpStatus.CREATED).body(kamarBaru);
    }

    @PostMapping("/{nomorKamar}/fasilitas")
    public ResponseEntity<?> tambahFasilitas(
            @PathVariable String nomorKamar,
            @RequestBody CreateFasilitasRequest req) {
        Kamar kamar = kosService.cariKamarByNomor(nomorKamar);
        if (kamar == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", "Kamar tidak ditemukan"));
        }
        String kode = (req.kodeFasilitas() != null && !req.kodeFasilitas().isBlank())
                ? req.kodeFasilitas() : "FAS-" + (kamar.getDaftarFasilitas().size() + 1);
        String kondisi = (req.kondisi() != null && !req.kondisi().isBlank()) ? req.kondisi() : "Baik";
        int jumlah = (req.jumlah() != null && req.jumlah() > 0) ? req.jumlah() : 1;

        Fasilitas fasilitas = new Fasilitas(kode, req.namaBarang(), kondisi, jumlah);
        kamar.tambahFasilitas(fasilitas);
        return ResponseEntity.ok(kamar);
    }
}
