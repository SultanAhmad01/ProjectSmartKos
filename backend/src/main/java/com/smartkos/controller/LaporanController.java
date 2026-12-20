package com.smartkos.controller;

import java.util.LinkedHashMap;
import java.util.Map;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.smartkos.service.KosService;
import com.smartkos.service.LaporanKeuangan;

@RestController
@RequestMapping("/api/laporan")
public class LaporanController {

    private final KosService kosService;

    public LaporanController(KosService kosService) {
        this.kosService = kosService;
    }

    @GetMapping
    public Map<String, Object> getLaporan(
            @RequestParam(defaultValue = "Desember 2026") String periode,
            @RequestParam(required = false) String status) {

        LaporanKeuangan laporan = new LaporanKeuangan(periode);
        laporan.hitungRekapBulanan(kosService.getListTagihan(), kosService.getListKamar());

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("periodeBulan", laporan.getPeriodeBulan());
        response.put("jumlahKamarTerisi", laporan.getJumlahKamarTerisi());
        response.put("totalPemasukan", laporan.getTotalPemasukan());
        response.put("totalTunggakan", laporan.getTotalTunggakan());
        response.put("ringkasan", status != null && !status.isBlank()
                ? laporan.cetakLaporanRingkas(status)
                : laporan.cetakLaporanRingkas());
        response.put("detail", laporan.cetakLaporanDetail());

        return response;
    }
}
