/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package com.mycompany.sistempenggajian.pegawai;

import com.mycompany.sistempenggajian.DBConnection;
import com.mycompany.sistempenggajian.pegawai.Presensi;
import com.mycompany.sistempenggajian.pegawai.SlipGaji;
import javax.swing.*;
import com.mycompany.sistempenggajian.LoginSemua;
import java.awt.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

/**
 *
 * @author ASUS
 */
public class TampilanUtamaPegawai extends javax.swing.JFrame {

    private int idPegawai;
    private String nama, jabatan, email, telepon, alamat;

    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(TampilanUtamaPegawai.class.getName());

    /**
     * Creates new form TampilanUtamaPegawai
     */
    public TampilanUtamaPegawai() {
        initComponents();

        setExtendedState(JFrame.MAXIMIZED_BOTH);
    }

    public TampilanUtamaPegawai(String nama,
            String jabatan,
            String email,
            String telepon,
            String alamat,
            int idPegawai) {

        initComponents();
        setExtendedState(JFrame.MAXIMIZED_BOTH);

        this.idPegawai = idPegawai;
        this.nama = nama;
        this.jabatan = jabatan;
        this.email = email;
        this.telepon = telepon;
        this.alamat = alamat;
        this.idPegawai = idPegawai;

        lblNama.setText(nama);
        lblJabatan.setText(jabatan + " · " + getNIK(idPegawai));
        lblEmail.setText(email);
        lblTelepon.setText(telepon);
        lbl_Jabatan.setText(jabatan);
        lblAlamat.setText(alamat);
        lblWelcome.setText("Selamat datang, " + nama);

        loadProfilPegawai();

        loadDataKehadiran(idPegawai);
        loadDataGaji(idPegawai);

        btnLihatSlipGaji.addActionListener(evt -> {
            SlipGaji slip = new SlipGaji(idPegawai, nama, jabatan, "");
            slip.setVisible(true);
            dispose();
        });
    }
    

    private String getNIK(int idPegawai) {

        String nik = "";
        String sql = "SELECT nik FROM pegawai WHERE id_pegawai = ?";
        java.sql.Connection conn = DBConnection.getConnection();
        try (java.sql.PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idPegawai);
            java.sql.ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                nik = rs.getString("nik");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return nik;
    }

    private void loadDataKehadiran(int idPegawai) {
        try (java.sql.Connection conn = DBConnection.getConnection()) {

            int bulan = 6;   // Juni
            int tahun = 2026;

            String sql = "SELECT "
                    + "SUM(CASE WHEN status_presensi IN ('hadir','terlambat') THEN 1 ELSE 0 END) AS hadir, "
                    + "SUM(CASE WHEN status_presensi = 'izin' THEN 1 ELSE 0 END) AS izin, "
                    + "SUM(CASE WHEN status_presensi = 'sakit' THEN 1 ELSE 0 END) AS sakit, "
                    + "SUM(CASE WHEN status_presensi = 'alpha' THEN 1 ELSE 0 END) AS alpha "
                    + "FROM presensi "
                    + "WHERE id_pegawai = ? "
                    + "AND MONTH(tgl_presensi) = ? "
                    + "AND YEAR(tgl_presensi) = ?";

            try (java.sql.PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, idPegawai);
                ps.setInt(2, bulan);
                ps.setInt(3, tahun);

                java.sql.ResultSet rs = ps.executeQuery();

                if (rs.next()) {
                    lblHadir.setText(String.valueOf(rs.getInt("hadir")));
                    lblIzin.setText(String.valueOf(rs.getInt("izin")));
                    lblSakit.setText(String.valueOf(rs.getInt("sakit")));
                    lblAlpha.setText(String.valueOf(rs.getInt("alpha")));
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void loadDataGaji(int idPegawai) {
        System.out.println("DEBUG idPegawai: " + idPegawai);
        try (java.sql.Connection conn = DBConnection.getConnection()) {
            String periodeBulanIni = null;

            String sqlPeriode = "SELECT MAX(periode) AS periode FROM penggajian";

            try (PreparedStatement ps = conn.prepareStatement(sqlPeriode); ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    periodeBulanIni = rs.getString("periode");
                }
            }

            String[] namaBulan = {"Januari", "Februari", "Maret", "April", "Mei", "Juni",
                "Juli", "Agustus", "September", "Oktober", "November", "Desember"};

            String sql = "SELECT pg.total_gaji, pg.tunjangan, pg.potongan, pg.periode, "
                    + "j.gaji_pokok "
                    + "FROM penggajian pg "
                    + "JOIN pegawai p ON pg.id_pegawai = p.id_pegawai "
                    + "JOIN jabatan j ON p.id_jabatan = j.id_jabatan "
                    + "WHERE pg.id_pegawai = ? AND pg.periode = ? LIMIT 1";

            java.text.NumberFormat fmt = new java.text.DecimalFormat("#,###");

            try (java.sql.PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, idPegawai);
                ps.setString(2, periodeBulanIni);
                java.sql.ResultSet rs = ps.executeQuery();

                if (rs.next()) {
                    double totalGaji = rs.getDouble("total_gaji");
                    double tunjangan = rs.getDouble("tunjangan");
                    double potongan = rs.getDouble("potongan");
                    double gajiPokok = rs.getDouble("gaji_pokok");
                    String periode = rs.getString("periode");

                    int bln = Integer.parseInt(periode.split("-")[1]);
                    lblPeriode.setText("Periode: " + namaBulan[bln - 1] + " " + periode.split("-")[0]);
                    lblTotalGaji.setText("Rp " + fmt.format(totalGaji));
                    lblGajiPokok.setText("Rp " + fmt.format(gajiPokok));
                    lblTunjangan.setText("+ Rp " + fmt.format(tunjangan));
                    lblPotongan.setText("- Rp " + fmt.format(potongan));
                } else {
                    lblTotalGaji.setText("Belum diproses");
                    lblPeriode.setText("Periode: " + periodeBulanIni);
                    lblGajiPokok.setText("-");
                    lblTunjangan.setText("-");
                    lblPotongan.setText("-");
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void loadProfilPegawai() {
        try {
            Connection conn = DBConnection.getConnection();

            String sql
                    = "SELECT p.*, j.nama_jabatan "
                    + "FROM pegawai p "
                    + "JOIN jabatan j ON p.id_jabatan = j.id_jabatan "
                    + "WHERE p.id_pegawai=?";

            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, idPegawai);

            ResultSet rs = ps.executeQuery();

            if (rs.next()) {

                lblNama.setText(rs.getString("nama"));

                lblJabatan.setText(
                        rs.getString("nama_jabatan")
                        + " · "
                        + rs.getString("nik")
                );

                lblEmail.setText(rs.getString("email"));
                lblTelepon.setText(rs.getString("no_tlpn"));
                lblAlamat.setText(rs.getString("alamat"));

                lbl_Jabatan.setText(
                        rs.getString("nama_jabatan")
                );

                lblWelcome.setText(
                        "Selamat datang, "
                        + rs.getString("nama")
                );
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

        panelUtama = new javax.swing.JPanel();
        panelHeader = new javax.swing.JPanel();
        jPanel1 = new javax.swing.JPanel();
        jLabel2 = new javax.swing.JLabel();
        btn_keluar = new javax.swing.JButton();
        jLabel1 = new javax.swing.JLabel();
        panelSidebar = new javax.swing.JPanel();
        lblMenuPegawai = new javax.swing.JLabel();
        lblBeranda = new javax.swing.JLabel();
        lblPresensi = new javax.swing.JLabel();
        lblSlipGaji = new javax.swing.JLabel();
        panelContent = new javax.swing.JPanel();
        panelProfil = new javax.swing.JPanel();
        lblNama = new javax.swing.JLabel();
        lblJabatan = new javax.swing.JLabel();
        lblStatus = new javax.swing.JLabel();
        jLabel13 = new javax.swing.JLabel();
        jLabel14 = new javax.swing.JLabel();
        jLabel15 = new javax.swing.JLabel();
        jSeparator1 = new javax.swing.JSeparator();
        jSeparator2 = new javax.swing.JSeparator();
        jSeparator3 = new javax.swing.JSeparator();
        jLabel16 = new javax.swing.JLabel();
        lblEmail = new javax.swing.JLabel();
        lblTelepon = new javax.swing.JLabel();
        lbl_Jabatan = new javax.swing.JLabel();
        lblAlamat = new javax.swing.JLabel();
        lblJudulHalaman = new javax.swing.JLabel();
        lblWelcome = new javax.swing.JLabel();
        panelGaji = new javax.swing.JPanel();
        lblGajiBulanIni = new javax.swing.JLabel();
        lblTotalGaji = new javax.swing.JLabel();
        lblPeriode = new javax.swing.JLabel();
        jLabel24 = new javax.swing.JLabel();
        jSeparator4 = new javax.swing.JSeparator();
        jLabel25 = new javax.swing.JLabel();
        jSeparator5 = new javax.swing.JSeparator();
        jLabel26 = new javax.swing.JLabel();
        jSeparator6 = new javax.swing.JSeparator();
        btnLihatSlipGaji = new javax.swing.JButton();
        lblGajiPokok = new javax.swing.JLabel();
        lblTunjangan = new javax.swing.JLabel();
        lblPotongan = new javax.swing.JLabel();
        panelKehadiran = new javax.swing.JPanel();
        lblRingkasanHadir = new javax.swing.JLabel();
        jSeparator7 = new javax.swing.JSeparator();
        panelHadir = new javax.swing.JPanel();
        lblHadir = new javax.swing.JLabel();
        jLabel33 = new javax.swing.JLabel();
        panelIzin = new javax.swing.JPanel();
        lblIzin = new javax.swing.JLabel();
        jLabel36 = new javax.swing.JLabel();
        panelSakit = new javax.swing.JPanel();
        jLabel37 = new javax.swing.JLabel();
        lblSakit = new javax.swing.JLabel();
        panelAlpha = new javax.swing.JPanel();
        jLabel39 = new javax.swing.JLabel();
        lblAlpha = new javax.swing.JLabel();
        lblJudulKehadiran = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        panelUtama.setBackground(new java.awt.Color(204, 204, 204));
        panelUtama.setPreferredSize(new java.awt.Dimension(1143, 726));

        panelHeader.setBackground(new java.awt.Color(255, 255, 255));

        jPanel1.setBackground(new java.awt.Color(255, 255, 255));

        jLabel2.setBackground(new java.awt.Color(51, 102, 0));
        jLabel2.setFont(new java.awt.Font("Segoe UI", 1, 36)); // NOI18N
        jLabel2.setForeground(new java.awt.Color(51, 102, 0));
        jLabel2.setText("Sistem Penggajian");

        btn_keluar.setText("Keluar");
        btn_keluar.addActionListener(this::btn_keluarActionPerformed);

        jLabel1.setIcon(new javax.swing.ImageIcon(getClass().getResource("/icon gaji.png"))); // NOI18N

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                .addGap(14, 14, 14)
                .addComponent(jLabel1)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel2)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(btn_keluar)
                .addGap(100, 100, 100))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(jLabel1)
                .addGap(312, 312, 312))
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addContainerGap()
                        .addComponent(jLabel2))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGap(19, 19, 19)
                        .addComponent(btn_keluar)))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        javax.swing.GroupLayout panelHeaderLayout = new javax.swing.GroupLayout(panelHeader);
        panelHeader.setLayout(panelHeaderLayout);
        panelHeaderLayout.setHorizontalGroup(
            panelHeaderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        panelHeaderLayout.setVerticalGroup(
            panelHeaderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelHeaderLayout.createSequentialGroup()
                .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, 71, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, Short.MAX_VALUE))
        );

        panelSidebar.setBackground(new java.awt.Color(255, 255, 255));

        lblMenuPegawai.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        lblMenuPegawai.setForeground(new java.awt.Color(0, 0, 0));
        lblMenuPegawai.setText("Menu Pegawai");

        lblBeranda.setForeground(new java.awt.Color(0, 0, 0));
        lblBeranda.setText("🏠 Beranda");
        lblBeranda.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                lblBerandaMouseClicked(evt);
            }
        });

        lblPresensi.setForeground(new java.awt.Color(0, 0, 0));
        lblPresensi.setText("📅 Presensi");
        lblPresensi.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                lblPresensiMouseClicked(evt);
            }
        });

        lblSlipGaji.setForeground(new java.awt.Color(0, 0, 0));
        lblSlipGaji.setText("📄 Slip Gaji ");
        lblSlipGaji.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                lblSlipGajiMouseClicked(evt);
            }
        });

        javax.swing.GroupLayout panelSidebarLayout = new javax.swing.GroupLayout(panelSidebar);
        panelSidebar.setLayout(panelSidebarLayout);
        panelSidebarLayout.setHorizontalGroup(
            panelSidebarLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelSidebarLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(panelSidebarLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblMenuPegawai)
                    .addComponent(lblBeranda)
                    .addComponent(lblPresensi)
                    .addComponent(lblSlipGaji))
                .addContainerGap(38, Short.MAX_VALUE))
        );
        panelSidebarLayout.setVerticalGroup(
            panelSidebarLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelSidebarLayout.createSequentialGroup()
                .addGap(42, 42, 42)
                .addComponent(lblMenuPegawai)
                .addGap(18, 18, 18)
                .addComponent(lblBeranda)
                .addGap(18, 18, 18)
                .addComponent(lblPresensi)
                .addGap(18, 18, 18)
                .addComponent(lblSlipGaji)
                .addContainerGap(562, Short.MAX_VALUE))
        );

        panelContent.setBackground(new java.awt.Color(204, 204, 204));
        panelContent.setPreferredSize(new java.awt.Dimension(1143, 726));

        panelProfil.setBackground(new java.awt.Color(255, 255, 255));
        panelProfil.setForeground(new java.awt.Color(0, 0, 0));

        lblNama.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        lblNama.setForeground(new java.awt.Color(0, 0, 0));
        lblNama.setText("Andi Pratama");

        lblJabatan.setBackground(new java.awt.Color(102, 102, 102));
        lblJabatan.setForeground(new java.awt.Color(51, 51, 51));
        lblJabatan.setText("Staff Admin · ALS-010");

        lblStatus.setForeground(new java.awt.Color(51, 102, 0));
        lblStatus.setText("Aktif");

        jLabel13.setForeground(new java.awt.Color(51, 51, 51));
        jLabel13.setText("Email");

        jLabel14.setForeground(new java.awt.Color(51, 51, 51));
        jLabel14.setText("No. Telepon ");

        jLabel15.setForeground(new java.awt.Color(51, 51, 51));
        jLabel15.setText("Jabatan");

        jSeparator1.setForeground(new java.awt.Color(204, 204, 204));

        jSeparator2.setForeground(new java.awt.Color(204, 204, 204));

        jSeparator3.setForeground(new java.awt.Color(204, 204, 204));

        jLabel16.setForeground(new java.awt.Color(51, 51, 51));
        jLabel16.setText("Alamat");

        lblEmail.setForeground(new java.awt.Color(0, 0, 0));
        lblEmail.setText(" andi@alifasa.co.id");

        lblTelepon.setForeground(new java.awt.Color(0, 0, 0));
        lblTelepon.setText(" 0812-9999-0000");

        lbl_Jabatan.setForeground(new java.awt.Color(0, 0, 0));
        lbl_Jabatan.setText(" Staff Admin");

        lblAlamat.setForeground(new java.awt.Color(0, 0, 0));
        lblAlamat.setText("Jl. Veteran No. 5, Surakarta");

        javax.swing.GroupLayout panelProfilLayout = new javax.swing.GroupLayout(panelProfil);
        panelProfil.setLayout(panelProfilLayout);
        panelProfilLayout.setHorizontalGroup(
            panelProfilLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelProfilLayout.createSequentialGroup()
                .addGap(33, 33, 33)
                .addGroup(panelProfilLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(panelProfilLayout.createSequentialGroup()
                        .addComponent(jLabel16)
                        .addGap(129, 129, 129)
                        .addComponent(lblAlamat))
                    .addGroup(panelProfilLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                        .addComponent(jSeparator2, javax.swing.GroupLayout.DEFAULT_SIZE, 386, Short.MAX_VALUE)
                        .addGroup(panelProfilLayout.createSequentialGroup()
                            .addComponent(jLabel15)
                            .addGap(125, 125, 125)
                            .addComponent(lbl_Jabatan))
                        .addGroup(panelProfilLayout.createSequentialGroup()
                            .addComponent(jLabel13)
                            .addGap(132, 132, 132)
                            .addComponent(lblEmail))
                        .addComponent(lblStatus)
                        .addComponent(lblJabatan)
                        .addComponent(lblNama)
                        .addGroup(panelProfilLayout.createSequentialGroup()
                            .addComponent(jLabel14)
                            .addGap(97, 97, 97)
                            .addComponent(lblTelepon))
                        .addComponent(jSeparator1)
                        .addComponent(jSeparator3)))
                .addContainerGap(25, Short.MAX_VALUE))
        );
        panelProfilLayout.setVerticalGroup(
            panelProfilLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelProfilLayout.createSequentialGroup()
                .addGap(21, 21, 21)
                .addComponent(lblNama)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(lblJabatan)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(lblStatus)
                .addGap(56, 56, 56)
                .addGroup(panelProfilLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel13)
                    .addComponent(lblEmail))
                .addGap(3, 3, 3)
                .addComponent(jSeparator1, javax.swing.GroupLayout.PREFERRED_SIZE, 10, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(14, 14, 14)
                .addGroup(panelProfilLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel14)
                    .addComponent(lblTelepon))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jSeparator2, javax.swing.GroupLayout.PREFERRED_SIZE, 10, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(panelProfilLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel15)
                    .addComponent(lbl_Jabatan))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jSeparator3, javax.swing.GroupLayout.PREFERRED_SIZE, 10, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(panelProfilLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel16)
                    .addComponent(lblAlamat))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        lblJudulHalaman.setBackground(new java.awt.Color(0, 0, 0));
        lblJudulHalaman.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N
        lblJudulHalaman.setForeground(new java.awt.Color(0, 0, 0));
        lblJudulHalaman.setText("Beranda Pegawai");

        lblWelcome.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        lblWelcome.setForeground(new java.awt.Color(0, 0, 0));
        lblWelcome.setText("Selamat datang, Andi Pratama ");

        panelGaji.setBackground(new java.awt.Color(255, 255, 255));

        lblGajiBulanIni.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        lblGajiBulanIni.setForeground(new java.awt.Color(0, 0, 0));
        lblGajiBulanIni.setText("Gaji Bulan Ini");

        lblTotalGaji.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N
        lblTotalGaji.setForeground(new java.awt.Color(51, 102, 0));
        lblTotalGaji.setText("Rp 4.350.000 ");

        lblPeriode.setForeground(new java.awt.Color(51, 51, 51));
        lblPeriode.setText("Periode: Juni 2026 ");

        jLabel24.setForeground(new java.awt.Color(51, 51, 51));
        jLabel24.setText("Gaji Pokok ");

        jSeparator4.setForeground(new java.awt.Color(204, 204, 204));

        jLabel25.setForeground(new java.awt.Color(51, 51, 51));
        jLabel25.setText("Total Tunjangan");

        jSeparator5.setForeground(new java.awt.Color(204, 204, 204));

        jLabel26.setForeground(new java.awt.Color(51, 51, 51));
        jLabel26.setText("Total Potongan");

        jSeparator6.setForeground(new java.awt.Color(204, 204, 204));

        btnLihatSlipGaji.setBackground(new java.awt.Color(51, 102, 0));
        btnLihatSlipGaji.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        btnLihatSlipGaji.setText("Lihat Slip Gaji");
        btnLihatSlipGaji.addActionListener(this::btnLihatSlipGajiActionPerformed);

        lblGajiPokok.setForeground(new java.awt.Color(0, 0, 0));
        lblGajiPokok.setText(" Rp 3.500.000");

        lblTunjangan.setForeground(new java.awt.Color(51, 102, 0));
        lblTunjangan.setText("+ Rp 1.000.000");

        lblPotongan.setForeground(new java.awt.Color(153, 0, 0));
        lblPotongan.setText(" - Rp 150.000");

        javax.swing.GroupLayout panelGajiLayout = new javax.swing.GroupLayout(panelGaji);
        panelGaji.setLayout(panelGajiLayout);
        panelGajiLayout.setHorizontalGroup(
            panelGajiLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelGajiLayout.createSequentialGroup()
                .addGap(23, 23, 23)
                .addGroup(panelGajiLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(jSeparator6)
                    .addGroup(panelGajiLayout.createSequentialGroup()
                        .addComponent(jLabel26)
                        .addGap(144, 144, 144)
                        .addComponent(lblPotongan))
                    .addComponent(jSeparator5)
                    .addGroup(panelGajiLayout.createSequentialGroup()
                        .addComponent(jLabel25)
                        .addGap(141, 141, 141)
                        .addComponent(lblTunjangan))
                    .addComponent(jSeparator4)
                    .addGroup(panelGajiLayout.createSequentialGroup()
                        .addComponent(jLabel24)
                        .addGap(162, 162, 162)
                        .addComponent(lblGajiPokok))
                    .addComponent(lblPeriode)
                    .addComponent(lblTotalGaji)
                    .addComponent(lblGajiBulanIni)
                    .addComponent(btnLihatSlipGaji, javax.swing.GroupLayout.DEFAULT_SIZE, 440, Short.MAX_VALUE))
                .addContainerGap(20, Short.MAX_VALUE))
        );
        panelGajiLayout.setVerticalGroup(
            panelGajiLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelGajiLayout.createSequentialGroup()
                .addGap(26, 26, 26)
                .addComponent(lblGajiBulanIni)
                .addGap(20, 20, 20)
                .addComponent(lblTotalGaji)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(lblPeriode)
                .addGap(28, 28, 28)
                .addGroup(panelGajiLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel24)
                    .addComponent(lblGajiPokok))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jSeparator4, javax.swing.GroupLayout.PREFERRED_SIZE, 10, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(panelGajiLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel25)
                    .addComponent(lblTunjangan))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jSeparator5, javax.swing.GroupLayout.PREFERRED_SIZE, 10, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(panelGajiLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel26)
                    .addComponent(lblPotongan))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jSeparator6, javax.swing.GroupLayout.PREFERRED_SIZE, 10, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(btnLihatSlipGaji)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        panelKehadiran.setBackground(new java.awt.Color(255, 255, 255));
        panelKehadiran.setForeground(new java.awt.Color(255, 255, 255));

        lblRingkasanHadir.setBackground(new java.awt.Color(0, 0, 0));
        lblRingkasanHadir.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblRingkasanHadir.setForeground(new java.awt.Color(51, 102, 0));
        lblRingkasanHadir.setText("22/22 hari hadir ");

        jSeparator7.setForeground(new java.awt.Color(204, 204, 204));

        panelHadir.setBackground(new java.awt.Color(204, 204, 204));

        lblHadir.setFont(new java.awt.Font("Segoe UI", 1, 36)); // NOI18N
        lblHadir.setForeground(new java.awt.Color(51, 102, 0));
        lblHadir.setText("22");

        jLabel33.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel33.setForeground(new java.awt.Color(51, 51, 51));
        jLabel33.setText("Hadir");

        javax.swing.GroupLayout panelHadirLayout = new javax.swing.GroupLayout(panelHadir);
        panelHadir.setLayout(panelHadirLayout);
        panelHadirLayout.setHorizontalGroup(
            panelHadirLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelHadirLayout.createSequentialGroup()
                .addGap(81, 81, 81)
                .addGroup(panelHadirLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel33, javax.swing.GroupLayout.PREFERRED_SIZE, 39, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblHadir))
                .addContainerGap(145, Short.MAX_VALUE))
        );
        panelHadirLayout.setVerticalGroup(
            panelHadirLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
            .addGroup(javax.swing.GroupLayout.Alignment.LEADING, panelHadirLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(lblHadir, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 7, Short.MAX_VALUE)
                .addComponent(jLabel33)
                .addGap(11, 11, 11))
        );

        panelIzin.setBackground(new java.awt.Color(204, 204, 204));

        lblIzin.setFont(new java.awt.Font("Segoe UI", 1, 36)); // NOI18N
        lblIzin.setForeground(new java.awt.Color(0, 0, 0));
        lblIzin.setText("0");

        jLabel36.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel36.setForeground(new java.awt.Color(51, 51, 51));
        jLabel36.setText("Izin");

        javax.swing.GroupLayout panelIzinLayout = new javax.swing.GroupLayout(panelIzin);
        panelIzin.setLayout(panelIzinLayout);
        panelIzinLayout.setHorizontalGroup(
            panelIzinLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, panelIzinLayout.createSequentialGroup()
                .addContainerGap(95, Short.MAX_VALUE)
                .addGroup(panelIzinLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel36)
                    .addComponent(lblIzin))
                .addGap(81, 81, 81))
        );
        panelIzinLayout.setVerticalGroup(
            panelIzinLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelIzinLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(lblIzin, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel36)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        panelSakit.setBackground(new java.awt.Color(204, 204, 204));

        jLabel37.setForeground(new java.awt.Color(51, 51, 51));
        jLabel37.setText("Sakit");

        lblSakit.setFont(new java.awt.Font("Segoe UI", 1, 36)); // NOI18N
        lblSakit.setForeground(new java.awt.Color(0, 0, 0));
        lblSakit.setText("0");

        javax.swing.GroupLayout panelSakitLayout = new javax.swing.GroupLayout(panelSakit);
        panelSakit.setLayout(panelSakitLayout);
        panelSakitLayout.setHorizontalGroup(
            panelSakitLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelSakitLayout.createSequentialGroup()
                .addGap(91, 91, 91)
                .addGroup(panelSakitLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(lblSakit)
                    .addComponent(jLabel37))
                .addContainerGap(120, Short.MAX_VALUE))
        );
        panelSakitLayout.setVerticalGroup(
            panelSakitLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, panelSakitLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(lblSakit, javax.swing.GroupLayout.PREFERRED_SIZE, 0, Short.MAX_VALUE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jLabel37)
                .addGap(14, 14, 14))
        );

        panelAlpha.setBackground(new java.awt.Color(204, 204, 204));

        jLabel39.setForeground(new java.awt.Color(51, 51, 51));
        jLabel39.setText("Alpha");

        lblAlpha.setFont(new java.awt.Font("Segoe UI", 1, 36)); // NOI18N
        lblAlpha.setForeground(new java.awt.Color(153, 0, 0));
        lblAlpha.setText("0");

        javax.swing.GroupLayout panelAlphaLayout = new javax.swing.GroupLayout(panelAlpha);
        panelAlpha.setLayout(panelAlphaLayout);
        panelAlphaLayout.setHorizontalGroup(
            panelAlphaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelAlphaLayout.createSequentialGroup()
                .addGap(85, 85, 85)
                .addGroup(panelAlphaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel39)
                    .addComponent(lblAlpha))
                .addContainerGap(88, Short.MAX_VALUE))
        );
        panelAlphaLayout.setVerticalGroup(
            panelAlphaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, panelAlphaLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(lblAlpha, javax.swing.GroupLayout.PREFERRED_SIZE, 0, Short.MAX_VALUE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jLabel39)
                .addGap(14, 14, 14))
        );

        lblJudulKehadiran.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblJudulKehadiran.setForeground(new java.awt.Color(0, 0, 0));
        lblJudulKehadiran.setText("Kehadiran Bulan Ini ");

        javax.swing.GroupLayout panelKehadiranLayout = new javax.swing.GroupLayout(panelKehadiran);
        panelKehadiran.setLayout(panelKehadiranLayout);
        panelKehadiranLayout.setHorizontalGroup(
            panelKehadiranLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jSeparator7)
            .addGroup(panelKehadiranLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(panelKehadiranLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addGroup(panelKehadiranLayout.createSequentialGroup()
                        .addComponent(panelHadir, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(panelIzin, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(panelSakit, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(panelAlpha, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(7, 7, 7))
                    .addGroup(panelKehadiranLayout.createSequentialGroup()
                        .addComponent(lblJudulKehadiran)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(lblRingkasanHadir)
                        .addGap(24, 24, 24))))
        );
        panelKehadiranLayout.setVerticalGroup(
            panelKehadiranLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelKehadiranLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(panelKehadiranLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblRingkasanHadir)
                    .addComponent(lblJudulKehadiran))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jSeparator7, javax.swing.GroupLayout.PREFERRED_SIZE, 10, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(panelKehadiranLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(panelAlpha, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(panelSakit, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(panelIzin, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(panelHadir, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        javax.swing.GroupLayout panelContentLayout = new javax.swing.GroupLayout(panelContent);
        panelContent.setLayout(panelContentLayout);
        panelContentLayout.setHorizontalGroup(
            panelContentLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelContentLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(panelContentLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblJudulHalaman)
                    .addComponent(lblWelcome)
                    .addGroup(panelContentLayout.createSequentialGroup()
                        .addComponent(panelProfil, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(panelGaji, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addComponent(panelKehadiran, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(201, Short.MAX_VALUE))
        );
        panelContentLayout.setVerticalGroup(
            panelContentLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelContentLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(lblJudulHalaman)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(lblWelcome)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(panelContentLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(panelGaji, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(panelProfil, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(panelKehadiran, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(204, Short.MAX_VALUE))
        );

        javax.swing.GroupLayout panelUtamaLayout = new javax.swing.GroupLayout(panelUtama);
        panelUtama.setLayout(panelUtamaLayout);
        panelUtamaLayout.setHorizontalGroup(
            panelUtamaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(panelHeader, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addGroup(panelUtamaLayout.createSequentialGroup()
                .addComponent(panelSidebar, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(panelContent, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        panelUtamaLayout.setVerticalGroup(
            panelUtamaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelUtamaLayout.createSequentialGroup()
                .addComponent(panelHeader, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGroup(panelUtamaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(panelUtamaLayout.createSequentialGroup()
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(panelSidebar, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, panelUtamaLayout.createSequentialGroup()
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(panelContent, javax.swing.GroupLayout.PREFERRED_SIZE, 709, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addContainerGap())))
        );

        getContentPane().add(panelUtama, java.awt.BorderLayout.CENTER);

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void lblPresensiMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_lblPresensiMouseClicked
        // TODO add your handling code here:
        Presensi p = new Presensi(idPegawai, nama, jabatan, "");
        p.setVisible(true);
        dispose();
    }//GEN-LAST:event_lblPresensiMouseClicked

    private void lblBerandaMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_lblBerandaMouseClicked
        // TODO add your handling code here:
        TampilanUtamaPegawai home = new TampilanUtamaPegawai(
                nama, jabatan, email, telepon, alamat, idPegawai
        );
        home.setVisible(true);
        dispose();
    }//GEN-LAST:event_lblBerandaMouseClicked

    private void btnLihatSlipGajiActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnLihatSlipGajiActionPerformed
        // TODO add your handling code here:
        SlipGaji slip = new SlipGaji(idPegawai, lblNama.getText(), lbl_Jabatan.getText(), "");
    }//GEN-LAST:event_btnLihatSlipGajiActionPerformed

    private void btn_keluarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_keluarActionPerformed
        LoginSemua halamanLogin = new LoginSemua();
        halamanLogin.setVisible(true);

        this.dispose();
    }//GEN-LAST:event_btn_keluarActionPerformed

    private void lblSlipGajiMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_lblSlipGajiMouseClicked
        // TODO add your handling code here:
        SlipGaji form = new SlipGaji(idPegawai, nama, jabatan, "");
        form.setVisible(true);
        dispose();
    }//GEN-LAST:event_lblSlipGajiMouseClicked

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
        } catch (ReflectiveOperationException | javax.swing.UnsupportedLookAndFeelException ex) {
            logger.log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(() -> new TampilanUtamaPegawai().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnLihatSlipGaji;
    private javax.swing.JButton btn_keluar;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel13;
    private javax.swing.JLabel jLabel14;
    private javax.swing.JLabel jLabel15;
    private javax.swing.JLabel jLabel16;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel24;
    private javax.swing.JLabel jLabel25;
    private javax.swing.JLabel jLabel26;
    private javax.swing.JLabel jLabel33;
    private javax.swing.JLabel jLabel36;
    private javax.swing.JLabel jLabel37;
    private javax.swing.JLabel jLabel39;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JSeparator jSeparator1;
    private javax.swing.JSeparator jSeparator2;
    private javax.swing.JSeparator jSeparator3;
    private javax.swing.JSeparator jSeparator4;
    private javax.swing.JSeparator jSeparator5;
    private javax.swing.JSeparator jSeparator6;
    private javax.swing.JSeparator jSeparator7;
    private javax.swing.JLabel lblAlamat;
    private javax.swing.JLabel lblAlpha;
    private javax.swing.JLabel lblBeranda;
    private javax.swing.JLabel lblEmail;
    private javax.swing.JLabel lblGajiBulanIni;
    private javax.swing.JLabel lblGajiPokok;
    private javax.swing.JLabel lblHadir;
    private javax.swing.JLabel lblIzin;
    private javax.swing.JLabel lblJabatan;
    private javax.swing.JLabel lblJudulHalaman;
    private javax.swing.JLabel lblJudulKehadiran;
    private javax.swing.JLabel lblMenuPegawai;
    private javax.swing.JLabel lblNama;
    private javax.swing.JLabel lblPeriode;
    private javax.swing.JLabel lblPotongan;
    private javax.swing.JLabel lblPresensi;
    private javax.swing.JLabel lblRingkasanHadir;
    private javax.swing.JLabel lblSakit;
    private javax.swing.JLabel lblSlipGaji;
    private javax.swing.JLabel lblStatus;
    private javax.swing.JLabel lblTelepon;
    private javax.swing.JLabel lblTotalGaji;
    private javax.swing.JLabel lblTunjangan;
    private javax.swing.JLabel lblWelcome;
    private javax.swing.JLabel lbl_Jabatan;
    private javax.swing.JPanel panelAlpha;
    private javax.swing.JPanel panelContent;
    private javax.swing.JPanel panelGaji;
    private javax.swing.JPanel panelHadir;
    private javax.swing.JPanel panelHeader;
    private javax.swing.JPanel panelIzin;
    private javax.swing.JPanel panelKehadiran;
    private javax.swing.JPanel panelProfil;
    private javax.swing.JPanel panelSakit;
    private javax.swing.JPanel panelSidebar;
    private javax.swing.JPanel panelUtama;
    // End of variables declaration//GEN-END:variables
}
