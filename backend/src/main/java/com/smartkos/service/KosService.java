package com.smartkos.service;

import java.util.ArrayList;

import org.springframework.stereotype.Service;

import com.smartkos.entity.*;

@Service 
public class KosService {
    private ArrayList<User> listUser;
    private ArrayList<Kamar> listKamar;
    private ArrayList<KontrakSewa> listKontrak;
    private ArrayList<Tagihan> listTagihan;
    private ArrayList<Keluhan> listKeluhan;

    public KosService() {
        this.listUser = new ArrayList<>();
        this.listKamar = new ArrayList<>();
        this.listKontrak = new ArrayList<>();
        this.listTagihan = new ArrayList<>();
        this.listKeluhan = new ArrayList<>();
    }

    public void tambahUser(User user) {
        if (user != null) {
            listUser.add(user);
        }
    }

    public User autentikasi(String username, String password) {
        for (User user : listUser) {
            if (user.login(username, password)) {
                return user;
            }
        }
        return null;
    }

    public void tambahKamar(Kamar kamar) {
        if (kamar != null) {
            listKamar.add(kamar);
        }
    }

    public ArrayList<Kamar> cariKamarKosong() {
        ArrayList<Kamar> kamarTersedia = new ArrayList<>();
        for (Kamar kamar : listKamar) {
            if (!kamar.isStatusTerisi()) {
                kamarTersedia.add(kamar);
            }
        }
        return kamarTersedia;
    }

    public Kamar cariKamarByNomor(String nomorKamar) {
        for (Kamar kamar : listKamar) {
            if (kamar.getNomorKamar().equalsIgnoreCase(nomorKamar)) {
                return kamar;
            }
        }
        return null;
    }

    public KontrakSewa buatKontrakBaru(String idKontrak, PenghuniKos penghuni, Kamar kamar, String tanggalMulai,
            int durasiBulan) {
        if (penghuni == null || kamar == null || kamar.isStatusTerisi()) {
            return null;
        }
        KontrakSewa kontrakBaru = new KontrakSewa(idKontrak, penghuni, kamar, tanggalMulai, durasiBulan, true);
        kamar.setStatusTerisi(true);
        listKontrak.add(kontrakBaru);
        return kontrakBaru;
    }

    public void tambahTagihan(Tagihan tagihan) {
        if (tagihan != null) {
            listTagihan.add(tagihan);
        }
    }

    public void tambahKeluhan(Keluhan keluhan) {
        if (keluhan != null) {
            listKeluhan.add(keluhan);
        }
    }

    public ArrayList<User> getListUser() {
        return listUser;
    }

    public void setListUser(ArrayList<User> listUser) {
        this.listUser = listUser;
    }

    public ArrayList<Kamar> getListKamar() {
        return listKamar;
    }

    public void setListKamar(ArrayList<Kamar> listKamar) {
        this.listKamar = listKamar;
    }

    public ArrayList<KontrakSewa> getListKontrak() {
        return listKontrak;
    }

    public void setListKontrak(ArrayList<KontrakSewa> listKontrak) {
        this.listKontrak = listKontrak;
    }

    public ArrayList<Tagihan> getListTagihan() {
        return listTagihan;
    }

    public ArrayList<Tagihan> cariTagihanBelumLunasByNik(String nik) {
    ArrayList<Tagihan> hasil = new ArrayList<>();
    for (Tagihan t : listTagihan) {
        if (!t.isStatusLunas() && t.getNikPenghuni() != null && t.getNikPenghuni().equals(nik)) {
            hasil.add(t);
        }
    }
    return hasil;
}
    public void setListTagihan(ArrayList<Tagihan> listTagihan) {
        this.listTagihan = listTagihan;
    }

    public ArrayList<Keluhan> getListKeluhan() {
        return listKeluhan;
    }

    public void setListKeluhan(ArrayList<Keluhan> listKeluhan) {
        this.listKeluhan = listKeluhan;
    }


    private ArrayList<TransaksiPembayaran> listTransaksi = new ArrayList<>();

    // Helper Methods
    public PemilikKos getPemilikKos() {
        for (User user : listUser) {
            if (user instanceof PemilikKos pemilik) {
                return pemilik;
            }
        }
        return null;
    }

    public PenghuniKos cariPenghuniByNik(String nik) {
        for (User user : listUser) {
            if (user instanceof PenghuniKos penghuni && penghuni.getNik().equals(nik)) {
                return penghuni;
            }
        }
        return null;
    }

    public KontrakSewa cariKontrakById(String idKontrak) {
        for (KontrakSewa kontrak : listKontrak) {
            if (kontrak.getIdKontrak().equalsIgnoreCase(idKontrak)) {
                return kontrak;
            }
        }
        return null;
    }

    public Tagihan cariTagihanById(String idTagihan) {
        for (Tagihan tagihan : listTagihan) {
            if (tagihan.getIdTagihan().equalsIgnoreCase(idTagihan)) {
                return tagihan;
            }
        }
        return null;
    }

    public Keluhan cariKeluhanById(String idKeluhan) {
        for (Keluhan keluhan : listKeluhan) {
            if (keluhan.getIdKeluhan().equalsIgnoreCase(idKeluhan)) {
                return keluhan;
            }
        }
        return null;
    }

    public void tambahTransaksi(TransaksiPembayaran transaksi) {
        if (transaksi != null) {
            listTransaksi.add(transaksi);
        }
    }

    public ArrayList<TransaksiPembayaran> getListTransaksi() {
        return listTransaksi;
    }
}
