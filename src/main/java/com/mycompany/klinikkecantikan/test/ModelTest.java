package com.mycompany.klinikkecantikan.test;

import com.mycompany.klinikkecantikan.model.Klinik;
import com.mycompany.klinikkecantikan.model.PerawatanWajah;
import java.io.File;

/** Pengujian lapisan Model tanpa membuka GUI. Jalankan dengan opsi VM -ea. */
public class ModelTest {

    private static final String FILE_DATA_TES = "test_data.dat";
    private static final String FILE_LOG_TES = "test_log.txt";

    public static void main(String[] args) throws Exception {
        boolean aktif = false;
        assert aktif = true;
        if (!aktif) {
            System.out.println("PERINGATAN: assert belum aktif, jalankan dengan -ea");
            return;
        }
        testTambahValid();
        testNamaKosong();
        testHargaTidakValid();
        testNamaDuplikat();
        testEnkapsulasi();
        testSimpanMuat();
        System.out.println("=== SEMUA TEST SELESAI ===");
    }

    private static Klinik klinikBaru() {
        return new Klinik(FILE_DATA_TES, FILE_LOG_TES);
    }

    // Positive test
    private static void testTambahValid() {
        Klinik k = klinikBaru();
        k.tambah(new PerawatanWajah("Facial Brightening", 220000, 50, "Normal"));
        assert k.getJumlah() == 1 : "Jumlah harus 1";
        assert k.cari("bright").size() == 1 : "Pencarian harus menemukan 1 data";
        System.out.println("[PASS] testTambahValid");
    }

    // Negative test
    private static void testNamaKosong() {
        Klinik k = klinikBaru();
        try {
            k.tambah(new PerawatanWajah("  ", 100000, 30, "Normal"));
            assert false : "Seharusnya melempar IllegalArgumentException";
        } catch (IllegalArgumentException e) {
            assert k.getJumlah() == 0 : "Data tidak boleh bertambah";
        }
        System.out.println("[PASS] testNamaKosong");
    }

    // Negative test
    private static void testHargaTidakValid() {
        Klinik k = klinikBaru();
        try {
            k.tambah(new PerawatanWajah("Facial Murah", 0, 30, "Normal"));
            assert false : "Seharusnya melempar IllegalArgumentException";
        } catch (IllegalArgumentException e) {
            assert k.getJumlah() == 0 : "Data tidak boleh bertambah";
        }
        System.out.println("[PASS] testHargaTidakValid");
    }

    // Negative test (keunikan data)
    private static void testNamaDuplikat() {
        Klinik k = klinikBaru();
        k.tambah(new PerawatanWajah("Facial Acne Care", 250000, 60, "Berminyak"));
        try {
            k.tambah(new PerawatanWajah("facial acne care", 250000, 60, "Berminyak"));
            assert false : "Seharusnya menolak nama duplikat";
        } catch (IllegalArgumentException e) {
            assert k.getJumlah() == 1 : "Jumlah tetap 1";
        }
        System.out.println("[PASS] testNamaDuplikat");
    }

    // Enkapsulasi
    private static void testEnkapsulasi() {
        Klinik k = klinikBaru();
        try {
            k.getDaftar().add(new PerawatanWajah("Curang", 100000, 30, "Normal"));
            assert false : "Seharusnya melempar UnsupportedOperationException";
        } catch (UnsupportedOperationException e) {
            assert k.getJumlah() == 0 : "Daftar tidak boleh berubah";
        }
        System.out.println("[PASS] testEnkapsulasi");
    }

    // Integration test File I/O
    private static void testSimpanMuat() throws Exception {
        Klinik k1 = klinikBaru();
        k1.tambah(new PerawatanWajah("Facial Brightening", 220000, 50, "Normal"));
        k1.simpan();
        k1.catatLog("Tambah perawatan: Facial Brightening");

        Klinik k2 = klinikBaru();
        assert k2.muat() : "File data harus ditemukan";
        assert k2.getJumlah() == 1 : "Data hasil muat harus 1";
        assert k2.getDaftar().get(0).getNama().equals("Facial Brightening") : "Nama harus sama";
        assert k2.bacaLog().contains("Facial Brightening") : "Log harus terbaca";

        new File(FILE_DATA_TES).delete();
        new File(FILE_LOG_TES).delete();
        System.out.println("[PASS] testSimpanMuat");
    }
}
