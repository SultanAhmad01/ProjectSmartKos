# Database SmartKos

Data contoh aplikasi disimpan di `smartkos_seed.sql`. Data tersebut **bukan lagi dimasukkan oleh `DataSeeder.java`** dan tidak dibuat ulang ke memory saat aplikasi startup.

## Urutan instalasi database

1. Jalankan MySQL dari Laragon.
2. Buat database:

   ```sql
   CREATE DATABASE smartkos
   CHARACTER SET utf8mb4
   COLLATE utf8mb4_unicode_ci;
   ```

3. Pastikan `backend/src/main/resources/application.properties` mengarah ke MySQL Laragon.
4. Jalankan backend satu kali. Hibernate akan membuat tabel berdasarkan JPA entity karena konfigurasi development memakai `spring.jpa.hibernate.ddl-auto=update`.
5. Buka phpMyAdmin atau HeidiSQL, pilih database `smartkos`, lalu import `smartkos_seed.sql`.
6. Restart backend, lalu login di frontend.

`smartkos_seed.sql` memakai `INSERT IGNORE`, jadi aman diimpor ulang untuk row yang primary key-nya sudah ada. Jika ingin mengulang database dari nol, hapus database `smartkos`, buat ulang, jalankan backend, lalu import seed.

## Akun demo

Password disimpan menggunakan BCrypt hash. Hash untuk keempat akun demo sudah diverifikasi terhadap password yang tercantum di bawah.

| Role | Username | Password |
|---|---|---|
| Pemilik | `admin` | `admin123` |
| Penghuni | `rizky` | `rizky123` |
| Penghuni | `nadia` | `nadia123` |
| Penghuni | `dimas` | `dimas123` |

Ganti password akun demo sebelum aplikasi digunakan di luar lingkungan tugas kuliah.

## Konfigurasi koneksi

Default di `application.properties`:

- Host: `localhost`
- Port: `3306`
- Database: `smartkos`
- Username: `root`
- Password: kosong

Jika Laragon memakai konfigurasi berbeda, atur environment variables `DB_URL`, `DB_USERNAME`, dan `DB_PASSWORD`.
