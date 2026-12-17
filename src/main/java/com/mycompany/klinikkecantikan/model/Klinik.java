package com.mycompany.klinikkecantikan.model;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.FileWriter;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Scanner;

/**
 * Lapisan Model: mengelola daftar perawatan klinik, aturan bisnis,
 * dan penyimpanan file. Class ini tidak boleh memakai javafx.*.
 */
public class Klinik {

    /** Nama file default untuk data objek (serialization). */
    public static final String FILE_DATA = "data_klinik.dat";
    /** Nama file default untuk log aktivitas. */
    public static final String FILE_LOG = "log_klinik.txt";

    private final List<Perawatan> daftar = new ArrayList<>();
    private final String fileData;
    private final String fileLog;

    /** Membuat Klinik dengan nama file default. */
    public Klinik() {
        this(FILE_DATA, FILE_LOG);
    }

    /**
     * Membuat Klinik dengan nama file tertentu (dipakai saat pengujian).
     * @param fileData nama file data objek
     * @param fileLog nama file log
     */
    public Klinik(String fileData, String fileLog) {
        this.fileData = fileData;
        this.fileLog = fileLog;
    }

    /**
     * Mengambil daftar perawatan dalam bentuk hanya-baca.
     * @return daftar yang tidak dapat diubah dari luar class
     */
    public List<Perawatan> getDaftar() {
        return Collections.unmodifiableList(daftar);
    }

    /**
     * Mengambil jumlah perawatan yang terdaftar.
     * @return jumlah perawatan
     */
    public int getJumlah() {
        return daftar.size();
    }

    /**
     * Menambah perawatan baru setelah data divalidasi.
     * @param p objek perawatan yang akan ditambahkan
     * @throws IllegalArgumentException jika data tidak valid atau nama sudah terdaftar
     */
    public void tambah(Perawatan p) {
        if (p == null) {
            throw new IllegalArgumentException("Data perawatan tidak boleh kosong.");
        }
        if (p.getNama() == null || p.getNama().trim().isEmpty()) {
            throw new IllegalArgumentException("Nama perawatan wajib diisi.");
        }
        if (p.getHarga() <= 0) {
            throw new IllegalArgumentException("Harga harus lebih dari 0.");
        }
        if (p.getDurasiMenit() <= 0) {
            throw new IllegalArgumentException("Durasi harus lebih dari 0 menit.");
        }
        for (Perawatan x : daftar) {
            if (x.getNama().equalsIgnoreCase(p.getNama().trim())) {
                throw new IllegalArgumentException("Perawatan '" + p.getNama() + "' sudah terdaftar.");
            }
        }
        daftar.add(p);
    }

    /** Mengisi lima data perawatan awal. */
    public void isiDataAwal() {
        daftar.add(new PerawatanWajah("Facial Acne Care", 250000, 60, "Berminyak"));
        daftar.add(new PerawatanWajah("Facial Hydrating", 300000, 75, "Kering"));
        daftar.add(new PerawatanTubuh("Body Scrub", 200000, 60, "Seluruh Tubuh"));
        daftar.add(new PerawatanRambut("Hair Spa", 180000, 50, "Keriting"));
        daftar.add(new PerawatanRambut("Creambath", 120000, 45, "Rontok"));
    }

    /**
     * Mencari perawatan berdasarkan nama.
     * @param kata kata kunci (kosong berarti semua data)
     * @return daftar perawatan yang cocok
     */
    public List<Perawatan> cari(String kata) {
        String kunci = (kata == null) ? "" : kata.trim().toLowerCase();
        List<Perawatan> hasil = new ArrayList<>();
        for (Perawatan p : daftar) {
            if (kunci.isEmpty() || p.getNama().toLowerCase().contains(kunci)) {
                hasil.add(p);
            }
        }
        return hasil;
    }

    /**
     * Menyimpan seluruh daftar ke file (Serialization).
     * @throws IOException jika file gagal ditulis
     */
    public void simpan() throws IOException {
        try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(fileData))) {
            out.writeObject(new ArrayList<>(daftar));
        }
    }

    /**
     * Memuat daftar dari file (Deserialization).
     * @return true jika file ditemukan dan dimuat, false jika file belum ada
     * @throws IOException jika file gagal dibaca
     * @throws ClassNotFoundException jika class pada file tidak dikenali
     */
    @SuppressWarnings("unchecked")
    public boolean muat() throws IOException, ClassNotFoundException {
        File f = new File(fileData);
        if (!f.exists()) {
            return false;
        }
        try (ObjectInputStream in = new ObjectInputStream(new FileInputStream(f))) {
            List<Perawatan> hasil = (List<Perawatan>) in.readObject();
            daftar.clear();
            daftar.addAll(hasil);
        }
        Perawatan.setTotalPerawatan(daftar.size());
        return true;
    }

    /**
     * Mencatat aktivitas ke file log (mode append).
     * @param aktivitas teks aktivitas
     * @throws IOException jika file log gagal ditulis
     */
    public void catatLog(String aktivitas) throws IOException {
        try (FileWriter w = new FileWriter(fileLog, true)) {
            w.write(aktivitas + "\n");
        }
    }

    /**
     * Membaca seluruh isi file log.
     * @return isi log, atau pesan jika log belum ada
     * @throws IOException jika file log gagal dibaca
     */
    public String bacaLog() throws IOException {
        File f = new File(fileLog);
        if (!f.exists()) {
            return "Belum ada log.";
        }
        StringBuilder sb = new StringBuilder();
        try (Scanner s = new Scanner(f)) {
            while (s.hasNextLine()) {
                sb.append(s.nextLine()).append("\n");
            }
        }
        return sb.toString();
    }
}
