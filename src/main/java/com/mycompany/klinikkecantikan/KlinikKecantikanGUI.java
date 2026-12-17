package com.mycompany.klinikkecantikan;

import com.mycompany.klinikkecantikan.controller.FormPerawatanController;
import com.mycompany.klinikkecantikan.model.PerawatanRambut;
import com.mycompany.klinikkecantikan.model.PerawatanTubuh;
import com.mycompany.klinikkecantikan.model.PerawatanWajah;
import com.mycompany.klinikkecantikan.model.Perawatan;
import com.mycompany.klinikkecantikan.model.Klinik;
import java.io.File;
import java.io.FileNotFoundException;
import java.util.Scanner;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;

public class KlinikKecantikanGUI extends Application {

    private static final int TAMBAH_KAPASITAS = 10;
    private static final String BTN = "-fx-background-color: #2563eb; -fx-text-fill: white; -fx-font-weight: bold;";
    private static final String BTN_HOVER = "-fx-background-color: #1d4ed8; -fx-text-fill: white; -fx-font-weight: bold;";
    private static final String SIDE = "-fx-background-color: #e2e8f0; -fx-text-fill: #1e293b;";
    private static final String SIDE_HOVER = "-fx-background-color: #cbd5e1; -fx-text-fill: #1e293b;";

    private Perawatan[] daftar = new Perawatan[10];
    private int jumlah = 0;
    private final Klinik klinik = new Klinik();

    private Stage stage;
    private Scene sceneLogin;
    private Scene sceneDashboard;

    private TextArea taOutput = new TextArea();
    private TextField tfCari = new TextField();
    private Label lblStatus = new Label("Siap.");
    private Label lblPetugas = new Label();

    @Override
    public void start(Stage primaryStage) {
        stage = primaryStage;

        // Memuat data dari file (Deserialization), jika kosong isi data awal
        jumlah = KlinikKecantikan.muatData(daftar);
        if (jumlah == 0) {
            isiDataAwal();
        }

        sceneLogin = buatSceneLogin();
        sceneDashboard = buatSceneDashboard();

        // Pengaturan Stage
        stage.setTitle("Klinik Glow - Login Petugas");
        stage.setScene(sceneLogin);
        stage.setResizable(false);
        stage.centerOnScreen();
        stage.setOnCloseRequest(e -> KlinikKecantikan.simpanData(daftar, jumlah));
        stage.show();
    }

    private void isiDataAwal() {
        daftar[jumlah++] = new PerawatanWajah("Facial Acne Care", 250000, 60, "Berminyak");
        daftar[jumlah++] = new PerawatanWajah("Facial Hydrating", 300000, 75, "Kering");
        daftar[jumlah++] = new PerawatanTubuh("Body Scrub", 200000, 60, "Seluruh Tubuh");
        daftar[jumlah++] = new PerawatanRambut("Hair Spa", 180000, 50, "Keriting");
        daftar[jumlah++] = new PerawatanRambut("Creambath", 120000, 45, "Rontok");
    }

    // ===================== SCENE 1: LOGIN =====================
    private Scene buatSceneLogin() {
        Label lblJudul = new Label("KLINIK KECANTIKAN GLOW");
        lblJudul.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");
        Label lblSub = new Label("Login Petugas");

        TextField tfUser = new TextField();
        tfUser.setPromptText("Username");
        PasswordField pfPass = new PasswordField();
        pfPass.setPromptText("Password");

        // Layout: GridPane untuk form
        GridPane form = new GridPane();
        form.setHgap(10);
        form.setVgap(10);
        form.setAlignment(Pos.CENTER);
        form.add(new Label("Username:"), 0, 0);
        form.add(tfUser, 1, 0);
        form.add(new Label("Password:"), 0, 1);
        form.add(pfPass, 1, 1);

        Button btnLogin = new Button("Masuk");
        btnLogin.setPrefWidth(100);
        aturHover(btnLogin, BTN, BTN_HOVER);
        Button btnReset = new Button("Reset");
        btnReset.setPrefWidth(100);

        // Layout: HBox untuk tombol
        HBox boxTombol = new HBox(10, btnLogin, btnReset);
        boxTombol.setAlignment(Pos.CENTER);

        Label lblInfo = new Label("Tips: tekan Enter untuk masuk, atau ESC untuk reset form.");
        lblInfo.setStyle("-fx-font-size: 11px; -fx-text-fill: #666666;");

        // Layout: VBox sebagai root
        VBox root = new VBox(12, lblJudul, lblSub, form, boxTombol, lblInfo);
        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(20));
        Scene scene = new Scene(root, 440, 320);

        Runnable aksiLogin = () -> {
            String user = tfUser.getText().trim();
            String pass = pfPass.getText();
            if (user.equalsIgnoreCase("admin") && pass.equals("1234")) {
                tfUser.clear();
                pfPass.clear();
                masukDashboard(user);
            } else {
                lblInfo.setText("Login gagal! Gunakan username 'admin' dan password '1234'.");
                lblInfo.setStyle("-fx-font-size: 11px; -fx-text-fill: #dc2626;");
            }
        };

        // Event 1: ActionEvent (klik tombol dan Enter di PasswordField)
        btnLogin.setOnAction(e -> aksiLogin.run());
        pfPass.setOnAction(e -> aksiLogin.run());
        btnReset.setOnAction(e -> {
            tfUser.clear();
            pfPass.clear();
            lblInfo.setText("Form login telah dibersihkan.");
            lblInfo.setStyle("-fx-font-size: 11px; -fx-text-fill: #666666;");
        });

        // Event 3: KeyEvent (shortcut ESC untuk reset form)
        scene.setOnKeyPressed(e -> {
            if (e.getCode() == KeyCode.ESCAPE) {
                tfUser.clear();
                pfPass.clear();
                lblInfo.setText("Shortcut [ESC] dipakai: form direset.");
            }
        });
        return scene;
    }

    // ===================== SCENE 2: DASHBOARD =====================
    private Scene buatSceneDashboard() {
        // ---- TOP: navbar (HBox) ----
        Label lblNav = new Label("Klinik Kecantikan Glow");
        lblNav.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: white;");
        lblPetugas.setStyle("-fx-text-fill: white;");
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        Button btnLogout = new Button("Logout");
        HBox navbar = new HBox(12, lblNav, spacer, lblPetugas, btnLogout);
        navbar.setAlignment(Pos.CENTER_LEFT);
        navbar.setPadding(new Insets(10, 15, 10, 15));
        navbar.setStyle("-fx-background-color: #2563eb;");

        // ---- LEFT: sidebar (VBox) ----
        Button btnSemua = new Button("Lihat Semua");
        Button btnLog = new Button("Lihat Log");
        Button btnSimpan = new Button("Simpan Data");
        Button btnForm = new Button("Form Perawatan");

        btnForm.setOnAction(e -> {
            bukaFormPerawatan();
            btnSemua.fire();
        });

        Button[] menu = {btnSemua, btnLog, btnSimpan, btnForm};
        VBox sidebar = new VBox(8);
        sidebar.setPadding(new Insets(15));
        sidebar.setPrefWidth(160);
        sidebar.setStyle("-fx-background-color: #f1f5f9;");
        for (Button b : menu) {
            b.setMaxWidth(Double.MAX_VALUE);
            aturHover(b, SIDE, SIDE_HOVER);
            sidebar.getChildren().add(b);
        }

        // ---- CENTER: pencarian, daftar, form tambah ----
        tfCari.setPromptText("Ketik nama perawatan...");
        HBox.setHgrow(tfCari, Priority.ALWAYS);
        HBox barCari = new HBox(10, new Label("Cari:"), tfCari);
        barCari.setAlignment(Pos.CENTER_LEFT);

        taOutput.setEditable(false);
        taOutput.setStyle("-fx-font-family: 'Consolas'; -fx-font-size: 12px;");
        VBox.setVgrow(taOutput, Priority.ALWAYS);

        ComboBox<String> cbJenis = new ComboBox<>();
        cbJenis.getItems().addAll("Wajah", "Tubuh", "Rambut");
        cbJenis.setValue("Wajah");
        TextField tfNama = new TextField();
        TextField tfHarga = new TextField();
        TextField tfDurasi = new TextField();
        TextField tfDetail = new TextField();
        Label lblDetail = new Label("Jenis Kulit:");
        Button btnTambah = new Button("Tambah");
        aturHover(btnTambah, BTN, BTN_HOVER);

        GridPane formTambah = new GridPane();
        formTambah.setHgap(10);
        formTambah.setVgap(8);
        formTambah.add(new Label("Jenis:"), 0, 0);
        formTambah.add(cbJenis, 1, 0);
        formTambah.add(new Label("Harga (Rp):"), 2, 0);
        formTambah.add(tfHarga, 3, 0);
        formTambah.add(new Label("Nama:"), 0, 1);
        formTambah.add(tfNama, 1, 1);
        formTambah.add(new Label("Durasi (menit):"), 2, 1);
        formTambah.add(tfDurasi, 3, 1);
        formTambah.add(lblDetail, 0, 2);
        formTambah.add(tfDetail, 1, 2);
        formTambah.add(btnTambah, 3, 2);

        Label lblFormJudul = new Label("Tambah Perawatan Baru");
        lblFormJudul.setStyle("-fx-font-weight: bold;");
        VBox center = new VBox(10, barCari, taOutput, lblFormJudul, formTambah);
        center.setPadding(new Insets(15));

        // ---- BOTTOM: status bar (HBox) ----
        HBox statusBar = new HBox(lblStatus);
        statusBar.setPadding(new Insets(6, 15, 6, 15));
        statusBar.setStyle("-fx-background-color: #e2e8f0;");

        // ---- Layout utama: BorderPane ----
        BorderPane root = new BorderPane();
        root.setTop(navbar);
        root.setLeft(sidebar);
        root.setCenter(center);
        root.setBottom(statusBar);
        Scene scene = new Scene(root, 900, 620);

        // Event 1: ActionEvent
        cbJenis.setOnAction(e -> {
            String j = cbJenis.getValue();
            if ("Wajah".equals(j)) {
                lblDetail.setText("Jenis Kulit:");
            } else if ("Tubuh".equals(j)) {
                lblDetail.setText("Area Tubuh:");
            } else {
                lblDetail.setText("Jenis Rambut:");
            }
        });
        btnSemua.setOnAction(e -> {
            tfCari.clear();
            tampilkan("");
        });
        btnLog.setOnAction(e -> {
            taOutput.setText(bacaLogTeks());
            lblStatus.setText("Menampilkan isi log_klinik.txt");
        });
        btnSimpan.setOnAction(e -> {
            KlinikKecantikan.simpanData(daftar, jumlah);
            lblStatus.setText("Data berhasil disimpan (Serialization) ke data_klinik.dat");
        });
        btnLogout.setOnAction(e -> keluarKeLogin());

        btnTambah.setOnAction(e -> {
            String nama = tfNama.getText().trim();
            String detail = tfDetail.getText().trim();
            if (nama.isEmpty() || detail.isEmpty()) {
                lblStatus.setText("Nama dan " + lblDetail.getText().replace(":", "") + " wajib diisi!");
                return;
            }
            if (jumlah >= daftar.length) {
                lblStatus.setText("Kapasitas penuh (maksimal " + daftar.length + " perawatan).");
                return;
            }
            try {
                int harga = Integer.parseInt(tfHarga.getText().trim());
                int durasi = Integer.parseInt(tfDurasi.getText().trim());
                String jenis = cbJenis.getValue();
                if ("Wajah".equals(jenis)) {
                    daftar[jumlah] = new PerawatanWajah(nama, harga, durasi, detail);
                } else if ("Tubuh".equals(jenis)) {
                    daftar[jumlah] = new PerawatanTubuh(nama, harga, durasi, detail);
                } else {
                    daftar[jumlah] = new PerawatanRambut(nama, harga, durasi, detail);
                }
                jumlah++;
                KlinikKecantikan.catatLog("Tambah perawatan (GUI): " + nama);
                tfNama.clear();
                tfHarga.clear();
                tfDurasi.clear();
                tfDetail.clear();
                tfCari.clear();
                tampilkan("");
                lblStatus.setText("Sukses! Perawatan '" + nama + "' berhasil ditambahkan.");
            } catch (NumberFormatException ex) {
                lblStatus.setText("Harga dan durasi harus berupa angka!");
            }
        });

        // Event 2: MouseEvent (double-click pada daftar)
        taOutput.setOnMouseClicked(e -> {
            if (e.getClickCount() == 2) {
                tfCari.clear();
                tampilkan("");
                lblStatus.setText("Double-click: daftar dimuat ulang (" + jumlah + " perawatan).");
            }
        });

        // Event 3: KeyEvent (live search dan shortcut ESC)
        tfCari.setOnKeyReleased(e -> tampilkan(tfCari.getText().trim()));
        scene.setOnKeyPressed(e -> {
            if (e.getCode() == KeyCode.ESCAPE) {
                tfCari.clear();
                tampilkan("");
                lblStatus.setText("Shortcut [ESC]: pencarian dibersihkan.");
            }
        });
        return scene;
    }

    // ===================== PINDAH SCENE =====================
    private void masukDashboard(String user) {
        lblPetugas.setText("Petugas: " + user);
        KlinikKecantikan.catatLog("Login petugas: " + user);
        tampilkan("");
        lblStatus.setText("Berhasil login sebagai " + user + ".");
        stage.setTitle("Klinik Glow - Dashboard Utama");
        stage.setScene(sceneDashboard);
        stage.setResizable(true);
        stage.setMinWidth(860);
        stage.setMinHeight(600);
        stage.sizeToScene();
        stage.centerOnScreen();
    }

    private void keluarKeLogin() {
        KlinikKecantikan.simpanData(daftar, jumlah);
        KlinikKecantikan.catatLog("Logout petugas");
        stage.setMinWidth(0);
        stage.setMinHeight(0);
        stage.setTitle("Klinik Glow - Login Petugas");
        stage.setScene(sceneLogin);
        stage.setResizable(false);
        stage.sizeToScene();
        stage.centerOnScreen();
    }

    // ===================== INTEGRASI DENGAN MODEL =====================
    private void tampilkan(String kata) {
        StringBuilder sb = new StringBuilder();
        int no = 0;
        for (int i = 0; i < jumlah; i++) {
            Perawatan p = daftar[i];
            if (kata.isEmpty() || p.getNama().toLowerCase().contains(kata.toLowerCase())) {
                no++;
                sb.append(no).append(". ").append(p.getInfoTeks()).append("\n");
            }
        }
        if (no == 0) {
            sb.append("Tidak ada perawatan yang cocok.");
        }
        taOutput.setText(sb.toString());
        lblStatus.setText("Menampilkan " + no + " dari " + jumlah + " perawatan.");
    }

    private String bacaLogTeks() {
        File f = new File("log_klinik.txt");
        if (!f.exists()) {
            return "Belum ada log.";
        }
        StringBuilder sb = new StringBuilder();
        try (Scanner mesinBaca = new Scanner(f)) {
            while (mesinBaca.hasNextLine()) {
                sb.append(mesinBaca.nextLine()).append("\n");
            }
        } catch (FileNotFoundException e) {
            return "Gagal membuka file log.";
        }
        return sb.toString();
    }

    // Event 2: MouseEvent (efek hover pada tombol)
    private void aturHover(Button b, String normal, String hover) {
        b.setStyle(normal);
        b.setOnMouseEntered(e -> b.setStyle(hover));
        b.setOnMouseExited(e -> b.setStyle(normal));
    }

    public static void main(String[] args) {
        launch(args);
    }

    private void bukaFormPerawatan() {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/com/mycompany/klinikkecantikan/view/FormPerawatan.fxml"));

            Parent root = loader.load();

            FormPerawatanController controller
                    = loader.getController();

            controller.setPenyimpan(this::tambahPerawatan);

            Stage formStage = new Stage();
            formStage.setTitle("Form Perawatan Klinik Glow");
            formStage.setScene(new Scene(root));
            formStage.showAndWait();

        } catch (Exception e) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Kesalahan");
            alert.setContentText(
                    "Gagal membuka form: " + e.getMessage());
            alert.showAndWait();
        }
    }

    private void tambahPerawatan(Perawatan perawatan) {
        Klinik validasi = new Klinik();

        for (int i = 0; i < jumlah; i++) {
            validasi.tambah(daftar[i]);
        }

        validasi.tambah(perawatan);

        if (jumlah >= daftar.length) {
            daftar = java.util.Arrays.copyOf(
                    daftar, daftar.length + TAMBAH_KAPASITAS);
        }

        daftar[jumlah++] = perawatan;
    }
}
