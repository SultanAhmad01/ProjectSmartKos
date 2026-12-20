package com.smartkos.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;

public abstract class User {
    private String idUser, nama, noHp, username, password;

    public User(String idUser, String nama, String noHp, String username, String password) {
        setIDUser(idUser);
        setNama(nama);
        setNoHp(noHp);
        setUsername(username);
        setPassword(password);
    }

    public boolean login(String user, String pass) {
        if (this.username == null || this.password == null || user == null || pass == null) {
            return false;
        }
        return this.username.equals(user) && this.password.equals(pass);
    }

    /*
     * Getter
     */
    @JsonProperty("idUser")
    public String getIDUser() {
        return this.idUser;
    }

    @JsonIgnore
    public String getNama() {
        return this.nama;
    }

    public String getNoHp() {
        return this.noHp;
    }

    public String getUsername() {
        return this.username;
    }

    public String getPassword() {
        return this.password;
    }

    // Helper Getter
    public String getRole() {
        return (this instanceof PemilikKos) ? "PEMILIK" : "PENGHUNI";
    }


    /*
     * Setter
     */
    public void setIDUser(String idUser) {
        if (idUser == null || idUser.isBlank()) {
            throw new IllegalArgumentException("Nomor Induk Pengguna tidak boleh kosong!");
        }
        this.idUser = idUser;
    }

    public void setNama(String nama) {
        if (nama == null || nama.isBlank()) {
            throw new IllegalArgumentException("Nama tidak boleh kosong!");
        }
        this.nama = nama;
    }

    public void setNoHp(String noHp) {
        if (noHp == null || noHp.isBlank()) {
            throw new IllegalArgumentException("Nomor Telepon tidak boleh kosong!");
        }
        this.noHp = noHp;
    }

    public void setUsername(String username) {
        if (username == null || username.isBlank()) {
            throw new IllegalArgumentException("Username tidak boleh kosong!");
        }
        this.username = username;
    }

    public void setPassword(String password) {
        if (password == null || password.isEmpty()) {
            throw new IllegalArgumentException("Password tidak boleh kosong!");
        }
        this.password = password;
    }

    /*
     * Metode Lain (Untuk Di @Override)
     */
    // Dengan pembatasan karakter:
    // Di sisi kiri dengan format "%-[jumlah]s"
    // Di sisi kanan setelah titik dua yang karakter dibatasi dengan masing masing
    // menggunakan "%.[batas]s"/dot
    public String getInfoProfil() {
        return String.format(
                "%-16s: %.50s\n" +
                        "%-16s: %.100s\n" +
                        "%-16s: %.16s\n" +
                        "%-16s: %.50s",

                "ID User", this.idUser,
                "Nama", this.nama,
                "No. HP", this.noHp,
                "Username", this.username);
    }

    public abstract void tampilkanMenu();
}
