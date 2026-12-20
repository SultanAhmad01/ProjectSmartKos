package app_SmartKos.kontrak;

public class Fasilitas {

    // Atribut (Encapsulation)
    private String kodeFasilitas;
    private String namaBarang;
    private String kondisi;
    private int jumlah;

    // Constructor
    public Fasilitas(
            String kodeFasilitas,
            String namaBarang,
            String kondisi,
            int jumlah) {

        this.kodeFasilitas = kodeFasilitas;
        this.namaBarang = namaBarang;
        this.kondisi = kondisi;
        this.jumlah = jumlah;
    }

    // Overloaded constructor for default values
    public Fasilitas(String kodeFasilitas, String namaBarang) {
        this(kodeFasilitas, namaBarang, "Baik", 1);
    }

    // Menampilkan detail fasilitas
    public String getDetailFasilitas() {
        return "Kode Fasilitas : " + kodeFasilitas +
                "\nNama Barang    : " + namaBarang +
                "\nKondisi        : " + kondisi +
                "\nJumlah         : " + jumlah;
    }

    // Getter dan Setter
    public String getKodeFasilitas() {
        return kodeFasilitas;
    }

    public void setKodeFasilitas(String kodeFasilitas) {
        this.kodeFasilitas = kodeFasilitas;
    }

    public String getNamaBarang() {
        return namaBarang;
    }

    public void setNamaBarang(String namaBarang) {
        this.namaBarang = namaBarang;
    }

    public String getKondisi() {
        return kondisi;
    }

    public void setKondisi(String kondisi) {
        this.kondisi = kondisi;
    }

    public int getJumlah() {
        return jumlah;
    }

    public void setJumlah(int jumlah) {
        this.jumlah = jumlah;
    }
}
