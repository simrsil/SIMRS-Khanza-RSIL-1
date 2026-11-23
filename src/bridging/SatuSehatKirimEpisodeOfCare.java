/*
  By Mas Elkhanza
 */

package bridging;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import fungsi.WarnaTable;
import fungsi.batasInput;
import fungsi.koneksiDB;
import java.awt.Dimension;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableColumn;
import fungsi.sekuel;
import fungsi.validasi;
import fungsi.akses;
import java.awt.Cursor;
import java.awt.Desktop;
import java.awt.event.KeyEvent;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import javax.swing.event.DocumentEvent;
import javax.swing.text.Document;
import javax.swing.text.html.HTMLEditorKit;
import javax.swing.text.html.StyleSheet;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.RejectedExecutionException;
import javax.swing.SwingUtilities;

//CUSTOM RSIL
import java.io.FileReader;

/**
 *
 * @author dosen
 */
public final class SatuSehatKirimEpisodeOfCare extends javax.swing.JDialog {
    private final DefaultTableModel tabMode;
    private sekuel Sequel = new sekuel();
    private validasi Valid = new validasi();
    private Connection koneksi = koneksiDB.condb();
    private PreparedStatement ps;
    private ResultSet rs;
    private int i = 0;
    private String link = "", json = "", idpasien = "";
    private ApiSatuSehat api = new ApiSatuSehat();
    private HttpHeaders headers;
    private HttpEntity requestEntity;
    private ObjectMapper mapper = new ObjectMapper();
    private JsonNode root;
    private JsonNode response;
    private SatuSehatCekNIK cekViaSatuSehat = new SatuSehatCekNIK();
    private StringBuilder htmlContent;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private volatile boolean ceksukses = false;

    /**
     * Creates new form DlgKamar
     * 
     * @param parent
     * @param modal
     */
    public SatuSehatKirimEpisodeOfCare(java.awt.Frame parent, boolean modal) {
        super(parent, modal);
        initComponents();

        this.setLocation(10, 2);
        setSize(628, 674);

        tabMode = new DefaultTableModel(null, new String[] {
                "P", "Tanggal Registrasi", "No.Rawat", "No.RM", "Nama Pasien", "No.KTP Pasien", "Stts Rawat",
                "Stts Lanjut",
                "Tanggal Pulang", "ID Encounter", "ICD 10", "Nama Penyakit", "ID Episode Of Care"
        }) {
            @Override
            public boolean isCellEditable(int rowIndex, int colIndex) {
                boolean a = false;
                if (colIndex == 0) {
                    a = true;
                }
                return a;
            }

            Class[] types = new Class[] {
                    java.lang.Boolean.class, java.lang.String.class, java.lang.String.class, java.lang.String.class,
                    java.lang.String.class,
                    java.lang.String.class, java.lang.String.class, java.lang.String.class, java.lang.String.class,
                    java.lang.String.class,
                    java.lang.String.class, java.lang.String.class, java.lang.String.class
            };

                         @Override
             public void addRow(Object[] rowData) {
                 if (cmbStatus != null && cmbStatus.getSelectedItem() != null) {
                     String st = cmbStatus.getSelectedItem().toString();
                     String idVal = (rowData != null && rowData.length > 12 && rowData[12] != null) ? rowData[12].toString().trim() : "";
                     if ("Belum Terkirim".equals(st) && !idVal.isEmpty()) {
                         return;
                     } else if ("Sudah Terkirim".equals(st) && idVal.isEmpty()) {
                         return;
                     }
                 }
                 super.addRow(rowData);
             }
             @Override
             public Class getColumnClass(int columnIndex) {
                return types[columnIndex];
            }
        };
        tbObat.setModel(tabMode);

        // tbKamar.setDefaultRenderer(Object.class, new
        // WarnaTable(panelJudul.getBackground(),tbKamar.getBackground()));
        tbObat.setPreferredScrollableViewportSize(new Dimension(500, 500));
        tbObat.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);

        for (i = 0; i < 13; i++) {
            TableColumn column = tbObat.getColumnModel().getColumn(i);
            if (i == 0) {
                column.setPreferredWidth(20);
            } else if (i == 1) {
                column.setPreferredWidth(110);
            } else if (i == 2) {
                column.setPreferredWidth(105);
            } else if (i == 3) {
                column.setPreferredWidth(70);
            } else if (i == 4) {
                column.setPreferredWidth(150);
            } else if (i == 5) {
                column.setPreferredWidth(110);
            } else if (i == 6) {
                column.setPreferredWidth(63);
            } else if (i == 7) {
                column.setPreferredWidth(63);
            } else if (i == 8) {
                column.setPreferredWidth(110);
            } else if (i == 9) {
                column.setPreferredWidth(215);
            } else if (i == 10) {
                column.setPreferredWidth(50);
            } else if (i == 11) {
                column.setPreferredWidth(225);
            } else if (i == 12) {
                column.setPreferredWidth(215);
            }
        }
        tbObat.setDefaultRenderer(Object.class, new WarnaTable());

        TCari.setDocument(new batasInput((byte) 100).getKata(TCari));

        if (koneksiDB.CARICEPAT().equals("aktif")) {
            TCari.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
                @Override
                public void insertUpdate(DocumentEvent e) {
                    if (TCari.getText().length() > 2) {
                        runBackground(() -> tampil());
                    }
                }

                @Override
                public void removeUpdate(DocumentEvent e) {
                    if (TCari.getText().length() > 2) {
                        runBackground(() -> tampil());
                    }
                }

                @Override
                public void changedUpdate(DocumentEvent e) {
                    if (TCari.getText().length() > 2) {
                        runBackground(() -> tampil());
                    }
                }
            });
        }

        try {
            link = koneksiDB.URLFHIRSATUSEHAT();
        } catch (Exception e) {
            System.out.println("Notif : " + e);
        }

        HTMLEditorKit kit = new HTMLEditorKit();
        LoadHTML.setEditable(true);
        LoadHTML.setEditorKit(kit);
        StyleSheet styleSheet = kit.getStyleSheet();
        styleSheet.addRule(
                ".isi td{border-right: 1px solid #e2e7dd;font: 8.5px tahoma;height:12px;border-bottom: 1px solid #e2e7dd;background: #ffffff;color:#323232;}"
                        +
                        ".isi2 td{font: 8.5px tahoma;border:none;height:12px;background: #ffffff;color:#323232;}" +
                        ".isi3 td{border-right: 1px solid #e2e7dd;font: 8.5px tahoma;height:12px;border-top: 1px solid #e2e7dd;background: #ffffff;color:#323232;}"
                        +
                        ".isi4 td{font: 11px tahoma;height:12px;border-top: 1px solid #e2e7dd;background: #ffffff;color:#323232;}"
                        +
                        ".isi5 td{font: 8.5px tahoma;border:none;height:12px;background: #ffffff;color:#AA0000;}" +
                        ".isi6 td{font: 8.5px tahoma;border:none;height:12px;background: #ffffff;color:#FF0000;}" +
                        ".isi7 td{font: 8.5px tahoma;border:none;height:12px;background: #ffffff;color:#C8C800;}" +
                        ".isi8 td{font: 8.5px tahoma;border:none;height:12px;background: #ffffff;color:#00AA00;}" +
                        ".isi9 td{font: 8.5px tahoma;border:none;height:12px;background: #ffffff;color:#969696;}");
        Document doc = kit.createDefaultDocument();
        LoadHTML.setDocument(doc);
    }

    /**
     * This method is called from within the constructor to
     * initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is
     * always regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated
    // Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPopupMenu1 = new javax.swing.JPopupMenu();
        ppPilihSemua = new javax.swing.JMenuItem();
        ppPilihBelumTerkirim = new javax.swing.JMenuItem();
        ppPilihSudahTerkirim = new javax.swing.JMenuItem();
        ppBersihkan = new javax.swing.JMenuItem();
        LoadHTML = new widget.editorpane();
        internalFrame1 = new widget.InternalFrame();
        Scroll = new widget.ScrollPane();
        tbObat = new widget.Table();
        jPanel3 = new javax.swing.JPanel();
        panelGlass8 = new widget.panelisi();
        jLabel7 = new widget.Label();
        LCount = new widget.Label();
        BtnAll = new widget.Button();
        BtnKirim = new widget.Button();
        BtnPrint = new widget.Button();
        BtnKeluar = new widget.Button();
        panelGlass9 = new widget.panelisi();
        jLabel15 = new widget.Label();
        DTPCari1 = new widget.Tanggal();
        jLabel17 = new widget.Label();
        DTPCari2 = new widget.Tanggal();
        jLabelStatus = new widget.Label();
        cmbStatus = new widget.ComboBox();
        jLabel16 = new widget.Label();
        TCari = new widget.TextBox();
        BtnCari = new widget.Button();

        jPopupMenu1.setName("jPopupMenu1"); // NOI18N

        ppPilihSemua.setBackground(new java.awt.Color(255, 255, 254));
        ppPilihSemua.setFont(new java.awt.Font("Tahoma", 0, 11)); // NOI18N
        ppPilihSemua.setForeground(new java.awt.Color(50, 50, 50));
        ppPilihSemua.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/category.png"))); // NOI18N
        ppPilihSemua.setText("Pilih Semua");
        ppPilihSemua.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        ppPilihSemua.setHorizontalTextPosition(javax.swing.SwingConstants.RIGHT);
        ppPilihSemua.setName("ppPilihSemua"); // NOI18N
        ppPilihSemua.setPreferredSize(new java.awt.Dimension(150, 26));
        ppPilihSemua.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                ppPilihSemuaActionPerformed(evt);
            }
        });
        jPopupMenu1.add(ppPilihSemua);

        ppPilihBelumTerkirim.setBackground(new java.awt.Color(255, 255, 254));
        ppPilihBelumTerkirim.setFont(new java.awt.Font("Tahoma", 0, 11));
        ppPilihBelumTerkirim.setForeground(new java.awt.Color(50, 50, 50));
        ppPilihBelumTerkirim.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/category.png")));
        ppPilihBelumTerkirim.setText("Pilih Belum Terkirim");
        ppPilihBelumTerkirim.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        ppPilihBelumTerkirim.setHorizontalTextPosition(javax.swing.SwingConstants.RIGHT);
        ppPilihBelumTerkirim.setName("ppPilihBelumTerkirim");
        ppPilihBelumTerkirim.setPreferredSize(new java.awt.Dimension(175, 26));
        ppPilihBelumTerkirim.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                ppPilihBelumTerkirimActionPerformed(evt);
            }
        });
        jPopupMenu1.add(ppPilihBelumTerkirim);

        ppPilihSudahTerkirim.setBackground(new java.awt.Color(255, 255, 254));
        ppPilihSudahTerkirim.setFont(new java.awt.Font("Tahoma", 0, 11));
        ppPilihSudahTerkirim.setForeground(new java.awt.Color(50, 50, 50));
        ppPilihSudahTerkirim.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/category.png")));
        ppPilihSudahTerkirim.setText("Pilih Sudah Terkirim");
        ppPilihSudahTerkirim.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        ppPilihSudahTerkirim.setHorizontalTextPosition(javax.swing.SwingConstants.RIGHT);
        ppPilihSudahTerkirim.setName("ppPilihSudahTerkirim");
        ppPilihSudahTerkirim.setPreferredSize(new java.awt.Dimension(175, 26));
        ppPilihSudahTerkirim.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                ppPilihSudahTerkirimActionPerformed(evt);
            }
        });
        jPopupMenu1.add(ppPilihSudahTerkirim);

        ppBersihkan.setBackground(new java.awt.Color(255, 255, 254));
        ppBersihkan.setFont(new java.awt.Font("Tahoma", 0, 11)); // NOI18N
        ppBersihkan.setForeground(new java.awt.Color(50, 50, 50));
        ppBersihkan.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/category.png"))); // NOI18N
        ppBersihkan.setText("Hilangkan Pilihan");
        ppBersihkan.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        ppBersihkan.setHorizontalTextPosition(javax.swing.SwingConstants.RIGHT);
        ppBersihkan.setName("ppBersihkan"); // NOI18N
        ppBersihkan.setPreferredSize(new java.awt.Dimension(150, 26));
        ppBersihkan.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                ppBersihkanActionPerformed(evt);
            }
        });
        jPopupMenu1.add(ppBersihkan);

        LoadHTML.setBorder(null);
        LoadHTML.setName("LoadHTML"); // NOI18N

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setIconImage(null);
        setIconImages(null);
        setUndecorated(true);
        setResizable(false);

        internalFrame1.setBorder(javax.swing.BorderFactory.createTitledBorder(
                javax.swing.BorderFactory.createLineBorder(new java.awt.Color(240, 245, 235)),
                "::[ Pengiriman Data Episode Of Care / Episode Kehamilan Awal ]::",
                javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.DEFAULT_POSITION,
                new java.awt.Font("Tahoma", 0, 11), new java.awt.Color(50, 50, 50))); // NOI18N
        internalFrame1.setFont(new java.awt.Font("Tahoma", 0, 11)); // NOI18N
        internalFrame1.setName("internalFrame1"); // NOI18N
        internalFrame1.setLayout(new java.awt.BorderLayout(1, 1));

        Scroll.setComponentPopupMenu(jPopupMenu1);
        Scroll.setName("Scroll"); // NOI18N
        Scroll.setOpaque(true);

        tbObat.setComponentPopupMenu(jPopupMenu1);
        tbObat.setName("tbObat"); // NOI18N
        Scroll.setViewportView(tbObat);

        internalFrame1.add(Scroll, java.awt.BorderLayout.CENTER);

        jPanel3.setName("jPanel3"); // NOI18N
        jPanel3.setOpaque(false);
        jPanel3.setPreferredSize(new java.awt.Dimension(44, 100));
        jPanel3.setLayout(new java.awt.BorderLayout(1, 1));

        panelGlass8.setName("panelGlass8"); // NOI18N
        panelGlass8.setPreferredSize(new java.awt.Dimension(44, 44));
        panelGlass8.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 5, 9));

        jLabel7.setText("Record :");
        jLabel7.setName("jLabel7"); // NOI18N
        jLabel7.setPreferredSize(new java.awt.Dimension(53, 23));
        panelGlass8.add(jLabel7);

        LCount.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        LCount.setText("0");
        LCount.setName("LCount"); // NOI18N
        LCount.setPreferredSize(new java.awt.Dimension(60, 23));
        panelGlass8.add(LCount);

        BtnAll.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/Search-16x16.png"))); // NOI18N
        BtnAll.setMnemonic('M');
        BtnAll.setText("Semua");
        BtnAll.setToolTipText("Alt+M");
        BtnAll.setName("BtnAll"); // NOI18N
        BtnAll.setPreferredSize(new java.awt.Dimension(100, 30));
        BtnAll.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                BtnAllActionPerformed(evt);
            }
        });
        BtnAll.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                BtnAllKeyPressed(evt);
            }
        });
        panelGlass8.add(BtnAll);

        BtnKirim.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/34.png"))); // NOI18N
        BtnKirim.setMnemonic('K');
        BtnKirim.setText("Kirim");
        BtnKirim.setToolTipText("Alt+K");
        BtnKirim.setName("BtnKirim"); // NOI18N
        BtnKirim.setPreferredSize(new java.awt.Dimension(100, 30));
        BtnKirim.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                BtnKirimActionPerformed(evt);
            }
        });
        panelGlass8.add(BtnKirim);

        BtnPrint.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/b_print.png"))); // NOI18N
        BtnPrint.setMnemonic('T');
        BtnPrint.setText("Cetak");
        BtnPrint.setToolTipText("Alt+T");
        BtnPrint.setName("BtnPrint"); // NOI18N
        BtnPrint.setPreferredSize(new java.awt.Dimension(100, 30));
        BtnPrint.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                BtnPrintActionPerformed(evt);
            }
        });
        panelGlass8.add(BtnPrint);

        BtnKeluar.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/exit.png"))); // NOI18N
        BtnKeluar.setMnemonic('K');
        BtnKeluar.setText("Keluar");
        BtnKeluar.setToolTipText("Alt+K");
        BtnKeluar.setName("BtnKeluar"); // NOI18N
        BtnKeluar.setPreferredSize(new java.awt.Dimension(100, 30));
        BtnKeluar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                BtnKeluarActionPerformed(evt);
            }
        });
        BtnKeluar.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                BtnKeluarKeyPressed(evt);
            }
        });
        panelGlass8.add(BtnKeluar);

        jPanel3.add(panelGlass8, java.awt.BorderLayout.CENTER);

        panelGlass9.setName("panelGlass9"); // NOI18N
        panelGlass9.setPreferredSize(new java.awt.Dimension(44, 44));
        panelGlass9.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 5, 9));

        jLabel15.setText("Tgl.Registrasi :");
        jLabel15.setName("jLabel15"); // NOI18N
        jLabel15.setPreferredSize(new java.awt.Dimension(85, 23));
        panelGlass9.add(jLabel15);

        DTPCari1.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "14-06-2023" }));
        DTPCari1.setDisplayFormat("dd-MM-yyyy");
        DTPCari1.setName("DTPCari1"); // NOI18N
        DTPCari1.setOpaque(false);
        DTPCari1.setPreferredSize(new java.awt.Dimension(95, 23));
        panelGlass9.add(DTPCari1);

        jLabel17.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel17.setText("s.d.");
        jLabel17.setName("jLabel17"); // NOI18N
        jLabel17.setPreferredSize(new java.awt.Dimension(24, 23));
        panelGlass9.add(jLabel17);

        DTPCari2.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "14-06-2023" }));
        DTPCari2.setDisplayFormat("dd-MM-yyyy");
        DTPCari2.setName("DTPCari2"); // NOI18N
        DTPCari2.setOpaque(false);
        DTPCari2.setPreferredSize(new java.awt.Dimension(95, 23));
        panelGlass9.add(DTPCari2);

        jLabelStatus.setText("Status :");
        jLabelStatus.setName("jLabelStatus");
        jLabelStatus.setPreferredSize(new java.awt.Dimension(50, 23));
        panelGlass9.add(jLabelStatus);

        cmbStatus.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "Semua", "Belum Terkirim", "Sudah Terkirim" }));
        cmbStatus.setName("cmbStatus");
        cmbStatus.setPreferredSize(new java.awt.Dimension(130, 23));
        cmbStatus.addItemListener(new java.awt.event.ItemListener() {
            public void itemStateChanged(java.awt.event.ItemEvent evt) {
                if (evt.getStateChange() == java.awt.event.ItemEvent.SELECTED) {
                    BtnCariActionPerformed(null);
                }
            }
        });
        panelGlass9.add(cmbStatus);

        jLabel16.setText("Key Word :");
        jLabel16.setName("jLabel16"); // NOI18N
        jLabel16.setPreferredSize(new java.awt.Dimension(70, 23));
        panelGlass9.add(jLabel16);

        TCari.setName("TCari"); // NOI18N
        TCari.setPreferredSize(new java.awt.Dimension(175, 23));
        TCari.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                TCariKeyPressed(evt);
            }
        });
        panelGlass9.add(TCari);

        BtnCari.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/accept.png"))); // NOI18N
        BtnCari.setMnemonic('6');
        BtnCari.setToolTipText("Alt+6");
        BtnCari.setName("BtnCari"); // NOI18N
        BtnCari.setPreferredSize(new java.awt.Dimension(28, 23));
        BtnCari.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                BtnCariActionPerformed(evt);
            }
        });
        BtnCari.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                BtnCariKeyPressed(evt);
            }
        });
        panelGlass9.add(BtnCari);

        jPanel3.add(panelGlass9, java.awt.BorderLayout.PAGE_START);

        internalFrame1.add(jPanel3, java.awt.BorderLayout.PAGE_END);

        getContentPane().add(internalFrame1, java.awt.BorderLayout.CENTER);

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void BtnKeluarActionPerformed(java.awt.event.ActionEvent evt) {// GEN-FIRST:event_BtnKeluarActionPerformed
        dispose();
    }// GEN-LAST:event_BtnKeluarActionPerformed

    private void BtnKeluarKeyPressed(java.awt.event.KeyEvent evt) {// GEN-FIRST:event_BtnKeluarKeyPressed
        if (evt.getKeyCode() == KeyEvent.VK_SPACE) {
            dispose();
        } else {
            Valid.pindah(evt, BtnPrint, BtnKeluar);
        }
    }// GEN-LAST:event_BtnKeluarKeyPressed

    private void BtnPrintActionPerformed(java.awt.event.ActionEvent evt) {// GEN-FIRST:event_BtnPrintActionPerformed
        this.setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
        try {
            htmlContent = new StringBuilder();
            htmlContent.append(
                    "<tr class='isi'>" +
                            "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Tanggal Registrasi</b></td>" +
                            "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>No.Rawat</b></td>" +
                            "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>No.RM</b></td>" +
                            "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Nama Pasien</b></td>" +
                            "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>No.KTP Pasien</b></td>" +
                            "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Stts Rawat</b></td>" +
                            "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Stts Lanjut</b></td>" +
                            "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Tanggal Pulang</b></td>" +
                            "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>ID Encounter</b></td>" +
                            "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Keluhan/Subjek/Objek</b></td>" +
                            "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Asesmen/Clinical Impression</b></td>"
                            +
                            "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Petugas/Dokter/Praktisi</b></td>" +
                            "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>No.KTP Praktisi</b></td>" +
                            "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Tanggal</b></td>" +
                            "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Jam</b></td>" +
                            "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>ICD 10</b></td>" +
                            "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Nama Penyakit</b></td>" +
                            "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>ID Condition</b></td>" +
                            "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>ID Clinicial Impression</b></td>" +
                            "</tr>");
            for (i = 0; i < tabMode.getRowCount(); i++) {
                htmlContent.append(
                        "<tr class='isi'>" +
                                "<td valign='top'>" + tbObat.getValueAt(i, 1).toString() + "</td>" +
                                "<td valign='top'>" + tbObat.getValueAt(i, 2).toString() + "</td>" +
                                "<td valign='top'>" + tbObat.getValueAt(i, 3).toString() + "</td>" +
                                "<td valign='top'>" + tbObat.getValueAt(i, 4).toString() + "</td>" +
                                "<td valign='top'>" + tbObat.getValueAt(i, 5).toString() + "</td>" +
                                "<td valign='top'>" + tbObat.getValueAt(i, 6).toString() + "</td>" +
                                "<td valign='top'>" + tbObat.getValueAt(i, 7).toString() + "</td>" +
                                "<td valign='top'>" + tbObat.getValueAt(i, 8).toString() + "</td>" +
                                "<td valign='top'>" + tbObat.getValueAt(i, 9).toString() + "</td>" +
                                "<td valign='top'>" + tbObat.getValueAt(i, 10).toString() + "</td>" +
                                "<td valign='top'>" + tbObat.getValueAt(i, 11).toString() + "</td>" +
                                "<td valign='top'>" + tbObat.getValueAt(i, 12).toString() + "</td>" +
                                "<td valign='top'>" + tbObat.getValueAt(i, 13).toString() + "</td>" +
                                "<td valign='top'>" + tbObat.getValueAt(i, 14).toString() + "</td>" +
                                "<td valign='top'>" + tbObat.getValueAt(i, 15).toString() + "</td>" +
                                "<td valign='top'>" + tbObat.getValueAt(i, 16).toString() + "</td>" +
                                "<td valign='top'>" + tbObat.getValueAt(i, 17).toString() + "</td>" +
                                "<td valign='top'>" + tbObat.getValueAt(i, 18).toString() + "</td>" +
                                "<td valign='top'>" + tbObat.getValueAt(i, 19).toString() + "</td>" +
                                "</tr>");
            }
            LoadHTML.setText(
                    "<html>" +
                            "<table width='1700px' border='0' align='center' cellpadding='1px' cellspacing='0' class='tbl_form'>"
                            +
                            htmlContent.toString() +
                            "</table>" +
                            "</html>");
            htmlContent = null;

            File g = new File("file2.css");
            BufferedWriter bg = new BufferedWriter(new FileWriter(g));
            bg.write(
                    ".isi td{border-right: 1px solid #e2e7dd;font: 8.5px tahoma;height:12px;border-bottom: 1px solid #e2e7dd;background: #ffffff;color:#323232;}"
                            +
                            ".isi2 td{font: 8.5px tahoma;border:none;height:12px;background: #ffffff;color:#323232;}" +
                            ".isi3 td{border-right: 1px solid #e2e7dd;font: 8.5px tahoma;height:12px;border-top: 1px solid #e2e7dd;background: #ffffff;color:#323232;}"
                            +
                            ".isi4 td{font: 11px tahoma;height:12px;border-top: 1px solid #e2e7dd;background: #ffffff;color:#323232;}"
                            +
                            ".isi5 td{font: 8.5px tahoma;border:none;height:12px;background: #ffffff;color:#AA0000;}" +
                            ".isi6 td{font: 8.5px tahoma;border:none;height:12px;background: #ffffff;color:#FF0000;}" +
                            ".isi7 td{font: 8.5px tahoma;border:none;height:12px;background: #ffffff;color:#C8C800;}" +
                            ".isi8 td{font: 8.5px tahoma;border:none;height:12px;background: #ffffff;color:#00AA00;}" +
                            ".isi9 td{font: 8.5px tahoma;border:none;height:12px;background: #ffffff;color:#969696;}");
            bg.close();

            File f = new File("DataSatuSehatEpisodeOfCare.html");
            BufferedWriter bw = new BufferedWriter(new FileWriter(f));
            bw.write(LoadHTML.getText().replaceAll("<head>", "<head>" +
                    "<link href=\"file2.css\" rel=\"stylesheet\" type=\"text/css\" />" +
                    "<table width='1700px' border='0' align='center' cellpadding='3px' cellspacing='0' class='tbl_form'>"
                    +
                    "<tr class='isi2'>" +
                    "<td valign='top' align='center'>" +
                    "<font size='4' face='Tahoma'>" + akses.getnamars() + "</font><br>" +
                    akses.getalamatrs() + ", " + akses.getkabupatenrs() + ", " + akses.getpropinsirs() + "<br>" +
                    akses.getkontakrs() + ", E-mail : " + akses.getemailrs() + "<br><br>" +
                    "<font size='2' face='Tahoma'>DATA PENGIRIMAN SATU SEHAT EPISODE OF CARE<br><br></font>" +
                    "</td>" +
                    "</tr>" +
                    "</table>"));
            bw.close();
            Desktop.getDesktop().browse(f.toURI());
        } catch (Exception e) {
            System.out.println("Notifikasi : " + e);
        }
        this.setCursor(Cursor.getDefaultCursor());
    }// GEN-LAST:event_BtnPrintActionPerformed

    private void TCariKeyPressed(java.awt.event.KeyEvent evt) {// GEN-FIRST:event_TCariKeyPressed
        if (evt.getKeyCode() == KeyEvent.VK_ENTER) {
            BtnCariActionPerformed(null);
        } else if (evt.getKeyCode() == KeyEvent.VK_PAGE_DOWN) {
            BtnCariActionPerformed(null);
        } else if (evt.getKeyCode() == KeyEvent.VK_PAGE_UP) {
            BtnKeluar.requestFocus();
        } else if (evt.getKeyCode() == KeyEvent.VK_UP) {
            tbObat.requestFocus();
        }
    }// GEN-LAST:event_TCariKeyPressed

    private void BtnCariActionPerformed(java.awt.event.ActionEvent evt) {// GEN-FIRST:event_BtnCariActionPerformed
        runBackground(() -> tampil());
    }// GEN-LAST:event_BtnCariActionPerformed                                       

    private void BtnCariKeyPressed(java.awt.event.KeyEvent evt) {// GEN-FIRST:event_BtnCariKeyPressed
        if (evt.getKeyCode() == KeyEvent.VK_SPACE) {
            BtnCariActionPerformed(null);
        } else {
            Valid.pindah(evt, TCari, BtnPrint);
        }
    }// GEN-LAST:event_BtnCariKeyPressed

    private String formatIsoDateTime(String raw) {
        if (raw == null) {
            return "";
        }
        String s = raw.trim().replace(" ", "T");
        if (s.isEmpty() || s.startsWith("0000-00-00") || s.startsWith("T")) {
            return "";
        }
        if (!s.contains("+") && !s.endsWith("Z")) {
            s = s + "+07:00";
        }
        return s;
    }

    private void BtnKirimActionPerformed(java.awt.event.ActionEvent evt) {// GEN-FIRST:event_BtnKirimActionPerformed
        runBackground(() -> {
            for (i = 0; i < tbObat.getRowCount(); i++) {
                if (tbObat.getValueAt(i, 0).toString().equals("true")
                        && (!tbObat.getValueAt(i, 5).toString().equals(""))) {
                    FileReader myObj = null;
                    try {
                        String norawat = tbObat.getValueAt(i, 2).toString();
                        String kdpenyakit = tbObat.getValueAt(i, 10).toString().replaceAll("(\r\n|\r|\n|\n\r)", "").replaceAll("\t", "");
                        String statuslanjut = tbObat.getValueAt(i, 7).toString();
                        String idEncounter = tbObat.getValueAt(i, 9).toString();
                        String currentTableEocId = tbObat.getValueAt(i, 12).toString().trim();

                        // Baca mapping EpisodeOfCare dari file .iyem
                        String eocCode = "", eocDisplay = "", eocCodingSystem = "";
                        myObj = new FileReader("./cache/episodeofcaresatusehat.iyem");
                        root = mapper.readTree(myObj);
                        response = root.path("episode_of_care");
                        if (response.isArray()) {
                            for (JsonNode list : response) {
                                if (kdpenyakit.startsWith(list.path("keyword").asText())) {
                                    eocCode = list.path("code").asText();
                                    eocCodingSystem = list.path("coding_system").asText();
                                    eocDisplay = list.path("display").asText();
                                    break;
                                }
                            }
                        }
                        myObj.close();
                        myObj = null;

                        // Jika kode ICD-10 tidak masuk mapping, skip baris ini
                        if (eocCode.equals("")) {
                            continue;
                        }

                        // Cek apakah no_rawat ini sudah memiliki id_episode_of_care di database lokal
                        // (untuk multi-diagnosa di no_rawat yang sama)
                        if (currentTableEocId.equals("")) {
                            String existingLocalId = Sequel.cariIsi(
                                    "select id_episode_of_care from satu_sehat_episode_of_care where no_rawat=? and id_episode_of_care<>'' limit 1",
                                    norawat);
                            if (!existingLocalId.equals("")) {
                                if (Sequel.menyimpantf2("satu_sehat_episode_of_care", "?,?,?,?", "EpisodeOfCare", 4,
                                        new String[]{norawat, kdpenyakit, statuslanjut, existingLocalId}) == true) {
                                    final int rowIdx = i;
                                    final String finalLocalId = existingLocalId;
                                    SwingUtilities.invokeLater(() -> {
                                        if (rowIdx < tbObat.getRowCount()) {
                                            tbObat.setValueAt(finalLocalId, rowIdx, 12);
                                            tbObat.setValueAt(false, rowIdx, 0);
                                        }
                                    });
                                }
                                continue;
                            }
                        }

                        idpasien = cekViaSatuSehat.tampilIDPasien(tbObat.getValueAt(i, 5).toString());
                        if (!idpasien.equals("")) {
                            String idOrg = koneksiDB.IDSATUSEHAT();
                            String namaPasien = tbObat.getValueAt(i, 4).toString();
                            String startPeriod = formatIsoDateTime(tbObat.getValueAt(i, 1).toString());
                            String endPeriod = formatIsoDateTime(tbObat.getValueAt(i, 8).toString());
                            if (endPeriod.equals("") || endPeriod.compareTo(startPeriod) < 0) {
                                endPeriod = startPeriod;
                            }

                            headers = new HttpHeaders();
                            headers.setContentType(MediaType.APPLICATION_JSON);
                            headers.add("Authorization", "Bearer " + api.TokenSatuSehat());

                            // ---- buildEpisodeOfCareJson (inline) --------------------------------
                            // Dipakai di POST awal dan retry, jadi dibuat sebagai lambda/helper lokal
                            final String _idOrg = idOrg;
                            final String _idpasien = idpasien;
                            final String _namaPasien = namaPasien;
                            final String _eocCode = eocCode;
                            final String _eocDisplay = eocDisplay;
                            final String _eocCodingSystem = eocCodingSystem;
                            final String _startPeriod = startPeriod;
                            final String _endPeriod = endPeriod;

                            java.util.function.BiFunction<String, Boolean, String> buildJson
                                    = (idEpisodeArg, includeEnd) -> {
                                        String idBlock = (idEpisodeArg != null && !idEpisodeArg.isEmpty())
                                        ? "    \"id\": \"" + idEpisodeArg + "\",\n" : "";
                                        String statusHistoryBlock
                                        = "    \"statusHistory\": [\n"
                                        + "        {\n"
                                        + "            \"status\": \"active\",\n"
                                        + "            \"period\": {\n"
                                        + "                \"start\": \"" + _startPeriod + "\"\n"
                                        + "            }\n"
                                        + "        }\n"
                                        + "    ],\n";
                                        return "{\n"
                                        + "    \"resourceType\": \"EpisodeOfCare\",\n"
                                        + idBlock
                                        + "    \"identifier\": [\n"
                                        + "        {\n"
                                        + "            \"system\": \"http://sys-ids.kemkes.go.id/episode-of-care/" + _idOrg + "\",\n"
                                        + "            \"value\": \"" + norawat + "\"\n"
                                        + "        }\n"
                                        + "    ],\n"
                                        + "    \"status\": \"active\",\n"
                                        + statusHistoryBlock
                                        + "    \"type\": [\n"
                                        + "        {\n"
                                        + "            \"coding\": [\n"
                                        + "                {\n"
                                        + "                    \"system\": \"" + _eocCodingSystem + "\",\n"
                                        + "                    \"code\": \"" + _eocCode + "\",\n"
                                        + "                    \"display\": \"" + _eocDisplay + "\"\n"
                                        + "                }\n"
                                        + "            ]\n"
                                        + "        }\n"
                                        + "    ],\n"
                                        + "    \"patient\": {\n"
                                        + "        \"reference\": \"Patient/" + _idpasien + "\",\n"
                                        + "        \"display\": \"" + _namaPasien + "\"\n"
                                        + "    },\n"
                                        + "    \"managingOrganization\": {\n"
                                        + "        \"reference\": \"Organization/" + _idOrg + "\"\n"
                                        + "    },\n"
                                        + "    \"period\": {\n"
                                        + "        \"start\": \"" + _startPeriod + "\"\n"
                                        + "    }\n"
                                        + "}";
                                    };
                            // ---------------------------------------------------------------------

                            String idEpisode = "";
                            try {
                                // Rule SatuSehat 10405 & 10109: POST wajib status "active" TANPA period.end
                                json = buildJson.apply("", false);
                                System.out.println("URL : " + link + "/EpisodeOfCare");
                                System.out.println("Request JSON : " + json);
                                requestEntity = new HttpEntity(json, headers);
                                String resBody = api.getRest()
                                        .exchange(link + "/EpisodeOfCare", HttpMethod.POST, requestEntity, String.class)
                                        .getBody();
                                System.out.println("Result JSON : " + resBody);
                                idEpisode = mapper.readTree(resBody).path("id").asText();
                            } catch (Exception e) {
                                System.out.println("Notifikasi Bridging : " + e);
                                if (e instanceof org.springframework.web.client.HttpStatusCodeException) {
                                    org.springframework.web.client.HttpStatusCodeException httpEx
                                            = (org.springframework.web.client.HttpStatusCodeException) e;
                                    System.out.println("Response Body Satu Sehat : " + httpEx.getResponseBodyAsString());

                                    // Jika gagal karena pasien masih punya EpisodeOfCare active (Rule 10109/10110)
                                    if (idEpisode.equals("")) {
                                        try {
                                            HttpEntity getEntity = new HttpEntity(headers);
                                            String searchJson = api.getRest()
                                                    .exchange(link + "/EpisodeOfCare?patient=" + idpasien,
                                                            HttpMethod.GET, getEntity, String.class)
                                                    .getBody();
                                            JsonNode searchRoot = mapper.readTree(searchJson);
                                            JsonNode entries = searchRoot.path("entry");
                                            if (entries.isArray()) {
                                                // Prioritaskan EpisodeOfCare dengan identifier no_rawat yang sama
                                                for (JsonNode entry : entries) {
                                                    JsonNode resNode = entry.path("resource");
                                                    String existingId = resNode.path("id").asText();
                                                    String existingVal = resNode.path("identifier").path(0).path("value").asText();
                                                    if (!existingId.equals("") && norawat.equals(existingVal)) {
                                                        idEpisode = existingId;
                                                        break;
                                                    }
                                                }
                                                if (idEpisode.equals("")) {
                                                    for (JsonNode entry : entries) {
                                                        JsonNode resNode = entry.path("resource");
                                                        String existingId = resNode.path("id").asText();
                                                        String existingStatus = resNode.path("status").asText();
                                                        String existingStart = resNode.path("period").path("start").asText();
                                                        if (existingStart.isEmpty()) {
                                                            existingStart = startPeriod;
                                                        }
                                                        if (!existingId.equals("") && "active".equalsIgnoreCase(existingStatus)) {
                                                            // Tutup EpisodeOfCare lama via PATCH, lalu POST baru
                                                            try {
                                                                String closeEnd = existingStart.compareTo(startPeriod) <= 0
                                                                        ? startPeriod : existingStart;
                                                                // PATCH finished EpisodeOfCare lama
                                                                String patchUrl = link + "/EpisodeOfCare/" + existingId;
                                                                String patchPayload = "[{\"op\":\"replace\",\"path\":\"/status\",\"value\":\"finished\"}"
                                                                        + ",{\"op\":\"add\",\"path\":\"/period/end\",\"value\":\"" + closeEnd + "\"}]";
                                                                System.out.println("URL : " + patchUrl);
                                                                System.out.println("Request PATCH JSON : " + patchPayload);
                                                                org.apache.http.client.HttpClient httpClient
                                                                        = ((org.springframework.http.client.HttpComponentsClientHttpRequestFactory) api.getRest().getRequestFactory()).getHttpClient();
                                                                org.apache.http.client.methods.HttpPatch httpPatch
                                                                        = new org.apache.http.client.methods.HttpPatch(patchUrl);
                                                                httpPatch.setHeader("Authorization", "Bearer " + api.TokenSatuSehat());
                                                                httpPatch.setHeader("Content-Type", "application/json-patch+json");
                                                                httpPatch.setEntity(new org.apache.http.entity.StringEntity(patchPayload, "UTF-8"));
                                                                org.apache.http.HttpResponse httpResp = httpClient.execute(httpPatch);
                                                                int patchStatus = httpResp.getStatusLine().getStatusCode();
                                                                String patchRes = httpResp.getEntity() != null
                                                                        ? org.apache.http.util.EntityUtils.toString(httpResp.getEntity(), "UTF-8") : "";
                                                                System.out.println("Result PATCH JSON (" + patchStatus + ") : " + patchRes);

                                                                // POST EpisodeOfCare baru
                                                                String retryJson = buildJson.apply("", false);
                                                                System.out.println("URL : " + link + "/EpisodeOfCare");
                                                                System.out.println("Request JSON : " + retryJson);
                                                                requestEntity = new HttpEntity(retryJson, headers);
                                                                String retryRes = api.getRest()
                                                                        .exchange(link + "/EpisodeOfCare", HttpMethod.POST, requestEntity, String.class)
                                                                        .getBody();
                                                                System.out.println("Result JSON : " + retryRes);
                                                                idEpisode = mapper.readTree(retryRes).path("id").asText();
                                                            } catch (Exception closeEx) {
                                                                System.out.println("Info: Menggunakan EpisodeOfCare aktif yang sudah ada ("
                                                                        + existingId + ") : " + closeEx.getMessage());
                                                                idEpisode = existingId;
                                                            }
                                                            if (!idEpisode.equals("")) {
                                                                break;
                                                            }
                                                        }
                                                    }
                                                }
                                                // Fallback: ambil entry pertama
                                                if (idEpisode.equals("") && entries.size() > 0) {
                                                    idEpisode = entries.get(0).path("resource").path("id").asText();
                                                }
                                            }
                                        } catch (Exception searchEx) {
                                            System.out.println("Notifikasi Cek EpisodeOfCare : " + searchEx);
                                        }
                                    }
                                }
                            }

                            if (!idEpisode.equals("")) {
                                // Hubungkan Encounter dengan EpisodeOfCare di SatuSehat
                                if (idEncounter != null && !idEncounter.trim().isEmpty()) {
                                    try {
                                        HttpEntity getEntity = new HttpEntity(headers);
                                        String encBody = api.getRest()
                                                .exchange(link + "/Encounter/" + idEncounter.trim(),
                                                        HttpMethod.GET, getEntity, String.class)
                                                .getBody();
                                        JsonNode encNode = mapper.readTree(encBody);
                                        if (encNode != null && encNode.isObject()) {
                                            com.fasterxml.jackson.databind.node.ObjectNode objNode
                                                    = (com.fasterxml.jackson.databind.node.ObjectNode) encNode;
                                            com.fasterxml.jackson.databind.node.ArrayNode eocArr = mapper.createArrayNode();
                                            com.fasterxml.jackson.databind.node.ObjectNode refObj = mapper.createObjectNode();
                                            refObj.put("reference", "EpisodeOfCare/" + idEpisode.trim());
                                            eocArr.add(refObj);
                                            objNode.set("episodeOfCare", eocArr);
                                            String updatedEncJson = mapper.writeValueAsString(objNode);
                                            System.out.println("URL PUT Encounter : " + link + "/Encounter/" + idEncounter.trim());
                                            HttpEntity putEntity = new HttpEntity(updatedEncJson, headers);
                                            String putRes = api.getRest()
                                                    .exchange(link + "/Encounter/" + idEncounter.trim(),
                                                            HttpMethod.PUT, putEntity, String.class)
                                                    .getBody();
                                            System.out.println("Result PUT Encounter : " + putRes);
                                        }
                                    } catch (Exception linkEx) {
                                        System.out.println("Notifikasi Link Encounter ke EpisodeOfCare : " + linkEx);
                                    }
                                }

                                // Jika kunjungan sudah selesai (Stts = Sudah), PATCH ke finished
                                String sttsRawat = tbObat.getValueAt(i, 6).toString();
                                if ("Sudah".equalsIgnoreCase(sttsRawat) && !endPeriod.equals("")) {
                                    try {
                                        String patchUrl = link + "/EpisodeOfCare/" + idEpisode;
                                        String patchPayload = "[{\"op\":\"replace\",\"path\":\"/status\",\"value\":\"finished\"}"
                                                + ",{\"op\":\"add\",\"path\":\"/period/end\",\"value\":\"" + endPeriod + "\"}]";
                                        System.out.println("URL : " + patchUrl);
                                        System.out.println("Request PATCH JSON : " + patchPayload);
                                        org.apache.http.client.HttpClient httpClient
                                                = ((org.springframework.http.client.HttpComponentsClientHttpRequestFactory) api.getRest().getRequestFactory()).getHttpClient();
                                        org.apache.http.client.methods.HttpPatch httpPatch
                                                = new org.apache.http.client.methods.HttpPatch(patchUrl);
                                        httpPatch.setHeader("Authorization", "Bearer " + api.TokenSatuSehat());
                                        httpPatch.setHeader("Content-Type", "application/json-patch+json");
                                        httpPatch.setEntity(new org.apache.http.entity.StringEntity(patchPayload, "UTF-8"));
                                        org.apache.http.HttpResponse httpResp
                                                = ((org.springframework.http.client.HttpComponentsClientHttpRequestFactory) api.getRest().getRequestFactory()).getHttpClient().execute(httpPatch);
                                        int patchStatus = httpResp.getStatusLine().getStatusCode();
                                        String patchRes = httpResp.getEntity() != null
                                                ? org.apache.http.util.EntityUtils.toString(httpResp.getEntity(), "UTF-8") : "";
                                        System.out.println("Result PATCH JSON (" + patchStatus + ") : " + patchRes);
                                    } catch (Exception finEx) {
                                        System.out.println("Info Update Finished EpisodeOfCare : " + finEx.getMessage());
                                    }
                                }

                                boolean saved;
                                if (!currentTableEocId.equals("")) {
                                    saved = Sequel.mengedittf("satu_sehat_episode_of_care",
                                            "no_rawat=? and kd_penyakit=? and status=?", "id_episode_of_care=?", 4,
                                            new String[]{idEpisode, norawat, kdpenyakit, statuslanjut});
                                } else {
                                    saved = Sequel.menyimpantf2("satu_sehat_episode_of_care", "?,?,?,?",
                                            "EpisodeOfCare", 4,
                                            new String[]{norawat, kdpenyakit, statuslanjut, idEpisode});
                                }
                                if (saved) {
                                    final int rowIdx = i;
                                    final String finalIdEpisode = idEpisode;
                                    SwingUtilities.invokeLater(() -> {
                                        if (rowIdx < tbObat.getRowCount()) {
                                            tbObat.setValueAt(finalIdEpisode, rowIdx, 12);
                                            tbObat.setValueAt(false, rowIdx, 0);
                                        }
                                    });
                                }
                            }
                        } else {
                            System.out.println("Gagal mendapatkan ID Pasien: " + tbObat.getValueAt(i, 5).toString());
                        }
                    } catch (Exception e) {
                        System.out.println("Notifikasi : " + e);
                    } finally {
                        if (myObj != null) try {
                            myObj.close();
                        } catch (Exception e) {
                        }
                        response = null;
                        root = null;
                    }
                }
            }
            tampil();
        });
    }// GEN-LAST:event_BtnKirimActionPerformed GEN-LAST:event_BtnKirimActionPerformed

    private void ppPilihSemuaActionPerformed(java.awt.event.ActionEvent evt) {// GEN-FIRST:event_ppPilihSemuaActionPerformed
        for (i = 0; i < tbObat.getRowCount(); i++) {
            tbObat.setValueAt(true, i, 0);
        }
    }// GEN-LAST:event_ppPilihSemuaActionPerformed

        private void ppPilihBelumTerkirimActionPerformed(java.awt.event.ActionEvent evt) {
        for (i = 0; i < tbObat.getRowCount(); i++) {
            boolean belum = tbObat.getValueAt(i, 12) == null || tbObat.getValueAt(i, 12).toString().trim().isEmpty();
            tbObat.setValueAt(belum, i, 0);
        }
    }

    private void ppPilihSudahTerkirimActionPerformed(java.awt.event.ActionEvent evt) {
        for (i = 0; i < tbObat.getRowCount(); i++) {
            boolean sudah = tbObat.getValueAt(i, 12) != null && !tbObat.getValueAt(i, 12).toString().trim().isEmpty();
            tbObat.setValueAt(sudah, i, 0);
        }
    }

    private void ppBersihkanActionPerformed(java.awt.event.ActionEvent evt) {// GEN-FIRST:event_ppBersihkanActionPerformed
        for (i = 0; i < tbObat.getRowCount(); i++) {
            tbObat.setValueAt(false, i, 0);
        }
    }// GEN-LAST:event_ppBersihkanActionPerformed

    private void BtnAllActionPerformed(java.awt.event.ActionEvent evt) {// GEN-FIRST:event_BtnAllActionPerformed
        TCari.setText("");
        if (cmbStatus != null) { cmbStatus.setSelectedIndex(0); }
        runBackground(() -> tampil());
    }// GEN-LAST:event_BtnAllActionPerformed

    private void BtnAllKeyPressed(java.awt.event.KeyEvent evt) {// GEN-FIRST:event_BtnAllKeyPressed
        if (evt.getKeyCode() == KeyEvent.VK_SPACE) {
            TCari.setText("");
            runBackground(() -> tampil());
        } else {
            Valid.pindah(evt, BtnPrint, BtnKeluar);
        }
    }// GEN-LAST:event_BtnAllKeyPressed

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        java.awt.EventQueue.invokeLater(() -> {
            SatuSehatKirimEpisodeOfCare dialog = new SatuSehatKirimEpisodeOfCare(new javax.swing.JFrame(), true);
            dialog.addWindowListener(new java.awt.event.WindowAdapter() {
                @Override
                public void windowClosing(java.awt.event.WindowEvent e) {
                    System.exit(0);
                }
            });
            dialog.setVisible(true);
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private widget.Button BtnAll;
    private widget.Button BtnCari;
    private widget.Button BtnKeluar;
    private widget.Button BtnKirim;
    private widget.Button BtnPrint;
    private widget.Tanggal DTPCari1;
    private widget.Tanggal DTPCari2;
    private widget.Label LCount;
    private widget.editorpane LoadHTML;
    private widget.ScrollPane Scroll;
    private widget.TextBox TCari;
    private widget.InternalFrame internalFrame1;
    private widget.Label jLabel15;
    private widget.Label jLabel16;
    private widget.Label jLabel17;
    private widget.Label jLabel7;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JPopupMenu jPopupMenu1;
    private widget.panelisi panelGlass8;
    private widget.panelisi panelGlass9;
    private widget.Label jLabelStatus;
    private widget.ComboBox cmbStatus;
    private javax.swing.JMenuItem ppBersihkan;
    private javax.swing.JMenuItem ppPilihBelumTerkirim;
    private javax.swing.JMenuItem ppPilihSemua;
    private javax.swing.JMenuItem ppPilihSudahTerkirim;
    private widget.Table tbObat;
    // End of variables declaration//GEN-END:variables

    private void tampil() {
        final java.util.List<Object[]> rows = new java.util.ArrayList<>();
        try {
            // Baca semua keyword dari file .iyem untuk dijadikan filter SQL dinamis
            java.util.List<String> keywords = new java.util.ArrayList<>();
            FileReader myObj = null;
            try {
                myObj = new FileReader("./cache/episodeofcaresatusehat.iyem");
                JsonNode iyemRoot = mapper.readTree(myObj);
                JsonNode iyemList = iyemRoot.path("episode_of_care");
                if (iyemList.isArray()) {
                    for (JsonNode item : iyemList) {
                        String kw = item.path("keyword").asText();
                        if (!kw.isEmpty() && !keywords.contains(kw)) {
                            keywords.add(kw);
                        }
                    }
                }
            } catch (Exception e) {
                System.out.println("Notifikasi baca iyem : " + e);
            } finally {
                if (myObj != null) try {
                    myObj.close();
                } catch (Exception e) {
                }
            }

            // Bangun kondisi WHERE dari keyword: kd_penyakit like 'Z34%' or kd_penyakit like 'O00%' ...
            StringBuilder kwFilter = new StringBuilder();
            if (!keywords.isEmpty()) {
                kwFilter.append("(");
                for (int k = 0; k < keywords.size(); k++) {
                    if (k > 0) {
                        kwFilter.append(" or ");
                    }
                    kwFilter.append("diagnosa_pasien.kd_penyakit like '").append(keywords.get(k)).append("%'");
                }
                kwFilter.append(")");
            } else {
                kwFilter.append("1=1");
            }

            String cariFilter = TCari.getText().equals("") ? ""
                    : "and (reg_periksa.no_rawat like ? or reg_periksa.no_rkm_medis like ? or "
                    + "pasien.nm_pasien like ? or pasien.no_ktp like ? or diagnosa_pasien.kd_penyakit like ? or penyakit.nm_penyakit like ? or "
                    + "reg_periksa.stts like ? or reg_periksa.status_lanjut like ?) ";

            String queryRalan
                    = "select reg_periksa.tgl_registrasi, reg_periksa.jam_reg, reg_periksa.no_rawat, reg_periksa.no_rkm_medis, "
                    + "pasien.nm_pasien, pasien.no_ktp, reg_periksa.stts, reg_periksa.status_lanjut, "
                    + "concat(pemeriksaan_ralan.tgl_perawatan,'T',pemeriksaan_ralan.jam_rawat,'+07:00') as pulang, "
                    + "satu_sehat_encounter.id_encounter, "
                    + "diagnosa_pasien.kd_penyakit, penyakit.nm_penyakit, "
                    + "ifnull(satu_sehat_episode_of_care.id_episode_of_care,'') as id_episode_of_care "
                    + "from reg_periksa "
                    + "inner join pasien on reg_periksa.no_rkm_medis = pasien.no_rkm_medis "
                    + "inner join pemeriksaan_ralan on pemeriksaan_ralan.no_rawat = reg_periksa.no_rawat "
                    + "inner join satu_sehat_encounter on satu_sehat_encounter.no_rawat = reg_periksa.no_rawat "
                    + "inner join diagnosa_pasien on diagnosa_pasien.no_rawat = reg_periksa.no_rawat "
                    + "inner join penyakit on diagnosa_pasien.kd_penyakit = penyakit.kd_penyakit "
                    + "left join satu_sehat_episode_of_care "
                    + "    on satu_sehat_episode_of_care.no_rawat = diagnosa_pasien.no_rawat "
                    + "    and satu_sehat_episode_of_care.kd_penyakit = diagnosa_pasien.kd_penyakit "
                    + "    and satu_sehat_episode_of_care.status = diagnosa_pasien.status "
                    + "where pemeriksaan_ralan.tgl_perawatan between ? and ? "
                    + "and " + kwFilter + " "
                    + cariFilter
                    + "group by reg_periksa.no_rawat, diagnosa_pasien.kd_penyakit, diagnosa_pasien.status";

            String queryRanap
                    = "select reg_periksa.tgl_registrasi, reg_periksa.jam_reg, reg_periksa.no_rawat, reg_periksa.no_rkm_medis, "
                    + "pasien.nm_pasien, pasien.no_ktp, reg_periksa.stts, reg_periksa.status_lanjut, "
                    + "concat(kamar_inap.tgl_keluar,'T',kamar_inap.jam_keluar,'+07:00') as pulang, "
                    + "satu_sehat_encounter.id_encounter, "
                    + "diagnosa_pasien.kd_penyakit, penyakit.nm_penyakit, "
                    + "ifnull(satu_sehat_episode_of_care.id_episode_of_care,'') as id_episode_of_care "
                    + "from reg_periksa "
                    + "inner join pasien on reg_periksa.no_rkm_medis = pasien.no_rkm_medis "
                    + "inner join kamar_inap on kamar_inap.no_rawat = reg_periksa.no_rawat "
                    + "inner join satu_sehat_encounter on satu_sehat_encounter.no_rawat = reg_periksa.no_rawat "
                    + "inner join diagnosa_pasien on diagnosa_pasien.no_rawat = reg_periksa.no_rawat "
                    + "inner join penyakit on diagnosa_pasien.kd_penyakit = penyakit.kd_penyakit "
                    + "left join satu_sehat_episode_of_care "
                    + "    on satu_sehat_episode_of_care.no_rawat = diagnosa_pasien.no_rawat "
                    + "    and satu_sehat_episode_of_care.kd_penyakit = diagnosa_pasien.kd_penyakit "
                    + "    and satu_sehat_episode_of_care.status = diagnosa_pasien.status "
                    + "where kamar_inap.tgl_keluar between ? and ? "
                    + "and " + kwFilter + " "
                    + cariFilter
                    + "group by reg_periksa.no_rawat, diagnosa_pasien.kd_penyakit, diagnosa_pasien.status";

            // Jalankan query Ralan
            ps = koneksi.prepareStatement(queryRalan);
            try {
                ps.setString(1, Valid.SetTgl(DTPCari1.getSelectedItem() + ""));
                ps.setString(2, Valid.SetTgl(DTPCari2.getSelectedItem() + ""));
                if (!TCari.getText().equals("")) {
                    for (int p = 3; p <= 10; p++) {
                        ps.setString(p, "%" + TCari.getText() + "%");
                    }
                }
                rs = ps.executeQuery();
                while (rs.next()) {
                    rows.add(new Object[]{
                        false,
                        rs.getString("tgl_registrasi") + " " + rs.getString("jam_reg"),
                        rs.getString("no_rawat"), rs.getString("no_rkm_medis"),
                        rs.getString("nm_pasien"), rs.getString("no_ktp"),
                        rs.getString("stts"), rs.getString("status_lanjut"),
                        rs.getString("pulang"), rs.getString("id_encounter"),
                        rs.getString("kd_penyakit"), rs.getString("nm_penyakit"),
                        rs.getString("id_episode_of_care")
                    });
                }
            } catch (Exception e) {
                System.out.println("Notif Ralan : " + e);
            } finally {
                if (rs != null) {
                    rs.close();
                }
                if (ps != null) {
                    ps.close();
                }
            }

            // Jalankan query Ranap
            ps = koneksi.prepareStatement(queryRanap);
            try {
                ps.setString(1, Valid.SetTgl(DTPCari1.getSelectedItem() + ""));
                ps.setString(2, Valid.SetTgl(DTPCari2.getSelectedItem() + ""));
                if (!TCari.getText().equals("")) {
                    for (int p = 3; p <= 10; p++) {
                        ps.setString(p, "%" + TCari.getText() + "%");
                    }
                }
                rs = ps.executeQuery();
                while (rs.next()) {
                    rows.add(new Object[]{
                        false,
                        rs.getString("tgl_registrasi") + " " + rs.getString("jam_reg"),
                        rs.getString("no_rawat"), rs.getString("no_rkm_medis"),
                        rs.getString("nm_pasien"), rs.getString("no_ktp"),
                        rs.getString("stts"), rs.getString("status_lanjut"),
                        rs.getString("pulang"), rs.getString("id_encounter"),
                        rs.getString("kd_penyakit"), rs.getString("nm_penyakit"),
                        rs.getString("id_episode_of_care")
                    });
                }
            } catch (Exception e) {
                System.out.println("Notif Ranap : " + e);
            } finally {
                if (rs != null) {
                    rs.close();
                }
                if (ps != null) {
                    ps.close();
                }
            }

        } catch (Exception e) {
            System.out.println("Notifikasi : " + e);
        }

        Runnable updateTable = () -> {
            Valid.tabelKosong(tabMode);
            for (Object[] row : rows) {
                tabMode.addRow(row);
            }
            LCount.setText("" + tabMode.getRowCount());
        };
        if (SwingUtilities.isEventDispatchThread()) {
            updateTable.run();
        } else {
            SwingUtilities.invokeLater(updateTable);
        }
    }

    public void isCek() {
        BtnKirim.setEnabled(akses.getsatu_sehat_kirim_clinicalimpression());
        BtnPrint.setEnabled(akses.getsatu_sehat_kirim_clinicalimpression());
    }

    public JTable getTable() {
        return tbObat;
    }

    @Override
    public void dispose() {
        executor.shutdownNow();
        super.dispose();
    }

    private void runBackground(Runnable task) {
        if (ceksukses)
            return;
        if (executor.isShutdown() || executor.isTerminated())
            return;
        if (!isDisplayable())
            return;

        ceksukses = true;
        setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));

        try {
            executor.submit(() -> {
                try {
                    task.run();
                } finally {
                    ceksukses = false;
                    SwingUtilities.invokeLater(() -> {
                        if (isDisplayable()) {
                            setCursor(Cursor.getDefaultCursor());
                        }
                    });
                }
            });
        } catch (RejectedExecutionException ex) {
            ceksukses = false;
        }
    }

}
