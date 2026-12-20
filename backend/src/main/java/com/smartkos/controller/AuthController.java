package com.smartkos.controller;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.smartkos.entity.PemilikKos;
import com.smartkos.entity.PenghuniKos;
import com.smartkos.entity.User;
import com.smartkos.service.KosService;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final KosService kosService;

    public AuthController(KosService kosService) {
        this.kosService = kosService;
    }

    public record LoginRequest(String username, String password) {}

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest request) {
        User user = kosService.autentikasi(request.username(), request.password());
        if (user == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", "Username atau password salah."));
        }
        return ResponseEntity.ok(toUserResponse(user));
    }

    @GetMapping("/users")
    public List<Map<String, Object>> getAllUsers() {
        return kosService.getListUser().stream().map(this::toUserResponse).toList();
    }

    private Map<String, Object> toUserResponse(User user) {
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("idUser", user.getIDUser());
        data.put("nama", user.getNama());
        data.put("noHp", user.getNoHp());
        data.put("username", user.getUsername());
        data.put("role", user.getRole());
        data.put("infoProfil", user.getInfoProfil());

        if (user instanceof PenghuniKos penghuni) {
            data.put("nik", penghuni.getNik());
            data.put("pekerjaan", penghuni.getPekerjaan());
            data.put("kontakDarurat", penghuni.getKontakDarurat());
        } else if (user instanceof PemilikKos pemilik) {
            data.put("namaKos", pemilik.getNamaKos());
            data.put("alamatKos", pemilik.getAlamatKos());
            data.put("rekeningTujuan", pemilik.getRekeningTujuan());
        }
        return data;
    }
}
