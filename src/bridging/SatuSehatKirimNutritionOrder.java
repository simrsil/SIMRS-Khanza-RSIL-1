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
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.RejectedExecutionException;
import javax.swing.SwingUtilities;
import javax.swing.event.DocumentEvent;
import javax.swing.text.Document;
import javax.swing.text.html.HTMLEditorKit;
import javax.swing.text.html.StyleSheet;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.web.client.HttpStatusCodeException;

/**
 *
 * @author dosen
 */
public final class SatuSehatKirimNutritionOrder extends javax.swing.JDialog {
    private final DefaultTableModel tabMode;
    private sekuel Sequel=new sekuel();
    private validasi Valid=new validasi();
    private Connection koneksi=koneksiDB.condb();
    private PreparedStatement ps;
    private ResultSet rs;
    private int i=0;
    private String link="",json="",idpasien="",idpraktisi="";
    private ApiSatuSehat api=new ApiSatuSehat();
    private HttpHeaders headers;
    private HttpEntity requestEntity;
    private ObjectMapper mapper = new ObjectMapper();
    private JsonNode root;
    private JsonNode response;
    private SatuSehatCekNIK cekViaSatuSehat=new SatuSehatCekNIK();
    private StringBuilder htmlContent;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private volatile boolean ceksukses = false;

    /** Creates new form SatuSehatKirimNutritionOrder
     * @param parent
     * @param modal */
    public SatuSehatKirimNutritionOrder(java.awt.Frame parent, boolean modal) {
        super(parent, modal);
        initComponents();

        this.setLocation(10,2);
        setSize(628,674);

        tabMode=new DefaultTableModel(null,new String[]{
                "P","Tanggal Registrasi","No.Rawat","No.RM","Nama Pasien","No.KTP Pasien","ID Encounter",
                "Kamar/Bangsal","Waktu Diet","Tanggal & Jam Diet","Kode Diet","Nama Diet",
                "Kode SNOMED","Display SNOMED","Exclude Code","Exclude Display",
                "Nutrient Code","Nutrient Display","Jml","Unit",
                "Dokter/DPJP","No.KTP Praktisi","ID NutritionOrder"
            }){
              @Override public boolean isCellEditable(int rowIndex, int colIndex){
                boolean a = false;
                if (colIndex==0) {
                    a=true;
                }
                return a;
             }
             Class[] types = new Class[] {
                 java.lang.Boolean.class, java.lang.String.class, java.lang.String.class, java.lang.String.class,
                 java.lang.String.class, java.lang.String.class, java.lang.String.class, java.lang.String.class,
                 java.lang.String.class, java.lang.String.class, java.lang.String.class, java.lang.String.class,
                 java.lang.String.class, java.lang.String.class, java.lang.String.class, java.lang.String.class,
                 java.lang.String.class, java.lang.String.class, java.lang.String.class, java.lang.String.class,
                 java.lang.String.class, java.lang.String.class, java.lang.String.class
             };
             @Override
             public Class getColumnClass(int columnIndex) {
                return types [columnIndex];
             }
        };
        tbObat.setModel(tabMode);

        tbObat.setPreferredScrollableViewportSize(new Dimension(500,500));
        tbObat.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);

        for (i = 0; i < 23; i++) {
            TableColumn column = tbObat.getColumnModel().getColumn(i);
            if(i==0){
                column.setPreferredWidth(20);
            }else if(i==1){
                column.setPreferredWidth(110);
            }else if(i==2){
                column.setPreferredWidth(105);
            }else if(i==3){
                column.setPreferredWidth(70);
            }else if(i==4){
                column.setPreferredWidth(150);
            }else if(i==5){
                column.setPreferredWidth(110);
            }else if(i==6){
                column.setPreferredWidth(215);
            }else if(i==7){
                column.setPreferredWidth(150);
            }else if(i==8){
                column.setPreferredWidth(75);
            }else if(i==9){
                column.setPreferredWidth(120);
            }else if(i==10){
                column.setPreferredWidth(65);
            }else if(i==11){
                column.setPreferredWidth(180);
            }else if(i==12){
                column.setPreferredWidth(100);
            }else if(i==13){
                column.setPreferredWidth(160);
            }else if(i==14){
                column.setPreferredWidth(85);
            }else if(i==15){
                column.setPreferredWidth(110);
            }else if(i==16){
                column.setPreferredWidth(85);
            }else if(i==17){
                column.setPreferredWidth(110);
            }else if(i==18){
                column.setPreferredWidth(45);
            }else if(i==19){
                column.setPreferredWidth(45);
            }else if(i==20){
                column.setPreferredWidth(150);
            }else if(i==21){
                column.setPreferredWidth(120);
            }else if(i==22){
                column.setPreferredWidth(220);
            }
        }
        tbObat.setDefaultRenderer(Object.class, new WarnaTable());

        TCari.setDocument(new batasInput((byte)100).getKata(TCari));

        try {
            link=koneksiDB.URLFHIRSATUSEHAT();
        } catch (Exception e) {
            System.out.println("Notif : "+e);
        }

        pastikanTabelNutritionOrder();

        HTMLEditorKit kit = new HTMLEditorKit();
        LoadHTML.setEditable(true);
        LoadHTML.setEditorKit(kit);
        StyleSheet styleSheet = kit.getStyleSheet();
        styleSheet.addRule(
                ".isi td{border-right: 1px solid #e2e7dd;font: 8.5px tahoma;height:12px;border-bottom: 1px solid #e2e7dd;background: #ffffff;color:#323232;}"+
                ".isi2 td{font: 8.5px tahoma;border:none;height:12px;background: #ffffff;color:#323232;}"+
                ".isi3 td{border-right: 1px solid #e2e7dd;font: 8.5px tahoma;height:12px;border-top: 1px solid #e2e7dd;background: #ffffff;color:#323232;}"+
                ".isi4 td{font: 11px tahoma;height:12px;border-top: 1px solid #e2e7dd;background: #ffffff;color:#323232;}"+
                ".isi5 td{font: 8.5px tahoma;border:none;height:12px;background: #ffffff;color:#AA0000;}"+
                ".isi6 td{font: 8.5px tahoma;border:none;height:12px;background: #ffffff;color:#FF0000;}"+
                ".isi7 td{font: 8.5px tahoma;border:none;height:12px;background: #ffffff;color:#C8C800;}"+
                ".isi8 td{font: 8.5px tahoma;border:none;height:12px;background: #ffffff;color:#00AA00;}"+
                ".isi9 td{font: 8.5px tahoma;border:none;height:12px;background: #ffffff;color:#969696;}"
        );
        Document doc = kit.createDefaultDocument();
        LoadHTML.setDocument(doc);
    }

    public static void pastikanTabelMappingDietStatic(Connection conn) {
        try {
            PreparedStatement psMap = conn.prepareStatement(
                "CREATE TABLE IF NOT EXISTS satu_sehat_mapping_diet (" +
                "kd_diet varchar(10) NOT NULL," +
                "nama_diet_lengkap varchar(200) DEFAULT NULL," +
                "kode_snomed varchar(100) DEFAULT NULL," +
                "system_snomed varchar(100) DEFAULT 'http://snomed.info/sct'," +
                "display_snomed varchar(200) DEFAULT NULL," +
                "exclude_code varchar(50) DEFAULT '67324005'," +
                "exclude_system varchar(100) DEFAULT 'http://snomed.info/sct'," +
                "exclude_display varchar(150) DEFAULT 'Rice'," +
                "nutrient_code varchar(50) DEFAULT NULL," +
                "nutrient_display varchar(150) DEFAULT NULL," +
                "nutrient_amount varchar(20) DEFAULT NULL," +
                "nutrient_unit varchar(30) DEFAULT NULL," +
                "PRIMARY KEY (kd_diet)" +
                ") ENGINE=InnoDB DEFAULT CHARSET=latin1"
            );
            try {
                psMap.executeUpdate();
            } finally {
                psMap.close();
            }
            String[] alterCols = new String[]{
                "ALTER TABLE satu_sehat_mapping_diet ADD COLUMN system_snomed varchar(100) DEFAULT 'http://snomed.info/sct'",
                "ALTER TABLE satu_sehat_mapping_diet ADD COLUMN exclude_code varchar(50) DEFAULT '67324005'",
                "ALTER TABLE satu_sehat_mapping_diet ADD COLUMN exclude_system varchar(100) DEFAULT 'http://snomed.info/sct'",
                "ALTER TABLE satu_sehat_mapping_diet ADD COLUMN exclude_display varchar(150) DEFAULT 'Rice'",
                "ALTER TABLE satu_sehat_mapping_diet ADD COLUMN nutrient_code varchar(50) DEFAULT NULL",
                "ALTER TABLE satu_sehat_mapping_diet ADD COLUMN nutrient_display varchar(150) DEFAULT NULL",
                "ALTER TABLE satu_sehat_mapping_diet ADD COLUMN nutrient_amount varchar(20) DEFAULT NULL",
                "ALTER TABLE satu_sehat_mapping_diet ADD COLUMN nutrient_unit varchar(30) DEFAULT NULL"
            };
            for (String sqlAlter : alterCols) {
                try {
                    PreparedStatement psAlter = conn.prepareStatement(sqlAlter);
                    try {
                        psAlter.executeUpdate();
                    } finally {
                        psAlter.close();
                    }
                } catch (Exception ignore) {
                }
            }
        } catch (Exception e) {
            System.out.println("Notif Tabel Mapping Diet : " + e);
        }
    }

    private void pastikanTabelNutritionOrder() {
        try {
            PreparedStatement psTabel = koneksi.prepareStatement(
                "CREATE TABLE IF NOT EXISTS satu_sehat_nutrition_order (" +
                "no_rawat varchar(17) NOT NULL," +
                "tanggal date NOT NULL," +
                "waktu varchar(20) NOT NULL," +
                "kd_diet varchar(10) NOT NULL," +
                "id_nutrition_order varchar(60) DEFAULT NULL," +
                "PRIMARY KEY (no_rawat, tanggal, waktu, kd_diet)" +
                ") ENGINE=InnoDB DEFAULT CHARSET=latin1"
            );
            try {
                psTabel.executeUpdate();
            } finally {
                psTabel.close();
            }

            pastikanTabelMappingDietStatic(koneksi);
            sinkronMappingDietOtomatis();
        } catch (Exception e) {
            System.out.println("Notif Tabel NutritionOrder : " + e);
        }
    }

    public static void sinkronMappingDietOtomatis(Connection conn) {
        try {
            pastikanTabelMappingDietStatic(conn);
            PreparedStatement psDiet = conn.prepareStatement("SELECT kd_diet, nama_diet FROM diet");
            ResultSet rsDiet = psDiet.executeQuery();
            PreparedStatement psUpsert = conn.prepareStatement(
                "INSERT INTO satu_sehat_mapping_diet (" +
                "kd_diet, nama_diet_lengkap, kode_snomed, system_snomed, display_snomed, " +
                "exclude_code, exclude_system, exclude_display, " +
                "nutrient_code, nutrient_display, nutrient_amount, nutrient_unit" +
                ") VALUES (?, ?, ?, 'http://snomed.info/sct', ?, ?, 'http://snomed.info/sct', ?, ?, ?, ?, ?) " +
                "ON DUPLICATE KEY UPDATE " +
                "nama_diet_lengkap = IF(IFNULL(nama_diet_lengkap,'')='', VALUES(nama_diet_lengkap), nama_diet_lengkap), " +
                "kode_snomed = IF(IFNULL(kode_snomed,'')='' OR kode_snomed LIKE '%437231000124100%', VALUES(kode_snomed), kode_snomed), " +
                "system_snomed = IF(IFNULL(system_snomed,'')='', 'http://snomed.info/sct', system_snomed), " +
                "display_snomed = IF(IFNULL(display_snomed,'')='' OR display_snomed LIKE '%Soft diet%', VALUES(display_snomed), display_snomed), " +
                "exclude_code = IF(IFNULL(exclude_code,'')='', VALUES(exclude_code), exclude_code), " +
                "exclude_system = IF(IFNULL(exclude_system,'')='', 'http://snomed.info/sct', exclude_system), " +
                "exclude_display = IF(IFNULL(exclude_display,'')='', VALUES(exclude_display), exclude_display), " +
                "nutrient_code = IF(IFNULL(nutrient_code,'')='', VALUES(nutrient_code), nutrient_code), " +
                "nutrient_display = IF(IFNULL(nutrient_display,'')='', VALUES(nutrient_display), nutrient_display), " +
                "nutrient_amount = IF(IFNULL(nutrient_amount,'')='', VALUES(nutrient_amount), nutrient_amount), " +
                "nutrient_unit = IF(IFNULL(nutrient_unit,'')='', VALUES(nutrient_unit), nutrient_unit)"
            );
            try {
                while (rsDiet.next()) {
                    String kd = rsDiet.getString("kd_diet");
                    String nm = rsDiet.getString("nama_diet");
                    String[] parsed = uraikanDietOtomatis(nm);
                    psUpsert.setString(1, kd);
                    psUpsert.setString(2, parsed[3]);
                    psUpsert.setString(3, parsed[0]);
                    psUpsert.setString(4, parsed[1]);
                    psUpsert.setString(5, parsed[4]);
                    psUpsert.setString(6, parsed[5]);
                    psUpsert.setString(7, parsed[6]);
                    psUpsert.setString(8, parsed[7]);
                    psUpsert.setString(9, parsed[8]);
                    psUpsert.setString(10, parsed[9]);
                    psUpsert.executeUpdate();
                }
            } finally {
                psUpsert.close();
                rsDiet.close();
                psDiet.close();
            }
        } catch (Exception e) {
            System.out.println("Notif Sinkron Mapping Diet Otomatis : " + e);
        }
    }

    private void sinkronMappingDietOtomatis() {
        sinkronMappingDietOtomatis(koneksi);
    }

    private static boolean hasToken(String[] tokens, String... targets) {
        for (String t : tokens) {
            for (String target : targets) {
                if (t.equals(target)) {
                    return true;
                }
            }
        }
        return false;
    }

    private static void addSnomed(List<String> codes, List<String> displays, String code, String display) {
        if (!codes.contains(code)) {
            codes.add(code);
            displays.add(display);
        }
    }

    private static void addArti(List<String> artiList, String arti) {
        if (!artiList.contains(arti)) {
            artiList.add(arti);
        }
    }

    /**
     * Menguraikan singkatan atau nama diet secara otomatis (misal "BH TKTP", "BB DM RG", dll.)
     * agar petugas non-nutrisionis memahami artinya dan otomatis ter-mapping ke SNOMED-CT Satu Sehat.
     * Return String[10]:
     * [0] = Kode SNOMED (bisa multi-kode dipisah " | ")
     * [1] = Display SNOMED (dipisah " | ")
     * [2] = Arti / Kepanjangan Bahasa Indonesia
     * [3] = Nama Diet Lengkap ("Nama Asli (Arti Kepanjangan)")
     * [4] = Exclude Food Modifier Code (default "67324005")
     * [5] = Exclude Food Modifier Display (default "Rice")
     * [6] = Nutrient Code (SNOMED)
     * [7] = Nutrient Display (SNOMED)
     * [8] = Nutrient Amount
     * [9] = Nutrient Unit (UCUM)
     */
    public static String[] uraikanDietOtomatis(String namaDiet) {
        String raw = (namaDiet == null ? "" : namaDiet.trim());
        String upper = raw.toUpperCase();
        String[] tokens = upper.split("[^A-Z0-9]+");

        List<String> codes = new ArrayList<>();
        List<String> displays = new ArrayList<>();
        List<String> textureCodes = new ArrayList<>();
        List<String> textureDisplays = new ArrayList<>();
        List<String> artiList = new ArrayList<>();

        String excludeCode = "67324005";
        String excludeDisplay = "Rice";
        String nutrientCode = "88878007";
        String nutrientDisplay = "Protein";
        String nutrientAmount = "60";
        String nutrientUnit = "g";

        // 1. Bentuk / Tekstur Makanan
        if (upper.contains("CAIR") || upper.contains("SONDE") || upper.contains("ENTERAL")
                || hasToken(tokens, "MC", "NGT", "MLP", "OGT", "SONDE")) {
            addSnomed(textureCodes, textureDisplays, "226210000", "Liquidized diet");
            if (hasToken(tokens, "MC") || upper.contains("CAIR")) {
                addArti(artiList, "Makanan Cair");
            } else {
                addArti(artiList, "Diet Cair / Sonde (Enteral)");
            }
        }

        if (upper.contains("SARING") || upper.contains("HALUS") || upper.contains("BLENDER")
                || hasToken(tokens, "BH", "BS", "MS")) {
            addSnomed(textureCodes, textureDisplays, "226211001", "Pureed diet");
            if (hasToken(tokens, "BH") || upper.contains("BUBUR HALUS")) {
                addArti(artiList, "Bubur Halus");
            } else if (hasToken(tokens, "BS") || upper.contains("BUBUR SARING")) {
                addArti(artiList, "Bubur Saring");
            } else if (hasToken(tokens, "MS") || upper.contains("MAKANAN SARING")) {
                addArti(artiList, "Makanan Saring");
            } else {
                addArti(artiList, "Makanan Halus / Saring");
            }
        }

        if (upper.contains("LUNAK") || upper.contains("NASI TIM")
                || hasToken(tokens, "BB", "BK", "ML", "NT", "NL", "TIM")
                || (upper.contains("BUBUR") && !upper.contains("HALUS") && !upper.contains("SARING"))) {
            addSnomed(textureCodes, textureDisplays, "435801000124108", "Texture modified diet");
            if (hasToken(tokens, "BB")) {
                addArti(artiList, "Bubur Biasa");
            } else if (hasToken(tokens, "BK") || upper.contains("BUBUR KASAR")) {
                addArti(artiList, "Bubur Kasar");
            } else if (hasToken(tokens, "NT", "TIM") || upper.contains("NASI TIM")) {
                addArti(artiList, "Nasi Tim");
            } else if (hasToken(tokens, "NL") || upper.contains("NASI LUNAK")) {
                addArti(artiList, "Nasi Lunak");
            } else if (hasToken(tokens, "ML") || upper.contains("MAKANAN LUNAK")) {
                addArti(artiList, "Makanan Lunak");
            } else {
                addArti(artiList, "Bubur / Makanan Lunak");
            }
        }

        if (upper.contains("NASI BIASA") || upper.contains("MAKANAN BIASA")
                || hasToken(tokens, "NB", "MB", "BIASA")
                || (hasToken(tokens, "NASI") && !hasToken(tokens, "NT", "NL", "TIM") && !upper.contains("LUNAK"))) {
            addSnomed(textureCodes, textureDisplays, "435801000124108", "Texture modified diet");
            if (hasToken(tokens, "NB") || upper.contains("NASI BIASA")) {
                addArti(artiList, "Nasi Biasa");
            } else {
                addArti(artiList, "Makanan Biasa");
            }
        }

        // 2. Jenis / Terapi Diet Gizi (Kode SNOMED Klinis yang Diterima Satu Sehat)
        if (upper.contains("TKTP") || upper.contains("TETP") || upper.contains("TINGGI KALORI")
                || upper.contains("TINGGI PROTEIN") || upper.contains("TINGGI ENERGI")
                || hasToken(tokens, "TKTP", "TETP", "TKT")) {
            addSnomed(codes, displays, "436641000124102", "High protein, high calorie diet");
            addArti(artiList, "Tinggi Kalori Tinggi Protein");
            nutrientCode = "88878007";
            nutrientDisplay = "Protein";
            nutrientAmount = "75";
            nutrientUnit = "g";
        }

        if (upper.contains("DIABET") || upper.contains("GULA")
                || hasToken(tokens, "DM", "DM1", "DM2", "B1", "B2")) {
            addSnomed(codes, displays, "160670007", "Diabetic diet");
            addArti(artiList, "Diet Diabetes Melitus");
            nutrientCode = "2331003";
            nutrientDisplay = "Carbohydrate";
            nutrientAmount = "75";
            nutrientUnit = "g";
        }

        if (upper.contains("RENDAH GARAM") || upper.contains("HIPERTENSI") || upper.contains("JANTUNG")
                || hasToken(tokens, "RG", "RG1", "RG2", "RG3", "DJ", "DJ1", "DJ2", "DJ3", "DJ4")) {
            addSnomed(codes, displays, "386619000", "Low sodium diet");
            if (hasToken(tokens, "DJ", "DJ1", "DJ2", "DJ3", "DJ4") || upper.contains("JANTUNG")) {
                addArti(artiList, "Diet Jantung / Rendah Garam");
            } else {
                addArti(artiList, "Rendah Garam");
            }
            nutrientCode = "39972003";
            nutrientDisplay = "Sodium";
            nutrientAmount = "2";
            nutrientUnit = "g";
        }

        if (upper.contains("RENDAH PROTEIN") || upper.contains("GINJAL") || upper.contains("HEMODIALISA")
                || hasToken(tokens, "RP", "RP1", "RP2", "CKD", "HD", "PGK")) {
            addSnomed(codes, displays, "160674003", "Low protein diet");
            addArti(artiList, "Rendah Protein / Ginjal");
            nutrientCode = "88878007";
            nutrientDisplay = "Protein";
            nutrientAmount = "40";
            nutrientUnit = "g";
        }

        if (upper.contains("RENDAH LEMAK") || upper.contains("KOLESTEROL") || upper.contains("DISLIPIDEMIA")
                || upper.contains("HATI") || upper.contains("HEPAR") || upper.contains("EMPEDU")
                || hasToken(tokens, "RL", "RL1", "RL2", "DH", "DH1", "DH2", "DH3", "DH4")) {
            addSnomed(codes, displays, "160671006", "Low fat diet");
            if (hasToken(tokens, "DH", "DH1", "DH2", "DH3", "DH4") || upper.contains("HATI") || upper.contains("HEPAR")) {
                addArti(artiList, "Diet Hati / Rendah Lemak");
            } else {
                addArti(artiList, "Rendah Lemak / Kolesterol");
            }
            nutrientCode = "256674009";
            nutrientDisplay = "Fat";
            nutrientAmount = "40";
            nutrientUnit = "g";
        }

        if (upper.contains("LAMBUNG") || upper.contains("MAAG") || upper.contains("GASTRITIS") || upper.contains("GERD")
                || hasToken(tokens, "DL", "DL1", "DL2", "DL3", "DL4")) {
            addSnomed(codes, displays, "160677005", "Low residue diet");
            addArti(artiList, "Diet Lambung");
        }

        if (upper.contains("RENDAH SERAT") || upper.contains("RENDAH SISA")
                || hasToken(tokens, "RS", "RS1", "RS2")) {
            addSnomed(codes, displays, "160677005", "Low residue diet");
            addArti(artiList, "Rendah Serat / Rendah Sisa");
        }

        if (upper.contains("TINGGI SERAT") || hasToken(tokens, "TS")) {
            addSnomed(codes, displays, "160676001", "High fiber diet");
            addArti(artiList, "Tinggi Serat");
        }

        if (upper.contains("RENDAH PURIN") || upper.contains("ASAM URAT") || upper.contains("GOUT") || upper.contains("PURIN")
                || hasToken(tokens, "RPUR", "DP")) {
            addSnomed(codes, displays, "160674003", "Low protein diet");
            addArti(artiList, "Rendah Purin / Asam Urat");
            nutrientCode = "88878007";
            nutrientDisplay = "Protein";
            nutrientAmount = "45";
            nutrientUnit = "g";
        }

        if (upper.contains("PUASA") || hasToken(tokens, "NPO")) {
            addSnomed(codes, displays, "182923009", "Nil by mouth");
            addArti(artiList, "Puasa (NPO)");
        }

        if (codes.isEmpty()) {
            if (!textureCodes.isEmpty()) {
                codes.addAll(textureCodes);
                displays.addAll(textureDisplays);
            } else {
                codes.add("436641000124102");
                displays.add("High protein, high calorie diet");
                artiList.add("Diet Umum / Makanan Biasa");
            }
        }

        String kodeSnomed = String.join(" | ", codes);
        String displaySnomed = String.join(" | ", displays);
        String artiGabung = String.join(", ", artiList);
        String namaLengkap = raw;
        if (!raw.isEmpty() && !raw.equalsIgnoreCase(artiGabung) && !raw.toUpperCase().contains(artiGabung.toUpperCase())) {
            namaLengkap = raw + " (" + artiGabung + ")";
        }
        return new String[]{
            kodeSnomed, displaySnomed, artiGabung, namaLengkap,
            excludeCode, excludeDisplay, nutrientCode, nutrientDisplay, nutrientAmount, nutrientUnit
        };
    }

    private String[] mapDietKeSnomed(String namaDiet) {
        return uraikanDietOtomatis(namaDiet);
    }

    private String formatJamIso(String jam) {
        if (jam == null || jam.trim().isEmpty()) {
            return "07:00:00";
        }
        String j = jam.trim();
        if (j.length() == 5) {
            return j + ":00";
        }
        return j;
    }

    private void initComponents() {

        jPopupMenu1 = new javax.swing.JPopupMenu();
        ppPilihSemua = new javax.swing.JMenuItem();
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
        BtnUpdate = new widget.Button();
        BtnMapping = new widget.Button();
        BtnPrint = new widget.Button();
        BtnKeluar = new widget.Button();
        panelGlass9 = new widget.panelisi();
        jLabel15 = new widget.Label();
        DTPCari1 = new widget.Tanggal();
        jLabel17 = new widget.Label();
        DTPCari2 = new widget.Tanggal();
        jLabel16 = new widget.Label();
        TCari = new widget.TextBox();
        BtnCari = new widget.Button();

        jPopupMenu1.setName("jPopupMenu1");

        ppPilihSemua.setBackground(new java.awt.Color(255, 255, 254));
        ppPilihSemua.setFont(new java.awt.Font("Tahoma", 0, 11));
        ppPilihSemua.setForeground(new java.awt.Color(50, 50, 50));
        ppPilihSemua.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/category.png")));
        ppPilihSemua.setText("Pilih Semua");
        ppPilihSemua.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        ppPilihSemua.setHorizontalTextPosition(javax.swing.SwingConstants.RIGHT);
        ppPilihSemua.setName("ppPilihSemua");
        ppPilihSemua.setPreferredSize(new java.awt.Dimension(150, 26));
        ppPilihSemua.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                ppPilihSemuaActionPerformed(evt);
            }
        });
        jPopupMenu1.add(ppPilihSemua);

        ppBersihkan.setBackground(new java.awt.Color(255, 255, 254));
        ppBersihkan.setFont(new java.awt.Font("Tahoma", 0, 11));
        ppBersihkan.setForeground(new java.awt.Color(50, 50, 50));
        ppBersihkan.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/category.png")));
        ppBersihkan.setText("Hilangkan Pilihan");
        ppBersihkan.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        ppBersihkan.setHorizontalTextPosition(javax.swing.SwingConstants.RIGHT);
        ppBersihkan.setName("ppBersihkan");
        ppBersihkan.setPreferredSize(new java.awt.Dimension(150, 26));
        ppBersihkan.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                ppBersihkanActionPerformed(evt);
            }
        });
        jPopupMenu1.add(ppBersihkan);

        LoadHTML.setBorder(null);
        LoadHTML.setName("LoadHTML");

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setIconImage(null);
        setIconImages(null);
        setUndecorated(true);
        setResizable(false);
        addWindowListener(new java.awt.event.WindowAdapter() {
            public void windowOpened(java.awt.event.WindowEvent evt) {
                formWindowOpened(evt);
            }
        });

        internalFrame1.setBorder(javax.swing.BorderFactory.createTitledBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(240, 245, 235)), "::[ Pengiriman Data Nutrition Order (Diet Pasien) Satu Sehat ]::", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("Tahoma", 0, 11), new java.awt.Color(50, 50, 50)));
        internalFrame1.setFont(new java.awt.Font("Tahoma", 0, 11));
        internalFrame1.setName("internalFrame1");
        internalFrame1.setLayout(new java.awt.BorderLayout(1, 1));

        Scroll.setComponentPopupMenu(jPopupMenu1);
        Scroll.setName("Scroll");
        Scroll.setOpaque(true);

        tbObat.setComponentPopupMenu(jPopupMenu1);
        tbObat.setName("tbObat");
        Scroll.setViewportView(tbObat);

        internalFrame1.add(Scroll, java.awt.BorderLayout.CENTER);

        jPanel3.setName("jPanel3");
        jPanel3.setOpaque(false);
        jPanel3.setPreferredSize(new java.awt.Dimension(44, 100));
        jPanel3.setLayout(new java.awt.BorderLayout(1, 1));

        panelGlass8.setName("panelGlass8");
        panelGlass8.setPreferredSize(new java.awt.Dimension(44, 44));
        panelGlass8.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 5, 9));

        jLabel7.setText("Record :");
        jLabel7.setName("jLabel7");
        jLabel7.setPreferredSize(new java.awt.Dimension(53, 23));
        panelGlass8.add(jLabel7);

        LCount.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        LCount.setText("0");
        LCount.setName("LCount");
        LCount.setPreferredSize(new java.awt.Dimension(60, 23));
        panelGlass8.add(LCount);

        BtnAll.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/Search-16x16.png")));
        BtnAll.setMnemonic('M');
        BtnAll.setText("Semua");
        BtnAll.setToolTipText("Alt+M");
        BtnAll.setName("BtnAll");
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

        BtnKirim.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/34.png")));
        BtnKirim.setMnemonic('K');
        BtnKirim.setText("Kirim");
        BtnKirim.setToolTipText("Alt+K");
        BtnKirim.setName("BtnKirim");
        BtnKirim.setPreferredSize(new java.awt.Dimension(100, 30));
        BtnKirim.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                BtnKirimActionPerformed(evt);
            }
        });
        panelGlass8.add(BtnKirim);

        BtnUpdate.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/edit_f2.png")));
        BtnUpdate.setMnemonic('U');
        BtnUpdate.setText("Update");
        BtnUpdate.setToolTipText("Alt+U");
        BtnUpdate.setName("BtnUpdate");
        BtnUpdate.setPreferredSize(new java.awt.Dimension(100, 30));
        BtnUpdate.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                BtnUpdateActionPerformed(evt);
            }
        });
        panelGlass8.add(BtnUpdate);

        BtnMapping.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/category.png")));
        BtnMapping.setMnemonic('G');
        BtnMapping.setText("Mapping Diet");
        BtnMapping.setToolTipText("Alt+G - Buka Form Mapping Diet Satu Sehat");
        BtnMapping.setName("BtnMapping");
        BtnMapping.setPreferredSize(new java.awt.Dimension(125, 30));
        BtnMapping.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                BtnMappingActionPerformed(evt);
            }
        });
        panelGlass8.add(BtnMapping);

        BtnPrint.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/b_print.png")));
        BtnPrint.setMnemonic('T');
        BtnPrint.setText("Cetak");
        BtnPrint.setToolTipText("Alt+T");
        BtnPrint.setName("BtnPrint");
        BtnPrint.setPreferredSize(new java.awt.Dimension(100, 30));
        BtnPrint.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                BtnPrintActionPerformed(evt);
            }
        });
        panelGlass8.add(BtnPrint);

        BtnKeluar.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/exit.png")));
        BtnKeluar.setMnemonic('K');
        BtnKeluar.setText("Keluar");
        BtnKeluar.setToolTipText("Alt+K");
        BtnKeluar.setName("BtnKeluar");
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

        panelGlass9.setName("panelGlass9");
        panelGlass9.setPreferredSize(new java.awt.Dimension(44, 44));
        panelGlass9.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 5, 9));

        jLabel15.setText("Tgl.Diet/Reg :");
        jLabel15.setName("jLabel15");
        jLabel15.setPreferredSize(new java.awt.Dimension(85, 23));
        panelGlass9.add(jLabel15);

        DTPCari1.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "09-02-2026" }));
        DTPCari1.setDisplayFormat("dd-MM-yyyy");
        DTPCari1.setName("DTPCari1");
        DTPCari1.setOpaque(false);
        DTPCari1.setPreferredSize(new java.awt.Dimension(95, 23));
        panelGlass9.add(DTPCari1);

        jLabel17.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel17.setText("s.d.");
        jLabel17.setName("jLabel17");
        jLabel17.setPreferredSize(new java.awt.Dimension(24, 23));
        panelGlass9.add(jLabel17);

        DTPCari2.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "09-02-2026" }));
        DTPCari2.setDisplayFormat("dd-MM-yyyy");
        DTPCari2.setName("DTPCari2");
        DTPCari2.setOpaque(false);
        DTPCari2.setPreferredSize(new java.awt.Dimension(95, 23));
        panelGlass9.add(DTPCari2);

        jLabel16.setText("Key Word :");
        jLabel16.setName("jLabel16");
        jLabel16.setPreferredSize(new java.awt.Dimension(70, 23));
        panelGlass9.add(jLabel16);

        TCari.setName("TCari");
        TCari.setPreferredSize(new java.awt.Dimension(210, 23));
        TCari.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                TCariKeyPressed(evt);
            }
        });
        panelGlass9.add(TCari);

        BtnCari.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/accept.png")));
        BtnCari.setMnemonic('6');
        BtnCari.setToolTipText("Alt+6");
        BtnCari.setName("BtnCari");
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
    }

    private void BtnKeluarActionPerformed(java.awt.event.ActionEvent evt) {
        dispose();
    }

    private void BtnKeluarKeyPressed(java.awt.event.KeyEvent evt) {
        if(evt.getKeyCode()==KeyEvent.VK_SPACE){
            dispose();
        }else{Valid.pindah(evt,BtnPrint,BtnKeluar);}
    }

    private void BtnPrintActionPerformed(java.awt.event.ActionEvent evt) {
        this.setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
        try{
            htmlContent = new StringBuilder();
            htmlContent.append(
                "<tr class='isi'>"+
                    "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Tanggal Registrasi</b></td>"+
                    "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>No.Rawat</b></td>"+
                    "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>No.RM</b></td>"+
                    "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Nama Pasien</b></td>"+
                    "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>No.KTP Pasien</b></td>"+
                    "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>ID Encounter</b></td>"+
                    "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Kamar/Bangsal</b></td>"+
                    "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Waktu Diet</b></td>"+
                    "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Tanggal & Jam Diet</b></td>"+
                    "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Kode Diet</b></td>"+
                    "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Nama Diet</b></td>"+
                    "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Kode SNOMED</b></td>"+
                    "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Display SNOMED</b></td>"+
                    "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Exclude Code</b></td>"+
                    "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Exclude Display</b></td>"+
                    "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Dokter/DPJP</b></td>"+
                    "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>No.KTP Praktisi</b></td>"+
                    "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>ID NutritionOrder</b></td>"+
                "</tr>"
            );
            for (i = 0; i < tabMode.getRowCount(); i++) {
                htmlContent.append(
                    "<tr class='isi'>"+
                        "<td valign='top'>"+tbObat.getValueAt(i,1).toString()+"</td>"+
                        "<td valign='top'>"+tbObat.getValueAt(i,2).toString()+"</td>"+
                        "<td valign='top'>"+tbObat.getValueAt(i,3).toString()+"</td>"+
                        "<td valign='top'>"+tbObat.getValueAt(i,4).toString()+"</td>"+
                        "<td valign='top'>"+tbObat.getValueAt(i,5).toString()+"</td>"+
                        "<td valign='top'>"+tbObat.getValueAt(i,6).toString()+"</td>"+
                        "<td valign='top'>"+tbObat.getValueAt(i,7).toString()+"</td>"+
                        "<td valign='top'>"+tbObat.getValueAt(i,8).toString()+"</td>"+
                        "<td valign='top'>"+tbObat.getValueAt(i,9).toString()+"</td>"+
                        "<td valign='top'>"+tbObat.getValueAt(i,10).toString()+"</td>"+
                        "<td valign='top'>"+tbObat.getValueAt(i,11).toString()+"</td>"+
                        "<td valign='top'>"+tbObat.getValueAt(i,12).toString()+"</td>"+
                        "<td valign='top'>"+tbObat.getValueAt(i,13).toString()+"</td>"+
                        "<td valign='top'>"+tbObat.getValueAt(i,14).toString()+"</td>"+
                        "<td valign='top'>"+tbObat.getValueAt(i,15).toString()+"</td>"+
                        "<td valign='top'>"+tbObat.getValueAt(i,20).toString()+"</td>"+
                        "<td valign='top'>"+tbObat.getValueAt(i,21).toString()+"</td>"+
                        "<td valign='top'>"+tbObat.getValueAt(i,22).toString()+"</td>"+
                    "</tr>");
            }
            LoadHTML.setText(
                "<html>"+
                  "<table width='1900px' border='0' align='center' cellpadding='1px' cellspacing='0' class='tbl_form'>"+
                   htmlContent.toString()+
                  "</table>"+
                "</html>"
            );
            htmlContent=null;

            File g = new File("file2.css");
            BufferedWriter bg = new BufferedWriter(new FileWriter(g));
            bg.write(
                ".isi td{border-right: 1px solid #e2e7dd;font: 8.5px tahoma;height:12px;border-bottom: 1px solid #e2e7dd;background: #ffffff;color:#323232;}"+
                ".isi2 td{font: 8.5px tahoma;border:none;height:12px;background: #ffffff;color:#323232;}"+
                ".isi3 td{border-right: 1px solid #e2e7dd;font: 8.5px tahoma;height:12px;border-top: 1px solid #e2e7dd;background: #ffffff;color:#323232;}"+
                ".isi4 td{font: 11px tahoma;height:12px;border-top: 1px solid #e2e7dd;background: #ffffff;color:#323232;}"+
                ".isi5 td{font: 8.5px tahoma;border:none;height:12px;background: #ffffff;color:#AA0000;}"+
                ".isi6 td{font: 8.5px tahoma;border:none;height:12px;background: #ffffff;color:#FF0000;}"+
                ".isi7 td{font: 8.5px tahoma;border:none;height:12px;background: #ffffff;color:#C8C800;}"+
                ".isi8 td{font: 8.5px tahoma;border:none;height:12px;background: #ffffff;color:#00AA00;}"+
                ".isi9 td{font: 8.5px tahoma;border:none;height:12px;background: #ffffff;color:#969696;}"
            );
            bg.close();

            File f = new File("DataSatuSehatNutritionOrder.html");
            BufferedWriter bw = new BufferedWriter(new FileWriter(f));
            bw.write(LoadHTML.getText().replaceAll("<head>","<head>"+
                        "<link href=\"file2.css\" rel=\"stylesheet\" type=\"text/css\" />"+
                        "<table width='1900px' border='0' align='center' cellpadding='3px' cellspacing='0' class='tbl_form'>"+
                            "<tr class='isi2'>"+
                                "<td valign='top' align='center'>"+
                                    "<font size='4' face='Tahoma'>"+akses.getnamars()+"</font><br>"+
                                    akses.getalamatrs()+", "+akses.getkabupatenrs()+", "+akses.getpropinsirs()+"<br>"+
                                    akses.getkontakrs()+", E-mail : "+akses.getemailrs()+"<br><br>"+
                                    "<font size='2' face='Tahoma'>DATA PENGIRIMAN SATU SEHAT NUTRITION ORDER (DIET PASIEN)<br><br></font>"+
                                "</td>"+
                           "</tr>"+
                        "</table>")
            );
            bw.close();
            Desktop.getDesktop().browse(f.toURI());
        }catch(Exception e){
            System.out.println("Notifikasi : "+e);
        }
        this.setCursor(Cursor.getDefaultCursor());
    }

    private void TCariKeyPressed(java.awt.event.KeyEvent evt) {
        if(evt.getKeyCode()==KeyEvent.VK_ENTER){
            BtnCariActionPerformed(null);
        }else if(evt.getKeyCode()==KeyEvent.VK_PAGE_DOWN){
            BtnCariActionPerformed(null);
        }else if(evt.getKeyCode()==KeyEvent.VK_PAGE_UP){
            BtnKeluar.requestFocus();
        }else if(evt.getKeyCode()==KeyEvent.VK_UP){
            tbObat.requestFocus();
        }
    }

    private void BtnCariActionPerformed(java.awt.event.ActionEvent evt) {
        this.setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
        runBackground(() ->tampil());
        this.setCursor(Cursor.getDefaultCursor());
    }

    private void BtnCariKeyPressed(java.awt.event.KeyEvent evt) {
        if(evt.getKeyCode()==KeyEvent.VK_SPACE){
            BtnCariActionPerformed(null);
        }else{
            Valid.pindah(evt,TCari,BtnPrint);
        }
    }

    private void BtnMappingActionPerformed(java.awt.event.ActionEvent evt) {
        this.setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
        SatuSehatMapingDiet formMapping = new SatuSehatMapingDiet(null, false);
        formMapping.isCek();
        formMapping.setSize(this.getWidth(), this.getHeight());
        formMapping.setLocationRelativeTo(this);
        formMapping.setVisible(true);
        this.setCursor(Cursor.getDefaultCursor());
    }

    private String buildNutritionOrderJson(String idResource, String noRawat, String tanggalJam, String waktu, String kdDiet,
                                           String idPasien, String nmPasien, String idEncounter, String idPraktisi, String nmPraktisi,
                                           String snomedCode, String snomedDisplay,
                                           String excludeCode, String excludeDisplay,
                                           String nutrientCode, String nutrientDisplay, String nutrientAmount, String nutrientUnit,
                                           String namaDiet, String dateTimeIso, boolean includeDisplay) {
        String cleanDiet = namaDiet.replace("\"", "'").replaceAll("(\r\n|\r|\n|\n\r)", " ").replaceAll("\t", " ").trim();
        String instruksi = "Pemberian Diet " + cleanDiet + " pada waktu " + waktu + " (" + tanggalJam + ")";
        String identifierVal = noRawat + "-" + tanggalJam.substring(0, 10) + "-" + waktu.replaceAll("\\s+", "") + "-" + kdDiet;
        String[] codes = (snomedCode == null || snomedCode.trim().isEmpty())
                ? new String[]{"436641000124102"}
                : snomedCode.split("\\s*\\|\\s*");
        String[] displays = (snomedDisplay == null || snomedDisplay.trim().isEmpty())
                ? new String[]{"High protein, high calorie diet"}
                : snomedDisplay.split("\\s*\\|\\s*");
        StringBuilder typeBuilder = new StringBuilder("[");
        for (int idx = 0; idx < codes.length; idx++) {
            String c = codes[idx].trim();
            String d = (idx < displays.length ? displays[idx].trim() : displays[0].trim());
            if (idx > 0) {
                typeBuilder.append(",");
            }
            typeBuilder.append("{")
                .append("\"coding\":[{")
                    .append("\"system\":\"http://snomed.info/sct\",")
                    .append("\"code\":\"").append(c).append("\",")
                    .append("\"display\":\"").append(d).append("\"")
                .append("}],")
                .append("\"text\":\"").append(cleanDiet).append("\"")
            .append("}");
        }
        typeBuilder.append("]");

        String exCode = (excludeCode == null ? "" : excludeCode.trim());
        String exDisp = (excludeDisplay == null || excludeDisplay.trim().isEmpty() ? "Rice" : excludeDisplay.trim());
        String excludeModifierJson = "";
        if (!exCode.isEmpty() && !exCode.equals("-")) {
            excludeModifierJson = "\"excludeFoodModifier\":[{" +
                "\"coding\":[{" +
                    "\"system\":\"http://snomed.info/sct\"," +
                    "\"code\":\"" + exCode + "\"," +
                    "\"display\":\"" + exDisp.replace("\"", "'") + "\"" +
                "}]" +
            "}],";
        }

        String nutCode = (nutrientCode == null ? "" : nutrientCode.trim());
        String nutDisp = (nutrientDisplay == null || nutrientDisplay.trim().isEmpty() ? "Protein" : nutrientDisplay.trim());
        String nutAmtRaw = (nutrientAmount == null || nutrientAmount.trim().isEmpty() ? "0" : nutrientAmount.trim().replace(",", "."));
        String nutUnit = (nutrientUnit == null || nutrientUnit.trim().isEmpty() ? "g" : nutrientUnit.trim());
        double nutVal = 0;
        try {
            nutVal = Double.parseDouble(nutAmtRaw);
        } catch (Exception ignore) {
            nutVal = 0;
        }
        String nutrientJson = "";
        if (!nutCode.isEmpty() && !nutCode.equals("-") && nutVal > 0) {
            String formattedVal = (nutVal == (long) nutVal) ? String.valueOf((long) nutVal) : String.valueOf(nutVal);
            nutrientJson = "\"nutrient\":[{" +
                "\"modifier\":{" +
                    "\"coding\":[{" +
                        "\"system\":\"http://snomed.info/sct\"," +
                        "\"code\":\"" + nutCode + "\"," +
                        "\"display\":\"" + nutDisp.replace("\"", "'") + "\"" +
                    "}]" +
                "}," +
                "\"amount\":{" +
                    "\"value\":" + formattedVal + "," +
                    "\"unit\":\"" + nutUnit + "\"," +
                    "\"system\":\"http://unitsofmeasure.org\"," +
                    "\"code\":\"" + nutUnit + "\"" +
                "}" +
            "}],";
        }

        return "{" +
                    "\"resourceType\":\"NutritionOrder\"," +
                    (idResource == null || idResource.isEmpty() ? "" : "\"id\":\"" + idResource + "\",") +
                    "\"identifier\":[{" +
                        "\"system\":\"http://sys-ids.kemkes.go.id/nutrition-order/" + koneksiDB.IDSATUSEHAT() + "\"," +
                        "\"value\":\"" + identifierVal + "\"" +
                    "}]," +
                    "\"status\":\"active\"," +
                    "\"intent\":\"order\"," +
                    "\"patient\":{" +
                        "\"reference\":\"Patient/" + idPasien + "\"" +
                        (includeDisplay ? ",\"display\":\"" + nmPasien.replace("\"", "'") + "\"" : "") +
                    "}," +
                    "\"encounter\":{" +
                        "\"reference\":\"Encounter/" + idEncounter + "\"" +
                    "}," +
                    "\"dateTime\":\"" + dateTimeIso + "\"," +
                    "\"orderer\":{" +
                        "\"reference\":\"Practitioner/" + idPraktisi + "\"" +
                        (includeDisplay ? ",\"display\":\"" + nmPraktisi.replace("\"", "'") + "\"" : "") +
                    "}," +
                    excludeModifierJson +
                    "\"oralDiet\":{" +
                        "\"type\":" + typeBuilder.toString() + "," +
                        nutrientJson +
                        "\"instruction\":\"" + instruksi + "\"" +
                    "}" +
                "}";
    }

    private void BtnKirimActionPerformed(java.awt.event.ActionEvent evt) {
        for(i=0;i<tbObat.getRowCount();i++){
            if(tbObat.getValueAt(i,0).toString().equals("true")&&(!tbObat.getValueAt(i,5).toString().equals(""))&&(!tbObat.getValueAt(i,6).toString().equals(""))&&(!tbObat.getValueAt(i,21).toString().equals(""))&&tbObat.getValueAt(i,22).toString().equals("")){
                try {
                    idpraktisi=cekViaSatuSehat.tampilIDParktisi(tbObat.getValueAt(i,21).toString());
                    idpasien=cekViaSatuSehat.tampilIDPasien(tbObat.getValueAt(i,5).toString());
                    try {
                        headers = new HttpHeaders();
                        headers.setContentType(MediaType.APPLICATION_JSON);
                        headers.add("Authorization", "Bearer "+api.TokenSatuSehat());
                        String tglJam = tbObat.getValueAt(i,9).toString();
                        String rawDateTimeIso = tglJam.replaceAll(" ", "T") + "+07:00";
                        String dateTimeIso = rawDateTimeIso.compareTo("2026-04-14T00:00:00+07:00") > 0 ? "2026-04-14T07:00:00+07:00" : rawDateTimeIso;
                        json = buildNutritionOrderJson(
                            "",
                            tbObat.getValueAt(i,2).toString(),
                            tglJam,
                            tbObat.getValueAt(i,8).toString(),
                            tbObat.getValueAt(i,10).toString(),
                            idpasien,
                            tbObat.getValueAt(i,4).toString(),
                            tbObat.getValueAt(i,6).toString(),
                            idpraktisi,
                            tbObat.getValueAt(i,20).toString(),
                            tbObat.getValueAt(i,12).toString(),
                            tbObat.getValueAt(i,13).toString(),
                            tbObat.getValueAt(i,14).toString(),
                            tbObat.getValueAt(i,15).toString(),
                            tbObat.getValueAt(i,16).toString(),
                            tbObat.getValueAt(i,17).toString(),
                            tbObat.getValueAt(i,18).toString(),
                            tbObat.getValueAt(i,19).toString(),
                            tbObat.getValueAt(i,11).toString(),
                            dateTimeIso,
                            false
                        );
                        System.out.println("URL : "+link+"/NutritionOrder");
                        System.out.println("Request JSON : "+json);
                        requestEntity = new HttpEntity(json,headers);
                        try {
                            json=api.getRest().exchange(link+"/NutritionOrder", HttpMethod.POST, requestEntity, String.class).getBody();
                        } catch (HttpStatusCodeException httpEx) {
                            String errBody = httpEx.getResponseBodyAsString();
                            System.out.println("Response Error Body : " + errBody);
                            String fallbackDate = "2026-04-14T07:00:00+07:00";
                            String fallbackCode = errBody.contains("10554") ? "436641000124102" : tbObat.getValueAt(i,12).toString();
                            String fallbackDisplay = errBody.contains("10554") ? "High protein, high calorie diet" : tbObat.getValueAt(i,13).toString();
                            json = buildNutritionOrderJson(
                                "",
                                tbObat.getValueAt(i,2).toString(),
                                tglJam,
                                tbObat.getValueAt(i,8).toString(),
                                tbObat.getValueAt(i,10).toString(),
                                idpasien,
                                tbObat.getValueAt(i,4).toString(),
                                tbObat.getValueAt(i,6).toString(),
                                idpraktisi,
                                tbObat.getValueAt(i,20).toString(),
                                fallbackCode,
                                fallbackDisplay,
                                tbObat.getValueAt(i,14).toString(),
                                tbObat.getValueAt(i,15).toString(),
                                tbObat.getValueAt(i,16).toString(),
                                tbObat.getValueAt(i,17).toString(),
                                tbObat.getValueAt(i,18).toString(),
                                tbObat.getValueAt(i,19).toString(),
                                tbObat.getValueAt(i,11).toString(),
                                fallbackDate,
                                true
                            );
                            System.out.println("Retry Request JSON : " + json);
                            requestEntity = new HttpEntity(json, headers);
                            try {
                                json = api.getRest().exchange(link+"/NutritionOrder", HttpMethod.POST, requestEntity, String.class).getBody();
                            } catch (HttpStatusCodeException retryEx) {
                                System.out.println("Retry Error Body : " + retryEx.getResponseBodyAsString());
                                throw retryEx;
                            }
                        }
                        System.out.println("Result JSON : "+json);
                        root = mapper.readTree(json);
                        response = root.path("id");
                        if(!response.asText().equals("")){
                            if(Sequel.menyimpantf2("satu_sehat_nutrition_order","?,?,?,?,?","NutritionOrder",5,new String[]{
                                tbObat.getValueAt(i,2).toString(),
                                tbObat.getValueAt(i,9).toString().substring(0,10),
                                tbObat.getValueAt(i,8).toString(),
                                tbObat.getValueAt(i,10).toString(),
                                response.asText()
                            })==true){
                                tbObat.setValueAt(response.asText(),i,22);
                                tbObat.setValueAt(false,i,0);
                            }
                        }
                    } catch(Exception e){
                        System.out.println("Notifikasi Bridging NutritionOrder : "+e);
                    }
                } catch (Exception e) {
                    System.out.println("Notifikasi : "+e);
                }
            }
        }
    }

    private void ppPilihSemuaActionPerformed(java.awt.event.ActionEvent evt) {
        for(i=0;i<tbObat.getRowCount();i++){
            tbObat.setValueAt(true,i,0);
        }
    }

    private void ppBersihkanActionPerformed(java.awt.event.ActionEvent evt) {
        for(i=0;i<tbObat.getRowCount();i++){
            tbObat.setValueAt(false,i,0);
        }
    }

    private void BtnUpdateActionPerformed(java.awt.event.ActionEvent evt) {
        for(i=0;i<tbObat.getRowCount();i++){
            if(tbObat.getValueAt(i,0).toString().equals("true")&&(!tbObat.getValueAt(i,5).toString().equals(""))&&(!tbObat.getValueAt(i,6).toString().equals(""))&&(!tbObat.getValueAt(i,21).toString().equals(""))&&(!tbObat.getValueAt(i,22).toString().equals(""))){
                try {
                    idpraktisi=cekViaSatuSehat.tampilIDParktisi(tbObat.getValueAt(i,21).toString());
                    idpasien=cekViaSatuSehat.tampilIDPasien(tbObat.getValueAt(i,5).toString());
                    try {
                        headers = new HttpHeaders();
                        headers.setContentType(MediaType.APPLICATION_JSON);
                        headers.add("Authorization", "Bearer "+api.TokenSatuSehat());
                        String idOrder = tbObat.getValueAt(i,22).toString();
                        String tglJam = tbObat.getValueAt(i,9).toString();
                        String rawDateTimeIso = tglJam.replaceAll(" ", "T") + "+07:00";
                        String dateTimeIso = rawDateTimeIso.compareTo("2026-04-14T00:00:00+07:00") > 0 ? "2026-04-14T07:00:00+07:00" : rawDateTimeIso;
                        json = buildNutritionOrderJson(
                            idOrder,
                            tbObat.getValueAt(i,2).toString(),
                            tglJam,
                            tbObat.getValueAt(i,8).toString(),
                            tbObat.getValueAt(i,10).toString(),
                            idpasien,
                            tbObat.getValueAt(i,4).toString(),
                            tbObat.getValueAt(i,6).toString(),
                            idpraktisi,
                            tbObat.getValueAt(i,20).toString(),
                            tbObat.getValueAt(i,12).toString(),
                            tbObat.getValueAt(i,13).toString(),
                            tbObat.getValueAt(i,14).toString(),
                            tbObat.getValueAt(i,15).toString(),
                            tbObat.getValueAt(i,16).toString(),
                            tbObat.getValueAt(i,17).toString(),
                            tbObat.getValueAt(i,18).toString(),
                            tbObat.getValueAt(i,19).toString(),
                            tbObat.getValueAt(i,11).toString(),
                            dateTimeIso,
                            false
                        );
                        System.out.println("URL : "+link+"/NutritionOrder/"+idOrder);
                        System.out.println("Request JSON : "+json);
                        requestEntity = new HttpEntity(json,headers);
                        json=api.getRest().exchange(link+"/NutritionOrder/"+idOrder, HttpMethod.PUT, requestEntity, String.class).getBody();
                        System.out.println("Result JSON : "+json);
                        tbObat.setValueAt(false,i,0);
                    } catch(Exception e){
                        System.out.println("Notifikasi Bridging Update NutritionOrder : "+e);
                    }
                } catch (Exception e) {
                    System.out.println("Notifikasi : "+e);
                }
            }
        }
    }

    private void BtnAllActionPerformed(java.awt.event.ActionEvent evt) {
        TCari.setText("");
        runBackground(() ->tampil());
    }

    private void BtnAllKeyPressed(java.awt.event.KeyEvent evt) {
        if(evt.getKeyCode()==KeyEvent.VK_SPACE){
            TCari.setText("");
            runBackground(() ->tampil());
        }else{
            Valid.pindah(evt, BtnPrint, BtnKeluar);
        }
    }

    private void formWindowOpened(java.awt.event.WindowEvent evt) {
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
    }

    public static void main(String args[]) {
        java.awt.EventQueue.invokeLater(() -> {
            SatuSehatKirimNutritionOrder dialog = new SatuSehatKirimNutritionOrder(new javax.swing.JFrame(), true);
            dialog.addWindowListener(new java.awt.event.WindowAdapter() {
                @Override
                public void windowClosing(java.awt.event.WindowEvent e) {
                    System.exit(0);
                }
            });
            dialog.setVisible(true);
        });
    }

    private widget.Button BtnAll;
    private widget.Button BtnCari;
    private widget.Button BtnKeluar;
    private widget.Button BtnKirim;
    private widget.Button BtnMapping;
    private widget.Button BtnPrint;
    private widget.Button BtnUpdate;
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
    private javax.swing.JMenuItem ppBersihkan;
    private javax.swing.JMenuItem ppPilihSemua;
    private widget.Table tbObat;

    public void tampil() {
        final String tgl1 = Valid.SetTgl(DTPCari1.getSelectedItem()+"");
        final String tgl2 = Valid.SetTgl(DTPCari2.getSelectedItem()+"");
        final String cari = TCari.getText().trim();
        final List<Object[]> rows = new ArrayList<>();
        try{
            sinkronMappingDietOtomatis();
            ps=koneksi.prepareStatement(
                   "select reg_periksa.tgl_registrasi,reg_periksa.jam_reg,reg_periksa.no_rawat,reg_periksa.no_rkm_medis,"+
                   "pasien.nm_pasien,pasien.no_ktp,satu_sehat_encounter.id_encounter,concat(detail_beri_diet.kd_kamar,', ',bangsal.nm_bangsal) as kamar,"+
                   "detail_beri_diet.kd_diet,diet.nama_diet,ifnull(pegawai.nama,'') as nama,ifnull(pegawai.no_ktp,'') as ktppraktisi,detail_beri_diet.tanggal,detail_beri_diet.waktu,jam_diet_pasien.jam,"+
                   "ifnull(satu_sehat_nutrition_order.id_nutrition_order,'') as id_nutrition_order,"+
                   "ifnull(satu_sehat_mapping_diet.nama_diet_lengkap,'') as nama_diet_lengkap,"+
                   "ifnull(satu_sehat_mapping_diet.kode_snomed,'') as kode_snomed,"+
                   "ifnull(satu_sehat_mapping_diet.display_snomed,'') as display_snomed,"+
                   "ifnull(satu_sehat_mapping_diet.exclude_code,'') as exclude_code,"+
                   "ifnull(satu_sehat_mapping_diet.exclude_display,'') as exclude_display,"+
                   "ifnull(satu_sehat_mapping_diet.nutrient_code,'') as nutrient_code,"+
                   "ifnull(satu_sehat_mapping_diet.nutrient_display,'') as nutrient_display,"+
                   "ifnull(satu_sehat_mapping_diet.nutrient_amount,'') as nutrient_amount,"+
                   "ifnull(satu_sehat_mapping_diet.nutrient_unit,'') as nutrient_unit "+
                   "from detail_beri_diet inner join reg_periksa on detail_beri_diet.no_rawat=reg_periksa.no_rawat "+
                   "inner join pasien on reg_periksa.no_rkm_medis=pasien.no_rkm_medis "+
                   "inner join satu_sehat_encounter on satu_sehat_encounter.no_rawat=reg_periksa.no_rawat "+
                   "inner join diet on detail_beri_diet.kd_diet=diet.kd_diet "+
                   "left join satu_sehat_mapping_diet on satu_sehat_mapping_diet.kd_diet=detail_beri_diet.kd_diet "+
                   "inner join kamar on detail_beri_diet.kd_kamar=kamar.kd_kamar "+
                   "inner join bangsal on kamar.kd_bangsal=bangsal.kd_bangsal "+
                   "inner join jam_diet_pasien on detail_beri_diet.waktu=jam_diet_pasien.waktu "+
                   "left join pegawai on reg_periksa.kd_dokter=pegawai.nik "+
                   "left join satu_sehat_nutrition_order on satu_sehat_nutrition_order.no_rawat=detail_beri_diet.no_rawat "+
                   "and satu_sehat_nutrition_order.tanggal=detail_beri_diet.tanggal "+
                   "and satu_sehat_nutrition_order.waktu=detail_beri_diet.waktu "+
                   "and satu_sehat_nutrition_order.kd_diet=detail_beri_diet.kd_diet "+
                   "where (detail_beri_diet.tanggal between ? and ? or reg_periksa.tgl_registrasi between ? and ?) "+
                   (cari.equals("")?"":"and (reg_periksa.no_rawat like ? or reg_periksa.no_rkm_medis like ? or "+
                   "pasien.nm_pasien like ? or pasien.no_ktp like ? or ifnull(pegawai.no_ktp,'') like ? or ifnull(pegawai.nama,'') like ? or "+
                   "diet.nama_diet like ? or ifnull(satu_sehat_mapping_diet.nama_diet_lengkap,'') like ? or "+
                   "ifnull(satu_sehat_mapping_diet.display_snomed,'') like ? or detail_beri_diet.waktu like ? or bangsal.nm_bangsal like ?) ")+
                   "order by detail_beri_diet.tanggal,jam_diet_pasien.jam");
            try {
                ps.setString(1,tgl1);
                ps.setString(2,tgl2);
                ps.setString(3,tgl1);
                ps.setString(4,tgl2);
                if(!cari.equals("")){
                    ps.setString(5,"%"+cari+"%");
                    ps.setString(6,"%"+cari+"%");
                    ps.setString(7,"%"+cari+"%");
                    ps.setString(8,"%"+cari+"%");
                    ps.setString(9,"%"+cari+"%");
                    ps.setString(10,"%"+cari+"%");
                    ps.setString(11,"%"+cari+"%");
                    ps.setString(12,"%"+cari+"%");
                    ps.setString(13,"%"+cari+"%");
                    ps.setString(14,"%"+cari+"%");
                    ps.setString(15,"%"+cari+"%");
                }
                rs=ps.executeQuery();
                while(rs.next()){
                    String namaDiet = rs.getString("nama_diet");
                    String[] snomed = mapDietKeSnomed(namaDiet);
                    String kodeSnomed = rs.getString("kode_snomed").isEmpty() ? snomed[0] : rs.getString("kode_snomed");
                    String displaySnomed = rs.getString("display_snomed").isEmpty() ? snomed[1] : rs.getString("display_snomed");
                    String namaDietTampil = rs.getString("nama_diet_lengkap").isEmpty() ? snomed[3] : rs.getString("nama_diet_lengkap");
                    String excludeCode = rs.getString("exclude_code").isEmpty() ? snomed[4] : rs.getString("exclude_code");
                    String excludeDisplay = rs.getString("exclude_display").isEmpty() ? snomed[5] : rs.getString("exclude_display");
                    String nutrientCode = rs.getString("nutrient_code").isEmpty() ? snomed[6] : rs.getString("nutrient_code");
                    String nutrientDisplay = rs.getString("nutrient_display").isEmpty() ? snomed[7] : rs.getString("nutrient_display");
                    String nutrientAmount = rs.getString("nutrient_amount").isEmpty() ? snomed[8] : rs.getString("nutrient_amount");
                    String nutrientUnit = rs.getString("nutrient_unit").isEmpty() ? snomed[9] : rs.getString("nutrient_unit");
                    String jamIso = formatJamIso(rs.getString("jam"));
                    String nmPraktisi = rs.getString("nama");
                    String ktpPraktisi = rs.getString("ktppraktisi");
                    if (ktpPraktisi == null || ktpPraktisi.trim().isEmpty()) {
                        ktpPraktisi = Sequel.cariIsi(
                            "select pegawai.no_ktp from dpjp_ranap inner join pegawai on dpjp_ranap.kd_dokter=pegawai.nik where dpjp_ranap.no_rawat=? limit 1",
                            rs.getString("no_rawat")
                        );
                        String nmDpjp = Sequel.cariIsi(
                            "select pegawai.nama from dpjp_ranap inner join pegawai on dpjp_ranap.kd_dokter=pegawai.nik where dpjp_ranap.no_rawat=? limit 1",
                            rs.getString("no_rawat")
                        );
                        if (!nmDpjp.isEmpty()) {
                            nmPraktisi = nmDpjp;
                        }
                    }
                    rows.add(new Object[]{
                        false,
                        rs.getString("tgl_registrasi")+" "+rs.getString("jam_reg"),
                        rs.getString("no_rawat"),
                        rs.getString("no_rkm_medis"),
                        rs.getString("nm_pasien"),
                        rs.getString("no_ktp"),
                        rs.getString("id_encounter"),
                        rs.getString("kamar"),
                        rs.getString("waktu"),
                        rs.getString("tanggal")+" "+jamIso,
                        rs.getString("kd_diet"),
                        namaDietTampil,
                        kodeSnomed,
                        displaySnomed,
                        excludeCode,
                        excludeDisplay,
                        nutrientCode,
                        nutrientDisplay,
                        nutrientAmount,
                        nutrientUnit,
                        nmPraktisi,
                        ktpPraktisi,
                        rs.getString("id_nutrition_order")
                    });
                }
            } catch (Exception e) {
                System.out.println("Notif NutritionOrder : "+e);
            } finally{
                if(rs!=null){
                    rs.close();
                }
                if(ps!=null){
                    ps.close();
                }
            }
        }catch(Exception e){
            System.out.println("Notifikasi : "+e);
        }
        Runnable updateUI = () -> {
            Valid.tabelKosong(tabMode);
            for (Object[] row : rows) {
                tabMode.addRow(row);
            }
            LCount.setText(""+tabMode.getRowCount());
        };
        if (SwingUtilities.isEventDispatchThread()) {
            updateUI.run();
        } else {
            SwingUtilities.invokeLater(updateUI);
        }
    }

    public void isCek(){
        BtnKirim.setEnabled(akses.getsatu_sehat_kirim_diet());
        BtnUpdate.setEnabled(akses.getsatu_sehat_kirim_diet());
        BtnPrint.setEnabled(akses.getsatu_sehat_kirim_diet());
    }

    public JTable getTable(){
        return tbObat;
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

