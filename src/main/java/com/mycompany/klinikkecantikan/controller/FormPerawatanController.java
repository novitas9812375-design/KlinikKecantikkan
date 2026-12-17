package com.mycompany.klinikkecantikan.controller;

import com.mycompany.klinikkecantikan.model.PerawatanRambut;
import com.mycompany.klinikkecantikan.model.PerawatanTubuh;
import com.mycompany.klinikkecantikan.model.PerawatanWajah;
import com.mycompany.klinikkecantikan.model.Perawatan;
import java.time.LocalDate;
import java.util.Optional;
import java.util.function.Consumer;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;

public class FormPerawatanController {

    @FXML private ComboBox<String> cmbJenis;
    @FXML private TextField txtNama;
    @FXML private TextField txtHarga;
    @FXML private TextField txtDurasi;
    @FXML private DatePicker dpTanggal;
    @FXML private TextArea txtDeskripsi;
    @FXML private CheckBox chkTersedia;

    private Consumer<Perawatan> penyimpan;

    public void setPenyimpan(Consumer<Perawatan> penyimpan) {
        this.penyimpan = penyimpan;
    }

    @FXML
    private void initialize() {
        cmbJenis.getItems().addAll("Wajah", "Rambut", "Tubuh");
        cmbJenis.setValue("Wajah");
        dpTanggal.setValue(LocalDate.now());
        chkTersedia.setSelected(true);
    }

    @FXML
    private void handleSimpan(ActionEvent event) {
        event.consume();

        String nama = txtNama.getText().trim();
        String jenis = cmbJenis.getValue();

        if (nama.isEmpty() ||
            txtHarga.getText().trim().isEmpty() ||
            txtDurasi.getText().trim().isEmpty() ||
            txtDeskripsi.getText().trim().isEmpty() ||
            dpTanggal.getValue() == null ||
            jenis == null) {

            tampilkanAlert(Alert.AlertType.WARNING,
                    "Peringatan", "Semua kolom wajib diisi!");
            return;
        }

        try {
            int harga = Integer.parseInt(txtHarga.getText().trim());
            int durasi = Integer.parseInt(txtDurasi.getText().trim());

            if (harga <= 0 || durasi <= 0) {
                tampilkanAlert(Alert.AlertType.WARNING,
                        "Peringatan",
                        "Harga dan durasi harus lebih dari 0!");
                return;
            }

            if (dpTanggal.getValue().isBefore(LocalDate.now())) {
                tampilkanAlert(Alert.AlertType.WARNING,
                        "Tanggal Tidak Valid",
                        "Tanggal tidak boleh sebelum hari ini!");
                return;
            }

            TextInputDialog dialog = new TextInputDialog();
            dialog.setTitle("Detail Perawatan");
            dialog.setHeaderText("Masukkan detail perawatan " + jenis);
            dialog.setContentText("Detail:");

            Optional<String> detail = dialog.showAndWait();

            if (detail.isEmpty()) {
                return;
            }

            if (detail.get().trim().isEmpty()) {
                tampilkanAlert(Alert.AlertType.WARNING,
                        "Peringatan", "Detail wajib diisi!");
                return;
            }

            Alert konfirmasi = new Alert(Alert.AlertType.CONFIRMATION);
            konfirmasi.setTitle("Konfirmasi");
            konfirmasi.setHeaderText("Simpan Data Perawatan");
            konfirmasi.setContentText("Apakah data sudah benar?");

            Optional<ButtonType> hasil = konfirmasi.showAndWait();

            if (hasil.isEmpty() || hasil.get() != ButtonType.OK) {
                return;
            }

            Perawatan perawatan;

            switch (jenis) {
                case "Wajah":
                    perawatan = new PerawatanWajah(
                            nama, harga, durasi, detail.get());
                    break;

                case "Rambut":
                    perawatan = new PerawatanRambut(
                            nama, harga, durasi, detail.get());
                    break;

                default:
                    perawatan = new PerawatanTubuh(
                            nama, harga, durasi, detail.get());
                    break;
            }

            perawatan.setTanggalPerawatan(dpTanggal.getValue());
            perawatan.setDeskripsi(txtDeskripsi.getText().trim());
            perawatan.setTersedia(chkTersedia.isSelected());

            if (penyimpan == null) {
                tampilkanAlert(Alert.AlertType.ERROR,
                        "Kesalahan",
                        "Form belum terhubung dengan penyimpanan.");
                return;
            }

            penyimpan.accept(perawatan);

            tampilkanAlert(Alert.AlertType.INFORMATION,
                    "Sukses",
                    "Perawatan " + nama + " berhasil ditambahkan!");

            resetForm();

        } catch (NumberFormatException e) {
            tampilkanAlert(Alert.AlertType.ERROR,
                    "Input Salah",
                    "Harga dan durasi harus berupa angka!");

        } catch (Exception e) {
            tampilkanAlert(Alert.AlertType.ERROR,
                    "Kesalahan", e.getMessage());
            e.printStackTrace();
        }
    }

    @FXML
    private void handleReset(ActionEvent event) {
        event.consume();
        resetForm();
    }

    private void resetForm() {
        txtNama.clear();
        txtHarga.clear();
        txtDurasi.clear();
        txtDeskripsi.clear();
        cmbJenis.setValue("Wajah");
        dpTanggal.setValue(LocalDate.now());
        chkTersedia.setSelected(true);
    }

    private void tampilkanAlert(Alert.AlertType tipe,
            String judul, String pesan) {

        Alert alert = new Alert(tipe);
        alert.setTitle(judul);
        alert.setHeaderText(null);
        alert.setContentText(pesan);
        alert.showAndWait();
    }
}