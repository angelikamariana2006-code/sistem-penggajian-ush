/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package com.mycompany.sistempenggajian.hrd;

import javax.swing.*;
import com.mycompany.sistempenggajian.DBConnection;
import com.mycompany.sistempenggajian.pegawai.SlipGaji;
import com.mycompany.sistempenggajian.pemilik.laporanDP;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;
import com.mycompany.sistempenggajian.LoginSemua;
import java.awt.Image;
import javax.swing.ImageIcon;
import com.mycompany.sistempenggajian.hrd.FormDataPegawai;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import javax.swing.Timer;

/**
 *
 * @author User
 */
public class Beranda extends javax.swing.JFrame {

    public Beranda() {
        initComponents();
        refreshData();
    }

    private String getPeriodeAktif() {
        String periode = "2026-06";

        try (Connection conn = DBConnection.getConnection()) {

            PreparedStatement ps = conn.prepareStatement(
                    "SELECT MAX(periode) AS periode FROM penggajian");

            ResultSet rs = ps.executeQuery();

            if (rs.next() && rs.getString("periode") != null) {
                periode = rs.getString("periode");
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return periode;
    }

    private int idPegawai;
    private String nama;
    private String jabatan;
    private String inisial;

    private String[] namaBulan = {"Januari", "Februari", "Maret", "April", "Mei", "Juni",
        "Juli", "Agustus", "September", "Oktober", "November", "Desember"};
    private int bulan;
    private int tahun;
    private int totalHariKerja;

    public Beranda(String nama, String jabatan, String inisial) {
        initComponents();

        System.out.println("Beranda dibuka");

        this.nama = nama;
        this.jabatan = jabatan;
        this.inisial = inisial;

        jLabel10.setText("Selamat datang, " + nama + "!");

        insertAlphaOtomatis();
        sinkronGajiTerverifikasi();

        loadDashboard();
        loadPersenGaji();
        loadRekapKehadiran();
        loadGajiBelumDiproses();
        loadTrenGaji();
    }

    private void refreshData() {
        insertAlphaOtomatis();
        sinkronGajiTerverifikasi();
        loadDashboard();
        loadPersenGaji();
        loadRekapKehadiran();
        loadGajiBelumDiproses();
        loadTrenGaji();
    }

    private void loadDashboard() {
        try (java.sql.Connection conn = DBConnection.getConnection()) {
            java.text.NumberFormat fmt = new java.text.DecimalFormat("#,###");
            String p = null;

            try (PreparedStatement ps = conn.prepareStatement(
                    "SELECT MAX(periode) AS periode FROM penggajian"); ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    p = rs.getString("periode");
                }
            }

            try (java.sql.PreparedStatement ps = conn.prepareStatement(
                    "SELECT COALESCE(SUM(total_gaji),0) FROM penggajian WHERE periode = ?")) {
                ps.setString(1, p);
                java.sql.ResultSet rs = ps.executeQuery();
                if (rs.next()) {
                    jLabel13.setText("Rp " + fmt.format(rs.getDouble(1)));
                }
            }
            try (java.sql.ResultSet rs = conn.createStatement().executeQuery("SELECT COUNT(*) FROM pegawai")) {
                if (rs.next()) {
                    jLabel16.setText(rs.getInt(1) + " orang");
                }
            }
            try (java.sql.PreparedStatement ps = conn.prepareStatement(
                    "SELECT COUNT(*) FROM penggajian WHERE periode = ?")) {
                ps.setString(1, p);
                java.sql.ResultSet rs = ps.executeQuery();
                if (rs.next()) {
                    jLabel17.setText(rs.getInt(1) + " sudah diproses");
                }
            }
            try (java.sql.PreparedStatement ps = conn.prepareStatement(
                    "SELECT COUNT(*) FROM penggajian WHERE periode = ? AND status = 'menunggu'")) {
                ps.setString(1, p);
                java.sql.ResultSet rs = ps.executeQuery();
                if (rs.next()) {
                    jLabel19.setText(rs.getInt(1) + " orang");
                }
            }
            try (java.sql.PreparedStatement ps = conn.prepareStatement(
                    "SELECT COALESCE(SUM(potongan),0) FROM penggajian WHERE periode = ?")) {
                ps.setString(1, p);
                java.sql.ResultSet rs = ps.executeQuery();
                if (rs.next()) {
                    jLabel22.setText("Rp " + fmt.format(rs.getDouble(1)));
                }
            }
            tblRekapKehadiran.revalidate();
            tblRekapKehadiran.repaint();

            SwingUtilities.invokeLater(() -> {
                getContentPane().revalidate();
                getContentPane().repaint();
                pack();
                setSize(getWidth(), getHeight());
            });

        } catch (Exception e) {
            System.out.println("Error loadRekapKehadiran: " + e.getMessage());
            e.printStackTrace();
        }

    }

    private void loadPersenGaji() {
        try (java.sql.Connection conn = DBConnection.getConnection()) {
            java.time.LocalDate now = java.time.LocalDate.now();
            String p1 = now.getYear() + "-" + String.format("%02d", now.getMonthValue());
            String p2 = now.minusMonths(1).getYear() + "-" + String.format("%02d", now.minusMonths(1).getMonthValue());

            String sql = "SELECT periode, COALESCE(SUM(total_gaji),0) as total "
                    + "FROM penggajian WHERE periode IN (?, ?) GROUP BY periode";
            double bulanIni = 0, bulanLalu = 0;

            try (java.sql.PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, p1);
                ps.setString(2, p2);
                java.sql.ResultSet rs = ps.executeQuery();
                while (rs.next()) {
                    if (rs.getString("periode").equals(p1)) {
                        bulanIni = rs.getDouble("total");
                    } else {
                        bulanLalu = rs.getDouble("total");
                    }
                }
            }

            if (bulanLalu > 0) {
                double persen = ((bulanIni - bulanLalu) / bulanLalu) * 100;
                String tanda = persen >= 0 ? "+" : "";
                jLabel14.setText(String.format("%s%.1f%% dari %s %d",
                        tanda, persen, namaBulan[now.minusMonths(1).getMonthValue() - 1],
                        now.minusMonths(1).getYear()));
            }
        } catch (Exception e) {
            System.out.println("Error persen gaji: " + e.getMessage());
        }
    }

    private void loadRekapKehadiran() {
        System.out.println("loadRekapKehadiran jalan");
        try {
            Connection con = DBConnection.getConnection();

            String sql
                    = "SELECT pr.id_presensi, p.nama, pr.tgl_presensi, "
                    + "pr.jam_masuk, pr.jam_pulang, pr.status_presensi "
                    + "FROM presensi pr "
                    + "JOIN pegawai p ON pr.id_pegawai = p.id_pegawai "
                    + "ORDER BY pr.tgl_presensi DESC";

            PreparedStatement ps = con.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();

            DefaultTableModel model = (DefaultTableModel) tblRekapKehadiran.getModel();
            model.setRowCount(0);

            int count = 0; // ← tambah ini
            while (rs.next()) {
                model.addRow(new Object[]{
                    rs.getInt("id_presensi"),
                    rs.getString("nama"),
                    rs.getDate("tgl_presensi"),
                    rs.getTime("jam_masuk"),
                    rs.getTime("jam_pulang"),
                    rs.getString("status_presensi")
                });
                count++; // ← tambah ini
            }

            System.out.println("Total baris rekap: " + count); // ← tambah ini

            rs.close();
            ps.close();
            con.close();

            tblRekapKehadiran.revalidate();
            tblRekapKehadiran.repaint();
            jScrollPane3.revalidate();
            jScrollPane3.repaint();

        } catch (Exception e) {
            System.out.println("Error loadRekapKehadiran: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void loadGajiBelumDiproses() {
        try (java.sql.Connection conn = DBConnection.getConnection()) {
           String p = getPeriodeAktif();

            String sql = "SELECT p.nama, COALESCE(pg.status, 'belum') AS status_gaji "
                    + "FROM pegawai p LEFT JOIN penggajian pg ON pg.id_pegawai = p.id_pegawai "
                    + "AND pg.periode = ? WHERE pg.id_penggajian IS NULL OR pg.status = 'menunggu'";

            javax.swing.table.DefaultTableModel model = new javax.swing.table.DefaultTableModel(
                    new String[]{"NAMA", "KETERANGAN"}, 0) {
                @Override
                public boolean isCellEditable(int r, int c) {
                    return false;
                }
            };

            try (java.sql.PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, p);
                java.sql.ResultSet rs = ps.executeQuery();
                while (rs.next()) {
                    String status = rs.getString("status_gaji");
                    String ket = "menunggu".equals(status) ? "Menunggu verifikasi" : "Belum diproses";
                    model.addRow(new Object[]{rs.getString("nama"), ket});
                }
            }

            tblGajiBelumDiproses.setModel(model);
            btn_prosessemua.setVisible(model.getRowCount() > 0);

        } catch (Exception e) {
            System.out.println("Error gaji belum diproses: " + e.getMessage());
        }
    }

    private void loadTrenGaji() {
        try (java.sql.Connection conn = DBConnection.getConnection()) {
            java.text.NumberFormat fmt = new java.text.DecimalFormat("#,###");
            int tahunSekarang = java.time.LocalDate.now().getYear();

            String sql = "SELECT periode, SUM(total_gaji) AS total FROM penggajian "
                    + "WHERE periode LIKE ? GROUP BY periode ORDER BY periode ASC LIMIT 6";

            try (java.sql.PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, tahunSekarang + "-%");
                java.sql.ResultSet rs = ps.executeQuery();

                java.util.LinkedHashMap<String, Double> dataMap = new java.util.LinkedHashMap<>();
                String[] sb = {"Jan", "Feb", "Mar", "Apr", "Mei", "Jun", "Jul", "Ags", "Sep", "Okt", "Nov", "Des"};

                while (rs.next()) {
                    int idx = Integer.parseInt(rs.getString("periode").split("-")[1]) - 1;
                    dataMap.put(sb[idx], rs.getDouble("total"));
                }

                if (dataMap.isEmpty()) {
                    return;
                }

                double maxVal = dataMap.values().stream().mapToDouble(d -> d).max().orElse(1);
                javax.swing.JLabel[] lblB = {jLabel31, jLabel32, jLabel33, jLabel34, jLabel35, jLabel37};
                javax.swing.JLabel[] lblN = {jLabel26, jLabel27, jLabel28, jLabel29, jLabel36, jLabel30};
                javax.swing.JPanel[] pnl = {
                    jPanel11,
                    jPanel12,
                    jPanel13,
                    jPanel17,
                    jPanel19,
                    jPanel20
                };
                int i = 0;
                for (java.util.Map.Entry<String, Double> e : dataMap.entrySet()) {
                    if (i >= 6) {
                        break;
                    }
                    double nilai = e.getValue();
                    lblB[i].setText(e.getKey());
                    lblN[i].setText(nilai >= 1_000_000 ? String.format("%.1f jt", nilai / 1_000_000) : "Rp " + fmt.format(nilai));
                    pnl[i].setBackground(i == dataMap.size() - 1 ? new java.awt.Color(0, 153, 0) : new java.awt.Color(153, 255, 153));
                    pnl[i].setPreferredSize(new java.awt.Dimension(pnl[i].getPreferredSize().width, Math.max((int) ((nilai / maxVal) * 40), 5)));
                    pnl[i].revalidate();
                    i++;
                }
                for (int j = i; j < 6; j++) {
                    lblB[j].setText("-");
                    lblN[j].setText("-");
                    pnl[j].setBackground(new java.awt.Color(220, 220, 220));
                }
            }
        } catch (Exception e) {
            System.out.println("Error tren gaji: " + e.getMessage());
        }
    }

    private void prosesSemuaGaji() {
        try (java.sql.Connection conn = DBConnection.getConnection()) {
            String p = getPeriodeAktif();

            // Ambil hanya pegawai yang statusnya 'menunggu' bulan ini
            String sqlPegawai = "SELECT pg.id_pegawai, j.gaji_pokok, pg.tunjangan "
                    + "FROM penggajian pg "
                    + "JOIN pegawai p ON pg.id_pegawai = p.id_pegawai "
                    + "JOIN jabatan j ON p.id_jabatan = j.id_jabatan "
                    + "WHERE pg.periode = ? AND pg.status = 'menunggu'";

            try (java.sql.PreparedStatement psPegawai = conn.prepareStatement(sqlPegawai)) {
                psPegawai.setString(1, p);
                java.sql.ResultSet rsPegawai = psPegawai.executeQuery();

                while (rsPegawai.next()) {
                    int idPegawai = rsPegawai.getInt("id_pegawai");
                    double gajiPokok = rsPegawai.getDouble("gaji_pokok");
                    double tunjangan = rsPegawai.getDouble("tunjangan");

                    HitungGaji hasil = hitungKomponenGaji(conn, idPegawai, p, gajiPokok, tunjangan);

                    String sqlUpdate = "UPDATE penggajian SET potongan = ?, total_gaji = ?, "
                            + "status = 'diverifikasi' WHERE id_pegawai = ? AND periode = ?";
                    try (java.sql.PreparedStatement psUpdate = conn.prepareStatement(sqlUpdate)) {
                        psUpdate.setDouble(1, hasil.totalPotongan);
                        psUpdate.setDouble(2, hasil.totalGaji);
                        psUpdate.setInt(3, idPegawai);
                        psUpdate.setString(4, p);
                        psUpdate.executeUpdate();
                    }
                }
            }

            javax.swing.JOptionPane.showMessageDialog(this, "Gaji berstatus menunggu berhasil diproses!");

        } catch (Exception e) {
            javax.swing.JOptionPane.showMessageDialog(this, "Gagal: " + e.getMessage());
        }
    }

    private static class HitungGaji {

        double totalPotongan;
        double totalGaji;
    }

    private HitungGaji hitungKomponenGaji(java.sql.Connection conn, int idPegawai, String periode,
            double gajiPokok, double tunjangan) throws Exception {

        String sql = "SELECT status_presensi, jam_masuk, jam_pulang FROM presensi "
                + "WHERE id_pegawai = ? AND DATE_FORMAT(tgl_presensi, '%Y-%m') = ?";

        long totalMenitTerlambat = 0;
        long totalMenitLembur = 0;
        int jumlahAlpha = 0;

        java.time.LocalTime batasMasuk = java.time.LocalTime.of(8, 0);
        java.time.LocalTime batasPulang = java.time.LocalTime.of(16, 0);

        try (java.sql.PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idPegawai);
            ps.setString(2, periode);
            java.sql.ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                String status = rs.getString("status_presensi");

                if ("alpha".equals(status)) {
                    jumlahAlpha++;
                    continue;
                }

                java.sql.Time jamMasukSql = rs.getTime("jam_masuk");
                java.sql.Time jamPulangSql = rs.getTime("jam_pulang");

                if ("terlambat".equals(status) && jamMasukSql != null) {
                    java.time.LocalTime jamMasuk = jamMasukSql.toLocalTime();
                    if (jamMasuk.isAfter(batasMasuk)) {
                        totalMenitTerlambat += java.time.Duration.between(batasMasuk, jamMasuk).toMinutes();
                    }
                }

                if (jamPulangSql != null) {
                    java.time.LocalTime jamPulang = jamPulangSql.toLocalTime();
                    if (jamPulang.isAfter(batasPulang)) {
                        totalMenitLembur += java.time.Duration.between(batasPulang, jamPulang).toMinutes();
                    }
                }
            }
        }

        double potonganAlpha = jumlahAlpha * 100000.0;
        double potonganTerlambat = totalMenitTerlambat * 1000.0;
        double bonusLembur = (totalMenitLembur / 60.0) * 10000.0;
        double totalPotongan = potonganAlpha + potonganTerlambat;
        double totalGaji = gajiPokok + tunjangan + bonusLembur - totalPotongan;

        HitungGaji hasil = new HitungGaji();
        hasil.totalPotongan = totalPotongan;
        hasil.totalGaji = totalGaji;
        return hasil;
    }

    private void sinkronGajiTerverifikasi() {
        try (java.sql.Connection conn = DBConnection.getConnection()) {
            String p = getPeriodeAktif();

            String sqlPegawai = "SELECT pg.id_pegawai, j.gaji_pokok, pg.tunjangan "
                    + "FROM penggajian pg "
                    + "JOIN pegawai p ON pg.id_pegawai = p.id_pegawai "
                    + "JOIN jabatan j ON p.id_jabatan = j.id_jabatan "
                    + "WHERE pg.periode = ? AND pg.status = 'diverifikasi'";

            try (java.sql.PreparedStatement psPegawai = conn.prepareStatement(sqlPegawai)) {
                psPegawai.setString(1, p);
                java.sql.ResultSet rsPegawai = psPegawai.executeQuery();

                while (rsPegawai.next()) {
                    int idPegawai = rsPegawai.getInt("id_pegawai");
                    double gajiPokok = rsPegawai.getDouble("gaji_pokok");
                    double tunjangan = rsPegawai.getDouble("tunjangan");

                    HitungGaji hasil = hitungKomponenGaji(conn, idPegawai, p, gajiPokok, tunjangan);

                    String sqlUpdate = "UPDATE penggajian SET potongan = ?, total_gaji = ? "
                            + "WHERE id_pegawai = ? AND periode = ?";
                    try (java.sql.PreparedStatement psUpdate = conn.prepareStatement(sqlUpdate)) {
                        psUpdate.setDouble(1, hasil.totalPotongan);
                        psUpdate.setDouble(2, hasil.totalGaji);
                        psUpdate.setInt(3, idPegawai);
                        psUpdate.setString(4, p);
                        psUpdate.executeUpdate();
                    }
                }
            }
        } catch (Exception e) {
            System.out.println("Error sinkron gaji terverifikasi: " + e.getMessage());
        }
    }

    private void insertAlphaOtomatis() {
        try (java.sql.Connection conn = DBConnection.getConnection()) {

            // Tanggal kemarin (hari kerja yang sudah lewat)
            java.time.LocalDate kemarin = java.time.LocalDate.now().minusDays(1);

            // Skip kalau kemarin weekend
            if (kemarin.getDayOfWeek() == java.time.DayOfWeek.SATURDAY
                    || kemarin.getDayOfWeek() == java.time.DayOfWeek.SUNDAY) {
                return;
            }

            String tglKemarin = kemarin.toString(); // format: yyyy-MM-dd

            // Ambil semua pegawai yang TIDAK ada presensinya kemarin
            String sql
                    = "SELECT id_pegawai FROM pegawai "
                    + "WHERE id_pegawai NOT IN ("
                    + "    SELECT id_pegawai FROM presensi "
                    + "    WHERE tgl_presensi = ?"
                    + ")";

            try (java.sql.PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, tglKemarin);
                java.sql.ResultSet rs = ps.executeQuery();

                // Insert alpha untuk masing-masing pegawai
                String sqlInsert
                        = "INSERT INTO presensi (id_pegawai, tgl_presensi, status_presensi) "
                        + "VALUES (?, ?, 'alpha') "
                        + "ON DUPLICATE KEY UPDATE status_presensi = status_presensi";
                // ON DUPLICATE KEY biar tidak dobel kalau dijalankan 2x

                try (java.sql.PreparedStatement psInsert = conn.prepareStatement(sqlInsert)) {
                    while (rs.next()) {
                        psInsert.setInt(1, rs.getInt("id_pegawai"));
                        psInsert.setString(2, tglKemarin);
                        psInsert.executeUpdate();
                    }
                }
            }

            System.out.println("Alpha otomatis berhasil diinsert untuk: " + tglKemarin);

        } catch (Exception e) {
            System.out.println("Error insert alpha: " + e.getMessage());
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

        jSeparator4 = new javax.swing.JSeparator();
        jPanel1 = new javax.swing.JPanel();
        jLabel2 = new javax.swing.JLabel();
        btn_keluar = new javax.swing.JButton();
        jLabel1 = new javax.swing.JLabel();
        jPanel2 = new javax.swing.JPanel();
        jLabel7 = new javax.swing.JLabel();
        btn_beranda = new javax.swing.JButton();
        jLabel8 = new javax.swing.JLabel();
        btn_penggajian = new javax.swing.JButton();
        btn_presensi = new javax.swing.JButton();
        btn_datapegawai = new javax.swing.JButton();
        btn_jabatan = new javax.swing.JButton();
        jLabel10 = new javax.swing.JLabel();
        jLabel11 = new javax.swing.JLabel();
        jPanel5 = new javax.swing.JPanel();
        jLabel15 = new javax.swing.JLabel();
        jLabel16 = new javax.swing.JLabel();
        jLabel17 = new javax.swing.JLabel();
        jPanel6 = new javax.swing.JPanel();
        jLabel18 = new javax.swing.JLabel();
        jLabel19 = new javax.swing.JLabel();
        jLabel20 = new javax.swing.JLabel();
        jPanel7 = new javax.swing.JPanel();
        jLabel21 = new javax.swing.JLabel();
        jLabel22 = new javax.swing.JLabel();
        jLabel23 = new javax.swing.JLabel();
        jPanel8 = new javax.swing.JPanel();
        jLabel12 = new javax.swing.JLabel();
        jLabel13 = new javax.swing.JLabel();
        jLabel14 = new javax.swing.JLabel();
        jPanel9 = new javax.swing.JPanel();
        jSeparator1 = new javax.swing.JSeparator();
        jLabel24 = new javax.swing.JLabel();
        jLabel25 = new javax.swing.JLabel();
        jPanel11 = new javax.swing.JPanel();
        jLabel26 = new javax.swing.JLabel();
        jLabel31 = new javax.swing.JLabel();
        jPanel12 = new javax.swing.JPanel();
        jLabel28 = new javax.swing.JLabel();
        jLabel33 = new javax.swing.JLabel();
        jPanel13 = new javax.swing.JPanel();
        jLabel27 = new javax.swing.JLabel();
        jLabel32 = new javax.swing.JLabel();
        jPanel17 = new javax.swing.JPanel();
        jLabel36 = new javax.swing.JLabel();
        jLabel34 = new javax.swing.JLabel();
        jPanel19 = new javax.swing.JPanel();
        jLabel29 = new javax.swing.JLabel();
        jLabel35 = new javax.swing.JLabel();
        jPanel21 = new javax.swing.JPanel();
        jLabel30 = new javax.swing.JLabel();
        jLabel37 = new javax.swing.JLabel();
        jPanel10 = new javax.swing.JPanel();
        jLabel38 = new javax.swing.JLabel();
        jLabel39 = new javax.swing.JLabel();
        btn_prosessemua = new javax.swing.JButton();
        jScrollPane2 = new javax.swing.JScrollPane();
        tblGajiBelumDiproses = new javax.swing.JTable();
        jScrollPane1 = new javax.swing.JScrollPane();
        jPanel20 = new javax.swing.JPanel();
        jSeparator6 = new javax.swing.JSeparator();
        jSeparator7 = new javax.swing.JSeparator();
        jLabel47 = new javax.swing.JLabel();
        jSeparator8 = new javax.swing.JSeparator();
        jSeparator9 = new javax.swing.JSeparator();
        jSeparator10 = new javax.swing.JSeparator();
        jSeparator11 = new javax.swing.JSeparator();
        jLabel48 = new javax.swing.JLabel();
        jLabel54 = new javax.swing.JLabel();
        jLabel60 = new javax.swing.JLabel();
        jLabel66 = new javax.swing.JLabel();
        jLabel72 = new javax.swing.JLabel();
        jLabel78 = new javax.swing.JLabel();
        jLabel84 = new javax.swing.JLabel();
        jScrollPane3 = new javax.swing.JScrollPane();
        tblRekapKehadiran = new javax.swing.JTable();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        jPanel1.setBackground(new java.awt.Color(255, 255, 255));

        jLabel2.setBackground(new java.awt.Color(51, 102, 0));
        jLabel2.setFont(new java.awt.Font("Segoe UI", 1, 36)); // NOI18N
        jLabel2.setForeground(new java.awt.Color(51, 102, 0));
        jLabel2.setText("Sistem Penggajian");

        btn_keluar.setText("Keluar");
        btn_keluar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn_keluarActionPerformed(evt);
            }
        });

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
                .addGap(775, 775, 775)
                .addComponent(btn_keluar)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(jLabel1)
                .addGap(312, 312, 312))
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel2)
                    .addComponent(btn_keluar))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        jPanel2.setBackground(new java.awt.Color(255, 255, 255));

        jLabel7.setText("MENU UTAMA");

        btn_beranda.setText("Beranda");

        jLabel8.setText("DATA MASTER");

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
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(btn_beranda, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(btn_datapegawai, javax.swing.GroupLayout.DEFAULT_SIZE, 127, Short.MAX_VALUE)
                    .addComponent(btn_penggajian, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(btn_presensi, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(btn_jabatan, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                            .addComponent(jLabel7, javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel8, javax.swing.GroupLayout.Alignment.LEADING))
                        .addGap(0, 0, Short.MAX_VALUE)))
                .addGap(69, 69, 69))
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addGap(29, 29, 29)
                .addComponent(jLabel7)
                .addGap(18, 18, 18)
                .addComponent(btn_beranda)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(btn_penggajian)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(btn_presensi)
                .addGap(24, 24, 24)
                .addComponent(jLabel8)
                .addGap(18, 18, 18)
                .addComponent(btn_jabatan)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(btn_datapegawai)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        jLabel10.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel10.setText("Selamat datang, Admin! ");

        jLabel11.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel11.setText("Ringkasan sistem penggajian bulan Juni 2026");
        jLabel11.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                jLabel11MouseClicked(evt);
            }
        });

        jPanel5.setBackground(new java.awt.Color(255, 255, 255));

        jLabel15.setText("PEGAWAI AKTIF");

        jLabel16.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel16.setText("20 orang");

        jLabel17.setText("18 sudah diproses");

        javax.swing.GroupLayout jPanel5Layout = new javax.swing.GroupLayout(jPanel5);
        jPanel5.setLayout(jPanel5Layout);
        jPanel5Layout.setHorizontalGroup(
            jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel5Layout.createSequentialGroup()
                .addGap(23, 23, 23)
                .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel15)
                    .addComponent(jLabel16)
                    .addComponent(jLabel17))
                .addContainerGap(62, Short.MAX_VALUE))
        );
        jPanel5Layout.setVerticalGroup(
            jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel5Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel15)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel16)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel17)
                .addContainerGap(14, Short.MAX_VALUE))
        );

        jPanel6.setBackground(new java.awt.Color(255, 255, 255));

        jLabel18.setText("BELUM DIVERIFIKASI");

        jLabel19.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel19.setForeground(new java.awt.Color(255, 153, 51));
        jLabel19.setText("2 orang");

        jLabel20.setText("perlu tindakan segera");

        javax.swing.GroupLayout jPanel6Layout = new javax.swing.GroupLayout(jPanel6);
        jPanel6.setLayout(jPanel6Layout);
        jPanel6Layout.setHorizontalGroup(
            jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel6Layout.createSequentialGroup()
                .addGap(20, 20, 20)
                .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel18)
                    .addComponent(jLabel19)
                    .addComponent(jLabel20))
                .addContainerGap(46, Short.MAX_VALUE))
        );
        jPanel6Layout.setVerticalGroup(
            jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel6Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel18)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel19)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel20)
                .addContainerGap(14, Short.MAX_VALUE))
        );

        jPanel7.setBackground(new java.awt.Color(255, 255, 255));

        jLabel21.setText("TOTAL POTONGAN");

        jLabel22.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel22.setForeground(new java.awt.Color(204, 0, 51));
        jLabel22.setText("Rp 2,1 jt");

        jLabel23.setText("BPJS + absensi + lain");

        javax.swing.GroupLayout jPanel7Layout = new javax.swing.GroupLayout(jPanel7);
        jPanel7.setLayout(jPanel7Layout);
        jPanel7Layout.setHorizontalGroup(
            jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel7Layout.createSequentialGroup()
                .addGap(17, 17, 17)
                .addGroup(jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel22)
                    .addComponent(jLabel21)
                    .addComponent(jLabel23))
                .addContainerGap(52, Short.MAX_VALUE))
        );
        jPanel7Layout.setVerticalGroup(
            jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel7Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel21)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel22)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel23)
                .addContainerGap(14, Short.MAX_VALUE))
        );

        jPanel8.setBackground(new java.awt.Color(255, 255, 255));

        jLabel12.setText("TOTAL GAJI BULAN INI");

        jLabel13.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel13.setForeground(new java.awt.Color(51, 204, 0));
        jLabel13.setText("Rp 42,5 jt");

        jLabel14.setText("+3,2% dari Mei 2026");

        javax.swing.GroupLayout jPanel8Layout = new javax.swing.GroupLayout(jPanel8);
        jPanel8.setLayout(jPanel8Layout);
        jPanel8Layout.setHorizontalGroup(
            jPanel8Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel8Layout.createSequentialGroup()
                .addGap(16, 16, 16)
                .addGroup(jPanel8Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel12)
                    .addComponent(jLabel13)
                    .addComponent(jLabel14))
                .addContainerGap(43, Short.MAX_VALUE))
        );
        jPanel8Layout.setVerticalGroup(
            jPanel8Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel8Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel12)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel13)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel14)
                .addContainerGap(14, Short.MAX_VALUE))
        );

        jPanel9.setBackground(new java.awt.Color(255, 255, 255));
        jPanel9.setForeground(new java.awt.Color(255, 255, 255));

        jLabel24.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel24.setText("Tren Pengeluaran Gaji");

        jLabel25.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel25.setText("6 bulan");

        jPanel11.setBackground(new java.awt.Color(153, 255, 153));
        jPanel11.setMinimumSize(new java.awt.Dimension(90, 75));
        jPanel11.setPreferredSize(new java.awt.Dimension(90, 75));
        jPanel11.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jLabel26.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel26.setForeground(new java.awt.Color(0, 0, 0));
        jLabel26.setText("     38 jt     ");
        jPanel11.add(jLabel26, new org.netbeans.lib.awtextra.AbsoluteConstraints(6, 11, -1, -1));

        jLabel31.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel31.setForeground(new java.awt.Color(0, 0, 0));
        jLabel31.setText("     Jan     ");
        jPanel11.add(jLabel31, new org.netbeans.lib.awtextra.AbsoluteConstraints(6, 43, -1, -1));

        jPanel12.setBackground(new java.awt.Color(153, 255, 153));
        jPanel12.setMinimumSize(new java.awt.Dimension(90, 75));
        jPanel12.setPreferredSize(new java.awt.Dimension(79, 75));
        jPanel12.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jLabel28.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel28.setForeground(new java.awt.Color(0, 0, 0));
        jLabel28.setText("     40 jt     ");
        jPanel12.add(jLabel28, new org.netbeans.lib.awtextra.AbsoluteConstraints(6, 11, -1, -1));

        jLabel33.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel33.setForeground(new java.awt.Color(0, 0, 0));
        jLabel33.setText("     Mar     ");
        jPanel12.add(jLabel33, new org.netbeans.lib.awtextra.AbsoluteConstraints(6, 43, -1, -1));

        jPanel13.setBackground(new java.awt.Color(153, 255, 153));
        jPanel13.setMinimumSize(new java.awt.Dimension(90, 75));
        jPanel13.setPreferredSize(new java.awt.Dimension(90, 75));
        jPanel13.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jLabel27.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel27.setForeground(new java.awt.Color(0, 0, 0));
        jLabel27.setText("     39 jt     ");
        jPanel13.add(jLabel27, new org.netbeans.lib.awtextra.AbsoluteConstraints(6, 11, -1, -1));

        jLabel32.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel32.setForeground(new java.awt.Color(0, 0, 0));
        jLabel32.setText("     Feb     ");
        jPanel13.add(jLabel32, new org.netbeans.lib.awtextra.AbsoluteConstraints(6, 43, 78, -1));

        jPanel17.setBackground(new java.awt.Color(153, 255, 153));
        jPanel17.setMinimumSize(new java.awt.Dimension(90, 75));
        jPanel17.setPreferredSize(new java.awt.Dimension(79, 75));
        jPanel17.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jLabel36.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel36.setForeground(new java.awt.Color(0, 0, 0));
        jLabel36.setText("     39 jt     ");
        jPanel17.add(jLabel36, new org.netbeans.lib.awtextra.AbsoluteConstraints(6, 11, -1, -1));

        jLabel34.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel34.setForeground(new java.awt.Color(0, 0, 0));
        jLabel34.setText("     Apr     ");
        jPanel17.add(jLabel34, new org.netbeans.lib.awtextra.AbsoluteConstraints(6, 43, -1, -1));

        jPanel19.setBackground(new java.awt.Color(153, 255, 153));
        jPanel19.setMinimumSize(new java.awt.Dimension(90, 75));
        jPanel19.setPreferredSize(new java.awt.Dimension(79, 75));
        jPanel19.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jLabel29.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel29.setForeground(new java.awt.Color(0, 0, 0));
        jLabel29.setText("     41 jt     ");
        jPanel19.add(jLabel29, new org.netbeans.lib.awtextra.AbsoluteConstraints(6, 11, -1, -1));

        jLabel35.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel35.setForeground(new java.awt.Color(0, 0, 0));
        jLabel35.setText("     Mei     ");
        jPanel19.add(jLabel35, new org.netbeans.lib.awtextra.AbsoluteConstraints(6, 43, 67, -1));

        jPanel21.setBackground(new java.awt.Color(153, 255, 153));
        jPanel21.setMinimumSize(new java.awt.Dimension(90, 75));
        jPanel21.setPreferredSize(new java.awt.Dimension(93, 75));
        jPanel21.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jLabel30.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel30.setForeground(new java.awt.Color(0, 0, 0));
        jLabel30.setText("     42,5jt     ");
        jPanel21.add(jLabel30, new org.netbeans.lib.awtextra.AbsoluteConstraints(6, 11, -1, -1));

        jLabel37.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel37.setForeground(new java.awt.Color(0, 0, 0));
        jLabel37.setText("     Jun     ");
        jPanel21.add(jLabel37, new org.netbeans.lib.awtextra.AbsoluteConstraints(6, 43, -1, -1));

        javax.swing.GroupLayout jPanel9Layout = new javax.swing.GroupLayout(jPanel9);
        jPanel9.setLayout(jPanel9Layout);
        jPanel9Layout.setHorizontalGroup(
            jPanel9Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jSeparator1)
            .addGroup(jPanel9Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel9Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel9Layout.createSequentialGroup()
                        .addComponent(jLabel24)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(jLabel25, javax.swing.GroupLayout.PREFERRED_SIZE, 71, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(37, 37, 37))
                    .addGroup(jPanel9Layout.createSequentialGroup()
                        .addGap(0, 0, Short.MAX_VALUE)
                        .addComponent(jPanel11, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18)
                        .addComponent(jPanel13, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18)
                        .addComponent(jPanel12, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18)
                        .addComponent(jPanel17, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18)
                        .addComponent(jPanel19, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18)
                        .addComponent(jPanel21, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addContainerGap())))
        );
        jPanel9Layout.setVerticalGroup(
            jPanel9Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel9Layout.createSequentialGroup()
                .addGap(11, 11, 11)
                .addGroup(jPanel9Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel24)
                    .addComponent(jLabel25))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jSeparator1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 28, Short.MAX_VALUE)
                .addGroup(jPanel9Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(jPanel13, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jPanel19, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jPanel21, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jPanel17, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jPanel12, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jPanel11, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(29, Short.MAX_VALUE))
        );

        jPanel10.setBackground(new java.awt.Color(255, 255, 255));

        jLabel38.setText("Gaji Belum");

        jLabel39.setText("Diproses");

        btn_prosessemua.setBackground(new java.awt.Color(0, 204, 0));
        btn_prosessemua.setText("Proses Semua");
        btn_prosessemua.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn_prosessemuaActionPerformed(evt);
            }
        });

        tblGajiBelumDiproses.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null},
                {null, null},
                {null, null},
                {null, null}
            },
            new String [] {
                "NAMA ", "KETERANGAN"
            }
        ));
        jScrollPane2.setViewportView(tblGajiBelumDiproses);

        javax.swing.GroupLayout jPanel10Layout = new javax.swing.GroupLayout(jPanel10);
        jPanel10.setLayout(jPanel10Layout);
        jPanel10Layout.setHorizontalGroup(
            jPanel10Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel10Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel10Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jScrollPane2, javax.swing.GroupLayout.DEFAULT_SIZE, 394, Short.MAX_VALUE)
                    .addGroup(jPanel10Layout.createSequentialGroup()
                        .addGroup(jPanel10Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel38)
                            .addComponent(jLabel39))
                        .addGap(18, 18, 18)
                        .addComponent(btn_prosessemua, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)))
                .addContainerGap())
        );
        jPanel10Layout.setVerticalGroup(
            jPanel10Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel10Layout.createSequentialGroup()
                .addGroup(jPanel10Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel10Layout.createSequentialGroup()
                        .addComponent(jLabel38)
                        .addGap(1, 1, 1)
                        .addComponent(jLabel39))
                    .addComponent(btn_prosessemua, javax.swing.GroupLayout.Alignment.TRAILING))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 0, Short.MAX_VALUE)
                .addContainerGap())
        );

        jScrollPane1.setPreferredSize(new java.awt.Dimension(200, 400));

        jPanel20.setBackground(new java.awt.Color(255, 255, 255));
        jPanel20.setPreferredSize(new java.awt.Dimension(700, 400));

        jLabel47.setForeground(new java.awt.Color(0, 0, 0));
        jLabel47.setText("Rekap Kehadiran Bulan Ini");

        jLabel48.setForeground(new java.awt.Color(0, 0, 0));
        jLabel48.setText("Juni 2026");
        jLabel48.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                jLabel48MouseClicked(evt);
            }
        });

        jLabel54.setText("Citra Dewi");

        jLabel60.setText("Staff IT");

        jLabel66.setText("20");

        jLabel72.setText("2");

        jLabel78.setForeground(new java.awt.Color(204, 0, 51));
        jLabel78.setText("0");

        jLabel84.setForeground(new java.awt.Color(255, 102, 0));
        jLabel84.setText("Menunggu");

        tblRekapKehadiran.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "ID Presensi", "Nama Pegawai", "Tanggal", "Jam Masuk", "Jam Pulang", "Status"
            }
        ));
        jScrollPane3.setViewportView(tblRekapKehadiran);

        javax.swing.GroupLayout jPanel20Layout = new javax.swing.GroupLayout(jPanel20);
        jPanel20.setLayout(jPanel20Layout);
        jPanel20Layout.setHorizontalGroup(
            jPanel20Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jSeparator10)
            .addComponent(jSeparator11)
            .addGroup(jPanel20Layout.createSequentialGroup()
                .addGroup(jPanel20Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel20Layout.createSequentialGroup()
                        .addContainerGap()
                        .addGroup(jPanel20Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(jPanel20Layout.createSequentialGroup()
                                .addComponent(jLabel54)
                                .addGap(82, 82, 82)
                                .addComponent(jLabel60, javax.swing.GroupLayout.PREFERRED_SIZE, 43, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(75, 75, 75)
                                .addComponent(jLabel66, javax.swing.GroupLayout.PREFERRED_SIZE, 43, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(52, 52, 52)
                                .addComponent(jLabel72, javax.swing.GroupLayout.PREFERRED_SIZE, 43, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(32, 32, 32)
                                .addComponent(jLabel78, javax.swing.GroupLayout.PREFERRED_SIZE, 43, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(67, 67, 67)
                                .addComponent(jLabel84)
                                .addGap(0, 435, Short.MAX_VALUE))
                            .addGroup(jPanel20Layout.createSequentialGroup()
                                .addComponent(jLabel47)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addComponent(jLabel48)
                                .addGap(18, 18, 18))))
                    .addComponent(jScrollPane3))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel20Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jSeparator6, javax.swing.GroupLayout.DEFAULT_SIZE, 1, Short.MAX_VALUE)
                    .addComponent(jSeparator7)
                    .addComponent(jSeparator8)
                    .addComponent(jSeparator9)))
        );
        jPanel20Layout.setVerticalGroup(
            jPanel20Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel20Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel20Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel47)
                    .addComponent(jLabel48))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel20Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel20Layout.createSequentialGroup()
                        .addComponent(jSeparator6, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(29, 29, 29)
                        .addComponent(jSeparator7, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jSeparator8, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(33, 33, 33)
                        .addComponent(jSeparator9, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addComponent(jScrollPane3, javax.swing.GroupLayout.PREFERRED_SIZE, 223, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(505, 505, 505)
                .addComponent(jSeparator10, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(37, 37, 37)
                .addComponent(jSeparator11, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGroup(jPanel20Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel54)
                    .addComponent(jLabel60)
                    .addComponent(jLabel66)
                    .addComponent(jLabel72)
                    .addComponent(jLabel78)
                    .addComponent(jLabel84))
                .addContainerGap())
        );

        jScrollPane1.setViewportView(jPanel20);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addGroup(layout.createSequentialGroup()
                .addComponent(jPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                        .addComponent(jPanel8, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18)
                        .addComponent(jPanel5, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18)
                        .addComponent(jPanel6, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18)
                        .addComponent(jPanel7, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(1112, 1112, 1112))
                    .addGroup(layout.createSequentialGroup()
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(layout.createSequentialGroup()
                                .addComponent(jPanel9, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(jPanel10, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addComponent(jLabel11)
                            .addComponent(jLabel10)
                            .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 1057, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, 71, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jPanel2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(jLabel10)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jLabel11)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jPanel5, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jPanel8, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jPanel6, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jPanel7, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(jPanel10, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(jPanel9, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 280, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(0, 505, Short.MAX_VALUE))))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btn_keluarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_keluarActionPerformed
        LoginSemua halamanLogin = new LoginSemua();
        halamanLogin.setVisible(true);

        // Menutup halaman beranda
        this.dispose();        // TODO add your handling code here:
    }//GEN-LAST:event_btn_keluarActionPerformed

    private void btn_penggajianActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_penggajianActionPerformed
        // TODO add your handling code here:
        this.dispose();

        Penggajian form = new Penggajian();
        form.setVisible(true);
    }//GEN-LAST:event_btn_penggajianActionPerformed

    private void jLabel11MouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jLabel11MouseClicked
        // TODO add your handling code here:
        jLabel11.setText("Ringkasan sistem penggajian bulan "
                + namaBulan[bulan - 1] + " " + tahun);
    }//GEN-LAST:event_jLabel11MouseClicked

    private void btn_prosessemuaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_prosessemuaActionPerformed
        // TODO add your handling code here:
        int konfirmasi = JOptionPane.showConfirmDialog(
                this,
                "Proses gaji semua pegawai?",
                "Konfirmasi",
                JOptionPane.YES_NO_OPTION);

        if (konfirmasi == JOptionPane.YES_OPTION) {
            prosesSemuaGaji();
            refreshData();
        }
    }//GEN-LAST:event_btn_prosessemuaActionPerformed

    private void jLabel48MouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jLabel48MouseClicked
        // TODO add your handling code here:
        jLabel48.setText(namaBulan[bulan - 1] + " " + tahun + " — " + totalHariKerja + " hari kerja");
    }//GEN-LAST:event_jLabel48MouseClicked

    private void btn_jabatanActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_jabatanActionPerformed
        // TODO add your handling code here:
        new FormJabatan().setVisible(true);
        this.dispose();
    }//GEN-LAST:event_btn_jabatanActionPerformed

    private void btn_presensiActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_presensiActionPerformed
        // TODO add your handling code here:
        new FormPresensi().setVisible(true);
        this.dispose();
    }//GEN-LAST:event_btn_presensiActionPerformed

    private void btn_datapegawaiActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_datapegawaiActionPerformed
        // TODO add your handling code here:
        new FormDataPegawai().setVisible(true);
        this.dispose();
    }//GEN-LAST:event_btn_datapegawaiActionPerformed

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        /* Set the Nimbus look and feel */
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (Exception ex) {
            java.util.logging.Logger.getLogger(Beranda.class.getName())
                    .log(java.util.logging.Level.SEVERE, null, ex);
        }

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(() -> {
            new Beranda("Ahmad Santoso", "Direktur", "AS").setVisible(true);
        });
    }


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btn_beranda;
    private javax.swing.JButton btn_datapegawai;
    private javax.swing.JButton btn_jabatan;
    private javax.swing.JButton btn_keluar;
    private javax.swing.JButton btn_penggajian;
    private javax.swing.JButton btn_presensi;
    private javax.swing.JButton btn_prosessemua;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel10;
    private javax.swing.JLabel jLabel11;
    private javax.swing.JLabel jLabel12;
    private javax.swing.JLabel jLabel13;
    private javax.swing.JLabel jLabel14;
    private javax.swing.JLabel jLabel15;
    private javax.swing.JLabel jLabel16;
    private javax.swing.JLabel jLabel17;
    private javax.swing.JLabel jLabel18;
    private javax.swing.JLabel jLabel19;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel20;
    private javax.swing.JLabel jLabel21;
    private javax.swing.JLabel jLabel22;
    private javax.swing.JLabel jLabel23;
    private javax.swing.JLabel jLabel24;
    private javax.swing.JLabel jLabel25;
    private javax.swing.JLabel jLabel26;
    private javax.swing.JLabel jLabel27;
    private javax.swing.JLabel jLabel28;
    private javax.swing.JLabel jLabel29;
    private javax.swing.JLabel jLabel30;
    private javax.swing.JLabel jLabel31;
    private javax.swing.JLabel jLabel32;
    private javax.swing.JLabel jLabel33;
    private javax.swing.JLabel jLabel34;
    private javax.swing.JLabel jLabel35;
    private javax.swing.JLabel jLabel36;
    private javax.swing.JLabel jLabel37;
    private javax.swing.JLabel jLabel38;
    private javax.swing.JLabel jLabel39;
    private javax.swing.JLabel jLabel47;
    private javax.swing.JLabel jLabel48;
    private javax.swing.JLabel jLabel54;
    private javax.swing.JLabel jLabel60;
    private javax.swing.JLabel jLabel66;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel72;
    private javax.swing.JLabel jLabel78;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JLabel jLabel84;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel10;
    private javax.swing.JPanel jPanel11;
    private javax.swing.JPanel jPanel12;
    private javax.swing.JPanel jPanel13;
    private javax.swing.JPanel jPanel17;
    private javax.swing.JPanel jPanel19;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel20;
    private javax.swing.JPanel jPanel21;
    private javax.swing.JPanel jPanel5;
    private javax.swing.JPanel jPanel6;
    private javax.swing.JPanel jPanel7;
    private javax.swing.JPanel jPanel8;
    private javax.swing.JPanel jPanel9;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JScrollPane jScrollPane3;
    private javax.swing.JSeparator jSeparator1;
    private javax.swing.JSeparator jSeparator10;
    private javax.swing.JSeparator jSeparator11;
    private javax.swing.JSeparator jSeparator4;
    private javax.swing.JSeparator jSeparator6;
    private javax.swing.JSeparator jSeparator7;
    private javax.swing.JSeparator jSeparator8;
    private javax.swing.JSeparator jSeparator9;
    private javax.swing.JTable tblGajiBelumDiproses;
    private javax.swing.JTable tblRekapKehadiran;
    // End of variables declaration//GEN-END:variables
}
