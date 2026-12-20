package com.smartkos.controller;

import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.smartkos.entity.PemilikKos;
import com.smartkos.entity.PenghuniKos;
import com.smartkos.entity.Tagihan;
import com.smartkos.entity.TransaksiPembayaran;
import com.smartkos.service.KosService;

@RestController
@RequestMapping("/api/tagihan")
public class TagihanController {

    private final KosService kosService;

    public TagihanController(KosService kosService) {
        this.kosService = kosService;
    }

    public record CreateTagihanRequest(String nikPenghuni, String bulanTagihan, double nominal, double denda) {}
    public record BayarRequest(double jumlahBayar, Double diskon, String metodeBayar, String tanggalBayar) {}

    @GetMapping("/penghuni/{nik}")
    public List<Tagihan> getTagihanByPenghuni(@PathVariable String nik) {
        return kosService.getListTagihan().stream()
                .filter(t -> t.getNikPenghuni() != null && t.getNikPenghuni().equals(nik))
                .toList();
    }

    @GetMapping
    public List<Tagihan> getAllTagihan() {
        return kosService.getListTagihan();
    }

    @GetMapping("/belum-lunas/{nik}")
    public List<Tagihan> getTagihanBelumLunas(@PathVariable String nik) {
        return kosService.cariTagihanBelumLunasByNik(nik);
    }

    @PostMapping
    public ResponseEntity<?> tambahTagihan(@RequestBody CreateTagihanRequest req) {
        PenghuniKos penghuni = kosService.cariPenghuniByNik(req.nikPenghuni());
        if (penghuni == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", "Penghuni tidak ditemukan"));
        }

        String idTagihan = String.format("TGH-%03d", kosService.getListTagihan().size() + 1);
        Tagihan tagihan = new Tagihan(
                idTagihan, penghuni.getNamaPenghuni(), penghuni.getNik(),
                req.bulanTagihan(), req.nominal(), req.denda(), false);
        kosService.tambahTagihan(tagihan);
        return ResponseEntity.status(HttpStatus.CREATED).body(tagihan);
    }

    @PostMapping("/{idTagihan}/bayar")
    public ResponseEntity<?> bayarTagihan(
            @PathVariable String idTagihan,
            @RequestBody BayarRequest req) {
        Tagihan tagihan = kosService.cariTagihanById(idTagihan);
        if (tagihan == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", "Tagihan tidak ditemukan"));
        }
        if (tagihan.isStatusLunas()) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", "Tagihan sudah berstatus LUNAS"));
        }

        double diskon = (req.diskon() != null) ? req.diskon() : 0.0;
        if (diskon < 0) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", "Nominal diskon tidak boleh negatif"));
        }

        String idTransaksi = String.format("TRX-%03d", kosService.getListTransaksi().size() + 1);
        String tanggal = (req.tanggalBayar() != null && !req.tanggalBayar().isBlank())
                ? req.tanggalBayar() : LocalDate.now().toString();
        String metode = (req.metodeBayar() != null && !req.metodeBayar().isBlank())
                ? req.metodeBayar() : "Transfer";

        TransaksiPembayaran transaksi = new TransaksiPembayaran(idTransaksi, tagihan, tanggal, metode);
        boolean sukses = transaksi.prosesBayar(req.jumlahBayar(), diskon);
        if (!sukses) {
            double wajibBayar = (diskon > 0) ? tagihan.hitungTotal(diskon) : tagihan.hitungTotal();
            return ResponseEntity.badRequest().body(Map.of(
                    "error", "Nominal pembayaran kurang dari total tagihan (Rp " + String.format("%,.2f", wajibBayar) + ")"));
        }

        kosService.tambahTransaksi(transaksi);
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("transaksi", transaksi);
        result.put("struk", transaksi.cetakStruk());
        return ResponseEntity.ok(result);
    }

    @PatchMapping("/{idTagihan}/validasi")
    public ResponseEntity<?> validasiPembayaran(@PathVariable String idTagihan) {
        Tagihan tagihan = kosService.cariTagihanById(idTagihan);
        if (tagihan == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", "Tagihan tidak ditemukan"));
        }

        PemilikKos pemilik = kosService.getPemilikKos();
        if (pemilik != null) {
            pemilik.validasiPembayaran(tagihan);
        } else {
            tagihan.setStatusLunas(true);
        }
        return ResponseEntity.ok(tagihan);
    }
}