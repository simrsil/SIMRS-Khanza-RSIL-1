package bridging;

import fungsi.WarnaTable;
import fungsi.akses;
import fungsi.batasInput;
import fungsi.koneksiDB;
import fungsi.sekuel;
import fungsi.validasi;
import java.awt.BorderLayout;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.event.KeyEvent;
import java.awt.event.WindowEvent;
import java.awt.event.WindowListener;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.RejectedExecutionException;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.SwingUtilities;
import javax.swing.event.DocumentEvent;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableColumn;
import simrskhanza.DlgCariDiet;

public final class SatuSehatMapingDiet extends javax.swing.JDialog {
    private final DefaultTableModel tabMode;
    private sekuel Sequel = new sekuel();
    private validasi Valid = new validasi();
    private Connection koneksi = koneksiDB.condb();
    private PreparedStatement ps;
    private ResultSet rs;
    private int i = 0;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private volatile boolean ceksukses = false;

    public SatuSehatMapingDiet(java.awt.Frame parent, boolean modal) {
        super(parent, modal);
        initComponents();

        this.setLocation(8, 1);
        setSize(885, 674);

        tabMode = new DefaultTableModel(null, new Object[]{
            "Kode Diet", "Nama Diet RS", "Arti / Penjelasan Diet",
            "Oral Diet Code", "Oral Diet System", "Oral Diet Display",
            "Exclude Code", "Exclude System", "Exclude Display",
            "Nutrient Code", "Nutrient Display", "Nutrient Amount", "Nutrient Unit"
        }) {
            @Override
            public boolean isCellEditable(int rowIndex, int colIndex) {
                return false;
            }
        };
        tbJnsPerawatan.setModel(tabMode);
        tbJnsPerawatan.setPreferredScrollableViewportSize(new Dimension(500, 500));
        tbJnsPerawatan.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);

        int[] widths = {70, 150, 230, 110, 150, 200, 90, 150, 130, 95, 130, 95, 80};
        for (i = 0; i < widths.length; i++) {
            TableColumn column = tbJnsPerawatan.getColumnModel().getColumn(i);
            column.setPreferredWidth(widths[i]);
        }
        tbJnsPerawatan.setDefaultRenderer(Object.class, new WarnaTable());

        KodeDiet.setDocument(new batasInput((byte) 10).getKata(KodeDiet));
        ArtiDiet.setDocument(new batasInput((int) 200).getKata(ArtiDiet));
        DietCode.setDocument(new batasInput((byte) 50).getKata(DietCode));
        DietSystem.setDocument(new batasInput((byte) 100).getKata(DietSystem));
        DietDisplay.setDocument(new batasInput((int) 150).getKata(DietDisplay));
        ExcludeCode.setDocument(new batasInput((byte) 50).getKata(ExcludeCode));
        ExcludeSystem.setDocument(new batasInput((byte) 100).getKata(ExcludeSystem));
        ExcludeDisplay.setDocument(new batasInput((int) 150).getKata(ExcludeDisplay));
        NutrientCode.setDocument(new batasInput((byte) 50).getKata(NutrientCode));
        NutrientDisplay.setDocument(new batasInput((int) 150).getKata(NutrientDisplay));
        NutrientAmount.setDocument(new batasInput((byte) 20).getKata(NutrientAmount));
        NutrientUnit.setDocument(new batasInput((byte) 20).getKata(NutrientUnit));
        TCari.setDocument(new batasInput((byte) 100).getKata(TCari));

        SatuSehatKirimNutritionOrder.pastikanTabelMappingDietStatic(koneksi);
        ChkInput.setSelected(true);
        isForm();
    }

    private void initComponents() {
        internalFrame1 = new widget.InternalFrame();
        Scroll = new widget.ScrollPane();
        tbJnsPerawatan = new widget.Table();
        jPanel3 = new JPanel();
        panelGlass8 = new widget.panelisi();
        BtnSimpan = new widget.Button();
        BtnBatal = new widget.Button();
        BtnHapus = new widget.Button();
        BtnEdit = new widget.Button();
        BtnAutoMap = new widget.Button();
        BtnAll = new widget.Button();
        BtnKeluar = new widget.Button();
        panelGlass9 = new widget.panelisi();
        jLabel6 = new widget.Label();
        TCari = new widget.TextBox();
        BtnCari = new widget.Button();
        jLabel7 = new widget.Label();
        LCount = new widget.Label();
        PanelInput = new JPanel();
        ChkInput = new widget.CekBox();
        FormInput = new widget.PanelBiasa();

        jLabel4 = new widget.Label();
        KodeDiet = new widget.TextBox();
        NamaDiet = new widget.TextBox();
        btnDiet = new widget.Button();
        jLabelArti = new widget.Label();
        ArtiDiet = new widget.TextBox();

        jLabelTemplateDiet = new widget.Label();
        CmbTemplateDiet = new widget.ComboBox();
        jLabelDietCode = new widget.Label();
        DietCode = new widget.TextBox();
        jLabelDietSystem = new widget.Label();
        DietSystem = new widget.TextBox();
        jLabelDietDisplay = new widget.Label();
        DietDisplay = new widget.TextBox();

        jLabelTemplateExclude = new widget.Label();
        CmbTemplateExclude = new widget.ComboBox();
        jLabelExcludeCode = new widget.Label();
        ExcludeCode = new widget.TextBox();
        jLabelExcludeSystem = new widget.Label();
        ExcludeSystem = new widget.TextBox();
        jLabelExcludeDisplay = new widget.Label();
        ExcludeDisplay = new widget.TextBox();

        jLabelNutrientCode = new widget.Label();
        NutrientCode = new widget.TextBox();
        jLabelNutrientDisplay = new widget.Label();
        NutrientDisplay = new widget.TextBox();
        jLabelNutrientAmount = new widget.Label();
        NutrientAmount = new widget.TextBox();
        jLabelNutrientUnit = new widget.Label();
        NutrientUnit = new widget.TextBox();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setUndecorated(true);
        setResizable(false);
        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowOpened(java.awt.event.WindowEvent evt) {
                formWindowOpened(evt);
            }
        });

        internalFrame1.setBorder(javax.swing.BorderFactory.createTitledBorder(
            javax.swing.BorderFactory.createLineBorder(new java.awt.Color(240, 245, 235)),
            "::[ Data Mapping Diet & Exclude Food Modifier Satu Sehat (NutritionOrder) ]::",
            javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION,
            javax.swing.border.TitledBorder.DEFAULT_POSITION,
            new java.awt.Font("Tahoma", 0, 11),
            new java.awt.Color(50, 50, 50)
        ));
        internalFrame1.setName("internalFrame1");
        internalFrame1.setLayout(new BorderLayout(1, 1));

        Scroll.setName("Scroll");
        Scroll.setOpaque(true);

        tbJnsPerawatan.setToolTipText("Silahkan klik untuk memilih data yang mau diedit ataupun dihapus");
        tbJnsPerawatan.setName("tbJnsPerawatan");
        tbJnsPerawatan.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tbJnsPerawatanMouseClicked(evt);
            }
        });
        tbJnsPerawatan.addKeyListener(new java.awt.event.KeyAdapter() {
            @Override
            public void keyReleased(java.awt.event.KeyEvent evt) {
                tbJnsPerawatanKeyReleased(evt);
            }
        });
        Scroll.setViewportView(tbJnsPerawatan);
        internalFrame1.add(Scroll, BorderLayout.CENTER);

        jPanel3.setName("jPanel3");
        jPanel3.setOpaque(false);
        jPanel3.setPreferredSize(new Dimension(44, 100));
        jPanel3.setLayout(new BorderLayout(1, 1));

        panelGlass8.setName("panelGlass8");
        panelGlass8.setPreferredSize(new Dimension(44, 44));
        panelGlass8.setLayout(new FlowLayout(FlowLayout.LEFT, 5, 9));

        BtnSimpan.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/save-16x16.png")));
        BtnSimpan.setMnemonic('S');
        BtnSimpan.setText("Simpan");
        BtnSimpan.setToolTipText("Alt+S");
        BtnSimpan.setName("BtnSimpan");
        BtnSimpan.setPreferredSize(new Dimension(100, 30));
        BtnSimpan.addActionListener(evt -> BtnSimpanActionPerformed(evt));
        panelGlass8.add(BtnSimpan);

        BtnBatal.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/Cancel-2-16x16.png")));
        BtnBatal.setMnemonic('B');
        BtnBatal.setText("Baru");
        BtnBatal.setToolTipText("Alt+B");
        BtnBatal.setName("BtnBatal");
        BtnBatal.setPreferredSize(new Dimension(100, 30));
        BtnBatal.addActionListener(evt -> BtnBatalActionPerformed(evt));
        panelGlass8.add(BtnBatal);

        BtnHapus.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/stop_f2.png")));
        BtnHapus.setMnemonic('H');
        BtnHapus.setText("Hapus");
        BtnHapus.setToolTipText("Alt+H");
        BtnHapus.setName("BtnHapus");
        BtnHapus.setPreferredSize(new Dimension(100, 30));
        BtnHapus.addActionListener(evt -> BtnHapusActionPerformed(evt));
        panelGlass8.add(BtnHapus);

        BtnEdit.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/inventaris.png")));
        BtnEdit.setMnemonic('G');
        BtnEdit.setText("Ganti");
        BtnEdit.setToolTipText("Alt+G");
        BtnEdit.setName("BtnEdit");
        BtnEdit.setPreferredSize(new Dimension(100, 30));
        BtnEdit.addActionListener(evt -> BtnEditActionPerformed(evt));
        panelGlass8.add(BtnEdit);

        BtnAutoMap.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/refresh.png")));
        BtnAutoMap.setMnemonic('A');
        BtnAutoMap.setText("Auto-Map Semua Diet");
        BtnAutoMap.setToolTipText("Mapping otomatis seluruh master diet RS ke SNOMED Satu Sehat");
        BtnAutoMap.setName("BtnAutoMap");
        BtnAutoMap.setPreferredSize(new Dimension(175, 30));
        BtnAutoMap.addActionListener(evt -> BtnAutoMapActionPerformed(evt));
        panelGlass8.add(BtnAutoMap);

        BtnAll.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/Search-16x16.png")));
        BtnAll.setMnemonic('M');
        BtnAll.setText("Semua");
        BtnAll.setToolTipText("Alt+M");
        BtnAll.setName("BtnAll");
        BtnAll.setPreferredSize(new Dimension(100, 30));
        BtnAll.addActionListener(evt -> BtnAllActionPerformed(evt));
        panelGlass8.add(BtnAll);

        BtnKeluar.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/exit.png")));
        BtnKeluar.setMnemonic('K');
        BtnKeluar.setText("Keluar");
        BtnKeluar.setToolTipText("Alt+K");
        BtnKeluar.setName("BtnKeluar");
        BtnKeluar.setPreferredSize(new Dimension(100, 30));
        BtnKeluar.addActionListener(evt -> BtnKeluarActionPerformed(evt));
        panelGlass8.add(BtnKeluar);

        jPanel3.add(panelGlass8, BorderLayout.CENTER);

        panelGlass9.setName("panelGlass9");
        panelGlass9.setPreferredSize(new Dimension(44, 44));
        panelGlass9.setLayout(new FlowLayout(FlowLayout.LEFT, 5, 9));

        jLabel6.setText("Key Word :");
        jLabel6.setName("jLabel6");
        jLabel6.setPreferredSize(new Dimension(70, 23));
        panelGlass9.add(jLabel6);

        TCari.setName("TCari");
        TCari.setPreferredSize(new Dimension(450, 23));
        TCari.addKeyListener(new java.awt.event.KeyAdapter() {
            @Override
            public void keyPressed(java.awt.event.KeyEvent evt) {
                if (evt.getKeyCode() == KeyEvent.VK_ENTER) {
                    BtnCariActionPerformed(null);
                }
            }
        });
        panelGlass9.add(TCari);

        BtnCari.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/accept.png")));
        BtnCari.setMnemonic('2');
        BtnCari.setName("BtnCari");
        BtnCari.setPreferredSize(new Dimension(28, 23));
        BtnCari.addActionListener(evt -> BtnCariActionPerformed(evt));
        panelGlass9.add(BtnCari);

        jLabel7.setText("Record :");
        jLabel7.setName("jLabel7");
        jLabel7.setPreferredSize(new Dimension(75, 23));
        panelGlass9.add(jLabel7);

        LCount.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        LCount.setText("0");
        LCount.setName("LCount");
        LCount.setPreferredSize(new Dimension(80, 23));
        panelGlass9.add(LCount);

        jPanel3.add(panelGlass9, BorderLayout.PAGE_START);
        internalFrame1.add(jPanel3, BorderLayout.PAGE_END);

        PanelInput.setName("PanelInput");
        PanelInput.setOpaque(false);
        PanelInput.setPreferredSize(new Dimension(660, 225));
        PanelInput.setLayout(new BorderLayout(1, 1));

        ChkInput.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/143.png")));
        ChkInput.setMnemonic('I');
        ChkInput.setText(".: Input Data Mapping Diet & Exclude Food Modifier Satu Sehat");
        ChkInput.setBorderPainted(true);
        ChkInput.setBorderPaintedFlat(true);
        ChkInput.setFocusable(false);
        ChkInput.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        ChkInput.setHorizontalTextPosition(javax.swing.SwingConstants.RIGHT);
        ChkInput.setName("ChkInput");
        ChkInput.setPreferredSize(new Dimension(192, 20));
        ChkInput.setRolloverIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/143.png")));
        ChkInput.setRolloverSelectedIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/145.png")));
        ChkInput.setSelectedIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/145.png")));
        ChkInput.addActionListener(evt -> isForm());
        PanelInput.add(ChkInput, BorderLayout.PAGE_END);

        FormInput.setName("FormInput");
        FormInput.setPreferredSize(new Dimension(100, 200));
        FormInput.setLayout(null);

        // Baris 1: Diet RS & Arti Diet
        jLabel4.setText("Diet RS :");
        FormInput.add(jLabel4);
        jLabel4.setBounds(0, 10, 95, 23);

        KodeDiet.setEditable(false);
        FormInput.add(KodeDiet);
        KodeDiet.setBounds(99, 10, 70, 23);

        NamaDiet.setEditable(false);
        FormInput.add(NamaDiet);
        NamaDiet.setBounds(172, 10, 210, 23);

        btnDiet.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/190.png")));
        btnDiet.setToolTipText("Pilih Diet RS (Otomatis mengisi SNOMED & Exclude Food Modifier)");
        btnDiet.addActionListener(evt -> btnDietActionPerformed(evt));
        FormInput.add(btnDiet);
        btnDiet.setBounds(385, 10, 28, 23);

        jLabelArti.setText("Arti Singkatan :");
        FormInput.add(jLabelArti);
        jLabelArti.setBounds(420, 10, 90, 23);

        FormInput.add(ArtiDiet);
        ArtiDiet.setBounds(514, 10, 340, 23);

        // Baris 2: Template Oral Diet Type
        jLabelTemplateDiet.setText("Pilih Cepat Diet :");
        FormInput.add(jLabelTemplateDiet);
        jLabelTemplateDiet.setBounds(0, 40, 95, 23);

        CmbTemplateDiet.setModel(new javax.swing.DefaultComboBoxModel(new String[]{
            "- Pilih Cepat Jenis Oral Diet (SNOMED-CT) -",
            "436641000124102 | High protein, high calorie diet (TKTP / TETP)",
            "160670007 | Diabetic diet (Diet DM / Diabetes Melitus)",
            "386619000 | Low sodium diet (Diet Rendah Garam / RG / Jantung)",
            "160674003 | Low protein diet (Diet Rendah Protein / Ginjal / Rendah Purin)",
            "160671006 | Low fat diet (Diet Rendah Lemak / Hati / Kolesterol)",
            "160677005 | Low residue diet (Diet Rendah Serat / Lambung)",
            "160676001 | High fiber diet (Diet Tinggi Serat)",
            "226211001 | Pureed diet (Bubur Halus / Bubur Saring / Makanan Saring)",
            "226210000 | Liquidized diet (Makanan Cair / Sonde / Enteral)",
            "435801000124108 | Texture modified diet (Bubur / Makanan Lunak / Biasa)",
            "182923009 | Nil by mouth (Puasa / NPO)"
        }));
        CmbTemplateDiet.addActionListener(evt -> {
            int idx = CmbTemplateDiet.getSelectedIndex();
            if (idx > 0) {
                String item = CmbTemplateDiet.getSelectedItem().toString();
                String[] parts = item.split("\\s*\\|\\s*");
                if (parts.length >= 2) {
                    DietCode.setText(parts[0].trim());
                    DietSystem.setText("http://snomed.info/sct");
                    String disp = parts[1].replaceAll("\\s*\\(.*\\)$", "").trim();
                    DietDisplay.setText(disp);
                }
            }
        });
        FormInput.add(CmbTemplateDiet);
        CmbTemplateDiet.setBounds(99, 40, 420, 23);

        // Baris 3: Oral Diet Code, System, Display
        jLabelDietCode.setText("Oral Diet Code :");
        FormInput.add(jLabelDietCode);
        jLabelDietCode.setBounds(0, 70, 95, 23);

        FormInput.add(DietCode);
        DietCode.setBounds(99, 70, 130, 23);

        jLabelDietSystem.setText("Diet System :");
        FormInput.add(jLabelDietSystem);
        jLabelDietSystem.setBounds(235, 70, 80, 23);

        DietSystem.setText("http://snomed.info/sct");
        FormInput.add(DietSystem);
        DietSystem.setBounds(319, 70, 175, 23);

        jLabelDietDisplay.setText("Diet Display :");
        FormInput.add(jLabelDietDisplay);
        jLabelDietDisplay.setBounds(500, 70, 80, 23);

        FormInput.add(DietDisplay);
        DietDisplay.setBounds(584, 70, 270, 23);

        // Baris 4: Template Exclude Food Modifier (Sesuai Gambar 2 API Satu Sehat)
        jLabelTemplateExclude.setText("Pilih Exclude :");
        FormInput.add(jLabelTemplateExclude);
        jLabelTemplateExclude.setBounds(0, 100, 95, 23);

        CmbTemplateExclude.setModel(new javax.swing.DefaultComboBoxModel(new String[]{
            "67324005 | Rice (Nasi / Beras - Standar Contoh API Satu Sehat)",
            "387390002 | Sodium chloride (Garam / Natrium)",
            "74801000 | Sugar (Gula)",
            "256674009 | Fat (Lemak)",
            "88878007 | Protein (Protein)",
            "226760005 | Dairy foods (Susu & Olahan Susu)",
            "44027008 | Seafood (Makanan Laut)",
            "102263004 | Eggs (Telur)",
            "227493005 | Cashew Nut (Kacang)"
        }));
        CmbTemplateExclude.addActionListener(evt -> {
            String item = CmbTemplateExclude.getSelectedItem().toString();
            String[] parts = item.split("\\s*\\|\\s*");
            if (parts.length >= 2) {
                ExcludeCode.setText(parts[0].trim());
                ExcludeSystem.setText("http://snomed.info/sct");
                String disp = parts[1].replaceAll("\\s*\\(.*\\)$", "").trim();
                ExcludeDisplay.setText(disp);
            }
        });
        FormInput.add(CmbTemplateExclude);
        CmbTemplateExclude.setBounds(99, 100, 420, 23);

        // Baris 5: Exclude Food Modifier Code, System, Display
        jLabelExcludeCode.setText("Exclude Code :");
        FormInput.add(jLabelExcludeCode);
        jLabelExcludeCode.setBounds(0, 130, 95, 23);

        ExcludeCode.setText("67324005");
        FormInput.add(ExcludeCode);
        ExcludeCode.setBounds(99, 130, 130, 23);

        jLabelExcludeSystem.setText("Exclude Sys :");
        FormInput.add(jLabelExcludeSystem);
        jLabelExcludeSystem.setBounds(235, 130, 80, 23);

        ExcludeSystem.setText("http://snomed.info/sct");
        FormInput.add(ExcludeSystem);
        ExcludeSystem.setBounds(319, 130, 175, 23);

        jLabelExcludeDisplay.setText("Exclude Disp :");
        FormInput.add(jLabelExcludeDisplay);
        jLabelExcludeDisplay.setBounds(500, 130, 80, 23);

        ExcludeDisplay.setText("Rice");
        FormInput.add(ExcludeDisplay);
        ExcludeDisplay.setBounds(584, 130, 270, 23);

        // Baris 6: Nutrient Modifier
        jLabelNutrientCode.setText("Nutrient Code :");
        FormInput.add(jLabelNutrientCode);
        jLabelNutrientCode.setBounds(0, 160, 95, 23);

        FormInput.add(NutrientCode);
        NutrientCode.setBounds(99, 160, 130, 23);

        jLabelNutrientDisplay.setText("Nutrient Disp :");
        FormInput.add(jLabelNutrientDisplay);
        jLabelNutrientDisplay.setBounds(235, 160, 80, 23);

        FormInput.add(NutrientDisplay);
        NutrientDisplay.setBounds(319, 160, 175, 23);

        jLabelNutrientAmount.setText("Amount :");
        FormInput.add(jLabelNutrientAmount);
        jLabelNutrientAmount.setBounds(500, 160, 80, 23);

        FormInput.add(NutrientAmount);
        NutrientAmount.setBounds(584, 160, 90, 23);

        jLabelNutrientUnit.setText("Unit :");
        FormInput.add(jLabelNutrientUnit);
        jLabelNutrientUnit.setBounds(680, 160, 50, 23);

        NutrientUnit.setText("g");
        FormInput.add(NutrientUnit);
        NutrientUnit.setBounds(734, 160, 120, 23);

        PanelInput.add(FormInput, BorderLayout.CENTER);
        internalFrame1.add(PanelInput, BorderLayout.PAGE_START);

        getContentPane().add(internalFrame1, BorderLayout.CENTER);
        pack();
    }

    private void btnDietActionPerformed(java.awt.event.ActionEvent evt) {
        akses.setform("SatuSehatMapingDiet");
        DlgCariDiet diet = new DlgCariDiet(null, false);
        diet.addWindowListener(new WindowListener() {
            @Override
            public void windowOpened(WindowEvent e) {}
            @Override
            public void windowClosing(WindowEvent e) {}
            @Override
            public void windowClosed(WindowEvent e) {
                if (diet.getTable().getSelectedRow() != -1) {
                    String kd = diet.getTable().getValueAt(diet.getTable().getSelectedRow(), 0).toString();
                    String nm = diet.getTable().getValueAt(diet.getTable().getSelectedRow(), 1).toString();
                    KodeDiet.setText(kd);
                    NamaDiet.setText(nm);
                    isiOtomatisDariNamaDiet(nm);
                }
            }
            @Override
            public void windowIconified(WindowEvent e) {}
            @Override
            public void windowDeiconified(WindowEvent e) {}
            @Override
            public void windowActivated(WindowEvent e) {}
            @Override
            public void windowDeactivated(WindowEvent e) {}
        });
        diet.isCek();
        diet.emptTeks();
        diet.setSize(internalFrame1.getWidth() - 20, internalFrame1.getHeight() - 20);
        diet.setLocationRelativeTo(internalFrame1);
        diet.setVisible(true);
    }

    private void isiOtomatisDariNamaDiet(String nm) {
        String[] parsed = SatuSehatKirimNutritionOrder.uraikanDietOtomatis(nm);
        DietCode.setText(parsed[0]);
        DietSystem.setText("http://snomed.info/sct");
        DietDisplay.setText(parsed[1]);
        ArtiDiet.setText(parsed[3]);
        ExcludeCode.setText(parsed.length > 4 ? parsed[4] : "67324005");
        ExcludeSystem.setText("http://snomed.info/sct");
        ExcludeDisplay.setText(parsed.length > 5 ? parsed[5] : "Rice");
        NutrientCode.setText(parsed.length > 6 ? parsed[6] : "2331003");
        NutrientDisplay.setText(parsed.length > 7 ? parsed[7] : "Carbohydrate");
        NutrientAmount.setText(parsed.length > 8 ? parsed[8] : "75");
        NutrientUnit.setText(parsed.length > 9 ? parsed[9] : "g");
    }

    private void BtnSimpanActionPerformed(java.awt.event.ActionEvent evt) {
        if (KodeDiet.getText().trim().isEmpty()) {
            Valid.textKosong(KodeDiet, "Diet RS");
        } else if (DietCode.getText().trim().isEmpty()) {
            Valid.textKosong(DietCode, "Oral Diet Code");
        } else if (ExcludeCode.getText().trim().isEmpty()) {
            Valid.textKosong(ExcludeCode, "Exclude Food Code");
        } else {
            simpanAtauUpdateMapping();
            tampil();
            emptTeks();
        }
    }

    private void simpanAtauUpdateMapping() {
        try {
            PreparedStatement psUpsert = koneksi.prepareStatement(
                "INSERT INTO satu_sehat_mapping_diet (" +
                "kd_diet, nama_diet_lengkap, kode_snomed, system_snomed, display_snomed, " +
                "exclude_code, exclude_system, exclude_display, " +
                "nutrient_code, nutrient_display, nutrient_amount, nutrient_unit" +
                ") VALUES (?,?,?,?,?,?,?,?,?,?,?,?) " +
                "ON DUPLICATE KEY UPDATE " +
                "nama_diet_lengkap=VALUES(nama_diet_lengkap), " +
                "kode_snomed=VALUES(kode_snomed), " +
                "system_snomed=VALUES(system_snomed), " +
                "display_snomed=VALUES(display_snomed), " +
                "exclude_code=VALUES(exclude_code), " +
                "exclude_system=VALUES(exclude_system), " +
                "exclude_display=VALUES(exclude_display), " +
                "nutrient_code=VALUES(nutrient_code), " +
                "nutrient_display=VALUES(nutrient_display), " +
                "nutrient_amount=VALUES(nutrient_amount), " +
                "nutrient_unit=VALUES(nutrient_unit)"
            );
            try {
                psUpsert.setString(1, KodeDiet.getText().trim());
                psUpsert.setString(2, ArtiDiet.getText().trim().isEmpty() ? NamaDiet.getText().trim() : ArtiDiet.getText().trim());
                psUpsert.setString(3, DietCode.getText().trim());
                psUpsert.setString(4, DietSystem.getText().trim().isEmpty() ? "http://snomed.info/sct" : DietSystem.getText().trim());
                psUpsert.setString(5, DietDisplay.getText().trim());
                psUpsert.setString(6, ExcludeCode.getText().trim().isEmpty() ? "67324005" : ExcludeCode.getText().trim());
                psUpsert.setString(7, ExcludeSystem.getText().trim().isEmpty() ? "http://snomed.info/sct" : ExcludeSystem.getText().trim());
                psUpsert.setString(8, ExcludeDisplay.getText().trim().isEmpty() ? "Rice" : ExcludeDisplay.getText().trim());
                psUpsert.setString(9, NutrientCode.getText().trim());
                psUpsert.setString(10, NutrientDisplay.getText().trim());
                psUpsert.setString(11, NutrientAmount.getText().trim());
                psUpsert.setString(12, NutrientUnit.getText().trim().isEmpty() ? "g" : NutrientUnit.getText().trim());
                psUpsert.executeUpdate();
            } finally {
                psUpsert.close();
            }
        } catch (Exception e) {
            System.out.println("Notif Simpan Mapping Diet : " + e);
        }
    }

    private void BtnBatalActionPerformed(java.awt.event.ActionEvent evt) {
        ChkInput.setSelected(true);
        isForm();
        emptTeks();
    }

    private void BtnHapusActionPerformed(java.awt.event.ActionEvent evt) {
        if (Valid.hapusTabletf(tabMode, KodeDiet, "satu_sehat_mapping_diet", "kd_diet") == true) {
            tampil();
            emptTeks();
        }
    }

    private void BtnEditActionPerformed(java.awt.event.ActionEvent evt) {
        BtnSimpanActionPerformed(evt);
    }

    private void BtnAutoMapActionPerformed(java.awt.event.ActionEvent evt) {
        this.setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
        SatuSehatKirimNutritionOrder.sinkronMappingDietOtomatis(koneksi);
        tampil();
        this.setCursor(Cursor.getDefaultCursor());
        JOptionPane.showMessageDialog(null, "Seluruh master diet RS berhasil di-mapping otomatis ke standar SNOMED-CT & Exclude Food Modifier Satu Sehat!");
    }

    private void BtnAllActionPerformed(java.awt.event.ActionEvent evt) {
        TCari.setText("");
        tampil();
    }

    private void BtnKeluarActionPerformed(java.awt.event.ActionEvent evt) {
        dispose();
    }

    private void BtnCariActionPerformed(java.awt.event.ActionEvent evt) {
        tampil();
    }

    private void tbJnsPerawatanMouseClicked(java.awt.event.MouseEvent evt) {
        if (tabMode.getRowCount() != 0) {
            try {
                getData();
            } catch (java.lang.NullPointerException e) {
            }
        }
    }

    private void tbJnsPerawatanKeyReleased(java.awt.event.KeyEvent evt) {
        if (tabMode.getRowCount() != 0) {
            if ((evt.getKeyCode() == KeyEvent.VK_ENTER) || (evt.getKeyCode() == KeyEvent.VK_UP) || (evt.getKeyCode() == KeyEvent.VK_DOWN)) {
                try {
                    getData();
                } catch (java.lang.NullPointerException e) {
                }
            }
        }
    }

    private void formWindowOpened(java.awt.event.WindowEvent evt) {
        SatuSehatKirimNutritionOrder.sinkronMappingDietOtomatis(koneksi);
        tampil();
        if (koneksiDB.CARICEPAT().equals("aktif")) {
            TCari.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
                @Override
                public void insertUpdate(DocumentEvent e) {
                    if (TCari.getText().length() > 2) {
                        tampil();
                    }
                }
                @Override
                public void removeUpdate(DocumentEvent e) {
                    if (TCari.getText().length() > 2) {
                        tampil();
                    }
                }
                @Override
                public void changedUpdate(DocumentEvent e) {
                    if (TCari.getText().length() > 2) {
                        tampil();
                    }
                }
            });
        }
    }

    public void tampil() {
        Valid.tabelKosong(tabMode);
        try {
            String cari = TCari.getText().trim();
            ps = koneksi.prepareStatement(
                "SELECT satu_sehat_mapping_diet.kd_diet, diet.nama_diet, " +
                "ifnull(satu_sehat_mapping_diet.nama_diet_lengkap,'') as nama_diet_lengkap, " +
                "ifnull(satu_sehat_mapping_diet.kode_snomed,'') as kode_snomed, " +
                "ifnull(satu_sehat_mapping_diet.system_snomed,'http://snomed.info/sct') as system_snomed, " +
                "ifnull(satu_sehat_mapping_diet.display_snomed,'') as display_snomed, " +
                "ifnull(satu_sehat_mapping_diet.exclude_code,'67324005') as exclude_code, " +
                "ifnull(satu_sehat_mapping_diet.exclude_system,'http://snomed.info/sct') as exclude_system, " +
                "ifnull(satu_sehat_mapping_diet.exclude_display,'Rice') as exclude_display, " +
                "ifnull(satu_sehat_mapping_diet.nutrient_code,'') as nutrient_code, " +
                "ifnull(satu_sehat_mapping_diet.nutrient_display,'') as nutrient_display, " +
                "ifnull(satu_sehat_mapping_diet.nutrient_amount,'') as nutrient_amount, " +
                "ifnull(satu_sehat_mapping_diet.nutrient_unit,'g') as nutrient_unit " +
                "FROM satu_sehat_mapping_diet INNER JOIN diet ON satu_sehat_mapping_diet.kd_diet = diet.kd_diet " +
                (cari.isEmpty() ? "" : "WHERE satu_sehat_mapping_diet.kd_diet LIKE ? OR diet.nama_diet LIKE ? OR " +
                "satu_sehat_mapping_diet.nama_diet_lengkap LIKE ? OR satu_sehat_mapping_diet.kode_snomed LIKE ? OR " +
                "satu_sehat_mapping_diet.display_snomed LIKE ? OR satu_sehat_mapping_diet.exclude_display LIKE ? ") +
                "ORDER BY satu_sehat_mapping_diet.kd_diet"
            );
            try {
                if (!cari.isEmpty()) {
                    ps.setString(1, "%" + cari + "%");
                    ps.setString(2, "%" + cari + "%");
                    ps.setString(3, "%" + cari + "%");
                    ps.setString(4, "%" + cari + "%");
                    ps.setString(5, "%" + cari + "%");
                    ps.setString(6, "%" + cari + "%");
                }
                rs = ps.executeQuery();
                while (rs.next()) {
                    tabMode.addRow(new Object[]{
                        rs.getString("kd_diet"),
                        rs.getString("nama_diet"),
                        rs.getString("nama_diet_lengkap"),
                        rs.getString("kode_snomed"),
                        rs.getString("system_snomed"),
                        rs.getString("display_snomed"),
                        rs.getString("exclude_code"),
                        rs.getString("exclude_system"),
                        rs.getString("exclude_display"),
                        rs.getString("nutrient_code"),
                        rs.getString("nutrient_display"),
                        rs.getString("nutrient_amount"),
                        rs.getString("nutrient_unit")
                    });
                }
            } finally {
                if (rs != null) rs.close();
                if (ps != null) ps.close();
            }
        } catch (Exception e) {
            System.out.println("Notifikasi Tampil Mapping Diet : " + e);
        }
        LCount.setText("" + tabMode.getRowCount());
    }

    public void emptTeks() {
        KodeDiet.setText("");
        NamaDiet.setText("");
        ArtiDiet.setText("");
        DietCode.setText("");
        DietSystem.setText("http://snomed.info/sct");
        DietDisplay.setText("");
        ExcludeCode.setText("67324005");
        ExcludeSystem.setText("http://snomed.info/sct");
        ExcludeDisplay.setText("Rice");
        NutrientCode.setText("");
        NutrientDisplay.setText("");
        NutrientAmount.setText("");
        NutrientUnit.setText("g");
        CmbTemplateDiet.setSelectedIndex(0);
        CmbTemplateExclude.setSelectedIndex(0);
        btnDiet.requestFocus();
    }

    private void getData() {
        int row = tbJnsPerawatan.getSelectedRow();
        if (row != -1) {
            KodeDiet.setText(tbJnsPerawatan.getValueAt(row, 0).toString());
            NamaDiet.setText(tbJnsPerawatan.getValueAt(row, 1).toString());
            ArtiDiet.setText(tbJnsPerawatan.getValueAt(row, 2).toString());
            DietCode.setText(tbJnsPerawatan.getValueAt(row, 3).toString());
            DietSystem.setText(tbJnsPerawatan.getValueAt(row, 4).toString());
            DietDisplay.setText(tbJnsPerawatan.getValueAt(row, 5).toString());
            ExcludeCode.setText(tbJnsPerawatan.getValueAt(row, 6).toString());
            ExcludeSystem.setText(tbJnsPerawatan.getValueAt(row, 7).toString());
            ExcludeDisplay.setText(tbJnsPerawatan.getValueAt(row, 8).toString());
            NutrientCode.setText(tbJnsPerawatan.getValueAt(row, 9).toString());
            NutrientDisplay.setText(tbJnsPerawatan.getValueAt(row, 10).toString());
            NutrientAmount.setText(tbJnsPerawatan.getValueAt(row, 11).toString());
            NutrientUnit.setText(tbJnsPerawatan.getValueAt(row, 12).toString());
        }
    }

    private void isForm() {
        if (ChkInput.isSelected() == true) {
            ChkInput.setVisible(false);
            PanelInput.setPreferredSize(new Dimension(internalFrame1.getWidth(), 225));
            FormInput.setVisible(true);
            ChkInput.setVisible(true);
        } else if (ChkInput.isSelected() == false) {
            ChkInput.setVisible(false);
            PanelInput.setPreferredSize(new Dimension(internalFrame1.getWidth(), 20));
            FormInput.setVisible(false);
            ChkInput.setVisible(true);
        }
    }

    public void isCek() {
        BtnSimpan.setEnabled(akses.getsatu_sehat_kirim_diet());
        BtnHapus.setEnabled(akses.getsatu_sehat_kirim_diet());
        BtnEdit.setEnabled(akses.getsatu_sehat_kirim_diet());
        BtnAutoMap.setEnabled(akses.getsatu_sehat_kirim_diet());
    }

    public JTable getTable() {
        return tbJnsPerawatan;
    }

    private widget.TextBox ArtiDiet;
    private widget.Button BtnAll;
    private widget.Button BtnAutoMap;
    private widget.Button BtnBatal;
    private widget.Button BtnCari;
    private widget.Button BtnEdit;
    private widget.Button BtnHapus;
    private widget.Button BtnKeluar;
    private widget.Button BtnSimpan;
    private widget.CekBox ChkInput;
    private widget.ComboBox CmbTemplateDiet;
    private widget.ComboBox CmbTemplateExclude;
    private widget.TextBox DietCode;
    private widget.TextBox DietDisplay;
    private widget.TextBox DietSystem;
    private widget.TextBox ExcludeCode;
    private widget.TextBox ExcludeDisplay;
    private widget.TextBox ExcludeSystem;
    private widget.PanelBiasa FormInput;
    private widget.TextBox KodeDiet;
    private widget.Label LCount;
    private widget.TextBox NamaDiet;
    private widget.TextBox NutrientAmount;
    private widget.TextBox NutrientCode;
    private widget.TextBox NutrientDisplay;
    private widget.TextBox NutrientUnit;
    private JPanel PanelInput;
    private widget.ScrollPane Scroll;
    private widget.TextBox TCari;
    private widget.Button btnDiet;
    private widget.InternalFrame internalFrame1;
    private widget.Label jLabel4;
    private widget.Label jLabel6;
    private widget.Label jLabel7;
    private widget.Label jLabelArti;
    private widget.Label jLabelDietCode;
    private widget.Label jLabelDietDisplay;
    private widget.Label jLabelDietSystem;
    private widget.Label jLabelExcludeCode;
    private widget.Label jLabelExcludeDisplay;
    private widget.Label jLabelExcludeSystem;
    private widget.Label jLabelNutrientAmount;
    private widget.Label jLabelNutrientCode;
    private widget.Label jLabelNutrientDisplay;
    private widget.Label jLabelNutrientUnit;
    private widget.Label jLabelTemplateDiet;
    private widget.Label jLabelTemplateExclude;
    private JPanel jPanel3;
    private widget.panelisi panelGlass8;
    private widget.panelisi panelGlass9;
    private widget.Table tbJnsPerawatan;
}
