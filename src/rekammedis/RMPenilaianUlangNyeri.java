/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */


package rekammedis;

import fungsi.WarnaTable;
import fungsi.batasInput;
import fungsi.koneksiDB;
import fungsi.sekuel;
import fungsi.validasi;
import fungsi.akses;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.RejectedExecutionException;
import javax.swing.JOptionPane;
import javax.swing.JTable;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import javax.swing.WindowConstants;
import javax.swing.event.DocumentEvent;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableColumn;
import kepegawaian.DlgCariPetugas;


/**
 *
 * @author perpustakaan
 */
public final class RMPenilaianUlangNyeri extends javax.swing.JDialog {
    private final DefaultTableModel tabMode;
    private Connection koneksi=koneksiDB.condb();
    private sekuel Sequel=new sekuel();
    private validasi Valid=new validasi();
    private PreparedStatement ps;
    private ResultSet rs;
    private int i=0;    
    private DlgCariPetugas petugas;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private volatile boolean ceksukses = false;
    /** Creates new form DlgRujuk
     * @param parent
     * @param modal */
    public RMPenilaianUlangNyeri(java.awt.Frame parent, boolean modal) {
        super(parent, modal);
        initComponents();
        this.setLocation(8,1);
        setSize(628,674);

        tabMode=new DefaultTableModel(null,new Object[]{
            "No.Rawat","No.R.M.","Nama Pasien","Tgl.Lahir","JK","Tanggal","Tingkat Nyeri","Provokes","Ket. Provokes","Kualitas",
            "Ket. Kualitas","Lokasi","Menyebar","Skala Nyeri","Durasi","Nyeri Hilang","Ket. Hilang Nyeri","Skala NIPS 1","Nilai NIPS 1",
            "Skala NIPS 2","Nilai NIPS 2","Skala NIPS 3","Nilai NIPS 3","Skala NIPS 4","Nilai NIPS 4","Skala NIPS 5","Nilai Nips 5","Total Nilai NIPS",
            "Keterangan NIPS","Skala FLACC 1","Nilai FLACC 1","Skala FLACC 2","Nilai FLACC 2","Skala FLACC 3","Nilai FLACC 3","Skala FLACC 4","Nilai FLACC 4",
            "Skala FLACC 5","Nilai FLACC 5","Total Nilai FLACC","Keterangan FLACC","Kritria CPOT 1","Nilai CPOT 1","Kritria CPOT 2","Nilai CPOT 2","Kritria CPOT 3","Nilai CPOT 3",
            "Kritria CPOT 4","Nilai CPOT 4","Kritria CPOT 5","Nilai CPOT 5","Kritria CPOT 6","Nilai CPOT 6","Kritria CPOT 7","Nilai CPOT 7","Kritria CPOT 8","Nilai CPOT 8",
            "Kritria CPOT 9","Nilai CPOT 9","Total CPOT","Keterangan CPOT","NIP","Petugas"
        }){
              @Override public boolean isCellEditable(int rowIndex, int colIndex){return false;}
        };
        tbObat.setModel(tabMode);

        //tbObat.setDefaultRenderer(Object.class, new WarnaTable(panelJudul.getBackground(),tbObat.getBackground()));
        tbObat.setPreferredScrollableViewportSize(new Dimension(500,500));
        tbObat.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);

        for (i = 0; i < 63; i++) {
            TableColumn column = tbObat.getColumnModel().getColumn(i);
            if(i==0){
                column.setPreferredWidth(105);
            }else if(i==1){
                column.setPreferredWidth(65);
            }else if(i==2){
                column.setPreferredWidth(160);
            }else if(i==3){
                column.setPreferredWidth(65);
            }else if(i==4){
                column.setPreferredWidth(25);
            }else if(i==5){
                column.setPreferredWidth(115);
            }else if(i==6){
                column.setPreferredWidth(81);
            }else if(i==7){
                column.setPreferredWidth(82);
            }else if(i==8){
                column.setPreferredWidth(120);
            }else if(i==9){
                column.setPreferredWidth(87);
            }else if(i==10){
                column.setPreferredWidth(120);
            }else if(i==11){
                column.setPreferredWidth(120);
            }else if(i==12){
                column.setPreferredWidth(57);
            }else if(i==13){
                column.setPreferredWidth(61);
            }else if(i==14){
                column.setPreferredWidth(60);
            }else if(i==15){
                column.setPreferredWidth(85);
            }else if(i==16){
                column.setPreferredWidth(120);
            }else if(i==17){
                column.setPreferredWidth(90);
            }else if(i==18){
                column.setPreferredWidth(150);
            }else if(i==19){
                column.setPreferredWidth(120);
            }else if(i==20){
                column.setPreferredWidth(120);
            }else if(i==21){
                column.setPreferredWidth(57);
            }else if(i==22){
                column.setPreferredWidth(61);
            }else if(i==23){
                column.setPreferredWidth(60);
            }else if(i==25){
                column.setPreferredWidth(85);
            }else if(i==26){
                column.setPreferredWidth(120);
            }else if(i==27){
                column.setPreferredWidth(90);
            }else if(i==28){
                column.setPreferredWidth(150);
            }else if(i==29){
                column.setPreferredWidth(120);
            }else if(i==30){
                column.setPreferredWidth(120);
            }else if(i==31){
                column.setPreferredWidth(57);
            }else if(i==32){
                column.setPreferredWidth(61);
            }else if(i==34){
                column.setPreferredWidth(60);
            }else if(i==35){
                column.setPreferredWidth(85);
            }else if(i==36){
                column.setPreferredWidth(120);
            }else if(i==37){
                column.setPreferredWidth(90);
            }else if(i==38){
                column.setPreferredWidth(150);
            }else if(i==39){
                column.setPreferredWidth(120);
            }else if(i==40){
                column.setPreferredWidth(120);
            }else if(i==41){
                column.setPreferredWidth(57);
            }else if(i==42){
                column.setPreferredWidth(61);
            }else if(i==43){
                column.setPreferredWidth(61);
            }else if(i==44){
                column.setPreferredWidth(60);
            }else if(i==45){
                column.setPreferredWidth(85);
            }else if(i==46){
                column.setPreferredWidth(120);
            }else if(i==47){
                column.setPreferredWidth(90);
            }else if(i==48){
                column.setPreferredWidth(150);
            }else if(i==49){
                column.setPreferredWidth(120);
            }else if(i==50){
                column.setPreferredWidth(120);
            }else if(i==51){
                column.setPreferredWidth(57);
            }else if(i==52){
                column.setPreferredWidth(61);
            }else if(i==53){
                column.setPreferredWidth(61);
            }else if(i==54){
                column.setPreferredWidth(60);
            }else if(i==55){
                column.setPreferredWidth(85);
            }else if(i==56){
                column.setPreferredWidth(120);
            }else if(i==57){
                column.setPreferredWidth(90);
            }else if(i==58){
                column.setPreferredWidth(150);
            }else if(i==59){
                column.setPreferredWidth(120);
            }else if(i==60){
                column.setPreferredWidth(120);
            }else if(i==61){
                column.setPreferredWidth(57);
            }else if(i==62){
                column.setPreferredWidth(61);
            }
        }
        tbObat.setDefaultRenderer(Object.class, new WarnaTable());

        TNoRw.setDocument(new batasInput((byte)17).getKata(TNoRw));
        KdPetugas.setDocument(new batasInput((byte)20).getKata(KdPetugas));
        TCari.setDocument(new batasInput((int)100).getKata(TCari));
        KetProvokes.setDocument(new batasInput((int)40).getKata(KetProvokes));
        KetQuality.setDocument(new batasInput((int)50).getKata(KetQuality));
        Lokasi.setDocument(new batasInput((int)50).getKata(Lokasi));
        Durasi.setDocument(new batasInput((int)25).getKata(Durasi));
        KetNyeri.setDocument(new batasInput((int)40).getKata(KetNyeri));
        
        ChkInput.setSelected(false);
        isForm();
        jam();
    }


    /** This method is called from within the constructor to
     * initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is
     * always regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPopupMenu1 = new javax.swing.JPopupMenu();
        MnPenilaianUlangNyeri = new javax.swing.JMenuItem();
        MnNyeriBayi = new javax.swing.JMenuItem();
        MnNyeriAnak = new javax.swing.JMenuItem();
        MnNyeriPasienTidakSadar = new javax.swing.JMenuItem();
        JK = new widget.TextBox();
        internalFrame1 = new widget.InternalFrame();
        Scroll = new widget.ScrollPane();
        tbObat = new widget.Table();
        jPanel3 = new javax.swing.JPanel();
        panelGlass8 = new widget.panelisi();
        BtnSimpan = new widget.Button();
        BtnBatal = new widget.Button();
        BtnHapus = new widget.Button();
        BtnEdit = new widget.Button();
        BtnPrint = new widget.Button();
        jLabel7 = new widget.Label();
        LCount = new widget.Label();
        BtnKeluar = new widget.Button();
        panelGlass9 = new widget.panelisi();
        jLabel19 = new widget.Label();
        DTPCari1 = new widget.Tanggal();
        jLabel21 = new widget.Label();
        DTPCari2 = new widget.Tanggal();
        jLabel6 = new widget.Label();
        TCari = new widget.TextBox();
        BtnCari = new widget.Button();
        BtnAll = new widget.Button();
        PanelInput = new javax.swing.JPanel();
        ChkInput = new widget.CekBox();
        scrollInput = new widget.ScrollPane();
        FormInput = new widget.PanelBiasa();
        jLabel4 = new widget.Label();
        TNoRw = new widget.TextBox();
        TPasien = new widget.TextBox();
        Tanggal = new widget.Tanggal();
        TNoRM = new widget.TextBox();
        jLabel16 = new widget.Label();
        Jam = new widget.ComboBox();
        Menit = new widget.ComboBox();
        Detik = new widget.ComboBox();
        ChkKejadian = new widget.CekBox();
        jLabel18 = new widget.Label();
        KdPetugas = new widget.TextBox();
        NmPetugas = new widget.TextBox();
        BtnPetugas = new widget.Button();
        jLabel8 = new widget.Label();
        TglLahir = new widget.TextBox();
        jSeparator2 = new javax.swing.JSeparator();
        PanelWall = new usu.widget.glass.PanelGlass();
        jSeparator9 = new javax.swing.JSeparator();
        Nyeri = new widget.ComboBox();
        jLabel80 = new widget.Label();
        Provokes = new widget.ComboBox();
        KetProvokes = new widget.TextBox();
        jLabel81 = new widget.Label();
        Quality = new widget.ComboBox();
        KetQuality = new widget.TextBox();
        jLabel82 = new widget.Label();
        jLabel83 = new widget.Label();
        Lokasi = new widget.TextBox();
        jLabel67 = new widget.Label();
        Menyebar = new widget.ComboBox();
        jLabel88 = new widget.Label();
        jLabel85 = new widget.Label();
        SkalaNyeri = new widget.ComboBox();
        jLabel87 = new widget.Label();
        Durasi = new widget.TextBox();
        jLabel84 = new widget.Label();
        jLabel89 = new widget.Label();
        NyeriHilang = new widget.ComboBox();
        KetNyeri = new widget.TextBox();
        jLabel86 = new widget.Label();
        jLabel90 = new widget.Label();
        jLabel271 = new widget.Label();
        jLabel251 = new widget.Label();
        SkalaNIPS1 = new widget.ComboBox();
        NilaiNIPS1 = new widget.TextBox();
        NilaiNIPS2 = new widget.TextBox();
        SkalaNIPS2 = new widget.ComboBox();
        jLabel252 = new widget.Label();
        NilaiNIPS3 = new widget.TextBox();
        SkalaNIPS3 = new widget.ComboBox();
        jLabel253 = new widget.Label();
        NilaiNIPS4 = new widget.TextBox();
        SkalaNIPS4 = new widget.ComboBox();
        jLabel254 = new widget.Label();
        NilaiNIPS5 = new widget.TextBox();
        SkalaNIPS5 = new widget.ComboBox();
        jLabel255 = new widget.Label();
        jLabel258 = new widget.Label();
        TotalNIPS = new widget.TextBox();
        KeteranganPenilaianNyeri = new widget.TextBox();
        TingkatResiko2 = new widget.Label();
        jLabel269 = new widget.Label();
        jLabel272 = new widget.Label();
        jLabel256 = new widget.Label();
        SkalaFLACC1 = new widget.ComboBox();
        NilaiFLACC1 = new widget.TextBox();
        NilaiFLACC2 = new widget.TextBox();
        SkalaFLACC2 = new widget.ComboBox();
        jLabel257 = new widget.Label();
        NilaiFLACC3 = new widget.TextBox();
        SkalaFLACC3 = new widget.ComboBox();
        jLabel259 = new widget.Label();
        NilaiFLACC4 = new widget.TextBox();
        SkalaFLACC4 = new widget.ComboBox();
        jLabel260 = new widget.Label();
        NilaiFLACC5 = new widget.TextBox();
        SkalaFLACC5 = new widget.ComboBox();
        jLabel261 = new widget.Label();
        jLabel262 = new widget.Label();
        TotalFLACC = new widget.TextBox();
        KeteranganFLACC = new widget.TextBox();
        TingkatResiko3 = new widget.Label();
        jLabel270 = new widget.Label();
        jLabel274 = new widget.Label();
        jLabel273 = new widget.Label();
        jLabel263 = new widget.Label();
        CPOT1 = new widget.ComboBox();
        NilaiCPOT1 = new widget.TextBox();
        NilaiCPOT2 = new widget.TextBox();
        CPOT2 = new widget.ComboBox();
        jLabel264 = new widget.Label();
        NilaiCPOT3 = new widget.TextBox();
        CPOT3 = new widget.ComboBox();
        jLabel265 = new widget.Label();
        NilaiCPOT4 = new widget.TextBox();
        CPOT4 = new widget.ComboBox();
        jLabel266 = new widget.Label();
        NilaiCPOT5 = new widget.TextBox();
        CPOT5 = new widget.ComboBox();
        jLabel267 = new widget.Label();
        jLabel268 = new widget.Label();
        TotalCPOT = new widget.TextBox();
        KeteranganCPOT = new widget.TextBox();
        TingkatResiko4 = new widget.Label();
        jLabel275 = new widget.Label();
        jLabel276 = new widget.Label();
        CPOT7 = new widget.ComboBox();
        NilaiCPOT7 = new widget.TextBox();
        jLabel277 = new widget.Label();
        CPOT6 = new widget.ComboBox();
        NilaiCPOT6 = new widget.TextBox();
        jLabel278 = new widget.Label();
        CPOT9 = new widget.ComboBox();
        NilaiCPOT9 = new widget.TextBox();
        jLabel279 = new widget.Label();
        CPOT8 = new widget.ComboBox();
        NilaiCPOT8 = new widget.TextBox();

        jPopupMenu1.setName("jPopupMenu1"); // NOI18N

        MnPenilaianUlangNyeri.setBackground(new java.awt.Color(255, 255, 254));
        MnPenilaianUlangNyeri.setFont(new java.awt.Font("Tahoma", 0, 11)); // NOI18N
        MnPenilaianUlangNyeri.setForeground(new java.awt.Color(50, 50, 50));
        MnPenilaianUlangNyeri.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/category.png"))); // NOI18N
        MnPenilaianUlangNyeri.setText("Formulir Pengkajian Ulang Nyeri");
        MnPenilaianUlangNyeri.setName("MnPenilaianUlangNyeri"); // NOI18N
        MnPenilaianUlangNyeri.setPreferredSize(new java.awt.Dimension(230, 26));
        MnPenilaianUlangNyeri.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                MnPenilaianUlangNyeriActionPerformed(evt);
            }
        });
        jPopupMenu1.add(MnPenilaianUlangNyeri);

        MnNyeriBayi.setBackground(new java.awt.Color(255, 255, 254));
        MnNyeriBayi.setFont(new java.awt.Font("Tahoma", 0, 11)); // NOI18N
        MnNyeriBayi.setForeground(new java.awt.Color(50, 50, 50));
        MnNyeriBayi.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/category.png"))); // NOI18N
        MnNyeriBayi.setText("Formulir Pengkajian Ulang Nyeri Bayi");
        MnNyeriBayi.setName("MnNyeriBayi"); // NOI18N
        MnNyeriBayi.setPreferredSize(new java.awt.Dimension(230, 26));
        MnNyeriBayi.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                MnNyeriBayiActionPerformed(evt);
            }
        });
        jPopupMenu1.add(MnNyeriBayi);

        MnNyeriAnak.setBackground(new java.awt.Color(255, 255, 254));
        MnNyeriAnak.setFont(new java.awt.Font("Tahoma", 0, 11)); // NOI18N
        MnNyeriAnak.setForeground(new java.awt.Color(50, 50, 50));
        MnNyeriAnak.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/category.png"))); // NOI18N
        MnNyeriAnak.setText("Formulir Pengkajian Ulang Nyeri Anak");
        MnNyeriAnak.setName("MnNyeriAnak"); // NOI18N
        MnNyeriAnak.setPreferredSize(new java.awt.Dimension(230, 26));
        MnNyeriAnak.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                MnNyeriAnakActionPerformed(evt);
            }
        });
        jPopupMenu1.add(MnNyeriAnak);

        MnNyeriPasienTidakSadar.setBackground(new java.awt.Color(255, 255, 254));
        MnNyeriPasienTidakSadar.setFont(new java.awt.Font("Tahoma", 0, 11)); // NOI18N
        MnNyeriPasienTidakSadar.setForeground(new java.awt.Color(50, 50, 50));
        MnNyeriPasienTidakSadar.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/category.png"))); // NOI18N
        MnNyeriPasienTidakSadar.setText("Formulir Pengkajian Nyeri Pasien Tidak Sadar");
        MnNyeriPasienTidakSadar.setName("MnNyeriPasienTidakSadar"); // NOI18N
        MnNyeriPasienTidakSadar.setPreferredSize(new java.awt.Dimension(230, 26));
        MnNyeriPasienTidakSadar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                MnNyeriPasienTidakSadarActionPerformed(evt);
            }
        });
        jPopupMenu1.add(MnNyeriPasienTidakSadar);

        JK.setHighlighter(null);
        JK.setName("JK"); // NOI18N

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setUndecorated(true);
        setResizable(false);
        addWindowListener(new java.awt.event.WindowAdapter() {
            public void windowOpened(java.awt.event.WindowEvent evt) {
                formWindowOpened(evt);
            }
        });

        internalFrame1.setBorder(javax.swing.BorderFactory.createTitledBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(240, 245, 235)), "::[ Pengkajian Ulang Nyeri ]::", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("Tahoma", 0, 11), new java.awt.Color(50, 50, 50))); // NOI18N
        internalFrame1.setFont(new java.awt.Font("Tahoma", 2, 12)); // NOI18N
        internalFrame1.setName("internalFrame1"); // NOI18N
        internalFrame1.setLayout(new java.awt.BorderLayout(1, 1));

        Scroll.setName("Scroll"); // NOI18N
        Scroll.setOpaque(true);
        Scroll.setPreferredSize(new java.awt.Dimension(452, 200));

        tbObat.setToolTipText("Silahkan klik untuk memilih data yang mau diedit ataupun dihapus");
        tbObat.setComponentPopupMenu(jPopupMenu1);
        tbObat.setName("tbObat"); // NOI18N
        tbObat.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tbObatMouseClicked(evt);
            }
        });
        tbObat.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                tbObatKeyPressed(evt);
            }
        });
        Scroll.setViewportView(tbObat);

        internalFrame1.add(Scroll, java.awt.BorderLayout.CENTER);

        jPanel3.setName("jPanel3"); // NOI18N
        jPanel3.setOpaque(false);
        jPanel3.setPreferredSize(new java.awt.Dimension(44, 100));
        jPanel3.setLayout(new java.awt.BorderLayout(1, 1));

        panelGlass8.setName("panelGlass8"); // NOI18N
        panelGlass8.setPreferredSize(new java.awt.Dimension(44, 44));
        panelGlass8.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 5, 9));

        BtnSimpan.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/save-16x16.png"))); // NOI18N
        BtnSimpan.setMnemonic('S');
        BtnSimpan.setText("Simpan");
        BtnSimpan.setToolTipText("Alt+S");
        BtnSimpan.setName("BtnSimpan"); // NOI18N
        BtnSimpan.setPreferredSize(new java.awt.Dimension(100, 30));
        BtnSimpan.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                BtnSimpanActionPerformed(evt);
            }
        });
        BtnSimpan.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                BtnSimpanKeyPressed(evt);
            }
        });
        panelGlass8.add(BtnSimpan);

        BtnBatal.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/Cancel-2-16x16.png"))); // NOI18N
        BtnBatal.setMnemonic('B');
        BtnBatal.setText("Baru");
        BtnBatal.setToolTipText("Alt+B");
        BtnBatal.setName("BtnBatal"); // NOI18N
        BtnBatal.setPreferredSize(new java.awt.Dimension(100, 30));
        BtnBatal.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                BtnBatalActionPerformed(evt);
            }
        });
        BtnBatal.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                BtnBatalKeyPressed(evt);
            }
        });
        panelGlass8.add(BtnBatal);

        BtnHapus.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/stop_f2.png"))); // NOI18N
        BtnHapus.setMnemonic('H');
        BtnHapus.setText("Hapus");
        BtnHapus.setToolTipText("Alt+H");
        BtnHapus.setName("BtnHapus"); // NOI18N
        BtnHapus.setPreferredSize(new java.awt.Dimension(100, 30));
        BtnHapus.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                BtnHapusActionPerformed(evt);
            }
        });
        BtnHapus.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                BtnHapusKeyPressed(evt);
            }
        });
        panelGlass8.add(BtnHapus);

        BtnEdit.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/inventaris.png"))); // NOI18N
        BtnEdit.setMnemonic('G');
        BtnEdit.setText("Ganti");
        BtnEdit.setToolTipText("Alt+G");
        BtnEdit.setName("BtnEdit"); // NOI18N
        BtnEdit.setPreferredSize(new java.awt.Dimension(100, 30));
        BtnEdit.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                BtnEditActionPerformed(evt);
            }
        });
        BtnEdit.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                BtnEditKeyPressed(evt);
            }
        });
        panelGlass8.add(BtnEdit);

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
        BtnPrint.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                BtnPrintKeyPressed(evt);
            }
        });
        panelGlass8.add(BtnPrint);

        jLabel7.setText("Record :");
        jLabel7.setName("jLabel7"); // NOI18N
        jLabel7.setPreferredSize(new java.awt.Dimension(100, 23));
        panelGlass8.add(jLabel7);

        LCount.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        LCount.setText("0");
        LCount.setName("LCount"); // NOI18N
        LCount.setPreferredSize(new java.awt.Dimension(85, 23));
        panelGlass8.add(LCount);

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

        jLabel19.setText("Tanggal :");
        jLabel19.setName("jLabel19"); // NOI18N
        jLabel19.setPreferredSize(new java.awt.Dimension(60, 23));
        panelGlass9.add(jLabel19);

        DTPCari1.setForeground(new java.awt.Color(50, 70, 50));
        DTPCari1.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "10-08-2026" }));
        DTPCari1.setDisplayFormat("dd-MM-yyyy");
        DTPCari1.setName("DTPCari1"); // NOI18N
        DTPCari1.setOpaque(false);
        DTPCari1.setPreferredSize(new java.awt.Dimension(95, 23));
        panelGlass9.add(DTPCari1);

        jLabel21.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel21.setText("s.d.");
        jLabel21.setName("jLabel21"); // NOI18N
        jLabel21.setPreferredSize(new java.awt.Dimension(23, 23));
        panelGlass9.add(jLabel21);

        DTPCari2.setForeground(new java.awt.Color(50, 70, 50));
        DTPCari2.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "10-08-2026" }));
        DTPCari2.setDisplayFormat("dd-MM-yyyy");
        DTPCari2.setName("DTPCari2"); // NOI18N
        DTPCari2.setOpaque(false);
        DTPCari2.setPreferredSize(new java.awt.Dimension(95, 23));
        panelGlass9.add(DTPCari2);

        jLabel6.setText("Key Word :");
        jLabel6.setName("jLabel6"); // NOI18N
        jLabel6.setPreferredSize(new java.awt.Dimension(95, 23));
        panelGlass9.add(jLabel6);

        TCari.setName("TCari"); // NOI18N
        TCari.setPreferredSize(new java.awt.Dimension(350, 23));
        TCari.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                TCariKeyPressed(evt);
            }
        });
        panelGlass9.add(TCari);

        BtnCari.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/accept.png"))); // NOI18N
        BtnCari.setMnemonic('3');
        BtnCari.setToolTipText("Alt+3");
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

        BtnAll.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/Search-16x16.png"))); // NOI18N
        BtnAll.setMnemonic('M');
        BtnAll.setToolTipText("Alt+M");
        BtnAll.setName("BtnAll"); // NOI18N
        BtnAll.setPreferredSize(new java.awt.Dimension(28, 23));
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
        panelGlass9.add(BtnAll);

        jPanel3.add(panelGlass9, java.awt.BorderLayout.PAGE_START);

        internalFrame1.add(jPanel3, java.awt.BorderLayout.PAGE_END);

        PanelInput.setName("PanelInput"); // NOI18N
        PanelInput.setOpaque(false);
        PanelInput.setPreferredSize(new java.awt.Dimension(192, 276));
        PanelInput.setLayout(new java.awt.BorderLayout(1, 1));

        ChkInput.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/143.png"))); // NOI18N
        ChkInput.setMnemonic('I');
        ChkInput.setText(".: Input Data");
        ChkInput.setToolTipText("Alt+I");
        ChkInput.setBorderPainted(true);
        ChkInput.setBorderPaintedFlat(true);
        ChkInput.setFocusable(false);
        ChkInput.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        ChkInput.setHorizontalTextPosition(javax.swing.SwingConstants.RIGHT);
        ChkInput.setName("ChkInput"); // NOI18N
        ChkInput.setPreferredSize(new java.awt.Dimension(192, 20));
        ChkInput.setRolloverIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/143.png"))); // NOI18N
        ChkInput.setRolloverSelectedIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/145.png"))); // NOI18N
        ChkInput.setSelectedIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/145.png"))); // NOI18N
        ChkInput.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                ChkInputActionPerformed(evt);
            }
        });
        PanelInput.add(ChkInput, java.awt.BorderLayout.PAGE_END);

        scrollInput.setName("scrollInput"); // NOI18N
        scrollInput.setPreferredSize(new java.awt.Dimension(102, 557));

        FormInput.setBackground(new java.awt.Color(250, 255, 245));
        FormInput.setBorder(null);
        FormInput.setName("FormInput"); // NOI18N
        FormInput.setPreferredSize(new java.awt.Dimension(130, 1047));
        FormInput.setLayout(null);

        jLabel4.setText("No.Rawat :");
        jLabel4.setName("jLabel4"); // NOI18N
        FormInput.add(jLabel4);
        jLabel4.setBounds(0, 10, 80, 23);

        TNoRw.setHighlighter(null);
        TNoRw.setName("TNoRw"); // NOI18N
        TNoRw.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                TNoRwKeyPressed(evt);
            }
        });
        FormInput.add(TNoRw);
        TNoRw.setBounds(84, 10, 136, 23);

        TPasien.setEditable(false);
        TPasien.setHighlighter(null);
        TPasien.setName("TPasien"); // NOI18N
        TPasien.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                TPasienKeyPressed(evt);
            }
        });
        FormInput.add(TPasien);
        TPasien.setBounds(336, 10, 310, 23);

        Tanggal.setForeground(new java.awt.Color(50, 70, 50));
        Tanggal.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "10-08-2026" }));
        Tanggal.setDisplayFormat("dd-MM-yyyy");
        Tanggal.setName("Tanggal"); // NOI18N
        Tanggal.setOpaque(false);
        Tanggal.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                TanggalKeyPressed(evt);
            }
        });
        FormInput.add(Tanggal);
        Tanggal.setBounds(84, 40, 90, 23);

        TNoRM.setEditable(false);
        TNoRM.setHighlighter(null);
        TNoRM.setName("TNoRM"); // NOI18N
        TNoRM.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                TNoRMKeyPressed(evt);
            }
        });
        FormInput.add(TNoRM);
        TNoRM.setBounds(220, 10, 112, 23);

        jLabel16.setText("Tanggal :");
        jLabel16.setName("jLabel16"); // NOI18N
        jLabel16.setVerifyInputWhenFocusTarget(false);
        FormInput.add(jLabel16);
        jLabel16.setBounds(0, 40, 80, 23);

        Jam.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "00", "01", "02", "03", "04", "05", "06", "07", "08", "09", "10", "11", "12", "13", "14", "15", "16", "17", "18", "19", "20", "21", "22", "23" }));
        Jam.setName("Jam"); // NOI18N
        Jam.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                JamKeyPressed(evt);
            }
        });
        FormInput.add(Jam);
        Jam.setBounds(178, 40, 62, 23);

        Menit.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "00", "01", "02", "03", "04", "05", "06", "07", "08", "09", "10", "11", "12", "13", "14", "15", "16", "17", "18", "19", "20", "21", "22", "23", "24", "25", "26", "27", "28", "29", "30", "31", "32", "33", "34", "35", "36", "37", "38", "39", "40", "41", "42", "43", "44", "45", "46", "47", "48", "49", "50", "51", "52", "53", "54", "55", "56", "57", "58", "59" }));
        Menit.setName("Menit"); // NOI18N
        Menit.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                MenitKeyPressed(evt);
            }
        });
        FormInput.add(Menit);
        Menit.setBounds(243, 40, 62, 23);

        Detik.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "00", "01", "02", "03", "04", "05", "06", "07", "08", "09", "10", "11", "12", "13", "14", "15", "16", "17", "18", "19", "20", "21", "22", "23", "24", "25", "26", "27", "28", "29", "30", "31", "32", "33", "34", "35", "36", "37", "38", "39", "40", "41", "42", "43", "44", "45", "46", "47", "48", "49", "50", "51", "52", "53", "54", "55", "56", "57", "58", "59" }));
        Detik.setName("Detik"); // NOI18N
        Detik.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                DetikKeyPressed(evt);
            }
        });
        FormInput.add(Detik);
        Detik.setBounds(308, 40, 62, 23);

        ChkKejadian.setBorder(null);
        ChkKejadian.setSelected(true);
        ChkKejadian.setFont(new java.awt.Font("Tahoma", 1, 11)); // NOI18N
        ChkKejadian.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        ChkKejadian.setHorizontalTextPosition(javax.swing.SwingConstants.CENTER);
        ChkKejadian.setName("ChkKejadian"); // NOI18N
        FormInput.add(ChkKejadian);
        ChkKejadian.setBounds(373, 40, 23, 23);

        jLabel18.setText("Petugas :");
        jLabel18.setName("jLabel18"); // NOI18N
        FormInput.add(jLabel18);
        jLabel18.setBounds(400, 40, 70, 23);

        KdPetugas.setEditable(false);
        KdPetugas.setHighlighter(null);
        KdPetugas.setName("KdPetugas"); // NOI18N
        FormInput.add(KdPetugas);
        KdPetugas.setBounds(474, 40, 104, 23);

        NmPetugas.setEditable(false);
        NmPetugas.setName("NmPetugas"); // NOI18N
        FormInput.add(NmPetugas);
        NmPetugas.setBounds(580, 40, 214, 23);

        BtnPetugas.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/190.png"))); // NOI18N
        BtnPetugas.setMnemonic('2');
        BtnPetugas.setToolTipText("ALt+2");
        BtnPetugas.setName("BtnPetugas"); // NOI18N
        BtnPetugas.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                BtnPetugasActionPerformed(evt);
            }
        });
        BtnPetugas.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                BtnPetugasKeyPressed(evt);
            }
        });
        FormInput.add(BtnPetugas);
        BtnPetugas.setBounds(796, 40, 28, 23);

        jLabel8.setText("Tgl.Lahir :");
        jLabel8.setName("jLabel8"); // NOI18N
        FormInput.add(jLabel8);
        jLabel8.setBounds(660, 10, 60, 23);

        TglLahir.setHighlighter(null);
        TglLahir.setName("TglLahir"); // NOI18N
        FormInput.add(TglLahir);
        TglLahir.setBounds(724, 10, 100, 23);

        jSeparator2.setBackground(new java.awt.Color(239, 244, 234));
        jSeparator2.setForeground(new java.awt.Color(239, 244, 234));
        jSeparator2.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(239, 244, 234)));
        jSeparator2.setName("jSeparator2"); // NOI18N
        FormInput.add(jSeparator2);
        jSeparator2.setBounds(0, 70, 830, 1);

        PanelWall.setBackground(new java.awt.Color(29, 29, 29));
        PanelWall.setBackgroundImage(new javax.swing.ImageIcon(getClass().getResource("/picture/nyeri.png"))); // NOI18N
        PanelWall.setBackgroundImageType(usu.widget.constan.BackgroundConstan.BACKGROUND_IMAGE_STRECT);
        PanelWall.setPreferredSize(new java.awt.Dimension(200, 200));
        PanelWall.setRound(false);
        PanelWall.setWarna(new java.awt.Color(110, 110, 110));
        PanelWall.setLayout(null);
        FormInput.add(PanelWall);
        PanelWall.setBounds(10, 100, 330, 160);

        jSeparator9.setBackground(new java.awt.Color(239, 244, 234));
        jSeparator9.setForeground(new java.awt.Color(239, 244, 234));
        jSeparator9.setOrientation(javax.swing.SwingConstants.VERTICAL);
        jSeparator9.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(239, 244, 234)));
        jSeparator9.setName("jSeparator9"); // NOI18N
        FormInput.add(jSeparator9);
        jSeparator9.setBounds(340, 100, 1, 172);

        Nyeri.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "Tidak Ada Nyeri", "Nyeri Akut", "Nyeri Kronis" }));
        Nyeri.setName("Nyeri"); // NOI18N
        Nyeri.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                NyeriKeyPressed(evt);
            }
        });
        FormInput.add(Nyeri);
        Nyeri.setBounds(350, 100, 130, 23);

        jLabel80.setText("Penyebab :");
        jLabel80.setName("jLabel80"); // NOI18N
        FormInput.add(jLabel80);
        jLabel80.setBounds(490, 100, 60, 23);

        Provokes.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "Proses Penyakit", "Benturan", "Lain-lain", "-" }));
        Provokes.setName("Provokes"); // NOI18N
        Provokes.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                ProvokesKeyPressed(evt);
            }
        });
        FormInput.add(Provokes);
        Provokes.setBounds(550, 100, 130, 23);

        KetProvokes.setFocusTraversalPolicyProvider(true);
        KetProvokes.setName("KetProvokes"); // NOI18N
        KetProvokes.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                KetProvokesKeyPressed(evt);
            }
        });
        FormInput.add(KetProvokes);
        KetProvokes.setBounds(680, 100, 146, 23);

        jLabel81.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jLabel81.setText("Kualitas");
        jLabel81.setName("jLabel81"); // NOI18N
        FormInput.add(jLabel81);
        jLabel81.setBounds(350, 130, 60, 23);

        Quality.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "Seperti Tertusuk", "Berdenyut", "Teriris", "Tertindih", "Tertiban", "Lain-lain", "-" }));
        Quality.setName("Quality"); // NOI18N
        Quality.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                QualityKeyPressed(evt);
            }
        });
        FormInput.add(Quality);
        Quality.setBounds(400, 130, 140, 23);

        KetQuality.setFocusTraversalPolicyProvider(true);
        KetQuality.setName("KetQuality"); // NOI18N
        KetQuality.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                KetQualityKeyPressed(evt);
            }
        });
        FormInput.add(KetQuality);
        KetQuality.setBounds(550, 130, 283, 23);

        jLabel82.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jLabel82.setText("Wilayah :");
        jLabel82.setName("jLabel82"); // NOI18N
        FormInput.add(jLabel82);
        jLabel82.setBounds(350, 160, 55, 23);

        jLabel83.setText("Lokasi :");
        jLabel83.setName("jLabel83"); // NOI18N
        FormInput.add(jLabel83);
        jLabel83.setBounds(370, 180, 60, 23);

        Lokasi.setFocusTraversalPolicyProvider(true);
        Lokasi.setName("Lokasi"); // NOI18N
        Lokasi.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                LokasiKeyPressed(evt);
            }
        });
        FormInput.add(Lokasi);
        Lokasi.setBounds(430, 180, 225, 23);

        jLabel67.setText("Menyebar :");
        jLabel67.setName("jLabel67"); // NOI18N
        FormInput.add(jLabel67);
        jLabel67.setBounds(670, 180, 79, 23);

        Menyebar.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "Tidak", "Ya" }));
        Menyebar.setName("Menyebar"); // NOI18N
        Menyebar.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                MenyebarKeyPressed(evt);
            }
        });
        FormInput.add(Menyebar);
        Menyebar.setBounds(750, 180, 80, 23);

        jLabel88.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jLabel88.setText("Severity :");
        jLabel88.setName("jLabel88"); // NOI18N
        FormInput.add(jLabel88);
        jLabel88.setBounds(350, 210, 55, 23);

        jLabel85.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel85.setText("Skala Nyeri");
        jLabel85.setName("jLabel85"); // NOI18N
        FormInput.add(jLabel85);
        jLabel85.setBounds(400, 210, 70, 23);

        SkalaNyeri.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "0", "1", "2", "3", "4", "5", "6", "7", "8", "9", "10" }));
        SkalaNyeri.setName("SkalaNyeri"); // NOI18N
        SkalaNyeri.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                SkalaNyeriKeyPressed(evt);
            }
        });
        FormInput.add(SkalaNyeri);
        SkalaNyeri.setBounds(460, 210, 70, 23);

        jLabel87.setText("Waktu / Durasi :");
        jLabel87.setName("jLabel87"); // NOI18N
        FormInput.add(jLabel87);
        jLabel87.setBounds(600, 210, 90, 23);

        Durasi.setFocusTraversalPolicyProvider(true);
        Durasi.setName("Durasi"); // NOI18N
        Durasi.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                DurasiKeyPressed(evt);
            }
        });
        FormInput.add(Durasi);
        Durasi.setBounds(700, 210, 95, 23);

        jLabel84.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jLabel84.setText("Menit");
        jLabel84.setName("jLabel84"); // NOI18N
        FormInput.add(jLabel84);
        jLabel84.setBounds(800, 210, 35, 23);

        jLabel89.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jLabel89.setText("Nyeri Hilang Bila");
        jLabel89.setName("jLabel89"); // NOI18N
        FormInput.add(jLabel89);
        jLabel89.setBounds(350, 240, 110, 23);

        NyeriHilang.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "Istirahat", "Medengar Musik", "Minum Obat", "-" }));
        NyeriHilang.setName("NyeriHilang"); // NOI18N
        NyeriHilang.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                NyeriHilangKeyPressed(evt);
            }
        });
        FormInput.add(NyeriHilang);
        NyeriHilang.setBounds(440, 240, 130, 23);

        KetNyeri.setFocusTraversalPolicyProvider(true);
        KetNyeri.setName("KetNyeri"); // NOI18N
        KetNyeri.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                KetNyeriKeyPressed(evt);
            }
        });
        FormInput.add(KetNyeri);
        KetNyeri.setBounds(580, 240, 254, 23);

        jLabel86.setText(":");
        jLabel86.setName("jLabel86"); // NOI18N
        FormInput.add(jLabel86);
        jLabel86.setBounds(360, 130, 40, 23);

        jLabel90.setText(":");
        jLabel90.setName("jLabel90"); // NOI18N
        FormInput.add(jLabel90);
        jLabel90.setBounds(350, 240, 87, 23);

        jLabel271.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jLabel271.setText("III. PENGKAJIAN TINGKAT NYERI ANAK (SKALA FLACC)");
        jLabel271.setName("jLabel271"); // NOI18N
        FormInput.add(jLabel271);
        jLabel271.setBounds(20, 480, 380, 23);

        jLabel251.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jLabel251.setText("1. Ekspresi Wajah");
        jLabel251.setName("jLabel251"); // NOI18N
        FormInput.add(jLabel251);
        jLabel251.setBounds(50, 290, 200, 23);

        SkalaNIPS1.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "Otot Relaks / Wajah Tenang / Ekspresi Netral", "Meringis / Otot Wajah Tegang / Alis Berkerut (Ekspresi Wajah Negatif)" }));
        SkalaNIPS1.setName("SkalaNIPS1"); // NOI18N
        SkalaNIPS1.addItemListener(new java.awt.event.ItemListener() {
            public void itemStateChanged(java.awt.event.ItemEvent evt) {
                SkalaNIPS1ItemStateChanged(evt);
            }
        });
        SkalaNIPS1.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                SkalaNIPS1KeyPressed(evt);
            }
        });
        FormInput.add(SkalaNIPS1);
        SkalaNIPS1.setBounds(260, 290, 550, 23);

        NilaiNIPS1.setEditable(false);
        NilaiNIPS1.setFocusTraversalPolicyProvider(true);
        NilaiNIPS1.setName("NilaiNIPS1"); // NOI18N
        FormInput.add(NilaiNIPS1);
        NilaiNIPS1.setBounds(820, 290, 40, 23);

        NilaiNIPS2.setEditable(false);
        NilaiNIPS2.setFocusTraversalPolicyProvider(true);
        NilaiNIPS2.setName("NilaiNIPS2"); // NOI18N
        FormInput.add(NilaiNIPS2);
        NilaiNIPS2.setBounds(820, 320, 40, 23);

        SkalaNIPS2.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "Tenang / Tidak Menangis", "Merengek / Mengerang Lemah Intermiten", "Menangis Keras / Melengking Terus Menerus / Menangis Tanpa Suara Bila Bayi Intubasi" }));
        SkalaNIPS2.setName("SkalaNIPS2"); // NOI18N
        SkalaNIPS2.addItemListener(new java.awt.event.ItemListener() {
            public void itemStateChanged(java.awt.event.ItemEvent evt) {
                SkalaNIPS2ItemStateChanged(evt);
            }
        });
        SkalaNIPS2.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                SkalaNIPS2KeyPressed(evt);
            }
        });
        FormInput.add(SkalaNIPS2);
        SkalaNIPS2.setBounds(260, 320, 550, 23);

        jLabel252.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jLabel252.setText("2. Tangisan");
        jLabel252.setName("jLabel252"); // NOI18N
        FormInput.add(jLabel252);
        jLabel252.setBounds(50, 320, 200, 23);

        NilaiNIPS3.setEditable(false);
        NilaiNIPS3.setFocusTraversalPolicyProvider(true);
        NilaiNIPS3.setName("NilaiNIPS3"); // NOI18N
        FormInput.add(NilaiNIPS3);
        NilaiNIPS3.setBounds(820, 350, 40, 23);

        SkalaNIPS3.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "Relaks / Bernapas Biasa", "Perubahan Napas / Tarikan Irreguler / Lebih Cepat Dibandingkan Biasa / Menahan Napas / Tersedak" }));
        SkalaNIPS3.setName("SkalaNIPS3"); // NOI18N
        SkalaNIPS3.addItemListener(new java.awt.event.ItemListener() {
            public void itemStateChanged(java.awt.event.ItemEvent evt) {
                SkalaNIPS3ItemStateChanged(evt);
            }
        });
        SkalaNIPS3.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                SkalaNIPS3KeyPressed(evt);
            }
        });
        FormInput.add(SkalaNIPS3);
        SkalaNIPS3.setBounds(260, 350, 550, 23);

        jLabel253.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jLabel253.setText("3. Pola Nafas");
        jLabel253.setName("jLabel253"); // NOI18N
        FormInput.add(jLabel253);
        jLabel253.setBounds(50, 350, 200, 23);

        NilaiNIPS4.setEditable(false);
        NilaiNIPS4.setFocusTraversalPolicyProvider(true);
        NilaiNIPS4.setName("NilaiNIPS4"); // NOI18N
        FormInput.add(NilaiNIPS4);
        NilaiNIPS4.setBounds(820, 380, 40, 23);

        SkalaNIPS4.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "Relaks / Tidak Ada Kekakuan Otot / Gerakan Tungkai Biasa", "Fleksi / Ekstensi Tegang Kaku" }));
        SkalaNIPS4.setName("SkalaNIPS4"); // NOI18N
        SkalaNIPS4.addItemListener(new java.awt.event.ItemListener() {
            public void itemStateChanged(java.awt.event.ItemEvent evt) {
                SkalaNIPS4ItemStateChanged(evt);
            }
        });
        SkalaNIPS4.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                SkalaNIPS4ActionPerformed(evt);
            }
        });
        SkalaNIPS4.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                SkalaNIPS4KeyPressed(evt);
            }
        });
        FormInput.add(SkalaNIPS4);
        SkalaNIPS4.setBounds(260, 380, 550, 23);

        jLabel254.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jLabel254.setText("4. Tungkai");
        jLabel254.setName("jLabel254"); // NOI18N
        FormInput.add(jLabel254);
        jLabel254.setBounds(50, 380, 200, 23);

        NilaiNIPS5.setEditable(false);
        NilaiNIPS5.setFocusTraversalPolicyProvider(true);
        NilaiNIPS5.setName("NilaiNIPS5"); // NOI18N
        FormInput.add(NilaiNIPS5);
        NilaiNIPS5.setBounds(820, 410, 40, 23);

        SkalaNIPS5.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "Tenang / Tidur Lelap / Bangun", "Gelisah" }));
        SkalaNIPS5.setName("SkalaNIPS5"); // NOI18N
        SkalaNIPS5.addItemListener(new java.awt.event.ItemListener() {
            public void itemStateChanged(java.awt.event.ItemEvent evt) {
                SkalaNIPS5ItemStateChanged(evt);
            }
        });
        SkalaNIPS5.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                SkalaNIPS5KeyPressed(evt);
            }
        });
        FormInput.add(SkalaNIPS5);
        SkalaNIPS5.setBounds(260, 410, 550, 23);

        jLabel255.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jLabel255.setText("5. Tingkat kesadaran");
        jLabel255.setName("jLabel255"); // NOI18N
        FormInput.add(jLabel255);
        jLabel255.setBounds(50, 410, 200, 23);

        jLabel258.setText("Total :");
        jLabel258.setName("jLabel258"); // NOI18N
        FormInput.add(jLabel258);
        jLabel258.setBounds(740, 440, 70, 23);

        TotalNIPS.setEditable(false);
        TotalNIPS.setFocusTraversalPolicyProvider(true);
        TotalNIPS.setName("TotalNIPS"); // NOI18N
        FormInput.add(TotalNIPS);
        TotalNIPS.setBounds(820, 440, 40, 23);

        KeteranganPenilaianNyeri.setEditable(false);
        KeteranganPenilaianNyeri.setFocusTraversalPolicyProvider(true);
        KeteranganPenilaianNyeri.setName("KeteranganPenilaianNyeri"); // NOI18N
        FormInput.add(KeteranganPenilaianNyeri);
        KeteranganPenilaianNyeri.setBounds(120, 440, 383, 23);

        TingkatResiko2.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        TingkatResiko2.setText("Keterangan");
        TingkatResiko2.setToolTipText("");
        TingkatResiko2.setName("TingkatResiko2"); // NOI18N
        FormInput.add(TingkatResiko2);
        TingkatResiko2.setBounds(50, 440, 90, 23);

        jLabel269.setText(":");
        jLabel269.setName("jLabel269"); // NOI18N
        FormInput.add(jLabel269);
        jLabel269.setBounds(10, 440, 107, 23);

        jLabel272.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jLabel272.setText("I. PENGKAJIAN TINGKAT NYERI DEWASA");
        jLabel272.setName("jLabel272"); // NOI18N
        FormInput.add(jLabel272);
        jLabel272.setBounds(20, 70, 380, 23);

        jLabel256.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jLabel256.setText("1. Ekspresi Wajah");
        jLabel256.setName("jLabel256"); // NOI18N
        FormInput.add(jLabel256);
        jLabel256.setBounds(40, 510, 200, 23);

        SkalaFLACC1.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "Tidak ada ekspresi tertentu atau senyum", "Sesekali meringis atau mengerutkan kening, menarik diri, tidak tertarik", "Sering sampai konstan mengerutkan kening, rahang terkatup, dagu gemetaran" }));
        SkalaFLACC1.setName("SkalaFLACC1"); // NOI18N
        SkalaFLACC1.addItemListener(new java.awt.event.ItemListener() {
            public void itemStateChanged(java.awt.event.ItemEvent evt) {
                SkalaFLACC1ItemStateChanged(evt);
            }
        });
        SkalaFLACC1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                SkalaFLACC1ActionPerformed(evt);
            }
        });
        SkalaFLACC1.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                SkalaFLACC1KeyPressed(evt);
            }
        });
        FormInput.add(SkalaFLACC1);
        SkalaFLACC1.setBounds(250, 510, 550, 23);

        NilaiFLACC1.setEditable(false);
        NilaiFLACC1.setFocusTraversalPolicyProvider(true);
        NilaiFLACC1.setName("NilaiFLACC1"); // NOI18N
        FormInput.add(NilaiFLACC1);
        NilaiFLACC1.setBounds(810, 510, 40, 23);

        NilaiFLACC2.setEditable(false);
        NilaiFLACC2.setFocusTraversalPolicyProvider(true);
        NilaiFLACC2.setName("NilaiFLACC2"); // NOI18N
        NilaiFLACC2.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                NilaiFLACC2ActionPerformed(evt);
            }
        });
        FormInput.add(NilaiFLACC2);
        NilaiFLACC2.setBounds(810, 540, 40, 23);

        SkalaFLACC2.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "Posisi normal atau santai", "Cemas, gelisah, tegang", "Menendang, atau menarik kaki" }));
        SkalaFLACC2.setName("SkalaFLACC2"); // NOI18N
        SkalaFLACC2.addItemListener(new java.awt.event.ItemListener() {
            public void itemStateChanged(java.awt.event.ItemEvent evt) {
                SkalaFLACC2ItemStateChanged(evt);
            }
        });
        SkalaFLACC2.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                SkalaFLACC2KeyPressed(evt);
            }
        });
        FormInput.add(SkalaFLACC2);
        SkalaFLACC2.setBounds(250, 540, 550, 23);

        jLabel257.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jLabel257.setText("2. Kaki");
        jLabel257.setName("jLabel257"); // NOI18N
        FormInput.add(jLabel257);
        jLabel257.setBounds(40, 540, 200, 23);

        NilaiFLACC3.setEditable(false);
        NilaiFLACC3.setFocusTraversalPolicyProvider(true);
        NilaiFLACC3.setName("NilaiFLACC3"); // NOI18N
        FormInput.add(NilaiFLACC3);
        NilaiFLACC3.setBounds(810, 570, 40, 23);

        SkalaFLACC3.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "Berbaring tenang, posisi normal, bergerak dengan mudah", "Menggeliat, mondar mandir, tegang", "Melengkung, kaku, atau menyentak" }));
        SkalaFLACC3.setName("SkalaFLACC3"); // NOI18N
        SkalaFLACC3.addItemListener(new java.awt.event.ItemListener() {
            public void itemStateChanged(java.awt.event.ItemEvent evt) {
                SkalaFLACC3ItemStateChanged(evt);
            }
        });
        SkalaFLACC3.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                SkalaFLACC3KeyPressed(evt);
            }
        });
        FormInput.add(SkalaFLACC3);
        SkalaFLACC3.setBounds(250, 570, 550, 23);

        jLabel259.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jLabel259.setText("3.Aktifitas");
        jLabel259.setName("jLabel259"); // NOI18N
        FormInput.add(jLabel259);
        jLabel259.setBounds(40, 570, 200, 23);

        NilaiFLACC4.setEditable(false);
        NilaiFLACC4.setFocusTraversalPolicyProvider(true);
        NilaiFLACC4.setName("NilaiFLACC4"); // NOI18N
        FormInput.add(NilaiFLACC4);
        NilaiFLACC4.setBounds(810, 600, 40, 23);

        SkalaFLACC4.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "Tidak ada teriakan (terjaga atau tertidur)", "Mengerang atau merintih, sesekali mengeluh", "Menangis terus, teriak atau isak tangis, sering mengeluh" }));
        SkalaFLACC4.setName("SkalaFLACC4"); // NOI18N
        SkalaFLACC4.addItemListener(new java.awt.event.ItemListener() {
            public void itemStateChanged(java.awt.event.ItemEvent evt) {
                SkalaFLACC4ItemStateChanged(evt);
            }
        });
        SkalaFLACC4.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                SkalaFLACC4KeyPressed(evt);
            }
        });
        FormInput.add(SkalaFLACC4);
        SkalaFLACC4.setBounds(250, 600, 550, 20);

        jLabel260.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jLabel260.setText("4. Menangis");
        jLabel260.setName("jLabel260"); // NOI18N
        FormInput.add(jLabel260);
        jLabel260.setBounds(40, 600, 200, 23);

        NilaiFLACC5.setEditable(false);
        NilaiFLACC5.setFocusTraversalPolicyProvider(true);
        NilaiFLACC5.setName("NilaiFLACC5"); // NOI18N
        NilaiFLACC5.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                NilaiFLACC5ActionPerformed(evt);
            }
        });
        FormInput.add(NilaiFLACC5);
        NilaiFLACC5.setBounds(810, 630, 40, 23);

        SkalaFLACC5.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "Tenang / Tidur Lelap / Bangun", "Gelisah" }));
        SkalaFLACC5.setName("SkalaFLACC5"); // NOI18N
        SkalaFLACC5.addItemListener(new java.awt.event.ItemListener() {
            public void itemStateChanged(java.awt.event.ItemEvent evt) {
                SkalaFLACC5ItemStateChanged(evt);
            }
        });
        SkalaFLACC5.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                SkalaFLACC5KeyPressed(evt);
            }
        });
        FormInput.add(SkalaFLACC5);
        SkalaFLACC5.setBounds(250, 630, 550, 23);

        jLabel261.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jLabel261.setText("5. Kemampuan ditenangkan");
        jLabel261.setName("jLabel261"); // NOI18N
        FormInput.add(jLabel261);
        jLabel261.setBounds(40, 630, 200, 23);

        jLabel262.setText("Total :");
        jLabel262.setName("jLabel262"); // NOI18N
        FormInput.add(jLabel262);
        jLabel262.setBounds(730, 660, 70, 23);

        TotalFLACC.setEditable(false);
        TotalFLACC.setFocusTraversalPolicyProvider(true);
        TotalFLACC.setName("TotalFLACC"); // NOI18N
        TotalFLACC.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                TotalFLACCActionPerformed(evt);
            }
        });
        FormInput.add(TotalFLACC);
        TotalFLACC.setBounds(810, 660, 40, 23);

        KeteranganFLACC.setEditable(false);
        KeteranganFLACC.setFocusTraversalPolicyProvider(true);
        KeteranganFLACC.setName("KeteranganFLACC"); // NOI18N
        FormInput.add(KeteranganFLACC);
        KeteranganFLACC.setBounds(120, 660, 383, 23);

        TingkatResiko3.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        TingkatResiko3.setText("Keterangan");
        TingkatResiko3.setToolTipText("");
        TingkatResiko3.setName("TingkatResiko3"); // NOI18N
        FormInput.add(TingkatResiko3);
        TingkatResiko3.setBounds(40, 660, 90, 23);

        jLabel270.setText(":");
        jLabel270.setName("jLabel270"); // NOI18N
        FormInput.add(jLabel270);
        jLabel270.setBounds(10, 660, 107, 23);

        jLabel274.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jLabel274.setText("II. PENGKAJIAN TINGKAT NYERI BAYI (SKALA NIPS)");
        jLabel274.setName("jLabel274"); // NOI18N
        FormInput.add(jLabel274);
        jLabel274.setBounds(20, 260, 380, 23);

        jLabel273.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jLabel273.setText("III. PENGKAJIAN TINGKAT NYERI PASIEN TIDAK SADAR(Kriteria CPOT)");
        jLabel273.setName("jLabel273"); // NOI18N
        FormInput.add(jLabel273);
        jLabel273.setBounds(20, 700, 380, 23);

        jLabel263.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jLabel263.setText("1.Kewaspadaan");
        jLabel263.setName("jLabel263"); // NOI18N
        FormInput.add(jLabel263);
        jLabel263.setBounds(40, 730, 200, 23);

        CPOT1.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "Tidur Pulas / Nyenyak ", "Tidur Kurang Nyenyak ", "Gelisah", "Sadar Sepenuhnya dan Waspada", "Hiperaktif" }));
        CPOT1.setName("CPOT1"); // NOI18N
        CPOT1.addItemListener(new java.awt.event.ItemListener() {
            public void itemStateChanged(java.awt.event.ItemEvent evt) {
                CPOT1ItemStateChanged(evt);
            }
        });
        CPOT1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                CPOT1ActionPerformed(evt);
            }
        });
        CPOT1.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                CPOT1KeyPressed(evt);
            }
        });
        FormInput.add(CPOT1);
        CPOT1.setBounds(250, 730, 550, 23);

        NilaiCPOT1.setEditable(false);
        NilaiCPOT1.setFocusTraversalPolicyProvider(true);
        NilaiCPOT1.setName("NilaiCPOT1"); // NOI18N
        FormInput.add(NilaiCPOT1);
        NilaiCPOT1.setBounds(810, 730, 40, 23);

        NilaiCPOT2.setEditable(false);
        NilaiCPOT2.setFocusTraversalPolicyProvider(true);
        NilaiCPOT2.setName("NilaiCPOT2"); // NOI18N
        NilaiCPOT2.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                NilaiCPOT2ActionPerformed(evt);
            }
        });
        FormInput.add(NilaiCPOT2);
        NilaiCPOT2.setBounds(810, 760, 40, 23);

        CPOT2.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "Tenang", "Relaksasi", "Cemas", "Sangat Cemas", "Panik" }));
        CPOT2.setName("CPOT2"); // NOI18N
        CPOT2.addItemListener(new java.awt.event.ItemListener() {
            public void itemStateChanged(java.awt.event.ItemEvent evt) {
                CPOT2ItemStateChanged(evt);
            }
        });
        CPOT2.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                CPOT2KeyPressed(evt);
            }
        });
        FormInput.add(CPOT2);
        CPOT2.setBounds(250, 760, 550, 23);

        jLabel264.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jLabel264.setText("2. Ketenangan");
        jLabel264.setName("jLabel264"); // NOI18N
        FormInput.add(jLabel264);
        jLabel264.setBounds(40, 760, 200, 23);

        NilaiCPOT3.setEditable(false);
        NilaiCPOT3.setFocusTraversalPolicyProvider(true);
        NilaiCPOT3.setName("NilaiCPOT3"); // NOI18N
        FormInput.add(NilaiCPOT3);
        NilaiCPOT3.setBounds(810, 790, 40, 23);

        CPOT3.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "Tidak Ada Respirasi Spontan, Tidak Ada Batuk", "Respirasi Spontan dengan Bantuan Ventilasi", "Kadang Batuk, Terdapat Tahanan/Perlawanan Terhadap Ventilator", "Sering Batuk, Terdapat Tahanan/Perlawanan Terhadap Ventilator", "Melawan Secara Aktif Terhadap Ventilator, Batuk Terus Menerus Tersedak" }));
        CPOT3.setName("CPOT3"); // NOI18N
        CPOT3.addItemListener(new java.awt.event.ItemListener() {
            public void itemStateChanged(java.awt.event.ItemEvent evt) {
                CPOT3ItemStateChanged(evt);
            }
        });
        CPOT3.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                CPOT3KeyPressed(evt);
            }
        });
        FormInput.add(CPOT3);
        CPOT3.setBounds(250, 790, 550, 23);

        jLabel265.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jLabel265.setText("3.Distres Pernafasan");
        jLabel265.setName("jLabel265"); // NOI18N
        FormInput.add(jLabel265);
        jLabel265.setBounds(40, 790, 200, 23);

        NilaiCPOT4.setEditable(false);
        NilaiCPOT4.setFocusTraversalPolicyProvider(true);
        NilaiCPOT4.setName("NilaiCPOT4"); // NOI18N
        FormInput.add(NilaiCPOT4);
        NilaiCPOT4.setBounds(810, 820, 40, 23);

        CPOT4.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "Tidak Menangis, Tenang, Tidak Menangis", "Terisak-isak", "Merintih", "Menangis", "Berteriak" }));
        CPOT4.setName("CPOT4"); // NOI18N
        CPOT4.addItemListener(new java.awt.event.ItemListener() {
            public void itemStateChanged(java.awt.event.ItemEvent evt) {
                CPOT4ItemStateChanged(evt);
            }
        });
        CPOT4.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                CPOT4KeyPressed(evt);
            }
        });
        FormInput.add(CPOT4);
        CPOT4.setBounds(250, 820, 550, 20);

        jLabel266.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jLabel266.setText("4. Menangis");
        jLabel266.setName("jLabel266"); // NOI18N
        FormInput.add(jLabel266);
        jLabel266.setBounds(40, 820, 200, 23);

        NilaiCPOT5.setEditable(false);
        NilaiCPOT5.setFocusTraversalPolicyProvider(true);
        NilaiCPOT5.setName("NilaiCPOT5"); // NOI18N
        NilaiCPOT5.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                NilaiCPOT5ActionPerformed(evt);
            }
        });
        FormInput.add(NilaiCPOT5);
        NilaiCPOT5.setBounds(810, 850, 40, 23);

        CPOT5.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "Tidak Ada Pergerakan", "Kadang-kadang Pergerakan Perlahan", "Gerakan Pelan", "Pergerakan Aktif", "Pergerakan Sangat Aktif termasuk Badan & Kepala (5)" }));
        CPOT5.setName("CPOT5"); // NOI18N
        CPOT5.addItemListener(new java.awt.event.ItemListener() {
            public void itemStateChanged(java.awt.event.ItemEvent evt) {
                CPOT5ItemStateChanged(evt);
            }
        });
        CPOT5.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                CPOT5KeyPressed(evt);
            }
        });
        FormInput.add(CPOT5);
        CPOT5.setBounds(250, 850, 550, 23);

        jLabel267.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jLabel267.setText("5.Pergerakan");
        jLabel267.setName("jLabel267"); // NOI18N
        FormInput.add(jLabel267);
        jLabel267.setBounds(40, 850, 200, 23);

        jLabel268.setText("Total :");
        jLabel268.setName("jLabel268"); // NOI18N
        FormInput.add(jLabel268);
        jLabel268.setBounds(730, 1000, 70, 23);

        TotalCPOT.setEditable(false);
        TotalCPOT.setFocusTraversalPolicyProvider(true);
        TotalCPOT.setName("TotalCPOT"); // NOI18N
        FormInput.add(TotalCPOT);
        TotalCPOT.setBounds(810, 1000, 40, 23);

        KeteranganCPOT.setEditable(false);
        KeteranganCPOT.setText("Score 17–26 adalah indikasi untuk dilakukan manajemen nyeri dan pemakaian sedasi.");
        KeteranganCPOT.setFocusTraversalPolicyProvider(true);
        KeteranganCPOT.setName("KeteranganCPOT"); // NOI18N
        KeteranganCPOT.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                KeteranganCPOTActionPerformed(evt);
            }
        });
        FormInput.add(KeteranganCPOT);
        KeteranganCPOT.setBounds(130, 1000, 383, 23);

        TingkatResiko4.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        TingkatResiko4.setText("Keterangan");
        TingkatResiko4.setToolTipText("");
        TingkatResiko4.setName("TingkatResiko4"); // NOI18N
        FormInput.add(TingkatResiko4);
        TingkatResiko4.setBounds(50, 1000, 60, 23);

        jLabel275.setText(":");
        jLabel275.setName("jLabel275"); // NOI18N
        FormInput.add(jLabel275);
        jLabel275.setBounds(20, 1000, 107, 23);

        jLabel276.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jLabel276.setText("7. Tegangan Wajah");
        jLabel276.setName("jLabel276"); // NOI18N
        FormInput.add(jLabel276);
        jLabel276.setBounds(40, 910, 200, 23);

        CPOT7.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "Tonus relaks sepenuhnya tidak ada tonus otot", "Tonus otot wajah normal, tidak terlihat tegangan otot", "Wajah yang nyata", "Tegangan beberapa otot wajah terlihat nyata", "Seluruh wajah tegang, meringis", " ", " " }));
        CPOT7.setName("CPOT7"); // NOI18N
        CPOT7.addItemListener(new java.awt.event.ItemListener() {
            public void itemStateChanged(java.awt.event.ItemEvent evt) {
                CPOT7ItemStateChanged(evt);
            }
        });
        CPOT7.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                CPOT7ActionPerformed(evt);
            }
        });
        CPOT7.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                CPOT7KeyPressed(evt);
            }
        });
        FormInput.add(CPOT7);
        CPOT7.setBounds(250, 910, 550, 23);

        NilaiCPOT7.setEditable(false);
        NilaiCPOT7.setFocusTraversalPolicyProvider(true);
        NilaiCPOT7.setName("NilaiCPOT7"); // NOI18N
        NilaiCPOT7.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                NilaiCPOT7ActionPerformed(evt);
            }
        });
        FormInput.add(NilaiCPOT7);
        NilaiCPOT7.setBounds(810, 910, 40, 23);

        jLabel277.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jLabel277.setText("6.Tanus Otot");
        jLabel277.setName("jLabel277"); // NOI18N
        FormInput.add(jLabel277);
        jLabel277.setBounds(40, 880, 200, 23);

        CPOT6.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "Otot Relaks Sepenuhnya, Tidak Ada Tonus Otot", "Penurunan Tonus Otot", "Penurunan Tonus Otot", "Tonus Otot Normal", "Peningkatan Tonus Otot & Fleksi Jari", "Kekakuan Otot Ekstrim & Fleksi Jari & Kaki" }));
        CPOT6.setName("CPOT6"); // NOI18N
        CPOT6.addItemListener(new java.awt.event.ItemListener() {
            public void itemStateChanged(java.awt.event.ItemEvent evt) {
                CPOT6ItemStateChanged(evt);
            }
        });
        CPOT6.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                CPOT6KeyPressed(evt);
            }
        });
        FormInput.add(CPOT6);
        CPOT6.setBounds(250, 880, 550, 23);

        NilaiCPOT6.setEditable(false);
        NilaiCPOT6.setFocusTraversalPolicyProvider(true);
        NilaiCPOT6.setName("NilaiCPOT6"); // NOI18N
        NilaiCPOT6.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                NilaiCPOT6ActionPerformed(evt);
            }
        });
        FormInput.add(NilaiCPOT6);
        NilaiCPOT6.setBounds(810, 880, 40, 23);

        jLabel278.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jLabel278.setText("9. Denyut Jantung");
        jLabel278.setName("jLabel278"); // NOI18N
        FormInput.add(jLabel278);
        jLabel278.setBounds(40, 970, 200, 23);

        CPOT9.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "Denyut jantung di bawah batas normal", "Denyut jantung berada di batas normal secara konsisten", "Peningkatan denyut jantung sesekali >15% di atas batas normal (>3× dalam observasi selama 2 menit)", "Seringnya peningkatan denyut jantung >15% di atas batas normal (>3× dalam observasi selama 2 menit)", "Peningkatan denyut jantung terus-menerus 15%" }));
        CPOT9.setName("CPOT9"); // NOI18N
        CPOT9.addItemListener(new java.awt.event.ItemListener() {
            public void itemStateChanged(java.awt.event.ItemEvent evt) {
                CPOT9ItemStateChanged(evt);
            }
        });
        CPOT9.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                CPOT9ActionPerformed(evt);
            }
        });
        CPOT9.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                CPOT9KeyPressed(evt);
            }
        });
        FormInput.add(CPOT9);
        CPOT9.setBounds(250, 970, 550, 23);

        NilaiCPOT9.setEditable(false);
        NilaiCPOT9.setFocusTraversalPolicyProvider(true);
        NilaiCPOT9.setName("NilaiCPOT9"); // NOI18N
        NilaiCPOT9.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                NilaiCPOT9ActionPerformed(evt);
            }
        });
        FormInput.add(NilaiCPOT9);
        NilaiCPOT9.setBounds(810, 970, 40, 23);

        jLabel279.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jLabel279.setText("8. Tegangan Darah");
        jLabel279.setName("jLabel279"); // NOI18N
        FormInput.add(jLabel279);
        jLabel279.setBounds(40, 940, 200, 23);

        CPOT8.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "Tekanan darah di bawah batas normal", "Tekanan darah berada di batas normal secara konsisten", "Peningkatan tekanan darah sesekali >15% di atas batas normal (>3× dalam observasi selama 2 menit)", "Seringnya peningkatan tekanan darah >15% di atas batas normal (>3× dalam observasi selama 2 menit)", "Peningkatan tekanan darah terus-menerus 15%" }));
        CPOT8.setName("CPOT8"); // NOI18N
        CPOT8.addItemListener(new java.awt.event.ItemListener() {
            public void itemStateChanged(java.awt.event.ItemEvent evt) {
                CPOT8ItemStateChanged(evt);
            }
        });
        CPOT8.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                CPOT8ActionPerformed(evt);
            }
        });
        CPOT8.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                CPOT8KeyPressed(evt);
            }
        });
        FormInput.add(CPOT8);
        CPOT8.setBounds(250, 940, 550, 23);

        NilaiCPOT8.setEditable(false);
        NilaiCPOT8.setFocusTraversalPolicyProvider(true);
        NilaiCPOT8.setName("NilaiCPOT8"); // NOI18N
        NilaiCPOT8.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                NilaiCPOT8ActionPerformed(evt);
            }
        });
        FormInput.add(NilaiCPOT8);
        NilaiCPOT8.setBounds(810, 940, 40, 23);

        scrollInput.setViewportView(FormInput);

        PanelInput.add(scrollInput, java.awt.BorderLayout.CENTER);

        internalFrame1.add(PanelInput, java.awt.BorderLayout.PAGE_START);

        getContentPane().add(internalFrame1, java.awt.BorderLayout.CENTER);

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void TNoRwKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_TNoRwKeyPressed
        if(evt.getKeyCode()==KeyEvent.VK_PAGE_DOWN){
            isRawat();
            isPsien();
        }else{            
            Valid.pindah(evt,TCari,Tanggal);
        }
}//GEN-LAST:event_TNoRwKeyPressed

    private void TPasienKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_TPasienKeyPressed
        Valid.pindah(evt,TCari,BtnSimpan);
}//GEN-LAST:event_TPasienKeyPressed

    private void BtnSimpanActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BtnSimpanActionPerformed
        if(TNoRw.getText().trim().equals("")||TPasien.getText().trim().equals("")){
            Valid.textKosong(TNoRw,"pasien");
        }else if(KdPetugas.getText().trim().equals("")||NmPetugas.getText().trim().equals("")){
            Valid.textKosong(KdPetugas,"Petugas");
        }else{
            if (Sequel.menyimpantf("penilaian_ulang_nyeri", "?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?", "Data", 58, new String[]{
                    TNoRw.getText(), Valid.SetTgl(Tanggal.getSelectedItem() + "") + " " + Jam.getSelectedItem() + ":" + Menit.getSelectedItem() + ":" + Detik.getSelectedItem(),
                    Nyeri.getSelectedItem().toString(), Provokes.getSelectedItem().toString(), KetProvokes.getText(), Quality.getSelectedItem().toString(), KetQuality.getText(),
                    Lokasi.getText(), Menyebar.getSelectedItem().toString(), SkalaNyeri.getSelectedItem().toString(), Durasi.getText(), NyeriHilang.getSelectedItem().toString(),
                    KetNyeri.getText(), SkalaNIPS1.getSelectedItem().toString(), NilaiNIPS1.getText(), SkalaNIPS2.getSelectedItem().toString(), NilaiNIPS2.getText(), SkalaNIPS3.getSelectedItem().toString(),
                    NilaiNIPS3.getText(), SkalaNIPS4.getSelectedItem().toString(), NilaiNIPS4.getText(), SkalaNIPS5.getSelectedItem().toString(), NilaiNIPS5.getText(), TotalNIPS.getText(), KeteranganPenilaianNyeri.getText(),
                    SkalaFLACC1.getSelectedItem().toString(), NilaiFLACC1.getText(), SkalaFLACC2.getSelectedItem().toString(), NilaiFLACC2.getText(), SkalaFLACC3.getSelectedItem().toString(), NilaiFLACC3.getText(),
                    SkalaFLACC4.getSelectedItem().toString(), NilaiFLACC4.getText(), SkalaFLACC5.getSelectedItem().toString(), NilaiFLACC5.getText(), TotalFLACC.getText(), KeteranganFLACC.getText(), 
                    CPOT1.getSelectedItem().toString(),NilaiCPOT1.getText(),CPOT2.getSelectedItem().toString(),NilaiCPOT2.getText(),CPOT3.getSelectedItem().toString(),NilaiCPOT3.getText(),CPOT4.getSelectedItem().toString(),NilaiCPOT4.getText(),
                    CPOT5.getSelectedItem().toString(),NilaiCPOT5.getText(),CPOT6.getSelectedItem().toString(),NilaiCPOT6.getText(),CPOT7.getSelectedItem().toString(),NilaiCPOT7.getText(),CPOT8.getSelectedItem().toString(),NilaiCPOT8.getText(),CPOT9.getSelectedItem().toString(),
                    NilaiCPOT9.getText(),TotalCPOT.getText(),KeteranganCPOT.getText(),KdPetugas.getText()
            }) == true) {
                tabMode.addRow(new Object[]{
                    TNoRw.getText(), TNoRM.getText(), TPasien.getText(), TglLahir.getText(), JK.getText(), Valid.SetTgl(Tanggal.getSelectedItem() + "") + " " + Jam.getSelectedItem() + ":" + Menit.getSelectedItem() + ":" + Detik.getSelectedItem(),
                    Nyeri.getSelectedItem().toString(), Provokes.getSelectedItem().toString(), KetProvokes.getText(), Quality.getSelectedItem().toString(), KetQuality.getText(), Lokasi.getText(), Menyebar.getSelectedItem().toString(),
                    SkalaNyeri.getSelectedItem().toString(), Durasi.getText(), NyeriHilang.getSelectedItem().toString(), KetNyeri.getText(), SkalaNIPS1.getSelectedItem().toString(), NilaiNIPS1.getText(), SkalaNIPS2.getSelectedItem().toString(), NilaiNIPS2.getText(), SkalaNIPS3.getSelectedItem().toString(),
                    NilaiNIPS3.getText(), SkalaNIPS4.getSelectedItem().toString(), NilaiNIPS4.getText(), SkalaNIPS5.getSelectedItem().toString(), NilaiNIPS5.getText(), TotalNIPS.getText(), KeteranganPenilaianNyeri.getText(),
                    SkalaFLACC1.getSelectedItem().toString(), NilaiFLACC1.getText(), SkalaFLACC2.getSelectedItem().toString(), NilaiFLACC2.getText(), SkalaFLACC3.getSelectedItem().toString(), NilaiFLACC3.getText(),
                    SkalaFLACC4.getSelectedItem().toString(), NilaiFLACC4.getText(), SkalaFLACC5.getSelectedItem().toString(), NilaiFLACC5.getText(), TotalFLACC.getText(), KeteranganFLACC.getText(), 
                    CPOT1.getSelectedItem().toString(),NilaiCPOT1.getText(),CPOT2.getSelectedItem().toString(),NilaiCPOT2.getText(),CPOT3.getSelectedItem().toString(),NilaiCPOT3.getText(),CPOT4.getSelectedItem().toString(),NilaiCPOT4.getText(),
                    CPOT5.getSelectedItem().toString(),NilaiCPOT5.getText(),CPOT6.getSelectedItem().toString(),NilaiCPOT6.getText(),CPOT7.getSelectedItem().toString(),NilaiCPOT7.getText(),CPOT8.getSelectedItem().toString(),NilaiCPOT8.getText(),CPOT9.getSelectedItem().toString(),
                    NilaiCPOT9.getText(),TotalCPOT.getText(),KeteranganCPOT.getText(),KdPetugas.getText(), NmPetugas.getText()
                });
                emptTeks();
                LCount.setText("" + tabMode.getRowCount());
            }
        }
}//GEN-LAST:event_BtnSimpanActionPerformed

    private void BtnSimpanKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_BtnSimpanKeyPressed
        if(evt.getKeyCode()==KeyEvent.VK_SPACE){
            BtnSimpanActionPerformed(null);
        }else{
            Valid.pindah(evt,KetNyeri,BtnBatal);
        }
}//GEN-LAST:event_BtnSimpanKeyPressed

    private void BtnBatalActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BtnBatalActionPerformed
        emptTeks();
        ChkInput.setSelected(true);
        isForm(); 
}//GEN-LAST:event_BtnBatalActionPerformed

    private void BtnBatalKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_BtnBatalKeyPressed
        if(evt.getKeyCode()==KeyEvent.VK_SPACE){
            emptTeks();
        }else{Valid.pindah(evt, BtnSimpan, BtnHapus);}
}//GEN-LAST:event_BtnBatalKeyPressed

    private void BtnHapusActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BtnHapusActionPerformed
        if(tbObat.getSelectedRow()>-1){
            if(akses.getkode().equals("Admin Utama")){
                hapus();
            }else{
                if(KdPetugas.getText().equals(tbObat.getValueAt(tbObat.getSelectedRow(),61).toString())){
                    hapus();
                }else{
                    JOptionPane.showMessageDialog(null,"Hanya bisa dihapus oleh petugas yang bersangkutan..!!");
                }
            }
        }else{
            JOptionPane.showMessageDialog(rootPane,"Silahkan anda pilih data terlebih dahulu..!!");
        }   
}//GEN-LAST:event_BtnHapusActionPerformed

    private void BtnHapusKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_BtnHapusKeyPressed
        if(evt.getKeyCode()==KeyEvent.VK_SPACE){
            BtnHapusActionPerformed(null);
        }else{
            Valid.pindah(evt, BtnBatal, BtnEdit);
        }
}//GEN-LAST:event_BtnHapusKeyPressed

    private void BtnEditActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BtnEditActionPerformed
        if(TNoRw.getText().trim().equals("")||TPasien.getText().trim().equals("")){
            Valid.textKosong(TNoRw,"pasien");
        }else if(KdPetugas.getText().trim().equals("")||NmPetugas.getText().trim().equals("")){
            Valid.textKosong(KdPetugas,"Petugas");
        }else{
            if(tbObat.getSelectedRow()>-1){
                if(akses.getkode().equals("Admin Utama")){
                    ganti();
                }else{
                    if(KdPetugas.getText().equals(tbObat.getValueAt(tbObat.getSelectedRow(),61).toString())){
                        ganti();
                    }else{
                        JOptionPane.showMessageDialog(null,"Hanya bisa diganti oleh petugas yang bersangkutan..!!");
                    }
                }
            }else{
                JOptionPane.showMessageDialog(rootPane,"Silahkan anda pilih data terlebih dahulu..!!");
            }
        }
}//GEN-LAST:event_BtnEditActionPerformed

    private void BtnEditKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_BtnEditKeyPressed
        if(evt.getKeyCode()==KeyEvent.VK_SPACE){
            BtnEditActionPerformed(null);
        }else{
            Valid.pindah(evt, BtnHapus, BtnPrint);
        }
}//GEN-LAST:event_BtnEditKeyPressed

    private void BtnKeluarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BtnKeluarActionPerformed
        dispose();
}//GEN-LAST:event_BtnKeluarActionPerformed

    private void BtnKeluarKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_BtnKeluarKeyPressed
        if(evt.getKeyCode()==KeyEvent.VK_SPACE){
            BtnKeluarActionPerformed(null);
        }else{Valid.pindah(evt,BtnEdit,TCari);}
}//GEN-LAST:event_BtnKeluarKeyPressed

    private void BtnPrintActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BtnPrintActionPerformed
        this.setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
        if(tabMode.getRowCount()==0){
            JOptionPane.showMessageDialog(null,"Maaf, data sudah habis. Tidak ada data yang bisa anda print...!!!!");
            BtnBatal.requestFocus();
        }else if(tabMode.getRowCount()!=0){
            Map<String, Object> param = new HashMap<>(); 
            param.put("namars",akses.getnamars());
            param.put("alamatrs",akses.getalamatrs());
            param.put("kotars",akses.getkabupatenrs());
            param.put("propinsirs",akses.getpropinsirs());
            param.put("kontakrs",akses.getkontakrs());
            param.put("emailrs",akses.getemailrs());   
            param.put("logo",Sequel.cariGambar("select setting.logo from setting")); 
            if(TCari.getText().trim().equals("")){
                Valid.MyReportqry("rptPenilaianUlangNyeri.jasper","report","::[ Data Pengkajian Ulang Nyeri ]::",
                    "select reg_periksa.no_rawat,pasien.no_rkm_medis,pasien.nm_pasien,pasien.jk,pasien.tgl_lahir,penilaian_ulang_nyeri.tanggal,"+
                    "penilaian_ulang_nyeri.nyeri,penilaian_ulang_nyeri.provokes,penilaian_ulang_nyeri.ket_provokes,penilaian_ulang_nyeri.quality,"+
                    "penilaian_ulang_nyeri.ket_quality,penilaian_ulang_nyeri.lokasi,penilaian_ulang_nyeri.menyebar,penilaian_ulang_nyeri.skala_nyeri,"+
                    "penilaian_ulang_nyeri.durasi,penilaian_ulang_nyeri.nyeri_hilang,penilaian_ulang_nyeri.ket_nyeri,penilaian_ulang_nyeri.nip,petugas.nama "+
                    "from penilaian_ulang_nyeri inner join reg_periksa on penilaian_ulang_nyeri.no_rawat=reg_periksa.no_rawat "+
                    "inner join pasien on reg_periksa.no_rkm_medis=pasien.no_rkm_medis "+
                    "inner join petugas on penilaian_ulang_nyeri.nip=petugas.nip where "+
                    "penilaian_ulang_nyeri.tanggal between '"+Valid.SetTgl(DTPCari1.getSelectedItem()+"")+" 00:00:00' and '"+Valid.SetTgl(DTPCari2.getSelectedItem()+"")+" 23:59:59' "+
                    "order by penilaian_ulang_nyeri.tanggal",param);
            }else{
                Valid.MyReportqry("rptPenilaianUlangNyeri.jasper","report","::[ Data Pengkajian Ulang Nyeri ]::",
                    "select reg_periksa.no_rawat,pasien.no_rkm_medis,pasien.nm_pasien,pasien.jk,pasien.tgl_lahir,penilaian_ulang_nyeri.tanggal,"+
                    "penilaian_ulang_nyeri.nyeri,penilaian_ulang_nyeri.provokes,penilaian_ulang_nyeri.ket_provokes,penilaian_ulang_nyeri.quality,"+
                    "penilaian_ulang_nyeri.ket_quality,penilaian_ulang_nyeri.lokasi,penilaian_ulang_nyeri.menyebar,penilaian_ulang_nyeri.skala_nyeri,"+
                    "penilaian_ulang_nyeri.durasi,penilaian_ulang_nyeri.nyeri_hilang,penilaian_ulang_nyeri.ket_nyeri,penilaian_ulang_nyeri.nip,petugas.nama "+
                    "from penilaian_ulang_nyeri inner join reg_periksa on penilaian_ulang_nyeri.no_rawat=reg_periksa.no_rawat "+
                    "inner join pasien on reg_periksa.no_rkm_medis=pasien.no_rkm_medis "+
                    "inner join petugas on penilaian_ulang_nyeri.nip=petugas.nip where "+
                    "penilaian_ulang_nyeri.tanggal between '"+Valid.SetTgl(DTPCari1.getSelectedItem()+"")+" 00:00:00' and '"+Valid.SetTgl(DTPCari2.getSelectedItem()+"")+" 23:59:59' and "+
                    "(reg_periksa.no_rawat like '%"+TCari.getText().trim()+"%' or pasien.no_rkm_medis like '%"+TCari.getText().trim()+"%' or pasien.nm_pasien like '%"+TCari.getText().trim()+"%' "+
                    "or penilaian_ulang_nyeri.nip like '%"+TCari.getText().trim()+"%' or petugas.nama like '%"+TCari.getText().trim()+"%') "+
                    "order by penilaian_ulang_nyeri.tanggal ",param);
            }  
        }
        this.setCursor(Cursor.getDefaultCursor());
}//GEN-LAST:event_BtnPrintActionPerformed

    private void BtnPrintKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_BtnPrintKeyPressed
        if(evt.getKeyCode()==KeyEvent.VK_SPACE){
            BtnPrintActionPerformed(null);
        }else{
            Valid.pindah(evt, BtnEdit, BtnKeluar);
        }
}//GEN-LAST:event_BtnPrintKeyPressed

    private void TCariKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_TCariKeyPressed
        if(evt.getKeyCode()==KeyEvent.VK_ENTER){
            BtnCariActionPerformed(null);
        }else if(evt.getKeyCode()==KeyEvent.VK_PAGE_DOWN){
            BtnCari.requestFocus();
        }else if(evt.getKeyCode()==KeyEvent.VK_PAGE_UP){
            BtnKeluar.requestFocus();
        }
}//GEN-LAST:event_TCariKeyPressed

    private void BtnCariActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BtnCariActionPerformed
        runBackground(() ->tampil());
}//GEN-LAST:event_BtnCariActionPerformed

    private void BtnCariKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_BtnCariKeyPressed
        if(evt.getKeyCode()==KeyEvent.VK_SPACE){
            BtnCariActionPerformed(null);
        }else{
            Valid.pindah(evt, TCari, BtnAll);
        }
}//GEN-LAST:event_BtnCariKeyPressed

    private void BtnAllActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BtnAllActionPerformed
        TCari.setText("");
        runBackground(() ->tampil());
}//GEN-LAST:event_BtnAllActionPerformed

    private void BtnAllKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_BtnAllKeyPressed
        if(evt.getKeyCode()==KeyEvent.VK_SPACE){
            TCari.setText("");
            runBackground(() ->tampil());
        }else{
            Valid.pindah(evt, BtnCari, TPasien);
        }
}//GEN-LAST:event_BtnAllKeyPressed

    private void TanggalKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_TanggalKeyPressed
        Valid.pindah(evt,TCari,Jam);
}//GEN-LAST:event_TanggalKeyPressed

    private void TNoRMKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_TNoRMKeyPressed
        // Valid.pindah(evt, TNm, BtnSimpan);
}//GEN-LAST:event_TNoRMKeyPressed

    private void tbObatMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tbObatMouseClicked
        if(tabMode.getRowCount()!=0){
            try {
                getData();
            } catch (java.lang.NullPointerException e) {
            }
        }
}//GEN-LAST:event_tbObatMouseClicked

    private void tbObatKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_tbObatKeyPressed
        if(tabMode.getRowCount()!=0){
            if((evt.getKeyCode()==KeyEvent.VK_ENTER)||(evt.getKeyCode()==KeyEvent.VK_UP)||(evt.getKeyCode()==KeyEvent.VK_DOWN)){
                try {
                    getData();
                } catch (java.lang.NullPointerException e) {
                }
            }
        }
}//GEN-LAST:event_tbObatKeyPressed

    private void ChkInputActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_ChkInputActionPerformed
        isForm();
    }//GEN-LAST:event_ChkInputActionPerformed

    private void JamKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_JamKeyPressed
        Valid.pindah(evt,Tanggal,Menit);
    }//GEN-LAST:event_JamKeyPressed

    private void MenitKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_MenitKeyPressed
        Valid.pindah(evt,Jam,Detik);
    }//GEN-LAST:event_MenitKeyPressed

    private void DetikKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_DetikKeyPressed
        Valid.pindah(evt,Menit,BtnPetugas);
    }//GEN-LAST:event_DetikKeyPressed

    private void BtnPetugasActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BtnPetugasActionPerformed
        if (petugas == null || !petugas.isDisplayable()) {
            petugas=new DlgCariPetugas(null,false);
            petugas.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
            petugas.addWindowListener(new WindowAdapter() {
                @Override
                public void windowClosed(WindowEvent e) {
                    if(petugas.getTable().getSelectedRow()!= -1){                   
                        KdPetugas.setText(petugas.getTable().getValueAt(petugas.getTable().getSelectedRow(),0).toString());
                        NmPetugas.setText(petugas.getTable().getValueAt(petugas.getTable().getSelectedRow(),1).toString());
                    }  
                    BtnPetugas.requestFocus();
                    petugas=null;
                }
            });

            petugas.setSize(internalFrame1.getWidth()-20,internalFrame1.getHeight()-20);
            petugas.setLocationRelativeTo(internalFrame1);
        }
        if (petugas == null) return;
        if (!petugas.isVisible()) {
            petugas.isCek();    
            petugas.emptTeks();
        }
        
        if (petugas.isVisible()) {
            petugas.toFront();
            return;
        }
        petugas.setVisible(true); 
    }//GEN-LAST:event_BtnPetugasActionPerformed

    private void BtnPetugasKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_BtnPetugasKeyPressed
        Valid.pindah(evt,Detik,Nyeri);
    }//GEN-LAST:event_BtnPetugasKeyPressed

    private void MnPenilaianUlangNyeriActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_MnPenilaianUlangNyeriActionPerformed
        if(tbObat.getSelectedRow()>-1){
            Map<String, Object> param = new HashMap<>();
            param.put("namars",akses.getnamars());
            param.put("alamatrs",akses.getalamatrs());
            param.put("kotars",akses.getkabupatenrs());
            param.put("propinsirs",akses.getpropinsirs());
            param.put("kontakrs",akses.getkontakrs());
            param.put("emailrs",akses.getemailrs());   
            param.put("logo",Sequel.cariGambar("select setting.logo from setting")); 
            param.put("nyeri",Sequel.cariGambar("select gambar.nyeri from gambar")); 
            Valid.MyReportqry("rptFormulirPenilaianUlangNyeri.jasper","report","::[ Formulir Pengkajian Ulang Nyeri ]::",
                    "select reg_periksa.no_rawat,pasien.no_rkm_medis,pasien.nm_pasien,pasien.jk,pasien.tgl_lahir,penilaian_ulang_nyeri.tanggal,"+
                    "penilaian_ulang_nyeri.nyeri,penilaian_ulang_nyeri.provokes,penilaian_ulang_nyeri.ket_provokes,penilaian_ulang_nyeri.quality,"+
                    "penilaian_ulang_nyeri.ket_quality,penilaian_ulang_nyeri.lokasi,penilaian_ulang_nyeri.menyebar,penilaian_ulang_nyeri.skala_nyeri,"+
                    "penilaian_ulang_nyeri.durasi,penilaian_ulang_nyeri.nyeri_hilang,penilaian_ulang_nyeri.ket_nyeri,penilaian_ulang_nyeri.nip,petugas.nama "+
                    "from penilaian_ulang_nyeri inner join reg_periksa on penilaian_ulang_nyeri.no_rawat=reg_periksa.no_rawat "+
                    "inner join pasien on reg_periksa.no_rkm_medis=pasien.no_rkm_medis "+
                    "inner join petugas on penilaian_ulang_nyeri.nip=petugas.nip where reg_periksa.no_rawat='"+tbObat.getValueAt(tbObat.getSelectedRow(),0).toString()+"'",param);
        }
    }//GEN-LAST:event_MnPenilaianUlangNyeriActionPerformed

    private void NyeriKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_NyeriKeyPressed
        Valid.pindah(evt,BtnPetugas,Provokes);
    }//GEN-LAST:event_NyeriKeyPressed

    private void ProvokesKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_ProvokesKeyPressed
        Valid.pindah(evt,Nyeri,KetProvokes);
    }//GEN-LAST:event_ProvokesKeyPressed

    private void KetProvokesKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_KetProvokesKeyPressed
        Valid.pindah(evt,Provokes,Quality);
    }//GEN-LAST:event_KetProvokesKeyPressed

    private void QualityKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_QualityKeyPressed
        Valid.pindah(evt,KetProvokes,KetQuality);
    }//GEN-LAST:event_QualityKeyPressed

    private void KetQualityKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_KetQualityKeyPressed
        Valid.pindah(evt,Quality,Lokasi);
    }//GEN-LAST:event_KetQualityKeyPressed

    private void LokasiKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_LokasiKeyPressed
        Valid.pindah(evt,KetQuality,Menyebar);
    }//GEN-LAST:event_LokasiKeyPressed

    private void MenyebarKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_MenyebarKeyPressed
        Valid.pindah(evt,Lokasi,SkalaNyeri);
    }//GEN-LAST:event_MenyebarKeyPressed

    private void SkalaNyeriKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_SkalaNyeriKeyPressed
        Valid.pindah(evt,Menyebar,Durasi);
    }//GEN-LAST:event_SkalaNyeriKeyPressed

    private void DurasiKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_DurasiKeyPressed
        Valid.pindah(evt,SkalaNyeri,NyeriHilang);
    }//GEN-LAST:event_DurasiKeyPressed

    private void NyeriHilangKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_NyeriHilangKeyPressed
        Valid.pindah(evt,Durasi,KetNyeri);
    }//GEN-LAST:event_NyeriHilangKeyPressed

    private void KetNyeriKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_KetNyeriKeyPressed
        Valid.pindah(evt,NyeriHilang,BtnSimpan);
    }//GEN-LAST:event_KetNyeriKeyPressed

    private void formWindowOpened(java.awt.event.WindowEvent evt) {//GEN-FIRST:event_formWindowOpened
        if(koneksiDB.CARICEPAT().equals("aktif")){
            TCari.getDocument().addDocumentListener(new javax.swing.event.DocumentListener(){
                @Override
                public void insertUpdate(DocumentEvent e) {
                    if(TCari.getText().length()>2){
                        runBackground(() ->tampil());
                    }
                }
                @Override
                public void removeUpdate(DocumentEvent e) {
                    if(TCari.getText().length()>2){
                        runBackground(() ->tampil());
                    }
                }
                @Override
                public void changedUpdate(DocumentEvent e) {
                    if(TCari.getText().length()>2){
                        runBackground(() ->tampil());
                    }
                }
            });
        }
    }//GEN-LAST:event_formWindowOpened

    private void SkalaNIPS1ItemStateChanged(java.awt.event.ItemEvent evt) {//GEN-FIRST:event_SkalaNIPS1ItemStateChanged
        NilaiNIPS1.setText(SkalaNIPS1.getSelectedIndex() + "");
        isNyeri();
    }//GEN-LAST:event_SkalaNIPS1ItemStateChanged

    private void SkalaNIPS1KeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_SkalaNIPS1KeyPressed
//        Valid.pindah(evt, SkalaNIPS2);
    }//GEN-LAST:event_SkalaNIPS1KeyPressed

    private void SkalaNIPS2ItemStateChanged(java.awt.event.ItemEvent evt) {//GEN-FIRST:event_SkalaNIPS2ItemStateChanged
        NilaiNIPS2.setText(SkalaNIPS2.getSelectedIndex() + "");
        isNyeri();
    }//GEN-LAST:event_SkalaNIPS2ItemStateChanged

    private void SkalaNIPS2KeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_SkalaNIPS2KeyPressed
        Valid.pindah(evt, SkalaNIPS1, SkalaNIPS3);
    }//GEN-LAST:event_SkalaNIPS2KeyPressed

    private void SkalaNIPS3ItemStateChanged(java.awt.event.ItemEvent evt) {//GEN-FIRST:event_SkalaNIPS3ItemStateChanged
        NilaiNIPS3.setText(SkalaNIPS3.getSelectedIndex() + "");
        isNyeri();
    }//GEN-LAST:event_SkalaNIPS3ItemStateChanged

    private void SkalaNIPS3KeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_SkalaNIPS3KeyPressed
        Valid.pindah(evt, SkalaNIPS2, SkalaNIPS4);
    }//GEN-LAST:event_SkalaNIPS3KeyPressed

    private void SkalaNIPS4ItemStateChanged(java.awt.event.ItemEvent evt) {//GEN-FIRST:event_SkalaNIPS4ItemStateChanged
        NilaiNIPS4.setText(SkalaNIPS4.getSelectedIndex() + "");
        isNyeri();
    }//GEN-LAST:event_SkalaNIPS4ItemStateChanged

    private void SkalaNIPS4KeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_SkalaNIPS4KeyPressed
        Valid.pindah(evt, SkalaNIPS3, SkalaNIPS5);
    }//GEN-LAST:event_SkalaNIPS4KeyPressed

    private void SkalaNIPS5ItemStateChanged(java.awt.event.ItemEvent evt) {//GEN-FIRST:event_SkalaNIPS5ItemStateChanged
        NilaiNIPS5.setText(SkalaNIPS5.getSelectedIndex() + "");
        isNyeri();
    }//GEN-LAST:event_SkalaNIPS5ItemStateChanged

    private void SkalaNIPS5KeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_SkalaNIPS5KeyPressed
//        Valid.pindah(evt, SkalaNIPS4);
    }//GEN-LAST:event_SkalaNIPS5KeyPressed

    private void SkalaFLACC1ItemStateChanged(java.awt.event.ItemEvent evt) {//GEN-FIRST:event_SkalaFLACC1ItemStateChanged
        NilaiFLACC1.setText(SkalaFLACC1.getSelectedIndex() + "");
        isNyeri2();
    }//GEN-LAST:event_SkalaFLACC1ItemStateChanged

    private void SkalaFLACC1KeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_SkalaFLACC1KeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_SkalaFLACC1KeyPressed

    private void SkalaFLACC2ItemStateChanged(java.awt.event.ItemEvent evt) {//GEN-FIRST:event_SkalaFLACC2ItemStateChanged
        NilaiFLACC2.setText(SkalaFLACC2.getSelectedIndex() + "");
        isNyeri2();
    }//GEN-LAST:event_SkalaFLACC2ItemStateChanged

    private void SkalaFLACC2KeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_SkalaFLACC2KeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_SkalaFLACC2KeyPressed

    private void SkalaFLACC3ItemStateChanged(java.awt.event.ItemEvent evt) {//GEN-FIRST:event_SkalaFLACC3ItemStateChanged
        NilaiFLACC3.setText(SkalaFLACC3.getSelectedIndex() + "");
        isNyeri2();
    }//GEN-LAST:event_SkalaFLACC3ItemStateChanged

    private void SkalaFLACC3KeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_SkalaFLACC3KeyPressed
       
    }//GEN-LAST:event_SkalaFLACC3KeyPressed

    private void SkalaFLACC4ItemStateChanged(java.awt.event.ItemEvent evt) {//GEN-FIRST:event_SkalaFLACC4ItemStateChanged
       NilaiFLACC4.setText(SkalaFLACC4.getSelectedIndex() + "");
        isNyeri2();
    }//GEN-LAST:event_SkalaFLACC4ItemStateChanged

    private void SkalaFLACC4KeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_SkalaFLACC4KeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_SkalaFLACC4KeyPressed

    private void SkalaFLACC5ItemStateChanged(java.awt.event.ItemEvent evt) {//GEN-FIRST:event_SkalaFLACC5ItemStateChanged
       NilaiFLACC5.setText(SkalaFLACC5.getSelectedIndex() + "");
        isNyeri2();
    }//GEN-LAST:event_SkalaFLACC5ItemStateChanged

    private void SkalaFLACC5KeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_SkalaFLACC5KeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_SkalaFLACC5KeyPressed

    private void NilaiFLACC2ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_NilaiFLACC2ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_NilaiFLACC2ActionPerformed

    private void NilaiFLACC5ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_NilaiFLACC5ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_NilaiFLACC5ActionPerformed

    private void SkalaNIPS4ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_SkalaNIPS4ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_SkalaNIPS4ActionPerformed

    private void MnNyeriBayiActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_MnNyeriBayiActionPerformed
       if(tbObat.getSelectedRow()>-1){
            Map<String, Object> param = new HashMap<>();
            param.put("namars",akses.getnamars());
            param.put("alamatrs",akses.getalamatrs());
            param.put("kotars",akses.getkabupatenrs());
            param.put("propinsirs",akses.getpropinsirs());
            param.put("kontakrs",akses.getkontakrs());
            param.put("emailrs",akses.getemailrs());   
            param.put("logo",Sequel.cariGambar("select setting.logo from setting")); 
            param.put("nyeri",Sequel.cariGambar("select gambar.nyeri from gambar")); 
            Valid.MyReportqry("rptFormulirPenilaianUlangNyeriBayi.jasper","report","::[ Formulir Pengkajian Ulang Nyeri ]::",
                    "select reg_periksa.no_rawat,pasien.no_rkm_medis,pasien.nm_pasien,pasien.jk,pasien.tgl_lahir,penilaian_ulang_nyeri.tanggal,"+
                    "penilaian_ulang_nyeri.skala_nips1,penilaian_ulang_nyeri.nilai_nips1,penilaian_ulang_nyeri.skala_nips2,penilaian_ulang_nyeri.nilai_nips2,"+
                    "penilaian_ulang_nyeri.skala_nips3,penilaian_ulang_nyeri.nilai_nips3,penilaian_ulang_nyeri.skala_nips4,penilaian_ulang_nyeri.nilai_nips4,"+
                    "penilaian_ulang_nyeri.skala_nips5,penilaian_ulang_nyeri.nilai_nips5,penilaian_ulang_nyeri.skala_nips_total,penilaian_ulang_nyeri.skala_nips_keterangan,penilaian_ulang_nyeri.nip,petugas.nama "+
                    "from penilaian_ulang_nyeri inner join reg_periksa on penilaian_ulang_nyeri.no_rawat=reg_periksa.no_rawat "+
                    "inner join pasien on reg_periksa.no_rkm_medis=pasien.no_rkm_medis "+
                    "inner join petugas on penilaian_ulang_nyeri.nip=petugas.nip where reg_periksa.no_rawat='"+tbObat.getValueAt(tbObat.getSelectedRow(),0).toString()+"'",param);
        }
    }//GEN-LAST:event_MnNyeriBayiActionPerformed

    private void MnNyeriAnakActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_MnNyeriAnakActionPerformed
       if(tbObat.getSelectedRow()>-1){
            Map<String, Object> param = new HashMap<>();
            param.put("namars",akses.getnamars());
            param.put("alamatrs",akses.getalamatrs());
            param.put("kotars",akses.getkabupatenrs());
            param.put("propinsirs",akses.getpropinsirs());
            param.put("kontakrs",akses.getkontakrs());
            param.put("emailrs",akses.getemailrs());   
            param.put("logo",Sequel.cariGambar("select setting.logo from setting")); 
            param.put("nyeri",Sequel.cariGambar("select gambar.nyeri from gambar")); 
            Valid.MyReportqry("rptFormulirPenilaianUlangNyeriAnak.jasper","report","::[ Formulir Pengkajian Ulang Nyeri ]::",
                    "select reg_periksa.no_rawat,pasien.no_rkm_medis,pasien.nm_pasien,pasien.jk,pasien.tgl_lahir,penilaian_ulang_nyeri.tanggal,"+
                    "penilaian_ulang_nyeri.skala_flacc1,penilaian_ulang_nyeri.nilai_flacc1,penilaian_ulang_nyeri.skala_flacc2,penilaian_ulang_nyeri.nilai_flacc2,"+
                    "penilaian_ulang_nyeri.skala_flacc3,penilaian_ulang_nyeri.nilai_flacc3,penilaian_ulang_nyeri.skala_flacc4,penilaian_ulang_nyeri.nilai_flacc4,"+
                    "penilaian_ulang_nyeri.skala_flacc5,penilaian_ulang_nyeri.nilai_flacc5,penilaian_ulang_nyeri.skala_flacc_total,penilaian_ulang_nyeri.skala_flacc_keterangan,penilaian_ulang_nyeri.nip,petugas.nama "+
                    "from penilaian_ulang_nyeri inner join reg_periksa on penilaian_ulang_nyeri.no_rawat=reg_periksa.no_rawat "+
                    "inner join pasien on reg_periksa.no_rkm_medis=pasien.no_rkm_medis "+
                    "inner join petugas on penilaian_ulang_nyeri.nip=petugas.nip where reg_periksa.no_rawat='"+tbObat.getValueAt(tbObat.getSelectedRow(),0).toString()+"'",param);
        }
    }//GEN-LAST:event_MnNyeriAnakActionPerformed

    private void CPOT1ItemStateChanged(java.awt.event.ItemEvent evt) {//GEN-FIRST:event_CPOT1ItemStateChanged
      NilaiCPOT1.setText((CPOT1.getSelectedIndex() + 1) + "");
      isNyeri3();
    }//GEN-LAST:event_CPOT1ItemStateChanged

    private void CPOT1KeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_CPOT1KeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_CPOT1KeyPressed

    private void NilaiCPOT2ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_NilaiCPOT2ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_NilaiCPOT2ActionPerformed

    private void CPOT2ItemStateChanged(java.awt.event.ItemEvent evt) {//GEN-FIRST:event_CPOT2ItemStateChanged
       NilaiCPOT2.setText((CPOT2.getSelectedIndex() + 1) + "");
       isNyeri3();
    }//GEN-LAST:event_CPOT2ItemStateChanged

    private void CPOT2KeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_CPOT2KeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_CPOT2KeyPressed

    private void CPOT3ItemStateChanged(java.awt.event.ItemEvent evt) {//GEN-FIRST:event_CPOT3ItemStateChanged
       NilaiCPOT3.setText((CPOT3.getSelectedIndex() + 1) + "");
       isNyeri3();
    }//GEN-LAST:event_CPOT3ItemStateChanged

    private void CPOT3KeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_CPOT3KeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_CPOT3KeyPressed

    private void CPOT4ItemStateChanged(java.awt.event.ItemEvent evt) {//GEN-FIRST:event_CPOT4ItemStateChanged
        NilaiCPOT4.setText((CPOT4.getSelectedIndex() + 1) + "");
        isNyeri3();
    }//GEN-LAST:event_CPOT4ItemStateChanged

    private void CPOT4KeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_CPOT4KeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_CPOT4KeyPressed

    private void NilaiCPOT5ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_NilaiCPOT5ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_NilaiCPOT5ActionPerformed

    private void CPOT5ItemStateChanged(java.awt.event.ItemEvent evt) {//GEN-FIRST:event_CPOT5ItemStateChanged
        NilaiCPOT5.setText((CPOT5.getSelectedIndex() + 1) + "");
        isNyeri3();
    }//GEN-LAST:event_CPOT5ItemStateChanged

    private void CPOT5KeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_CPOT5KeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_CPOT5KeyPressed

    private void CPOT1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_CPOT1ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_CPOT1ActionPerformed

    private void CPOT7ItemStateChanged(java.awt.event.ItemEvent evt) {//GEN-FIRST:event_CPOT7ItemStateChanged
        NilaiCPOT7.setText((CPOT7.getSelectedIndex() + 1) + "");
        isNyeri3();
    }//GEN-LAST:event_CPOT7ItemStateChanged

    private void CPOT7KeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_CPOT7KeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_CPOT7KeyPressed

    private void NilaiCPOT7ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_NilaiCPOT7ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_NilaiCPOT7ActionPerformed

    private void CPOT6ItemStateChanged(java.awt.event.ItemEvent evt) {//GEN-FIRST:event_CPOT6ItemStateChanged
       NilaiCPOT6.setText((CPOT6.getSelectedIndex() + 1) + "");
       isNyeri3();
    }//GEN-LAST:event_CPOT6ItemStateChanged

    private void CPOT6KeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_CPOT6KeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_CPOT6KeyPressed

    private void NilaiCPOT6ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_NilaiCPOT6ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_NilaiCPOT6ActionPerformed

    private void CPOT7ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_CPOT7ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_CPOT7ActionPerformed

    private void CPOT9ItemStateChanged(java.awt.event.ItemEvent evt) {//GEN-FIRST:event_CPOT9ItemStateChanged
       NilaiCPOT9.setText((CPOT9.getSelectedIndex() + 1) + "");
       isNyeri3();
    }//GEN-LAST:event_CPOT9ItemStateChanged

    private void CPOT9ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_CPOT9ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_CPOT9ActionPerformed

    private void CPOT9KeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_CPOT9KeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_CPOT9KeyPressed

    private void NilaiCPOT9ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_NilaiCPOT9ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_NilaiCPOT9ActionPerformed

    private void CPOT8ItemStateChanged(java.awt.event.ItemEvent evt) {//GEN-FIRST:event_CPOT8ItemStateChanged
        NilaiCPOT8.setText((CPOT8.getSelectedIndex() + 1) + "");
        isNyeri3();
    }//GEN-LAST:event_CPOT8ItemStateChanged

    private void CPOT8ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_CPOT8ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_CPOT8ActionPerformed

    private void CPOT8KeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_CPOT8KeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_CPOT8KeyPressed

    private void NilaiCPOT8ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_NilaiCPOT8ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_NilaiCPOT8ActionPerformed

    private void KeteranganCPOTActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_KeteranganCPOTActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_KeteranganCPOTActionPerformed

    private void SkalaFLACC1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_SkalaFLACC1ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_SkalaFLACC1ActionPerformed

    private void TotalFLACCActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_TotalFLACCActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_TotalFLACCActionPerformed

    private void MnNyeriPasienTidakSadarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_MnNyeriPasienTidakSadarActionPerformed
        if(tbObat.getSelectedRow()>-1){
            Map<String, Object> param = new HashMap<>();
            param.put("namars",akses.getnamars());
            param.put("alamatrs",akses.getalamatrs());
            param.put("kotars",akses.getkabupatenrs());
            param.put("propinsirs",akses.getpropinsirs());
            param.put("kontakrs",akses.getkontakrs());
            param.put("emailrs",akses.getemailrs());   
            param.put("logo",Sequel.cariGambar("select setting.logo from setting")); 
            param.put("nyeri",Sequel.cariGambar("select gambar.nyeri from gambar")); 
            Valid.MyReportqry("rptFormulirPenilaianUlangNyeriTidakSadar.jasper", "report", "::[ Formulir Pengkajian Ulang Nyeri ]::",
                    "select reg_periksa.no_rawat,pasien.no_rkm_medis,pasien.nm_pasien,pasien.jk,pasien.tgl_lahir,penilaian_ulang_nyeri.tanggal,"
                    + "penilaian_ulang_nyeri.nyeri,penilaian_ulang_nyeri.cpot1,penilaian_ulang_nyeri.nilai_cpot1,penilaian_ulang_nyeri.cpot2,"
                    + "penilaian_ulang_nyeri.nilai_cpot2,penilaian_ulang_nyeri.cpot3,penilaian_ulang_nyeri.nilai_cpot3,penilaian_ulang_nyeri.cpot4,"
                    + "penilaian_ulang_nyeri.nilai_cpot4,penilaian_ulang_nyeri.cpot5,penilaian_ulang_nyeri.nilai_cpot5,penilaian_ulang_nyeri.cpot6,penilaian_ulang_nyeri.nilai_cpot6,"
                    + "penilaian_ulang_nyeri.cpot7,penilaian_ulang_nyeri.nilai_cpot7,penilaian_ulang_nyeri.cpot8,penilaian_ulang_nyeri.nilai_cpot8,penilaian_ulang_nyeri.cpot9,"
                    + "penilaian_ulang_nyeri.nilai_cpot9,penilaian_ulang_nyeri.cpot_total,penilaian_ulang_nyeri.cpot_keterangan,"
                    + "penilaian_ulang_nyeri.nip,petugas.nama "
                    + "from penilaian_ulang_nyeri inner join reg_periksa on penilaian_ulang_nyeri.no_rawat=reg_periksa.no_rawat "
                    + "inner join pasien on reg_periksa.no_rkm_medis=pasien.no_rkm_medis "
                    +"inner join petugas on penilaian_ulang_nyeri.nip=petugas.nip where reg_periksa.no_rawat='"+tbObat.getValueAt(tbObat.getSelectedRow(), 0).toString() + "'",param
        
    );
        }
    }//GEN-LAST:event_MnNyeriPasienTidakSadarActionPerformed

    /**
    * @param args the command line arguments
    */
    public static void main(String args[]) {
        java.awt.EventQueue.invokeLater(() -> {
            RMPenilaianUlangNyeri dialog = new RMPenilaianUlangNyeri(new javax.swing.JFrame(), true);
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
    private widget.Button BtnBatal;
    private widget.Button BtnCari;
    private widget.Button BtnEdit;
    private widget.Button BtnHapus;
    private widget.Button BtnKeluar;
    private widget.Button BtnPetugas;
    private widget.Button BtnPrint;
    private widget.Button BtnSimpan;
    private widget.ComboBox CPOT1;
    private widget.ComboBox CPOT2;
    private widget.ComboBox CPOT3;
    private widget.ComboBox CPOT4;
    private widget.ComboBox CPOT5;
    private widget.ComboBox CPOT6;
    private widget.ComboBox CPOT7;
    private widget.ComboBox CPOT8;
    private widget.ComboBox CPOT9;
    private widget.CekBox ChkInput;
    private widget.CekBox ChkKejadian;
    private widget.Tanggal DTPCari1;
    private widget.Tanggal DTPCari2;
    private widget.ComboBox Detik;
    private widget.TextBox Durasi;
    private widget.PanelBiasa FormInput;
    private widget.TextBox JK;
    private widget.ComboBox Jam;
    private widget.TextBox KdPetugas;
    private widget.TextBox KetNyeri;
    private widget.TextBox KetProvokes;
    private widget.TextBox KetQuality;
    private widget.TextBox KeteranganCPOT;
    private widget.TextBox KeteranganFLACC;
    private widget.TextBox KeteranganPenilaianNyeri;
    private widget.Label LCount;
    private widget.TextBox Lokasi;
    private widget.ComboBox Menit;
    private widget.ComboBox Menyebar;
    private javax.swing.JMenuItem MnNyeriAnak;
    private javax.swing.JMenuItem MnNyeriBayi;
    private javax.swing.JMenuItem MnNyeriPasienTidakSadar;
    private javax.swing.JMenuItem MnPenilaianUlangNyeri;
    private widget.TextBox NilaiCPOT1;
    private widget.TextBox NilaiCPOT2;
    private widget.TextBox NilaiCPOT3;
    private widget.TextBox NilaiCPOT4;
    private widget.TextBox NilaiCPOT5;
    private widget.TextBox NilaiCPOT6;
    private widget.TextBox NilaiCPOT7;
    private widget.TextBox NilaiCPOT8;
    private widget.TextBox NilaiCPOT9;
    private widget.TextBox NilaiFLACC1;
    private widget.TextBox NilaiFLACC2;
    private widget.TextBox NilaiFLACC3;
    private widget.TextBox NilaiFLACC4;
    private widget.TextBox NilaiFLACC5;
    private widget.TextBox NilaiNIPS1;
    private widget.TextBox NilaiNIPS2;
    private widget.TextBox NilaiNIPS3;
    private widget.TextBox NilaiNIPS4;
    private widget.TextBox NilaiNIPS5;
    private widget.TextBox NmPetugas;
    private widget.ComboBox Nyeri;
    private widget.ComboBox NyeriHilang;
    private javax.swing.JPanel PanelInput;
    private usu.widget.glass.PanelGlass PanelWall;
    private widget.ComboBox Provokes;
    private widget.ComboBox Quality;
    private widget.ScrollPane Scroll;
    private widget.ComboBox SkalaFLACC1;
    private widget.ComboBox SkalaFLACC2;
    private widget.ComboBox SkalaFLACC3;
    private widget.ComboBox SkalaFLACC4;
    private widget.ComboBox SkalaFLACC5;
    private widget.ComboBox SkalaNIPS1;
    private widget.ComboBox SkalaNIPS2;
    private widget.ComboBox SkalaNIPS3;
    private widget.ComboBox SkalaNIPS4;
    private widget.ComboBox SkalaNIPS5;
    private widget.ComboBox SkalaNyeri;
    private widget.TextBox TCari;
    private widget.TextBox TNoRM;
    private widget.TextBox TNoRw;
    private widget.TextBox TPasien;
    private widget.Tanggal Tanggal;
    private widget.TextBox TglLahir;
    private widget.Label TingkatResiko2;
    private widget.Label TingkatResiko3;
    private widget.Label TingkatResiko4;
    private widget.TextBox TotalCPOT;
    private widget.TextBox TotalFLACC;
    private widget.TextBox TotalNIPS;
    private widget.InternalFrame internalFrame1;
    private widget.Label jLabel16;
    private widget.Label jLabel18;
    private widget.Label jLabel19;
    private widget.Label jLabel21;
    private widget.Label jLabel251;
    private widget.Label jLabel252;
    private widget.Label jLabel253;
    private widget.Label jLabel254;
    private widget.Label jLabel255;
    private widget.Label jLabel256;
    private widget.Label jLabel257;
    private widget.Label jLabel258;
    private widget.Label jLabel259;
    private widget.Label jLabel260;
    private widget.Label jLabel261;
    private widget.Label jLabel262;
    private widget.Label jLabel263;
    private widget.Label jLabel264;
    private widget.Label jLabel265;
    private widget.Label jLabel266;
    private widget.Label jLabel267;
    private widget.Label jLabel268;
    private widget.Label jLabel269;
    private widget.Label jLabel270;
    private widget.Label jLabel271;
    private widget.Label jLabel272;
    private widget.Label jLabel273;
    private widget.Label jLabel274;
    private widget.Label jLabel275;
    private widget.Label jLabel276;
    private widget.Label jLabel277;
    private widget.Label jLabel278;
    private widget.Label jLabel279;
    private widget.Label jLabel4;
    private widget.Label jLabel6;
    private widget.Label jLabel67;
    private widget.Label jLabel7;
    private widget.Label jLabel8;
    private widget.Label jLabel80;
    private widget.Label jLabel81;
    private widget.Label jLabel82;
    private widget.Label jLabel83;
    private widget.Label jLabel84;
    private widget.Label jLabel85;
    private widget.Label jLabel86;
    private widget.Label jLabel87;
    private widget.Label jLabel88;
    private widget.Label jLabel89;
    private widget.Label jLabel90;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JPopupMenu jPopupMenu1;
    private javax.swing.JSeparator jSeparator2;
    private javax.swing.JSeparator jSeparator9;
    private widget.panelisi panelGlass8;
    private widget.panelisi panelGlass9;
    private widget.ScrollPane scrollInput;
    private widget.Table tbObat;
    // End of variables declaration//GEN-END:variables
    
    public void tampil() {
        Valid.tabelKosong(tabMode);
        try{
            if(TCari.getText().toString().trim().equals("")){
                ps=koneksi.prepareStatement(
                        "select reg_periksa.no_rawat,pasien.no_rkm_medis,pasien.nm_pasien,pasien.jk,pasien.tgl_lahir,penilaian_ulang_nyeri.tanggal,"
                        + "penilaian_ulang_nyeri.nyeri,penilaian_ulang_nyeri.provokes,penilaian_ulang_nyeri.ket_provokes,penilaian_ulang_nyeri.quality,"
                        + "penilaian_ulang_nyeri.ket_quality,penilaian_ulang_nyeri.lokasi,penilaian_ulang_nyeri.menyebar,penilaian_ulang_nyeri.skala_nyeri,"
                        + "penilaian_ulang_nyeri.durasi,penilaian_ulang_nyeri.nyeri_hilang,penilaian_ulang_nyeri.ket_nyeri,penilaian_ulang_nyeri.skala_nips1,"
                        + "penilaian_ulang_nyeri.nilai_nips1,penilaian_ulang_nyeri.skala_nips2,penilaian_ulang_nyeri.nilai_nips2,penilaian_ulang_nyeri.skala_nips3,"
                        + "penilaian_ulang_nyeri.nilai_nips3,penilaian_ulang_nyeri.skala_nips4,penilaian_ulang_nyeri.nilai_nips4,penilaian_ulang_nyeri.skala_nips5,"
                        + "penilaian_ulang_nyeri.nilai_nips5,penilaian_ulang_nyeri.skala_nips_total,penilaian_ulang_nyeri.skala_nips_keterangan,penilaian_ulang_nyeri.skala_flacc1,"
                        + "penilaian_ulang_nyeri.nilai_flacc1,penilaian_ulang_nyeri.skala_flacc2,penilaian_ulang_nyeri.nilai_flacc2,penilaian_ulang_nyeri.skala_flacc3,"
                        + "penilaian_ulang_nyeri.nilai_flacc3,penilaian_ulang_nyeri.skala_flacc4,penilaian_ulang_nyeri.nilai_flacc4,penilaian_ulang_nyeri.skala_flacc5,"
                        + "penilaian_ulang_nyeri.nilai_flacc5,penilaian_ulang_nyeri.skala_flacc_total,penilaian_ulang_nyeri.skala_flacc_keterangan,"
                        + "penilaian_ulang_nyeri.cpot1,penilaian_ulang_nyeri.nilai_cpot1,penilaian_ulang_nyeri.cpot2,penilaian_ulang_nyeri.nilai_cpot2,penilaian_ulang_nyeri.cpot3,"
                        + "penilaian_ulang_nyeri.nilai_cpot3,penilaian_ulang_nyeri.cpot4,penilaian_ulang_nyeri.nilai_cpot4,penilaian_ulang_nyeri.cpot5,"
                        + "penilaian_ulang_nyeri.nilai_cpot5,penilaian_ulang_nyeri.cpot6,penilaian_ulang_nyeri.nilai_cpot6,penilaian_ulang_nyeri.cpot7,penilaian_ulang_nyeri.nilai_cpot7,"
                        + "penilaian_ulang_nyeri.cpot8,penilaian_ulang_nyeri.nilai_cpot8,penilaian_ulang_nyeri.cpot9,penilaian_ulang_nyeri.nilai_cpot9,penilaian_ulang_nyeri.cpot_total,penilaian_ulang_nyeri.cpot_keterangan,penilaian_ulang_nyeri.nip,petugas.nama "
                        + "from penilaian_ulang_nyeri inner join reg_periksa on penilaian_ulang_nyeri.no_rawat=reg_periksa.no_rawat "
                        + "inner join pasien on reg_periksa.no_rkm_medis=pasien.no_rkm_medis "
                        + "inner join petugas on penilaian_ulang_nyeri.nip=petugas.nip where "
                        + "penilaian_ulang_nyeri.tanggal between ? and ? order by penilaian_ulang_nyeri.tanggal");
            }else{
                ps=koneksi.prepareStatement(
                        "select reg_periksa.no_rawat,pasien.no_rkm_medis,pasien.nm_pasien,pasien.jk,pasien.tgl_lahir,penilaian_ulang_nyeri.tanggal,"
                        + "penilaian_ulang_nyeri.nyeri,penilaian_ulang_nyeri.provokes,penilaian_ulang_nyeri.ket_provokes,penilaian_ulang_nyeri.quality,"
                        + "penilaian_ulang_nyeri.ket_quality,penilaian_ulang_nyeri.lokasi,penilaian_ulang_nyeri.menyebar,penilaian_ulang_nyeri.skala_nyeri,"
                        + "penilaian_ulang_nyeri.durasi,penilaian_ulang_nyeri.nyeri_hilang,penilaian_ulang_nyeri.ket_nyeri,penilaian_ulang_nyeri.skala_nips1,"
                        + "penilaian_ulang_nyeri.nilai_nips1,penilaian_ulang_nyeri.skala_nips2,penilaian_ulang_nyeri.nilai_nips2,penilaian_ulang_nyeri.skala_nips3,"
                        + "penilaian_ulang_nyeri.nilai_nips3,penilaian_ulang_nyeri.skala_nips4,penilaian_ulang_nyeri.nilai_nips4,penilaian_ulang_nyeri.skala_nips5,"
                        + "penilaian_ulang_nyeri.nilai_nips5,penilaian_ulang_nyeri.skala_nips_total,penilaian_ulang_nyeri.skala_nips_keterangan,penilaian_ulang_nyeri.skala_flacc1,"
                        + "penilaian_ulang_nyeri.nilai_flacc1,penilaian_ulang_nyeri.skala_flacc2,penilaian_ulang_nyeri.nilai_flacc2,penilaian_ulang_nyeri.skala_flacc3,"
                        + "penilaian_ulang_nyeri.nilai_flacc3,penilaian_ulang_nyeri.skala_flacc4,penilaian_ulang_nyeri.nilai_flacc4,penilaian_ulang_nyeri.skala_flacc5,"
                        + "penilaian_ulang_nyeri.nilai_flacc5,penilaian_ulang_nyeri.skala_flacc_total,penilaian_ulang_nyeri.skala_flacc_keterangan,"
                        + "penilaian_ulang_nyeri.cpot1,penilaian_ulang_nyeri.nilai_cpot1,penilaian_ulang_nyeri.cpot2,penilaian_ulang_nyeri.nilai_cpot2,penilaian_ulang_nyeri.cpot3,"
                        + "penilaian_ulang_nyeri.nilai_cpot3,penilaian_ulang_nyeri.cpot4,penilaian_ulang_nyeri.nilai_cpot4,penilaian_ulang_nyeri.cpot5,"
                        + "penilaian_ulang_nyeri.nilai_cpot5,penilaian_ulang_nyeri.cpot6,penilaian_ulang_nyeri.nilai_cpot6,penilaian_ulang_nyeri.cpot7,penilaian_ulang_nyeri.nilai_cpot7,"
                        + "penilaian_ulang_nyeri.cpot8,penilaian_ulang_nyeri.nilai_cpot8,penilaian_ulang_nyeri.cpot9,penilaian_ulang_nyeri.nilai_cpot9,penilaian_ulang_nyeri.cpot_total,penilaian_ulang_nyeri.cpot_keterangan,"
                        + "penilaian_ulang_nyeri.nip,petugas.nama "
                        + "from penilaian_ulang_nyeri inner join reg_periksa on penilaian_ulang_nyeri.no_rawat=reg_periksa.no_rawat "
                        + "inner join pasien on reg_periksa.no_rkm_medis=pasien.no_rkm_medis "
                        + "inner join petugas on penilaian_ulang_nyeri.nip=petugas.nip where "
                        + "penilaian_ulang_nyeri.tanggal between ? and ? and (reg_periksa.no_rawat like ? or pasien.no_rkm_medis like ? or pasien.nm_pasien like ? or penilaian_ulang_nyeri.nip like ? or petugas.nama like ?) "
                        + "order by penilaian_ulang_nyeri.tanggal ");
            }
                
            try {
                if(TCari.getText().toString().trim().equals("")){
                    ps.setString(1,Valid.SetTgl(DTPCari1.getSelectedItem()+"")+" 00:00:00");
                    ps.setString(2,Valid.SetTgl(DTPCari2.getSelectedItem()+"")+" 23:59:59");
                }else{
                    ps.setString(1,Valid.SetTgl(DTPCari1.getSelectedItem()+"")+" 00:00:00");
                    ps.setString(2,Valid.SetTgl(DTPCari2.getSelectedItem()+"")+" 23:59:59");
                    ps.setString(3,"%"+TCari.getText()+"%");
                    ps.setString(4,"%"+TCari.getText()+"%");
                    ps.setString(5,"%"+TCari.getText()+"%");
                    ps.setString(6,"%"+TCari.getText()+"%");
                    ps.setString(7,"%"+TCari.getText()+"%");
                }
                    
                rs=ps.executeQuery();
                while(rs.next()){
                    tabMode.addRow(new Object[]{
                        rs.getString("no_rawat"),rs.getString("no_rkm_medis"),rs.getString("nm_pasien"),rs.getDate("tgl_lahir"),rs.getString("jk"),rs.getString("tanggal"),
                        rs.getString("nyeri"),rs.getString("provokes"),rs.getString("ket_provokes"),rs.getString("quality"),rs.getString("ket_quality"),rs.getString("lokasi"),
                        rs.getString("menyebar"),rs.getString("skala_nyeri"),rs.getString("durasi"),rs.getString("nyeri_hilang"),rs.getString("ket_nyeri"),
                        rs.getString("skala_nips1"),rs.getString("nilai_nips1"),rs.getString("skala_nips2"),rs.getString("nilai_nips2"),rs.getString("skala_nips3"),rs.getString("nilai_nips3"),
                        rs.getString("skala_nips4"),rs.getString("nilai_nips4"),rs.getString("skala_nips5"),rs.getString("nilai_nips5"),rs.getString("skala_nips_total"),rs.getString("skala_nips_keterangan"),
                        rs.getString("skala_flacc1"),rs.getString("nilai_flacc1"),rs.getString("skala_flacc2"),rs.getString("nilai_flacc2"),rs.getString("skala_flacc3"),rs.getString("nilai_flacc3"),
                        rs.getString("skala_flacc4"),rs.getString("nilai_flacc4"),rs.getString("skala_flacc5"),rs.getString("nilai_flacc5"),rs.getString("skala_flacc_total"),rs.getString("skala_flacc_keterangan"),rs.getString("cpot1"),rs.getString("nilai_cpot1"),rs.getString("cpot2"),rs.getString("nilai_cpot2"),rs.getString("cpot3"),rs.getString("nilai_cpot3"),
                        rs.getString("cpot4"),rs.getString("nilai_cpot4"),rs.getString("cpot5"),rs.getString("nilai_cpot5"),rs.getString("cpot6"),rs.getString("nilai_cpot6"),rs.getString("cpot7"),rs.getString("nilai_cpot7"),rs.getString("cpot8"),rs.getString("nilai_cpot8"),rs.getString("cpot9"),rs.getString("nilai_cpot9"),rs.getString("cpot_total"),rs.getString("cpot_keterangan"),rs.getString("nip"),rs.getString("nama")
                    });
                }
            } catch (Exception e) {
                System.out.println("Notif : "+e);
            } finally{
                if(rs!=null){
                    rs.close();
                }
                if(ps!=null){
                    ps.close();
                }
            }
        }catch(SQLException e){
            System.out.println("Notifikasi : "+e);
        }
        LCount.setText(""+tabMode.getRowCount());
    }
    
    public void emptTeks() {
        Tanggal.setDate(new Date());
        Nyeri.setSelectedIndex(0);
        Provokes.setSelectedIndex(0);
        KetProvokes.setText("");
        Quality.setSelectedIndex(0);
        KetQuality.setText("");
        Lokasi.setText("");
        Menyebar.setSelectedIndex(0);
        SkalaNyeri.setSelectedIndex(0);
        Durasi.setText("");
        NyeriHilang.setSelectedIndex(0);
        KetNyeri.setText("");
        Nyeri.requestFocus();
    } 

    private void getData() {
        if(tbObat.getSelectedRow()!= -1){
            TNoRw.setText(tbObat.getValueAt(tbObat.getSelectedRow(),0).toString()); 
            TNoRM.setText(tbObat.getValueAt(tbObat.getSelectedRow(),1).toString());
            TPasien.setText(tbObat.getValueAt(tbObat.getSelectedRow(),2).toString());
            TglLahir.setText(tbObat.getValueAt(tbObat.getSelectedRow(),3).toString());
            JK.setText(tbObat.getValueAt(tbObat.getSelectedRow(),4).toString());
            Nyeri.setSelectedItem(tbObat.getValueAt(tbObat.getSelectedRow(),6).toString());
            Provokes.setSelectedItem(tbObat.getValueAt(tbObat.getSelectedRow(),7).toString());
            KetProvokes.setText(tbObat.getValueAt(tbObat.getSelectedRow(),8).toString());
            Quality.setSelectedItem(tbObat.getValueAt(tbObat.getSelectedRow(),9).toString());
            KetQuality.setText(tbObat.getValueAt(tbObat.getSelectedRow(),10).toString());
            Lokasi.setText(tbObat.getValueAt(tbObat.getSelectedRow(),11).toString());
            Menyebar.setSelectedItem(tbObat.getValueAt(tbObat.getSelectedRow(),12).toString());
            SkalaNyeri.setSelectedItem(tbObat.getValueAt(tbObat.getSelectedRow(),13).toString());
            Durasi.setText(tbObat.getValueAt(tbObat.getSelectedRow(),14).toString());
            NyeriHilang.setSelectedItem(tbObat.getValueAt(tbObat.getSelectedRow(),15).toString());
            KetNyeri.setText(tbObat.getValueAt(tbObat.getSelectedRow(),16).toString());
            SkalaNIPS1.setSelectedItem(tbObat.getValueAt(tbObat.getSelectedRow(),17).toString());
            NilaiNIPS1.setText(tbObat.getValueAt(tbObat.getSelectedRow(),18).toString());
            SkalaNIPS2.setSelectedItem(tbObat.getValueAt(tbObat.getSelectedRow(),19).toString());
            NilaiNIPS2.setText(tbObat.getValueAt(tbObat.getSelectedRow(),20).toString());
            SkalaNIPS3.setSelectedItem(tbObat.getValueAt(tbObat.getSelectedRow(),21).toString());
            NilaiNIPS3.setText(tbObat.getValueAt(tbObat.getSelectedRow(),22).toString());
            SkalaNIPS4.setSelectedItem(tbObat.getValueAt(tbObat.getSelectedRow(),23).toString());
            NilaiNIPS4.setText(tbObat.getValueAt(tbObat.getSelectedRow(),24).toString());
            SkalaNIPS5.setSelectedItem(tbObat.getValueAt(tbObat.getSelectedRow(),25).toString());
            NilaiNIPS5.setText(tbObat.getValueAt(tbObat.getSelectedRow(),26).toString());
            TotalNIPS.setText(tbObat.getValueAt(tbObat.getSelectedRow(),27).toString());
            KeteranganPenilaianNyeri.setText(tbObat.getValueAt(tbObat.getSelectedRow(),28).toString());
            SkalaFLACC1.setSelectedItem(tbObat.getValueAt(tbObat.getSelectedRow(),29).toString());
            NilaiFLACC1.setText(tbObat.getValueAt(tbObat.getSelectedRow(),30).toString());
            SkalaFLACC2.setSelectedItem(tbObat.getValueAt(tbObat.getSelectedRow(),31).toString());
            NilaiFLACC2.setText(tbObat.getValueAt(tbObat.getSelectedRow(),32).toString());
            SkalaFLACC3.setSelectedItem(tbObat.getValueAt(tbObat.getSelectedRow(),33).toString());
            NilaiFLACC3.setText(tbObat.getValueAt(tbObat.getSelectedRow(),34).toString());
            SkalaFLACC4.setSelectedItem(tbObat.getValueAt(tbObat.getSelectedRow(),35).toString());
            NilaiFLACC4.setText(tbObat.getValueAt(tbObat.getSelectedRow(),36).toString());
            SkalaFLACC5.setSelectedItem(tbObat.getValueAt(tbObat.getSelectedRow(),37).toString());
            NilaiFLACC5.setText(tbObat.getValueAt(tbObat.getSelectedRow(),38).toString());
            TotalFLACC.setText(tbObat.getValueAt(tbObat.getSelectedRow(),39).toString());
            KeteranganFLACC.setText(tbObat.getValueAt(tbObat.getSelectedRow(),40).toString());
            CPOT1.setSelectedItem(tbObat.getValueAt(tbObat.getSelectedRow(),41).toString());
            NilaiCPOT1.setText(tbObat.getValueAt(tbObat.getSelectedRow(),42).toString());
            CPOT2.setSelectedItem(tbObat.getValueAt(tbObat.getSelectedRow(),43).toString());
            NilaiCPOT2.setText(tbObat.getValueAt(tbObat.getSelectedRow(),44).toString());
            CPOT3.setSelectedItem(tbObat.getValueAt(tbObat.getSelectedRow(),45).toString());
            NilaiCPOT3.setText(tbObat.getValueAt(tbObat.getSelectedRow(),46).toString());
            CPOT4.setSelectedItem(tbObat.getValueAt(tbObat.getSelectedRow(),47).toString());
            NilaiCPOT4.setText(tbObat.getValueAt(tbObat.getSelectedRow(),48).toString());
            CPOT5.setSelectedItem(tbObat.getValueAt(tbObat.getSelectedRow(),49).toString());
            NilaiCPOT5.setText(tbObat.getValueAt(tbObat.getSelectedRow(),50).toString());
            CPOT6.setSelectedItem(tbObat.getValueAt(tbObat.getSelectedRow(),51).toString());
            NilaiCPOT6.setText(tbObat.getValueAt(tbObat.getSelectedRow(),52).toString());
            CPOT7.setSelectedItem(tbObat.getValueAt(tbObat.getSelectedRow(),53).toString());
            NilaiCPOT7.setText(tbObat.getValueAt(tbObat.getSelectedRow(),54).toString());
            CPOT8.setSelectedItem(tbObat.getValueAt(tbObat.getSelectedRow(),55).toString());
            NilaiCPOT8.setText(tbObat.getValueAt(tbObat.getSelectedRow(),56).toString());
            CPOT9.setSelectedItem(tbObat.getValueAt(tbObat.getSelectedRow(),57).toString());
            NilaiCPOT9.setText(tbObat.getValueAt(tbObat.getSelectedRow(),58).toString());
            TotalCPOT.setText(tbObat.getValueAt(tbObat.getSelectedRow(),59).toString());
            KeteranganCPOT.setText(tbObat.getValueAt(tbObat.getSelectedRow(),60).toString());
            Jam.setSelectedItem(tbObat.getValueAt(tbObat.getSelectedRow(),5).toString().substring(11,13));
            Menit.setSelectedItem(tbObat.getValueAt(tbObat.getSelectedRow(),5).toString().substring(14,16));
            Detik.setSelectedItem(tbObat.getValueAt(tbObat.getSelectedRow(),5).toString().substring(17,19));
            Valid.SetTgl(Tanggal,tbObat.getValueAt(tbObat.getSelectedRow(),5).toString());
        }
    }
    private void isRawat() {
         Sequel.cariIsi("select reg_periksa.no_rkm_medis from reg_periksa where reg_periksa.no_rawat='"+TNoRw.getText()+"' ",TNoRM);
    }

    private void isPsien() {
        try {
            ps=koneksi.prepareStatement("select pasien.nm_pasien,pasien.jk,date_format(pasien.tgl_lahir,'%d-%m-%Y') as lahir from pasien where pasien.no_rkm_medis=?");
            try {
                ps.setString(1,TNoRM.getText());
                rs=ps.executeQuery();
                if(rs.next()){
                    TPasien.setText(rs.getString("nm_pasien"));
                    JK.setText(rs.getString("jk"));
                    TglLahir.setText(rs.getString("lahir"));
                }
            } catch (Exception e) {
                System.out.println("Notif : "+e);
            }finally {
                if(rs!=null){
                    rs.close();
                }
                if(ps!=null){
                    ps.close();
                }
            }
        } catch (Exception e) {
            System.out.println("Notif : "+e);
        }
    }
    
    public void setNoRm(String norwt, Date tgl2) {
        TNoRw.setText(norwt);
        TCari.setText(norwt);
        Sequel.cariIsi("select reg_periksa.tgl_registrasi from reg_periksa where reg_periksa.no_rawat='"+norwt+"'", DTPCari1);
        DTPCari2.setDate(tgl2);
        isRawat();
        isPsien();
        ChkInput.setSelected(true);
        isForm();
    }
    
    private void isForm(){
        if(ChkInput.isSelected()==true){
            ChkInput.setVisible(false);
            PanelInput.setPreferredSize(new Dimension(WIDTH,281));
            FormInput.setVisible(true);      
            ChkInput.setVisible(true);
        }else if(ChkInput.isSelected()==false){           
            ChkInput.setVisible(false);            
            PanelInput.setPreferredSize(new Dimension(WIDTH,20));
            FormInput.setVisible(false);      
            ChkInput.setVisible(true);
        }
    }
    
    public void isCek(){
        BtnSimpan.setEnabled(akses.getpenilaian_ulang_nyeri());
        BtnHapus.setEnabled(akses.getpenilaian_ulang_nyeri());
        BtnEdit.setEnabled(akses.getpenilaian_ulang_nyeri());
        BtnPrint.setEnabled(akses.getpenilaian_ulang_nyeri()); 
        if(akses.getjml2()>=1){
            KdPetugas.setEditable(false);
            BtnPetugas.setEnabled(false);
            KdPetugas.setText(akses.getkode());
            NmPetugas.setText(Sequel.CariPetugas(KdPetugas.getText()));
            if(NmPetugas.getText().equals("")){
                KdPetugas.setText("");
                JOptionPane.showMessageDialog(null,"User login bukan petugas...!!");
            }
        }            
    }
    
     private void isNyeri() {
        try {
            TotalNIPS.setText((Integer.parseInt(NilaiNIPS1.getText()) + Integer.parseInt(NilaiNIPS2.getText()) + Integer.parseInt(NilaiNIPS3.getText()) + Integer.parseInt(NilaiNIPS4.getText()) + Integer.parseInt(NilaiNIPS5.getText())) + "");
            if (Integer.parseInt(TotalNIPS.getText()) == 0) {
                KeteranganPenilaianNyeri.setText("0 : Tidak Nyeri");
            } else if ((Integer.parseInt(TotalNIPS.getText()) == 1) || (Integer.parseInt(TotalNIPS.getText()) == 2)) {
                KeteranganPenilaianNyeri.setText("1-2 : Nyeri Ringan");
            } else if ((Integer.parseInt(TotalNIPS.getText()) == 3) || (Integer.parseInt(TotalNIPS.getText()) == 4)) {
                KeteranganPenilaianNyeri.setText("3-4 : Nyeri Sedang");
            } else if (Integer.parseInt(TotalNIPS.getText()) > 4) {
                KeteranganPenilaianNyeri.setText("> 4 : Nyeri Hebat");
            }
        } catch (Exception e) {
            TotalNIPS.setText("0");
            KeteranganPenilaianNyeri.setText("0 : Tidak Nyeri");
        }
    }
     
     private void isNyeri2() {
        try {
            TotalFLACC.setText((Integer.parseInt(NilaiFLACC1.getText()) + Integer.parseInt(NilaiFLACC2.getText()) + Integer.parseInt(NilaiFLACC3.getText()) + Integer.parseInt(NilaiFLACC4.getText()) + Integer.parseInt(NilaiFLACC5.getText())) + "");
            if (Integer.parseInt(TotalFLACC.getText()) == 0) {
                KeteranganFLACC.setText("0 : Tidak Nyeri");
            } else if ((Integer.parseInt(TotalFLACC.getText()) == 1) || (Integer.parseInt(TotalFLACC.getText()) == 3)) {
                KeteranganFLACC.setText("1-3 : Nyeri Ringan");
            } else if ((Integer.parseInt(TotalFLACC.getText()) == 4) || (Integer.parseInt(TotalFLACC.getText()) == 6)) {
                KeteranganFLACC.setText("4-6 : Nyeri Sedang");
            } else if (Integer.parseInt(TotalFLACC.getText()) > 4) {
                KeteranganFLACC.setText("> 4 : Nyeri Hebat");
            }
        } catch (Exception e) {
            TotalFLACC.setText("0");
            KeteranganFLACC.setText("0 : Tidak Nyeri");
        }
    }
     private void isNyeri3() {
        try {
            TotalCPOT.setText((Integer.parseInt(NilaiCPOT1.getText()) + Integer.parseInt(NilaiCPOT2.getText()) + Integer.parseInt(NilaiCPOT3.getText()) + Integer.parseInt(NilaiCPOT4.getText()) + Integer.parseInt(NilaiCPOT5.getText())+ Integer.parseInt(NilaiCPOT6.getText())+ Integer.parseInt(NilaiCPOT7.getText())+ Integer.parseInt(NilaiCPOT8.getText())+ Integer.parseInt(NilaiCPOT9.getText())) + "");
        } catch (Exception e) {
            TotalCPOT.setText("0");
        }
    }
     
     
     

    private void jam(){
        ActionListener taskPerformer = new ActionListener(){
            private int nilai_jam;
            private int nilai_menit;
            private int nilai_detik;
            public void actionPerformed(ActionEvent e) {
                String nol_jam = "";
                String nol_menit = "";
                String nol_detik = "";
                
                Date now = Calendar.getInstance().getTime();

                // Mengambil nilaj JAM, MENIT, dan DETIK Sekarang
                if(ChkKejadian.isSelected()==true){
                    nilai_jam = now.getHours();
                    nilai_menit = now.getMinutes();
                    nilai_detik = now.getSeconds();
                }else if(ChkKejadian.isSelected()==false){
                    nilai_jam =Jam.getSelectedIndex();
                    nilai_menit =Menit.getSelectedIndex();
                    nilai_detik =Detik.getSelectedIndex();
                }

                // Jika nilai JAM lebih kecil dari 10 (hanya 1 digit)
                if (nilai_jam <= 9) {
                    // Tambahkan "0" didepannya
                    nol_jam = "0";
                }
                // Jika nilai MENIT lebih kecil dari 10 (hanya 1 digit)
                if (nilai_menit <= 9) {
                    // Tambahkan "0" didepannya
                    nol_menit = "0";
                }
                // Jika nilai DETIK lebih kecil dari 10 (hanya 1 digit)
                if (nilai_detik <= 9) {
                    // Tambahkan "0" didepannya
                    nol_detik = "0";
                }
                // Membuat String JAM, MENIT, DETIK
                String jam = nol_jam + Integer.toString(nilai_jam);
                String menit = nol_menit + Integer.toString(nilai_menit);
                String detik = nol_detik + Integer.toString(nilai_detik);
                // Menampilkan pada Layar
                //tampil_jam.setText("  " + jam + " : " + menit + " : " + detik + "  ");
                Jam.setSelectedItem(jam);
                Menit.setSelectedItem(menit);
                Detik.setSelectedItem(detik);
            }
        };
        // Timer
        new Timer(1000, taskPerformer).start();
    }

    private void ganti() {
        if (Sequel.mengedittf("penilaian_ulang_nyeri", "tanggal=? and no_rawat=?", "no_rawat=?,tanggal=?,nyeri=?,provokes=?,ket_provokes=?,quality=?,ket_quality=?,lokasi=?,"
                + "menyebar=?,skala_nyeri=?,durasi=?,nyeri_hilang=?,ket_nyeri=?,skala_nips1=?,nilai_nips1=?,skala_nips2=?,nilai_nips2=?,skala_nips3=?,nilai_nips3=?,skala_nips4=?,"
                + "nilai_nips4=?,skala_nips5=?,nilai_nips5=?,skala_nips_total=?,skala_nips_keterangan=?,skala_flacc1=?,nilai_flacc1=?,skala_flacc2=?,nilai_flacc2=?,skala_flacc3=?,nilai_flacc3=?,"
                + "skala_flacc4=?,nilai_flacc4=?,skala_flacc5=?,nilai_flacc5=?,skala_flacc_total=?,skala_flacc_keterangan=?,cpot1=?,nilai_cpot1=?,cpot2=?,nilai_cpot2=?,cpot3=?,nilai_cpot3=?,cpot4=?,nilai_cpot4=?,cpot5=?,nilai_cpot5=?,cpot6=?,nilai_cpot6=?,cpot7=?,nilai_cpot7=?,cpot8=?,nilai_cpot8=?,cpot9=?,nilai_cpot9=?,cpot_total=?,cpot_keterangan=?,nip=?", 60, new String[]{
                    TNoRw.getText(), Valid.SetTgl(Tanggal.getSelectedItem() + "") + " " + Jam.getSelectedItem() + ":" + Menit.getSelectedItem() + ":" + Detik.getSelectedItem(),
                    Nyeri.getSelectedItem().toString(), Provokes.getSelectedItem().toString(), KetProvokes.getText(), Quality.getSelectedItem().toString(), KetQuality.getText(),
                    Lokasi.getText(), Menyebar.getSelectedItem().toString(), SkalaNyeri.getSelectedItem().toString(), Durasi.getText(), NyeriHilang.getSelectedItem().toString(),
                    KetNyeri.getText(), SkalaNIPS1.getSelectedItem().toString(), NilaiNIPS1.getText(), SkalaNIPS2.getSelectedItem().toString(), NilaiNIPS2.getText(), SkalaNIPS3.getSelectedItem().toString(),
                    NilaiNIPS3.getText(), SkalaNIPS4.getSelectedItem().toString(), NilaiNIPS4.getText(), SkalaNIPS5.getSelectedItem().toString(), NilaiNIPS5.getText(), TotalNIPS.getText(), KeteranganPenilaianNyeri.getText(),
                    SkalaFLACC1.getSelectedItem().toString(), NilaiFLACC1.getText(), SkalaFLACC2.getSelectedItem().toString(), NilaiFLACC2.getText(), SkalaFLACC3.getSelectedItem().toString(), NilaiFLACC3.getText(),
                    SkalaFLACC4.getSelectedItem().toString(), NilaiFLACC4.getText(), SkalaFLACC5.getSelectedItem().toString(), NilaiFLACC5.getText(), TotalFLACC.getText(), KeteranganFLACC.getText(),CPOT1.getSelectedItem().toString(),NilaiCPOT1.getText(),CPOT2.getSelectedItem().toString(),NilaiCPOT2.getText(),CPOT3.getSelectedItem().toString(),NilaiCPOT3.getText(),CPOT4.getSelectedItem().toString(),NilaiCPOT4.getText(),
                    CPOT5.getSelectedItem().toString(),NilaiCPOT5.getText(),CPOT6.getSelectedItem().toString(),NilaiCPOT6.getText(),CPOT7.getSelectedItem().toString(),NilaiCPOT7.getText(),CPOT8.getSelectedItem().toString(),NilaiCPOT8.getText(),CPOT9.getSelectedItem().toString(),
                    NilaiCPOT9.getText(),TotalCPOT.getText(),KeteranganCPOT.getText() ,KdPetugas.getText(), tbObat.getValueAt(tbObat.getSelectedRow(), 5).toString(), tbObat.getValueAt(tbObat.getSelectedRow(), 0).toString()
                }) == true) {
            tbObat.setValueAt(TNoRw.getText(), tbObat.getSelectedRow(), 0);
            tbObat.setValueAt(TNoRM.getText(), tbObat.getSelectedRow(), 1);
            tbObat.setValueAt(TPasien.getText(), tbObat.getSelectedRow(), 2);
            tbObat.setValueAt(TglLahir.getText(), tbObat.getSelectedRow(), 3);
            tbObat.setValueAt(JK.getText(), tbObat.getSelectedRow(), 4);
            tbObat.setValueAt(Valid.SetTgl(Tanggal.getSelectedItem() + "") + " " + Jam.getSelectedItem() + ":" + Menit.getSelectedItem() + ":" + Detik.getSelectedItem(), tbObat.getSelectedRow(), 5);
            tbObat.setValueAt(Nyeri.getSelectedItem().toString(), tbObat.getSelectedRow(), 6);
            tbObat.setValueAt(Provokes.getSelectedItem().toString(), tbObat.getSelectedRow(), 7);
            tbObat.setValueAt(KetProvokes.getText(), tbObat.getSelectedRow(), 8);
            tbObat.setValueAt(Quality.getSelectedItem().toString(), tbObat.getSelectedRow(), 9);
            tbObat.setValueAt(KetQuality.getText(), tbObat.getSelectedRow(), 10);
            tbObat.setValueAt(Lokasi.getText(), tbObat.getSelectedRow(), 11);
            tbObat.setValueAt(Menyebar.getSelectedItem().toString(), tbObat.getSelectedRow(), 12);
            tbObat.setValueAt(SkalaNyeri.getSelectedItem().toString(), tbObat.getSelectedRow(), 13);
            tbObat.setValueAt(Durasi.getText(), tbObat.getSelectedRow(), 14);
            tbObat.setValueAt(NyeriHilang.getSelectedItem().toString(), tbObat.getSelectedRow(), 15);
            tbObat.setValueAt(KetNyeri.getText(), tbObat.getSelectedRow(), 16);
            tbObat.setValueAt(SkalaNIPS1.getSelectedItem().toString(), tbObat.getSelectedRow(), 17);
            tbObat.setValueAt(NilaiNIPS1.getText(), tbObat.getSelectedRow(), 18);
            tbObat.setValueAt(SkalaNIPS2.getSelectedItem().toString(), tbObat.getSelectedRow(), 19);
            tbObat.setValueAt(NilaiNIPS2.getText(), tbObat.getSelectedRow(), 20);
            tbObat.setValueAt(SkalaNIPS3.getSelectedItem().toString(), tbObat.getSelectedRow(), 21);
            tbObat.setValueAt(NilaiNIPS3.getText(), tbObat.getSelectedRow(), 22);
            tbObat.setValueAt(SkalaNIPS4.getSelectedItem().toString(), tbObat.getSelectedRow(), 23);
            tbObat.setValueAt(NilaiNIPS4.getText(), tbObat.getSelectedRow(), 24);
            tbObat.setValueAt(SkalaNIPS5.getSelectedItem().toString(), tbObat.getSelectedRow(), 25);
            tbObat.setValueAt(NilaiNIPS5.getText(), tbObat.getSelectedRow(), 26);
            tbObat.setValueAt(TotalNIPS.getText(), tbObat.getSelectedRow(), 27);
            tbObat.setValueAt(KeteranganPenilaianNyeri.getText(), tbObat.getSelectedRow(), 28);
            tbObat.setValueAt(SkalaFLACC1.getSelectedItem().toString(), tbObat.getSelectedRow(), 29);
            tbObat.setValueAt(NilaiFLACC1.getText(), tbObat.getSelectedRow(), 30);
            tbObat.setValueAt(SkalaFLACC2.getSelectedItem().toString(), tbObat.getSelectedRow(), 31);
            tbObat.setValueAt(NilaiFLACC2.getText(), tbObat.getSelectedRow(), 32);
            tbObat.setValueAt(SkalaFLACC3.getSelectedItem().toString(), tbObat.getSelectedRow(), 33);
            tbObat.setValueAt(NilaiFLACC3.getText(), tbObat.getSelectedRow(), 34);
            tbObat.setValueAt(SkalaFLACC4.getSelectedItem().toString(), tbObat.getSelectedRow(), 35);
            tbObat.setValueAt(NilaiFLACC4.getText(), tbObat.getSelectedRow(), 36);
            tbObat.setValueAt(SkalaFLACC5.getSelectedItem().toString(), tbObat.getSelectedRow(), 37);
            tbObat.setValueAt(NilaiFLACC5.getText(), tbObat.getSelectedRow(), 38);
            tbObat.setValueAt(TotalFLACC.getText(), tbObat.getSelectedRow(), 39);
            tbObat.setValueAt(KeteranganFLACC.getText(), tbObat.getSelectedRow(), 40);
            tbObat.setValueAt(CPOT1.getSelectedItem().toString(), tbObat.getSelectedRow(), 41);
            tbObat.setValueAt(NilaiCPOT1.getText(), tbObat.getSelectedRow(), 42);
            tbObat.setValueAt(CPOT2.getSelectedItem().toString(), tbObat.getSelectedRow(), 43);
            tbObat.setValueAt(NilaiCPOT2.getText(), tbObat.getSelectedRow(), 44);
            tbObat.setValueAt(CPOT3.getSelectedItem().toString(), tbObat.getSelectedRow(), 45);
            tbObat.setValueAt(NilaiCPOT3.getText(), tbObat.getSelectedRow(), 46);
            tbObat.setValueAt(CPOT4.getSelectedItem().toString(), tbObat.getSelectedRow(), 47);
            tbObat.setValueAt(NilaiCPOT4.getText(), tbObat.getSelectedRow(), 48);
            tbObat.setValueAt(CPOT5.getSelectedItem().toString(), tbObat.getSelectedRow(), 49);
            tbObat.setValueAt(NilaiCPOT5.getText(), tbObat.getSelectedRow(), 50);
            tbObat.setValueAt(CPOT6.getSelectedItem().toString(), tbObat.getSelectedRow(), 51);
            tbObat.setValueAt(NilaiCPOT6.getText(), tbObat.getSelectedRow(), 52);
            tbObat.setValueAt(CPOT7.getSelectedItem().toString(), tbObat.getSelectedRow(), 53);
            tbObat.setValueAt(NilaiCPOT7.getText(), tbObat.getSelectedRow(), 54);
            tbObat.setValueAt(CPOT8.getSelectedItem().toString(), tbObat.getSelectedRow(), 55);
            tbObat.setValueAt(NilaiCPOT8.getText(), tbObat.getSelectedRow(), 56);
            tbObat.setValueAt(CPOT7.getSelectedItem().toString(), tbObat.getSelectedRow(), 57);
            tbObat.setValueAt(NilaiCPOT7.getText(), tbObat.getSelectedRow(), 58);
            tbObat.setValueAt(TotalCPOT.getText(), tbObat.getSelectedRow(), 59);
            tbObat.setValueAt(KeteranganCPOT.getText(), tbObat.getSelectedRow(), 60);
            tbObat.setValueAt(KdPetugas.getText(), tbObat.getSelectedRow(), 61);
            tbObat.setValueAt(NmPetugas.getText(), tbObat.getSelectedRow(), 62);
            emptTeks();
        }
    }

    private void hapus() {
        if(Sequel.queryu2tf("delete from penilaian_ulang_nyeri where tanggal=? and no_rawat=?",2,new String[]{
            tbObat.getValueAt(tbObat.getSelectedRow(),5).toString(),tbObat.getValueAt(tbObat.getSelectedRow(),0).toString()
        })==true){
            tabMode.removeRow(tbObat.getSelectedRow());
            emptTeks();
            LCount.setText(""+tabMode.getRowCount());
        }else{
            JOptionPane.showMessageDialog(null,"Gagal menghapus..!!");
        }
    }
    
    private void runBackground(Runnable task) {
        if (ceksukses) return;
        if (executor.isShutdown() || executor.isTerminated()) return;
        if (!isDisplayable()) return;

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
    
    @Override
    public void dispose() {
        executor.shutdownNow();
        super.dispose();
    }
}
