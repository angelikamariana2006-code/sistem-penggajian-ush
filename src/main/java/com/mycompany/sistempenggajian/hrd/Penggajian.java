/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package com.mycompany.sistempenggajian.hrd;

import com.mycompany.sistempenggajian.DBConnection;
import com.mycompany.sistempenggajian.LoginSemua;
import com.mycompany.sistempenggajian.pegawai.SlipGaji;
import com.mycompany.sistempenggajian.hrd.Beranda;
import com.mycompany.sistempenggajian.pemilik.laporanDP;
import com.mycompany.sistempenggajian.LoginSemua;
import javax.swing.JFrame;
import java.sql.Connection;
import java.sql.Statement;
import java.sql.ResultSet;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;
import javax.swing.event.DocumentListener;
import javax.swing.event.DocumentEvent;

/**
 *
 * @author User
 */
public class Penggajian extends javax.swing.JFrame {

    /**
     * Creates new form Penggajian
     */
    public Penggajian() {
        initComponents();

        setExtendedState(JFrame.MAXIMIZED_BOTH);

        prosesPenggajianOtomatis();
        tampilData();

        tblPenggajian.getColumn("Detail").setPreferredWidth(100);
        tblPenggajian.getColumn("Detail").setMinWidth(100);
        tblPenggajian.getColumn("Detail").setMaxWidth(120);

        tblPenggajian.getColumn("Detail")
                .setCellRenderer(new ButtonRenderer());

        tblPenggajian.getColumn("Detail")
                .setCellEditor(new ButtonEditor());

        loadSummary();

        java.time.LocalDate now = java.time.LocalDate.now();

        String[] namaBulan = {
            "Januari", "Februari", "Maret",
            "April", "Mei", "Juni",
            "Juli", "Agustus", "September",
            "Oktober", "November", "Desember"
        };

        jLabel2.setText(
                "Input dan verifikasi komponen gaji pegawai — "
                + namaBulan[now.getMonthValue() - 1]
                + " " + now.getYear()
        );

        input_cari.addFocusListener(new java.awt.event.FocusAdapter() {
            public void focusGained(java.awt.event.FocusEvent e) {
                if (input_cari.getText().equals("Cari Nama Pegawai...")) {
                    input_cari.setText("");
                }
            }

            public void focusLost(java.awt.event.FocusEvent e) {
                if (input_cari.getText().isEmpty()) {
                    input_cari.setText("Cari Nama Pegawai...");
                }
            }
        });

        input_cari.getDocument().addDocumentListener(
                new javax.swing.event.DocumentListener() {

            public void insertUpdate(
                    javax.swing.event.DocumentEvent e) {
                cariData();
            }

            public void removeUpdate(
                    javax.swing.event.DocumentEvent e) {
                cariData();
            }

            public void changedUpdate(
                    javax.swing.event.DocumentEvent e) {
                cariData();
            }
        });

        // BERANDA
        btn_beranda.addActionListener(e -> {
            new Beranda().setVisible(true);
            dispose();
        });

        // PENGGAJIAN
        btn_penggajian.addActionListener(e -> {
            new Penggajian().setVisible(true);
            dispose();
        });

        // PRESENSI
        btn_presensi.addActionListener(e -> {
            new FormPresensi().setVisible(true);
            dispose();
        });

        // DATA PEGAWAI
        btn_datapegawai.addActionListener(e -> {
            new FormDataPegawai().setVisible(true);
            dispose();
        });

        // JABATAN
        btn_jabatan.addActionListener(e -> {
            new FormJabatan().setVisible(true);
            dispose();
        });

        // KELUAR
        btn_keluar.addActionListener(e -> {
            new LoginSemua().setVisible(true);
            dispose();
        });

    }

    private void prosesPenggajianOtomatis() {
        String periodeBulanIni = "2026-06";
        int bulan = 6;
        int tahun = 2026;

        try (java.sql.Connection conn = DBConnection.getConnection()) {

            String sqlPegawai = "SELECT p.id_pegawai, j.gaji_pokok "
                    + "FROM pegawai p JOIN jabatan j ON p.id_jabatan = j.id_jabatan";

            try (java.sql.Statement stPegawai = conn.createStatement(); java.sql.ResultSet rsPegawai = stPegawai.executeQuery(sqlPegawai)) {

                while (rsPegawai.next()) {
                    int idPegawai = rsPegawai.getInt("id_pegawai");
                    double gajiPokok = rsPegawai.getDouble("gaji_pokok");

                    double gajiHarian = gajiPokok / 24.0;
                    double perMenit = gajiHarian / 480.0;

                    double totalPotonganTerlambat = 0;
                    double totalBonusLembur = 0;
                    int jumlahHadir = 0;
                    int totalTercatat = 0;

                    String sqlPresensi = "SELECT jam_masuk, jam_pulang, status_presensi "
                            + "FROM presensi WHERE id_pegawai = ? "
                            + "AND MONTH(tgl_presensi) = ? AND YEAR(tgl_presensi) = ?";

                    try (java.sql.PreparedStatement psPresensi = conn.prepareStatement(sqlPresensi)) {
                        psPresensi.setInt(1, idPegawai);
                        psPresensi.setInt(2, bulan);
                        psPresensi.setInt(3, tahun);

                        try (java.sql.ResultSet rsPresensi = psPresensi.executeQuery()) {
                            while (rsPresensi.next()) {
                                totalTercatat++;
                                String status = rsPresensi.getString("status_presensi");
                                java.sql.Time jamMasuk = rsPresensi.getTime("jam_masuk");
                                java.sql.Time jamPulang = rsPresensi.getTime("jam_pulang");

                                if ("izin".equals(status)) {
                                    continue;
                                }

                                if (jamMasuk != null) {
                                    java.time.LocalTime masuk = jamMasuk.toLocalTime();
                                    java.time.LocalTime batasNormal = java.time.LocalTime.of(8, 0);

                                    if (masuk.isAfter(batasNormal)) {
                                        long menitTelat = java.time.Duration.between(batasNormal, masuk).toMinutes();
                                        if (menitTelat >= 20) {
                                            totalPotonganTerlambat += menitTelat * perMenit;
                                        } else {
                                            jumlahHadir++;
                                        }
                                    } else {
                                        jumlahHadir++;
                                    }
                                }

                                if (jamPulang != null) {
                                    java.time.LocalTime pulang = jamPulang.toLocalTime();
                                    java.time.LocalTime batasPulang = java.time.LocalTime.of(16, 0);

                                    if (pulang.isAfter(batasPulang)) {
                                        long menitLembur = java.time.Duration.between(batasPulang, pulang).toMinutes();
                                        double jamLembur = menitLembur / 60.0;
                                        totalBonusLembur += jamLembur * 25000;
                                    }
                                }
                            }
                        }
                    }

                    java.time.LocalDate awal = java.time.LocalDate.of(tahun, bulan, 1);
                    java.time.LocalDate akhir = awal.withDayOfMonth(awal.lengthOfMonth());
                    int totalHariKerja = 0;
                    for (java.time.LocalDate d = awal; !d.isAfter(akhir); d = d.plusDays(1)) {
                        if (d.getDayOfWeek() != java.time.DayOfWeek.SATURDAY
                                && d.getDayOfWeek() != java.time.DayOfWeek.SUNDAY) {
                            totalHariKerja++;
                        }
                    }
                    int jumlahAlpha = Math.max(0, totalHariKerja - totalTercatat);
                    double potonganAlpha = jumlahAlpha * gajiHarian;

                    double totalPotongan = totalPotonganTerlambat + potonganAlpha;
                    double tunjanganTetap = 500000;
                    double totalTunjangan = tunjanganTetap + totalBonusLembur;
                    double totalGaji = gajiPokok + totalTunjangan - totalPotongan;

                    String sqlCek = "SELECT id_penggajian, status FROM penggajian "
                            + "WHERE id_pegawai = ? AND periode = ?";
                    boolean sudahAda = false;
                    String statusLama = null;

                    try (java.sql.PreparedStatement psCek = conn.prepareStatement(sqlCek)) {
                        psCek.setInt(1, idPegawai);
                        psCek.setString(2, periodeBulanIni);
                        try (java.sql.ResultSet rsCek = psCek.executeQuery()) {
                            if (rsCek.next()) {
                                sudahAda = true;
                                statusLama = rsCek.getString("status");
                            }
                        }
                    }

                    if (sudahAda && "diverifikasi".equals(statusLama)) {
                        continue;
                    }

                    if (sudahAda) {
                        String sqlUpdate = "UPDATE penggajian SET total_kehadiran=?, tunjangan=?, "
                                + "potongan=?, total_gaji=? WHERE id_pegawai=? AND periode=?";
                        try (java.sql.PreparedStatement psUpdate = conn.prepareStatement(sqlUpdate)) {
                            psUpdate.setInt(1, jumlahHadir);
                            psUpdate.setDouble(2, totalTunjangan);
                            psUpdate.setDouble(3, totalPotongan);
                            psUpdate.setDouble(4, totalGaji);
                            psUpdate.setInt(5, idPegawai);
                            psUpdate.setString(6, periodeBulanIni);
                            psUpdate.executeUpdate();
                        }
                    } else {
                        String sqlInsert = "INSERT INTO penggajian "
                                + "(id_pegawai, periode, total_kehadiran, tunjangan, potongan, total_gaji, status) "
                                + "VALUES (?, ?, ?, ?, ?, ?, 'menunggu')";
                        try (java.sql.PreparedStatement psInsert = conn.prepareStatement(sqlInsert)) {
                            psInsert.setInt(1, idPegawai);
                            psInsert.setString(2, periodeBulanIni);
                            psInsert.setInt(3, jumlahHadir);
                            psInsert.setDouble(4, totalTunjangan);
                            psInsert.setDouble(5, totalPotongan);
                            psInsert.setDouble(6, totalGaji);
                            psInsert.executeUpdate();
                        }
                    }
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jSeparator8 = new javax.swing.JSeparator();
        jPanel1 = new javax.swing.JPanel();
        jPanel10 = new javax.swing.JPanel();
        jLabel19 = new javax.swing.JLabel();
        btn_keluar = new javax.swing.JButton();
        jLabel20 = new javax.swing.JLabel();
        jPanel2 = new javax.swing.JPanel();
        jLabel15 = new javax.swing.JLabel();
        btn_beranda = new javax.swing.JButton();
        btn_penggajian = new javax.swing.JButton();
        btn_presensi = new javax.swing.JButton();
        jLabel16 = new javax.swing.JLabel();
        btn_datapegawai = new javax.swing.JButton();
        btn_jabatan = new javax.swing.JButton();
        jLabel1 = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();
        jPanel3 = new javax.swing.JPanel();
        jLabel9 = new javax.swing.JLabel();
        jLabel10 = new javax.swing.JLabel();
        jPanel5 = new javax.swing.JPanel();
        jLabel11 = new javax.swing.JLabel();
        jLabel12 = new javax.swing.JLabel();
        jPanel6 = new javax.swing.JPanel();
        jLabel13 = new javax.swing.JLabel();
        jLabel14 = new javax.swing.JLabel();
        jPanel7 = new javax.swing.JPanel();
        jLabel7 = new javax.swing.JLabel();
        jLabel8 = new javax.swing.JLabel();
        jPanel4 = new javax.swing.JPanel();
        jSeparator1 = new javax.swing.JSeparator();
        jLabel18 = new javax.swing.JLabel();
        input_cari = new javax.swing.JTextField();
        jScrollPane1 = new javax.swing.JScrollPane();
        tblPenggajian = new javax.swing.JTable();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        jPanel1.setBackground(new java.awt.Color(255, 255, 255));

        jPanel10.setBackground(new java.awt.Color(255, 255, 255));

        jLabel19.setBackground(new java.awt.Color(51, 102, 0));
        jLabel19.setFont(new java.awt.Font("Segoe UI", 1, 36)); // NOI18N
        jLabel19.setForeground(new java.awt.Color(51, 102, 0));
        jLabel19.setText("Sistem Penggajian");

        btn_keluar.setText("Keluar");
        btn_keluar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn_keluarActionPerformed(evt);
            }
        });

        jLabel20.setIcon(new javax.swing.ImageIcon(getClass().getResource("/icon gaji.png"))); // NOI18N

        javax.swing.GroupLayout jPanel10Layout = new javax.swing.GroupLayout(jPanel10);
        jPanel10.setLayout(jPanel10Layout);
        jPanel10Layout.setHorizontalGroup(
            jPanel10Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel10Layout.createSequentialGroup()
                .addGap(14, 14, 14)
                .addComponent(jLabel20)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel19)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(btn_keluar)
                .addGap(16, 16, 16))
        );
        jPanel10Layout.setVerticalGroup(
            jPanel10Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel10Layout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGroup(jPanel10Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel10Layout.createSequentialGroup()
                        .addGap(7, 7, 7)
                        .addComponent(btn_keluar))
                    .addComponent(jLabel20))
                .addGap(312, 312, 312))
            .addGroup(jPanel10Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel19)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel10, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addComponent(jPanel10, javax.swing.GroupLayout.PREFERRED_SIZE, 71, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, Short.MAX_VALUE))
        );

        jPanel2.setBackground(new java.awt.Color(255, 255, 255));

        jLabel15.setText("MENU UTAMA");

        btn_beranda.setText("Beranda");
        btn_beranda.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn_berandaActionPerformed(evt);
            }
        });

        btn_penggajian.setText("Penggajian");
        btn_penggajian.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn_penggajianActionPerformed(evt);
            }
        });

        btn_presensi.setText("Presensi");
        btn_presensi.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn_presensiActionPerformed(evt);
            }
        });

        jLabel16.setText("MENU MASTER");

        btn_datapegawai.setText("Data Pegawai");
        btn_datapegawai.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn_datapegawaiActionPerformed(evt);
            }
        });

        btn_jabatan.setText("Jabatan");
        btn_jabatan.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn_jabatanActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(jLabel15)
                    .addComponent(jLabel16)
                    .addComponent(btn_jabatan, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(btn_presensi, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(btn_penggajian, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(btn_datapegawai, javax.swing.GroupLayout.DEFAULT_SIZE, 128, Short.MAX_VALUE)
                    .addComponent(btn_beranda, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addContainerGap(66, Short.MAX_VALUE))
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addGap(26, 26, 26)
                .addComponent(jLabel15)
                .addGap(18, 18, 18)
                .addComponent(btn_beranda)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(btn_penggajian)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(btn_presensi)
                .addGap(18, 18, 18)
                .addComponent(jLabel16)
                .addGap(18, 18, 18)
                .addComponent(btn_jabatan)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(btn_datapegawai)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        jLabel1.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel1.setText("Pengelolaan Penggajian");

        jLabel2.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel2.setText("Verifikasi dan pemrosesan gaji pegawai periode Juni 2026");

        jPanel3.setBackground(new java.awt.Color(255, 255, 255));

        jLabel9.setText("TOTAL TUNJANGAN");

        jLabel10.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel10.setForeground(new java.awt.Color(0, 153, 0));
        jLabel10.setText("Rp 9,5 jt");

        javax.swing.GroupLayout jPanel3Layout = new javax.swing.GroupLayout(jPanel3);
        jPanel3.setLayout(jPanel3Layout);
        jPanel3Layout.setHorizontalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel10)
                    .addComponent(jLabel9))
                .addContainerGap(89, Short.MAX_VALUE))
        );
        jPanel3Layout.setVerticalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addGap(18, 18, 18)
                .addComponent(jLabel9)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel10)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        jPanel5.setBackground(new java.awt.Color(255, 255, 255));

        jLabel11.setText("TOTAL POTONGAN");

        jLabel12.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel12.setForeground(new java.awt.Color(204, 0, 51));
        jLabel12.setText("Rp 2,1 jt");

        javax.swing.GroupLayout jPanel5Layout = new javax.swing.GroupLayout(jPanel5);
        jPanel5.setLayout(jPanel5Layout);
        jPanel5Layout.setHorizontalGroup(
            jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel5Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel12)
                    .addComponent(jLabel11))
                .addContainerGap(94, Short.MAX_VALUE))
        );
        jPanel5Layout.setVerticalGroup(
            jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel5Layout.createSequentialGroup()
                .addGap(18, 18, 18)
                .addComponent(jLabel11)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel12)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        jPanel6.setBackground(new java.awt.Color(255, 255, 255));

        jLabel13.setText("TOTAL BERSIH");

        jLabel14.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel14.setForeground(new java.awt.Color(51, 153, 0));
        jLabel14.setText("Rp 42,5 jt");

        javax.swing.GroupLayout jPanel6Layout = new javax.swing.GroupLayout(jPanel6);
        jPanel6.setLayout(jPanel6Layout);
        jPanel6Layout.setHorizontalGroup(
            jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel6Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel14)
                    .addComponent(jLabel13))
                .addContainerGap(85, Short.MAX_VALUE))
        );
        jPanel6Layout.setVerticalGroup(
            jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel6Layout.createSequentialGroup()
                .addGap(18, 18, 18)
                .addComponent(jLabel13)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel14)
                .addContainerGap(20, Short.MAX_VALUE))
        );

        jPanel7.setBackground(new java.awt.Color(255, 255, 255));

        jLabel7.setText("TOTAL GAJI POKOK");

        jLabel8.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel8.setText("Rp 35 jt");

        javax.swing.GroupLayout jPanel7Layout = new javax.swing.GroupLayout(jPanel7);
        jPanel7.setLayout(jPanel7Layout);
        jPanel7Layout.setHorizontalGroup(
            jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel7Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel8)
                    .addComponent(jLabel7))
                .addContainerGap(96, Short.MAX_VALUE))
        );
        jPanel7Layout.setVerticalGroup(
            jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel7Layout.createSequentialGroup()
                .addGap(18, 18, 18)
                .addComponent(jLabel7)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel8)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        jPanel4.setBackground(new java.awt.Color(255, 255, 255));

        jLabel18.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel18.setText("Daftar Penggajian Pegawai");

        input_cari.setText("Cari Nama & ID Pegawai...");
        input_cari.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                input_cariActionPerformed(evt);
            }
        });

        tblPenggajian.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null}
            },
            new String [] {
                "Nama Pegawai", "Jabatan", "Gaji Pokok", "Tunjangan", "Potongan", "Gaji Bersih", "Status", "Detail"
            }
        ));
        tblPenggajian.setToolTipText("");
        jScrollPane1.setViewportView(tblPenggajian);

        javax.swing.GroupLayout jPanel4Layout = new javax.swing.GroupLayout(jPanel4);
        jPanel4.setLayout(jPanel4Layout);
        jPanel4Layout.setHorizontalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jSeparator1)
            .addGroup(jPanel4Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel4Layout.createSequentialGroup()
                        .addComponent(jLabel18)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(input_cari, javax.swing.GroupLayout.PREFERRED_SIZE, 200, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 788, Short.MAX_VALUE))
                .addContainerGap())
        );
        jPanel4Layout.setVerticalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel4Layout.createSequentialGroup()
                .addGap(21, 21, 21)
                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel18)
                    .addComponent(input_cari, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addComponent(jSeparator1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 459, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap())
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addGroup(layout.createSequentialGroup()
                .addComponent(jPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(layout.createSequentialGroup()
                                .addComponent(jPanel7, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(jPanel3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(jPanel5, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(jPanel6, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                            .addGroup(layout.createSequentialGroup()
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(jLabel1)
                                    .addComponent(jLabel2))
                                .addGap(0, 0, Short.MAX_VALUE)))
                        .addGap(6, 6, 6))
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(jPanel4, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addContainerGap())))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(jLabel1)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jLabel2)
                        .addGap(30, 30, 30)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(jPanel6, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(jPanel3, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(jPanel7, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(jPanel5, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                        .addGap(29, 29, 29)
                        .addComponent(jPanel4, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addContainerGap(12, Short.MAX_VALUE))
                    .addComponent(jPanel2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    public void tampilData() {

        DefaultTableModel model = new DefaultTableModel() {
            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 8;
            }
        };

        model.addColumn("ID Pegawai");
        model.addColumn("Nama Pegawai");
        model.addColumn("Jabatan");
        model.addColumn("Gaji Pokok");
        model.addColumn("Tunjangan");
        model.addColumn("Potongan");
        model.addColumn("Gaji Bersih");
        model.addColumn("Status");
        model.addColumn("Detail");

        java.text.NumberFormat fmt
                = new java.text.DecimalFormat("#,###");

        String periode
                = java.time.LocalDate.now().getYear()
                + "-"
                + String.format("%02d",
                        java.time.LocalDate.now().getMonthValue());

        try {

            Connection conn = DBConnection.getConnection();

            String sql
                    = "SELECT p.id_pegawai, p.nama, j.nama_jabatan, "
                    + "j.gaji_pokok, pg.tunjangan, "
                    + "pg.potongan, pg.total_gaji, pg.status "
                    + "FROM penggajian pg "
                    + "JOIN pegawai p "
                    + "ON pg.id_pegawai=p.id_pegawai "
                    + "JOIN jabatan j "
                    + "ON p.id_jabatan=j.id_jabatan "
                    + "WHERE pg.periode=?";

            java.sql.PreparedStatement ps
                    = conn.prepareStatement(sql);

            ps.setString(1, periode);

            ResultSet rs = ps.executeQuery();

            while (rs.next()) {

                model.addRow(new Object[]{
                    rs.getInt("id_pegawai"),
                    rs.getString("nama"),
                    rs.getString("nama_jabatan"),
                    "Rp "
                    + fmt.format(
                    rs.getDouble("gaji_pokok")
                    ),
                    "Rp "
                    + fmt.format(
                    rs.getDouble("tunjangan")
                    ),
                    "Rp "
                    + fmt.format(
                    rs.getDouble("potongan")
                    ),
                    "Rp "
                    + fmt.format(
                    rs.getDouble("total_gaji")
                    ),
                    rs.getString("status"),
                    "Detail"

                });

            }

            tblPenggajian.setModel(model);

            tblPenggajian.getColumn("Detail")
                    .setCellRenderer(new ButtonRenderer());

            tblPenggajian.getColumn("Detail")
                    .setCellEditor(new ButtonEditor());

        } catch (Exception e) {

            JOptionPane.showMessageDialog(
                    null,
                    e.getMessage()
            );

        }

    }

    private void loadSummary() {
        try (java.sql.Connection conn = DBConnection.getConnection()) {
            java.text.NumberFormat fmt = new java.text.DecimalFormat("#,###");
            String periode = "2026-06";

            String sql = "SELECT COALESCE(SUM(j.gaji_pokok),0) as total_pokok, "
                    + "COALESCE(SUM(pg.tunjangan),0) as total_tunjangan, "
                    + "COALESCE(SUM(pg.potongan),0) as total_potongan, "
                    + "COALESCE(SUM(pg.total_gaji),0) as total_bersih "
                    + "FROM penggajian pg "
                    + "JOIN pegawai p ON pg.id_pegawai = p.id_pegawai "
                    + "JOIN jabatan j ON p.id_jabatan = j.id_jabatan "
                    + "WHERE pg.periode = ?";

            try (java.sql.PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, periode);
                try (java.sql.ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        jLabel8.setText("Rp " + fmt.format(rs.getDouble("total_pokok")));
                        jLabel10.setText("Rp " + fmt.format(rs.getDouble("total_tunjangan")));
                        jLabel12.setText("Rp " + fmt.format(rs.getDouble("total_potongan")));
                        jLabel14.setText("Rp " + fmt.format(rs.getDouble("total_bersih")));
                    }
                }
            }
        } catch (Exception e) {
            System.out.println("Error summary: " + e.getMessage());
        }
    }

    private void cariData() {
        String keyword = input_cari.getText().toLowerCase();
        if (keyword.equals("cari nama pegawai...")) {
            return;
        }

        DefaultTableModel model = (DefaultTableModel) tblPenggajian.getModel();
        javax.swing.table.TableRowSorter<DefaultTableModel> sorter
                = new javax.swing.table.TableRowSorter<>(model);
        tblPenggajian.setRowSorter(sorter);

        if (keyword.isEmpty()) {
            sorter.setRowFilter(null);
        } else {
            sorter.setRowFilter(
                    javax.swing.RowFilter.regexFilter("(?i)" + keyword, 0, 1)
            );
        }
    }

    private void btn_datapegawaiActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_datapegawaiActionPerformed
        // TODO add your handling code here:
        FormDataPegawai dataPegawai = new FormDataPegawai();
        dataPegawai.setVisible(true);
        this.dispose();
    }//GEN-LAST:event_btn_datapegawaiActionPerformed

    private void btn_keluarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_keluarActionPerformed
        LoginSemua halamanLogin = new LoginSemua();
        halamanLogin.setVisible(true);

        // Menutup halaman beranda
        this.dispose();        // TODO add your handling code here:
    }//GEN-LAST:event_btn_keluarActionPerformed

    private void btn_jabatanActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_jabatanActionPerformed
        // TODO add your handling code here:
        FormJabatan jabatan = new FormJabatan();
        jabatan.setVisible(true);
        this.dispose();
    }//GEN-LAST:event_btn_jabatanActionPerformed

    private void btn_presensiActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_presensiActionPerformed
        // TODO add your handling code here:
        FormPresensi presensi = new FormPresensi();
        presensi.setVisible(true);
        this.dispose();
    }//GEN-LAST:event_btn_presensiActionPerformed

    private void btn_penggajianActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_penggajianActionPerformed
        // TODO add your handling code here:
        new Penggajian().setVisible(true);
        dispose();
    }//GEN-LAST:event_btn_penggajianActionPerformed

    private void btn_berandaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_berandaActionPerformed
        // TODO add your handling code here:
        this.dispose();

        Beranda form = new Beranda();
        form.setVisible(true);
    }//GEN-LAST:event_btn_berandaActionPerformed

    private void input_cariActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_input_cariActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_input_cariActionPerformed

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        /* Set the Nimbus look and feel */
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        /* If Nimbus (introduced in Java SE 6) is not available, stay with the default look and feel.
         * For details see http://download.oracle.com/javase/tutorial/uiswing/lookandfeel/plaf.html 
         */
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ClassNotFoundException ex) {
            java.util.logging.Logger.getLogger(Penggajian.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(Penggajian.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(Penggajian.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(Penggajian.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new Penggajian().setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btn_beranda;
    private javax.swing.JButton btn_datapegawai;
    private javax.swing.JButton btn_jabatan;
    private javax.swing.JButton btn_keluar;
    private javax.swing.JButton btn_penggajian;
    private javax.swing.JButton btn_presensi;
    private javax.swing.JTextField input_cari;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel10;
    private javax.swing.JLabel jLabel11;
    private javax.swing.JLabel jLabel12;
    private javax.swing.JLabel jLabel13;
    private javax.swing.JLabel jLabel14;
    private javax.swing.JLabel jLabel15;
    private javax.swing.JLabel jLabel16;
    private javax.swing.JLabel jLabel18;
    private javax.swing.JLabel jLabel19;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel20;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel10;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JPanel jPanel4;
    private javax.swing.JPanel jPanel5;
    private javax.swing.JPanel jPanel6;
    private javax.swing.JPanel jPanel7;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JSeparator jSeparator1;
    private javax.swing.JSeparator jSeparator8;
    private javax.swing.JTable tblPenggajian;
    // End of variables declaration//GEN-END:variables
}
