package com.mycompany.klinikkecantikan.model;
import java.io.Serializable;

import java.util.Locale;
/** Class dasar untuk data perawatan klinik.*/
public abstract class Perawatan implements Serializable {
    private static final long serialVersionUID = 1L;
    private static final int MIN_DURASI = 5;
    private static final int MAX_DURASI = 240;
    private String nama;
    private int harga;
    private int durasiMenit;
    private java.time.LocalDate tanggalPerawatan;
    private String deskripsi;
    private boolean tersedia = true;
    private static int totalPerawatan = 0;

    public Perawatan(String nama, int harga, int durasiMenit) {
        this.nama = nama;
        setHarga(harga);
        setDurasiMenit(durasiMenit);
        totalPerawatan++;
    }

    public String getNama() { return this.nama; }
    public int getHarga() { return this.harga; }
    public int getDurasiMenit() { return this.durasiMenit; }

    public void setNama(String nama) {
        if (nama != null && !nama.trim().isEmpty()) {
            this.nama = nama;
        } else {
            System.out.println("Nama perawatan tidak boleh kosong!");
        }
    }

    public void setHarga(int harga) {
        if (harga <= 0) {
            throw new
    IllegalArgumentException("Harga harus lebih dari 0") ;
        }
        this.harga = harga;
        }
    
/** Memvalidasi durasi perawatan dalam menit */
    public void setDurasiMenit(int durasiMenit) {
        if (durasiMenit >= MIN_DURASI && durasiMenit <= MAX_DURASI) {
            this.durasiMenit = durasiMenit;
        } else {
           System.out.println("Durasi harus " + MIN_DURASI + "-" + MAX_DURASI + " menit, diset ke 30 menit.");
            this.durasiMenit = 30;
        }
    }

    public static int getTotalPerawatan() { return totalPerawatan; }

    public static String formatRupiah(int angka) {
        return String.format(Locale.forLanguageTag("id-ID"), "Rp %,d", angka);
    }

    public void tampilkanInfo() {
        System.out.printf("%-10s | %-22s | %-12s | %3d menit%n",
                "[Umum]", this.nama, formatRupiah(this.harga), this.durasiMenit);
    }

    public void infoPersiapan() {
        System.out.println("   -> Persiapan: datang 10 menit sebelum jadwal.");
    }

    public void prosesPerawatan() {
        System.out.println("   -> [PROSES] Perawatan umum dimulai oleh terapis.");
    }

    public abstract void hitungBiayaTambahan();
        public static void setTotalPerawatan(int n) { totalPerawatan = n; }
            // Mengembalikan info perawatan dalam bentuk String (untuk ditampilkan di GUI)
    public String getInfoTeks() {
        String kategori = getClass().getSimpleName().replace("Perawatan", "");
        String hargaTeks = String.format("%,d", getHarga()).replace(',', '.');
        return String.format("[%s] %s | Rp %s | %d menit",
                kategori, getNama(), hargaTeks, getDurasiMenit());
    }
public java.time.LocalDate getTanggalPerawatan() {
    return tanggalPerawatan;
}

public void setTanggalPerawatan(java.time.LocalDate tanggalPerawatan) {
    this.tanggalPerawatan = tanggalPerawatan;
}

public String getDeskripsi() {
    return deskripsi;
}

public void setDeskripsi(String deskripsi) {
    this.deskripsi = deskripsi;
}

public boolean isTersedia() {
    return tersedia;
}

public void setTersedia(boolean tersedia) {
    this.tersedia = tersedia;
}
}