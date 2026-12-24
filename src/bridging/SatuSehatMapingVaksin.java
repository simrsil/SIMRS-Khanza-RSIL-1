/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */

package bridging;

import fungsi.WarnaTable;
import fungsi.akses;
import fungsi.batasInput;
import fungsi.koneksiDB;
import fungsi.sekuel;
import fungsi.validasi;
import inventory.DlgBarang;
import java.awt.BorderLayout;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.awt.event.WindowEvent;
import java.awt.event.WindowListener;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.RejectedExecutionException;
import javax.swing.JOptionPane;
import javax.swing.JTable;
import javax.swing.SwingUtilities;
import javax.swing.event.DocumentEvent;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableColumn;

/**
 *
 * @author dosen
 */
public final class SatuSehatMapingVaksin extends javax.swing.JDialog {
    private final DefaultTableModel tabMode;
    private sekuel Sequel = new sekuel();
    private validasi Valid = new validasi();
    private Connection koneksi = koneksiDB.condb();
    private PreparedStatement ps;
    private ResultSet rs;
    private int i = 0;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private volatile boolean ceksukses = false;

    private static final String SYSTEM_KFA = "http://sys-ids.kemkes.go.id/kfa";
    private static final String SYSTEM_ROUTE_ATC = "http://www.whocc.no/atc";
    private static final String SYSTEM_DOSE_UCUM = "http://unitsofmeasure.org";

    private static volatile List<String[]> kfaVaksinCache = null;

    private static final Set<String> STOP_WORDS_KFA = new HashSet<>(Arrays.asList(
            "VAKSIN", "VACCINE", "INJEKSI", "INJ", "SERBUK", "SUSPENSI", "LARUTAN",
            "CAIRAN", "VIAL", "AMP", "AMPUL", "SYRG", "SYRINGE", "ML", "MG", "MCG",
            "UG", "IU", "LF", "DOSIS", "DOSE", "UMUM", "FOR", "USE", "PRE", "FILLED",
            "DAN", "UNTUK", "ORAL", "TETES", "DROP", "BIO", "FARMA", "BIOFARMA",
            "PASTEUR", "OBAT", "NON", "ALAT", "SATU", "SEHAT", "DUA", "TIGA"
    ));

    /**
     * Creates new form SatuSehatMapingVaksin
     *
     * @param parent
     * @param modal
     */
    public SatuSehatMapingVaksin(java.awt.Frame parent, boolean modal) {
        super(parent, modal);
        initComponents();

        this.setLocation(8, 1);
        setSize(900, 674);

        tabMode = new DefaultTableModel(null, new Object[]{
            "Vaksin Code", "Vaksin System", "Kode Vaksin", "Nama Vaksin", "Vaksin Display", "Route Code",
            "Route System", "Route Display", "Dose Code", "Dose System", "Dose Unit"
        }) {
            @Override
            public boolean isCellEditable(int rowIndex, int colIndex) {
                return false;
            }
        };
        tbJnsPerawatan.setModel(tabMode);

        tbJnsPerawatan.setPreferredScrollableViewportSize(new Dimension(500, 500));
        tbJnsPerawatan.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);

        for (i = 0; i < 11; i++) {
            TableColumn column = tbJnsPerawatan.getColumnModel().getColumn(i);
            if (i == 0) {
                column.setPreferredWidth(90);
            } else if (i == 1) {
                column.setPreferredWidth(185);
            } else if (i == 2) {
                column.setPreferredWidth(85);
            } else if (i == 3) {
                column.setPreferredWidth(180);
            } else if (i == 4) {
                column.setPreferredWidth(230);
            } else if (i == 5) {
                column.setPreferredWidth(115);
            } else if (i == 6) {
                column.setPreferredWidth(175);
            } else if (i == 7) {
                column.setPreferredWidth(155);
            } else if (i == 8) {
                column.setPreferredWidth(65);
            } else if (i == 9) {
                column.setPreferredWidth(165);
            } else if (i == 10) {
                column.setPreferredWidth(65);
            }
        }
        tbJnsPerawatan.setDefaultRenderer(Object.class, new WarnaTable());

        KodeBarang.setDocument(new batasInput((byte) 15).getKata(KodeBarang));
        VaksinCode.setDocument(new batasInput((byte) 15).getKata(VaksinCode));
        VaksinSystem.setDocument(new batasInput((byte) 100).getKata(VaksinSystem));
        VaksinDisplay.setDocument(new batasInput((byte) 80).getKata(VaksinDisplay));
        RouteCode.setDocument(new batasInput((byte) 30).getKata(RouteCode));
        RouteSystem.setDocument(new batasInput((byte) 100).getKata(RouteSystem));
        RouteDisplay.setDocument(new batasInput((byte) 80).getKata(RouteDisplay));
        DoseCode.setDocument(new batasInput((byte) 15).getKata(DoseCode));
        DoseUnit.setDocument(new batasInput((byte) 15).getKata(DoseUnit));
        DoseSystem.setDocument(new batasInput((byte) 80).getKata(DoseSystem));
        TCari.setDocument(new batasInput((byte) 100).getKata(TCari));

        VaksinSystem.setText(SYSTEM_KFA);
        RouteSystem.setText(SYSTEM_ROUTE_ATC);
        DoseCode.setText("mL");
        DoseSystem.setText(SYSTEM_DOSE_UCUM);
        DoseUnit.setText("mL");

        ChkInput.setSelected(true);
        isForm();
    }

    private static String potong(String s, int maxLen) {
        if (s == null) {
            return "";
        }
        String clean = s.trim();
        if (clean.length() <= maxLen) {
            return clean;
        }
        return clean.substring(0, maxLen).trim();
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

    /**
     * Memeriksa apakah suatu barang di tabel databarang merupakan produk vaksin / imunisasi / serum imun.
     * Dirancang ketat agar tidak salah mendeteksi obat biasa (misal: Fluconazole, Angintriz MR, Otopain TT, Imunos).
     */
    public static boolean apakahBarangVaksin(String namaBrng, String namaJenis, String namaKategori, String namaGolongan) {
        String raw = (namaBrng == null ? "" : namaBrng.trim());
        if (raw.isEmpty()) {
            return false;
        }
        String u = raw.toUpperCase();
        String[] tokens = u.split("[^A-Z0-9]+");

        String jU = (namaJenis == null ? "" : namaJenis.toUpperCase());
        String kU = (namaKategori == null ? "" : namaKategori.toUpperCase());
        String gU = (namaGolongan == null ? "" : namaGolongan.toUpperCase());

        // Jika rumah sakit mengelompokkan khusus di Jenis/Kategori/Golongan Vaksin/Imunisasi
        if (jU.contains("VAKSIN") || jU.contains("VACCINE") || jU.contains("IMUNISASI")
                || kU.contains("VAKSIN") || kU.contains("VACCINE") || kU.contains("IMUNISASI")
                || gU.contains("VAKSIN") || gU.contains("VACCINE") || gU.contains("IMUNISASI")) {
            return true;
        }

        // Kata kunci eksplisit vaksin / imunisasi / imunoglobulin
        if (u.contains("VAKSIN") || u.contains("VACCINE") || u.contains("IMUNISASI")
                || u.contains("IMMUNIZATION") || u.contains("IMMUNOGLOBULIN") || u.contains("IMUNOGLOBULIN")
                || hasToken(tokens, "VAKS")) {
            return true;
        }

        // Guard negatif: obat oral tablet/kapsul/sirup/salep/tetes mata/telinga yang bukan vaksin
        if (u.contains("FLUCONAZOL") || u.contains("FLUNARIZIN") || u.contains("FLUOXETIN")
                || u.contains("ISOFLURAN") || u.contains("SEVOFLURAN") || u.contains("ANGINTRIZ")
                || u.contains("PROTAGENTA") || u.contains("IMUNOS") || u.contains("IMBOOST")
                || u.contains("STIMUNO") || u.contains("IMUNPED") || u.contains("IMUNVIT")
                || u.contains("TETES MATA") || u.contains("TETES TELINGA")
                || u.contains("SALEP") || u.contains("KRIM") || u.contains("CREAM")) {
            return false;
        }

        // Nama merek / antigen vaksin spesifik (Program Imunisasi Nasional & Swasta)
        if (hasToken(tokens,
                "BCG", "HB0", "HBV", "UNIJECT", "ENGERIX", "EUVAX", "HEBERBIOVAC", "HYPERHEP", "FOVEPTA",
                "HAVRIX", "AVAXIM", "HEALIVE", "TWINRIX",
                "POLIO", "POLIOMYELITIS", "OPV", "BOPV", "MOPV", "TOPV", "NOPV", "IPV",
                "PENTABIO", "PENTAXIM", "HEXAXIM", "INFANRIX", "TETRAXIM", "PEDIACEL", "TRIPACEL", "EUPENTA",
                "DPT", "DTP", "TDAP", "BOOSTRIX", "ADACEL", "BIOTD", "BIOTT",
                "CAMPAK", "MEASLES", "RUBELLA", "MMR", "MMRV", "PRIORIX", "PROQUAD",
                "PCV", "PCV10", "PCV13", "PCV15", "PCV20", "PREVENAR", "SYNFLORIX", "PNEUMOVAX",
                "ROTAVIRUS", "ROTARIX", "ROTATEQ", "ROTAVAC",
                "HPV", "GARDASIL", "GARDASIL9", "CERVARIX",
                "INFLUENZA", "VAXIGRIP", "FLUBIO", "FLUARIX", "FLUQUADRI", "INFLUVAC",
                "TETANUS", "TETAGAM", "BIOSAT", "TOXOID",
                "VARICELLA", "VARISELA", "VARIVAX", "VARILRIX", "SHINGRIX", "ZOSTAVAX",
                "MENINGITIS", "MENINGOCOCCAL", "MENIVAX", "MENACTRA", "MENVEO", "NIMENRIX", "FORMENING", "BEXSERO",
                "IMOJEV", "RABIES", "VERORAB", "CHIRORAB", "RABIPUR",
                "TYPHIM", "VIVAXIM", "QDENGA", "DENGVAXIA",
                "ACTHIB", "HIBERIX", "STAMARIL",
                "CORONAVAC", "SINOVAC", "COMIRNATY", "SPIKEVAX", "VAXZEVRIA", "INDOVAC", "COVAXIN",
                "CONVIDECIA", "COV2BIO", "SINOPHARM", "INAVAC")) {
            return true;
        }

        // Frasa gabungan spesifik (aman dari false-positive)
        if (u.contains("HEPATITIS B") || u.contains("HEP B") || u.contains("HEP.B") || u.contains("HEP-B")
                || u.contains("HB 0") || u.contains("HB-0")
                || u.contains("HEPATITIS A") || u.contains("HEP A") || u.contains("HEP.A") || u.contains("HEP-A")
                || u.contains("BIO TD") || u.contains("BIO-TD") || u.contains("BIO TT") || u.contains("BIO-TT")
                || u.contains("ACT-HIB") || u.contains("JAPANESE ENCEPHALITIS") || u.contains("YELLOW FEVER")
                || u.contains("ANTI TETANUS") || u.contains("SERUM ANTI") || u.contains("M-M-R")
                || u.contains("COVID-19") || u.contains("COVID 19")) {
            return true;
        }

        // Token pendek yang hanya valid sebagai vaksin jika disertai konteks injeksi/vial/serum
        boolean isSediaanSuntik = u.contains("INJ") || u.contains("VIAL") || u.contains("AMP")
                || u.contains("SYRG") || u.contains("SERUM") || u.contains("0,5") || u.contains("0.5")
                || jU.contains("SUNTIK") || jU.contains("NON ORAL") || jU.contains("AMPUL");
        if (isSediaanSuntik && hasToken(tokens, "ATS", "HIB", "TYPHOID", "TIFOID", "DENGUE")) {
            return true;
        }
        if (hasToken(tokens, "ATS") && !u.contains("TAB") && !u.contains("SYR") && !u.contains("SALEP")) {
            return true;
        }

        return false;
    }

    /**
     * Memuat indeks entri vaksin dari ./cache/kfa.iyem (streaming tanpa dependensi Jackson).
     * Tiap elemen: [Code, System, Display, UpperDisplay]
     */
    private static List<String[]> muatCacheKfaVaksin() {
        if (kfaVaksinCache != null) {
            return kfaVaksinCache;
        }
        List<String[]> list = new ArrayList<>();
        File file = new File("./cache/kfa.iyem");
        if (!file.exists()) {
            kfaVaksinCache = list;
            return list;
        }
        Pattern patField = Pattern.compile("\"(Code|System|Display)\"\\s*:\\s*\"((?:\\\\.|[^\"\\\\])*)\"");
        BufferedReader br = null;
        try {
            br = new BufferedReader(new InputStreamReader(new FileInputStream(file), StandardCharsets.UTF_8));
            String line;
            String code = "";
            String sys = "";
            String disp = "";
            while ((line = br.readLine()) != null) {
                Matcher m = patField.matcher(line);
                while (m.find()) {
                    String key = m.group(1);
                    String val = m.group(2).replace("\\\"", "\"").replace("\\\\", "\\").trim();
                    if ("Code".equals(key)) {
                        code = val;
                        sys = "";
                        disp = "";
                    } else if ("System".equals(key)) {
                        sys = val;
                    } else if ("Display".equals(key)) {
                        disp = val;
                        if (!code.isEmpty() && !disp.isEmpty() && !code.startsWith("KFATEST")
                                && (code.startsWith("93") || code.startsWith("92"))) {
                            String up = disp.toUpperCase();
                            if (up.contains("VAKSIN") || up.contains("VACCINE") || up.contains("IMMUNOGLOBULIN")
                                    || up.contains("SERUM ANTI TETANUS") || up.contains("TOXOID")
                                    || up.contains("PENTABIO") || up.contains("HEXAXIM") || up.contains("PENTAXIM")
                                    || up.contains("TETRAXIM") || up.contains("INFANRIX") || up.contains("BOOSTRIX")
                                    || up.contains("ADACEL") || up.contains("PREVENAR") || up.contains("SYNFLORIX")
                                    || up.contains("PNEUMOCOCCAL") || up.contains("ROTARIX") || up.contains("ROTATEQ")
                                    || up.contains("GARDASIL") || up.contains("CERVARIX") || up.contains("PAPILLOMAVIRUS")
                                    || up.contains("VAXIGRIP") || up.contains("FLUARIX") || up.contains("FLUBIO")
                                    || up.contains("ENGERIX") || up.contains("EUVAX") || up.contains("HEPATITIS B")
                                    || up.contains("HEPATITIS A") || up.contains("HAVRIX") || up.contains("AVAXIM")
                                    || up.contains("TWINRIX") || up.contains("MENACTRA") || up.contains("MENIVAX")
                                    || up.contains("MENVEO") || up.contains("VERORAB") || up.contains("CHIRORAB")
                                    || up.contains("TYPHIM") || up.contains("VIVAXIM") || up.contains("IMOJEV")
                                    || up.contains("DENGVAXIA") || up.contains("VARIVAX") || up.contains("PRIORIX")
                                    || up.contains("PROQUAD") || up.contains("TETAGAM") || up.contains("BIOSAT")
                                    || up.contains("POLIOMYELITIS") || up.contains("BCG")) {
                                list.add(new String[]{
                                    code,
                                    sys.isEmpty() ? SYSTEM_KFA : sys,
                                    disp,
                                    up
                                });
                            }
                        }
                        code = "";
                        sys = "";
                        disp = "";
                    }
                }
            }
        } catch (Exception e) {
            System.out.println("Notif Muat Cache KFA Vaksin : " + e);
        } finally {
            if (br != null) {
                try {
                    br.close();
                } catch (Exception ignore) {
                }
            }
        }
        kfaVaksinCache = list;
        return list;
    }

    private static String[] cariDiCacheKfa(String namaBrng) {
        List<String[]> cache = muatCacheKfaVaksin();
        if (cache.isEmpty() || namaBrng == null || namaBrng.trim().isEmpty()) {
            return null;
        }
        String[] rawTokens = namaBrng.toUpperCase().split("[^A-Z0-9]+");
        List<String> queryTokens = new ArrayList<>();
        for (String t : rawTokens) {
            if (t.length() >= 3 && !STOP_WORDS_KFA.contains(t) && !t.matches("\\d+")) {
                queryTokens.add(t);
            }
        }
        if (queryTokens.isEmpty()) {
            return null;
        }

        String[] best = null;
        int bestScore = 0;
        for (String[] entry : cache) {
            String dispUp = entry[3];
            int score = 0;
            for (String qt : queryTokens) {
                if (dispUp.contains(qt)) {
                    score += (qt.length() >= 5 ? 4 : 2);
                }
            }
            if (score > 0) {
                if (entry[0].startsWith("93")) {
                    score += 1; // Prioritaskan KFA Produk Aktual (93...) dibanding Virtual (92...)
                }
                if (score > bestScore) {
                    bestScore = score;
                    best = entry;
                }
            }
        }
        if (best != null && bestScore >= 4) {
            return best;
        }
        return null;
    }

    /**
     * Menentukan rute pemberian & satuan dosis standar SATUSEHAT berdasarkan nama vaksin / display KFA.
     * Return String[6]: [routeCode, routeSystem, routeDisplay, doseCode, doseSystem, doseUnit]
     */
    public static String[] deteksiRouteDanDosisVaksin(String teksVaksin) {
        String u = (teksVaksin == null ? "" : teksVaksin.toUpperCase());
        String[] tokens = u.split("[^A-Z0-9]+");

        // 1. Oral (OPV / Polio Oral / Rotavirus / Rotarix / Rotateq)
        if (u.contains("ORAL") || u.contains("TETES") || u.contains("ROTAVIRUS")
                || hasToken(tokens, "OPV", "BOPV", "MOPV", "TOPV", "NOPV", "ROTARIX", "ROTATEQ", "ROTAVAC")
                || (u.contains("POLIO") && !u.contains("IPV") && !u.contains("INAKTIF") && !u.contains("INACTIVATED") && !u.contains("INJ"))) {
            return new String[]{
                "O", SYSTEM_ROUTE_ATC, "Oral",
                "mL", SYSTEM_DOSE_UCUM, "mL"
            };
        }

        // 2. Intradermal / Intrakutan (BCG)
        if (hasToken(tokens, "BCG") || u.contains("INTRADERMAL") || u.contains("INTRAKUTAN")) {
            return new String[]{
                "inj.intradermal", SYSTEM_ROUTE_ATC, "Injection Intradermal",
                "mL", SYSTEM_DOSE_UCUM, "mL"
            };
        }

        // 3. Subcutaneous / Subkutan (Campak, MR, MMR, MMRV, Varicella, JE, Yellow Fever, Dengue, Menivax)
        if (u.contains("SUBCUTAN") || u.contains("SUBKUTAN")
                || u.contains("CAMPAK") || u.contains("MEASLES") || u.contains("RUBELLA")
                || u.contains("M/R") || u.contains("M-M-R")
                || u.contains("VARICELLA") || u.contains("VARISELA")
                || u.contains("YELLOW FEVER") || u.contains("JAPANESE ENCEPHALITIS")
                || hasToken(tokens, "MMR", "MMRV", "PRIORIX", "PROQUAD", "VARIVAX", "VARILRIX",
                        "IMOJEV", "JE", "STAMARIL", "DENGVAXIA", "QDENGA", "DENGUE", "MENIVAX")) {
            return new String[]{
                "inj.subcutaneous", SYSTEM_ROUTE_ATC, "Injection Subcutaneous",
                "mL", SYSTEM_DOSE_UCUM, "mL"
            };
        }

        // 4. Default Intramuscular (DPT, Pentabio, Hexaxim, Hep B, IPV, PCV, HPV, Influenza, TT/Td/Tdap, Tetagam, ATS, Rabies, Tifoid, COVID-19, dll.)
        return new String[]{
            "inj.intramuscular", SYSTEM_ROUTE_ATC, "Injection Intramuscular",
            "mL", SYSTEM_DOSE_UCUM, "mL"
        };
    }

    /**
     * Menguraikan nama barang vaksin RS secara otomatis ke standar KFA + Route + Dose SATUSEHAT.
     * Prioritas:
     * 1) Kode KFA yang sudah ada di satu_sehat_mapping_obat (jika valid)
     * 2) Kamus bawaan kode KFA resmi Kemenkes (diverifikasi dari cache/kfa.iyem)
     * 3) Pencarian kemiripan nama di ./cache/kfa.iyem
     *
     * Return String[10]:
     * [0]=vaksin_code, [1]=vaksin_system, [2]=vaksin_display,
     * [3]=route_code, [4]=route_system, [5]=route_display,
     * [6]=dose_code, [7]=dose_system, [8]=dose_unit,
     * [9]=sumber ("OBAT_KFA" | "KAMUS" | "CACHE_KFA" | "")
     */
    public static String[] uraikanVaksinOtomatis(String namaBrng, String kfaCodeObat, String kfaSystemObat, String kfaDisplayObat) {
        String raw = (namaBrng == null ? "" : namaBrng.trim());
        String u = raw.toUpperCase();
        String[] tokens = u.split("[^A-Z0-9]+");

        String vaksinCode = "";
        String vaksinSystem = SYSTEM_KFA;
        String vaksinDisplay = "";
        String sumber = "";

        // Prioritas 1: Reuse mapping KFA dari satu_sehat_mapping_obat jika sudah valid
        if (kfaCodeObat != null && !kfaCodeObat.trim().isEmpty()
                && !kfaCodeObat.trim().startsWith("KFATEST")) {
            String kc = kfaCodeObat.trim();
            String ks = (kfaSystemObat == null || kfaSystemObat.trim().isEmpty()) ? SYSTEM_KFA : kfaSystemObat.trim();
            if (kc.startsWith("92") || kc.startsWith("93") || kc.startsWith("VG") || ks.toLowerCase().contains("kfa")) {
                vaksinCode = potong(kc, 15);
                vaksinSystem = potong(ks, 100);
                vaksinDisplay = potong((kfaDisplayObat == null || kfaDisplayObat.trim().isEmpty()) ? raw : kfaDisplayObat.trim(), 80);
                sumber = "OBAT_KFA";
            }
        }

        // Prioritas 2: Kamus resmi KFA Kemenkes (semua kode terverifikasi di ./cache/kfa.iyem)
        if (vaksinCode.isEmpty()) {
            String[] matched = cocokkanKamusKfaVaksin(u, tokens);
            if (matched != null) {
                vaksinCode = potong(matched[0], 15);
                vaksinSystem = SYSTEM_KFA;
                vaksinDisplay = potong(matched[1], 80);
                sumber = "KAMUS";
            }
        }

        // Prioritas 3: Fallback pencarian kemiripan di ./cache/kfa.iyem
        if (vaksinCode.isEmpty()) {
            String[] dariCache = cariDiCacheKfa(raw);
            if (dariCache != null) {
                vaksinCode = potong(dariCache[0], 15);
                vaksinSystem = potong(dariCache[1], 100);
                vaksinDisplay = potong(dariCache[2], 80);
                sumber = "CACHE_KFA";
            }
        }

        String[] rd = deteksiRouteDanDosisVaksin(raw + " " + vaksinDisplay);
        return new String[]{
            vaksinCode,
            vaksinSystem,
            vaksinDisplay,
            potong(rd[0], 30),
            potong(rd[1], 100),
            potong(rd[2], 80),
            potong(rd[3], 15),
            potong(rd[4], 80),
            potong(rd[5], 15),
            sumber
        };
    }

    private static String[] cocokkanKamusKfaVaksin(String u, String[] tokens) {
        // 1. BCG
        if (hasToken(tokens, "BCG")) {
            if (u.contains("AJ") || u.contains("0,75") || u.contains("0.75")) {
                return new String[]{"93004566", "Vaksin BCG Kering 0,75 mg/mL Serbuk Injeksi (10, AJ Vaccine)"};
            }
            return new String[]{"93005208", "Vaksin BCG Kering 0,375 mg/mL Serbuk Injeksi (20, BIO FARMA)"};
        }

        // 2. Human Hepatitis B Immunoglobulin (HBIg)
        if ((u.contains("HEPATITIS B") || u.contains("HEP B") || hasToken(tokens, "HYPERHEP", "FOVEPTA", "HBIG"))
                && (u.contains("IMMUNOGLOBULIN") || u.contains("IMUNOGLOBULIN") || hasToken(tokens, "HYPERHEP", "FOVEPTA", "HBIG"))) {
            if (hasToken(tokens, "FOVEPTA") || u.contains("500")) {
                return new String[]{"93012122", "Human Hepatitis B Immunoglobulin 500 IU Injeksi (FOVEPTA)"};
            }
            if (hasToken(tokens, "HYPERHEP")) {
                return new String[]{"93015841", "Human Hepatitis B Immunoglobulin 220 IU Injeksi (HYPERHEP B S/D, 0.5 mL)"};
            }
            return new String[]{"92002357", "Human Hepatitis B Immunoglobulin 200 IU Injeksi"};
        }

        // 3. Hepatitis A + B (Twinrix)
        if (hasToken(tokens, "TWINRIX")) {
            return new String[]{"93015265", "Vaksin Hepatitis A 720 IU / Hepatitis B 20 mcg 1,0 mL Suspensi Injeksi (TWINRIX)"};
        }

        // 4. Hepatitis A + Typhoid (Vivaxim)
        if (hasToken(tokens, "VIVAXIM")) {
            return new String[]{"93014218", "Inactivated Hepatitis A Virus 160 IU / Typhoid vi 25 mcg 0.5 mL (VIVAXIM)"};
        }

        // 5. Hepatitis A
        if (u.contains("HEPATITIS A") || u.contains("HEP A") || u.contains("HEP.A") || u.contains("HEP-A")
                || hasToken(tokens, "HAVRIX", "AVAXIM", "HEALIVE")) {
            boolean ped = u.contains("PED") || u.contains("ANAK") || u.contains("JUNIOR") || u.contains("720") || u.contains("80");
            if (hasToken(tokens, "AVAXIM")) {
                return ped
                        ? new String[]{"93014157", "Inactivated Hepatitis A Virus 80 ELISA Unit/0,5 mL Injeksi (AVAXIM 80 PEDIATRIC)"}
                        : new String[]{"93004691", "Vaksin Hepatitis A 160 IU 0.5 mL Suspensi Injeksi (1, AVAXIM)"};
            }
            if (hasToken(tokens, "HAVRIX")) {
                return ped
                        ? new String[]{"93010320", "Vaksin Hepatitis A 720 IU 0,5 mL Suspensi Injeksi (HAVRIX 720 JUNIOR)"}
                        : new String[]{"93015071", "Vaksin Hepatitis A 1440 IU 1,0 mL Suspensi Injeksi (HAVRIX 1440 ADULT)"};
            }
            if (hasToken(tokens, "HEALIVE")) {
                return new String[]{"93012858", "Vaksin Hepatitis A 250 IU 0,5 mL Injeksi (HEALIVE)"};
            }
            return new String[]{"92002194", "Vaksin Hepatitis A 160 IU 0.5 mL Suspensi Injeksi"};
        }

        // 6. Kombinasi Hexavalen / Pentavalen / Tetravalen (cek sebelum Hep B / Polio / DPT tunggal)
        if (hasToken(tokens, "HEXAXIM")) {
            return new String[]{"93014388", "Vaksin DTaP - IPV - HB - Hib 0,5 mL Suspensi Injeksi (HEXAXIM)"};
        }
        if (hasToken(tokens, "INFANRIX")) {
            if (u.contains("HEXA")) {
                return new String[]{"93015113", "INFANRIX HEXA 0,5mL Suspensi Injeksi (INFANRIX HEXA)"};
            }
            return new String[]{"93015263", "INFANRIX-IPV+HIB 0,5 mL Suspensi Injeksi (INFANRIX-IPV+HIB)"};
        }
        if (hasToken(tokens, "PENTAXIM")) {
            return new String[]{"93014408", "Vaksin DTaP - IPV - Hib 0,5 mL Serbuk Untuk Injeksi (PENTAXIM)"};
        }
        if (hasToken(tokens, "TETRAXIM")) {
            return new String[]{"93014212", "Vaksin DTaP - IPV 0.5 mL Suspensi Injeksi (TETRAXIM)"};
        }
        if (hasToken(tokens, "PENTABIO", "EUPENTA", "PEDIACEL")
                || ((hasToken(tokens, "DPT", "DTP") || u.contains("PENTAVALEN")) && (u.contains("HB") || u.contains("HIB")))) {
            return new String[]{"93001282", "Vaksin DTP - HB - Hib Injeksi (1, PENTABIO)"};
        }

        // 7. Hepatitis B / HB0 / Uniject
        if (u.contains("HEPATITIS B") || u.contains("HEP B") || u.contains("HEP.B") || u.contains("HEP-B")
                || u.contains("HB 0") || u.contains("HB-0")
                || hasToken(tokens, "HB0", "HBV", "UNIJECT", "ENGERIX", "EUVAX", "HEBERBIOVAC")) {
            boolean adult = u.contains("ADULT") || u.contains("DEWASA") || u.contains("20 MCG")
                    || u.contains("20 UG") || u.contains("20MCG") || u.contains("20UG") || u.contains("1 ML");
            if (hasToken(tokens, "ENGERIX")) {
                return adult
                        ? new String[]{"93011776", "Vaksin Hepatitis B Recombinant 20 ug/1 mL Suspensi Injeksi (1, ENGERIX-B ADULT)"}
                        : new String[]{"93015676", "Vaksin Hepatitis B Recombinant 10 ug/0.5 mL Suspensi Injeksi (ENGERIX-B PEDIATRIC)"};
            }
            if (hasToken(tokens, "EUVAX")) {
                return adult
                        ? new String[]{"93014172", "Hepatitis B Surface Antigen 20 mcg/dose Injeksi (EUVAX B ADULT)"}
                        : new String[]{"93014109", "Hepatitis B Surface Antigen 10 mcg/dose (EUVAX B PEDIATRIC)"};
            }
            if (adult) {
                return new String[]{"93005477", "Vaksin Hepatitis B Recombinant 20 ug/1 mL Suspensi Injeksi (1, BIO FARMA)"};
            }
            return new String[]{"92003983", "Vaksin Hepatitis B Recombinant 10 ug/0.5 mL Suspensi Injeksi"};
        }

        // 8. Polio (IPV vs OPV)
        if (hasToken(tokens, "IPV") || (u.contains("POLIO") && (u.contains("INAKTIF") || u.contains("INACTIVATED") || u.contains("SUNTIK") || u.contains("INJ")))) {
            if (u.contains("SHAN")) {
                return new String[]{"93004736", "Vaksin Poliomyelitis Inaktif (IPV) Injeksi (10, Shan IPV)"};
            }
            return new String[]{"93014825", "Vaksin Poliomyelitis Inaktif (IPV) Injeksi (5, BIO FARMA)"};
        }
        if (u.contains("POLIO") || hasToken(tokens, "OPV", "BOPV", "MOPV", "TOPV", "NOPV")) {
            if (hasToken(tokens, "TOPV") || u.contains("TRIVALEN")) {
                return new String[]{"93004980", "Vaksin Poliomyelitis Oral Trivalen 0,5 mL (10, BIO FARMA)"};
            }
            if (hasToken(tokens, "NOPV") || u.contains("TIPE 2") || u.contains("TYPE 2")) {
                return new String[]{"93004996", "Vaksin Poliomyelitis Oral Monovalen Tipe 2 10^5.0 CCID_50/0.1 mL (20, BIO FARMA)"};
            }
            return new String[]{"93004968", "Vaksin Poliomyelitis Oral Bivalent Tipe 1 & 3 Tetes Oral (20, BIO FARMA)"};
        }

        // 9. Tdap / DTP / Td / DT / Tetanus / Tetagam / ATS
        if (hasToken(tokens, "BOOSTRIX")) {
            return new String[]{"93015125", "Boostrix 0,5 mL Suspensi Injeksi (BOOSTRIX)"};
        }
        if (hasToken(tokens, "ADACEL") || hasToken(tokens, "TDAP")) {
            return new String[]{"93014206", "Vaksin Tdap 0.5 mL Injeksi (ADACEL)"};
        }
        if (hasToken(tokens, "TRIPACEL")) {
            return new String[]{"93004711", "Vaksin DTP 0.5 mL Suspensi Injeksi (1, TRIPACEL)"};
        }
        if (hasToken(tokens, "DPT", "DTP")) {
            return new String[]{"93014904", "Vaksin DTP 0.5 mL Suspensi Injeksi (10, BIOFARMA)"};
        }
        if (hasToken(tokens, "TETAGAM")
                || (u.contains("TETANUS") && (u.contains("IMMUNOGLOBULIN") || u.contains("IMUNOGLOBULIN")))) {
            return new String[]{"93008362", "Human Tetanus Immunoglobulin 250 IU Injeksi (TETAGAM P)"};
        }
        if (hasToken(tokens, "BIOSAT", "ATS") || u.contains("ANTI TETANUS") || u.contains("SERUM ANTI TETANUS")) {
            return new String[]{"93014730", "Serum Anti Tetanus Kuda 1.500 IU, 1 mL (1, BIOSAT 1.5)"};
        }
        if (u.contains("BIO TD") || u.contains("BIO-TD") || hasToken(tokens, "BIOTD", "TD")) {
            return new String[]{"93014731", "Vaksin Diphteri Toxoid 2 Lf / Tetanus toxoid 7,5 Lf/0,5 mL Injeksi (1, Bio Td)"};
        }
        if (hasToken(tokens, "DT") && (u.contains("VAKSIN") || u.contains("VACCINE") || u.contains("DIPHT") || u.contains("BIO"))) {
            return new String[]{"93001642", "Vaksin Diphteri Toxoid 20 Lf / Tetanus toxoid 7,5 Lf/0,5 mL Injeksi (10, BIO FARMA)"};
        }
        if (u.contains("TETANUS") || u.contains("BIO TT") || u.contains("BIO-TT") || hasToken(tokens, "BIOTT", "TOXOID")) {
            return new String[]{"93008982", "Vaksin Tetanus Toxoid 10 Lf 0.5 mL (1, BIO-TT)"};
        }

        // 10. Campak / MR / MMR / MMRV
        if (hasToken(tokens, "PROQUAD")) {
            return new String[]{"93015250", "Vaksin Measles / Mumps / Rubella / Varicella 0.5 mL Suspensi Injeksi (PROQUAD)"};
        }
        if (hasToken(tokens, "PRIORIX", "MMRV")) {
            return new String[]{"93015264", "Vaksin Measles / Mumps / Rubella / Varicella 0.5 mL (PRIORIX TETRA)"};
        }
        if (hasToken(tokens, "MMR") || u.contains("M-M-R")) {
            return new String[]{"93015251", "Vaksin M/R 1000 CCID_50/0,5 mL Serbuk Injeksi (1, M-M-R II)"};
        }
        if (u.contains("RUBELLA") || u.contains("M/R")
                || (hasToken(tokens, "MR") && (u.contains("VAKSIN") || u.contains("VACCINE") || u.contains("CAMPAK") || u.contains("BIO") || u.contains("IMUNISASI")))) {
            return new String[]{"93005780", "Vaksin M/R 1000 CCID_50/0,5 mL Serbuk Injeksi (10, BIO FARMA)"};
        }
        if (u.contains("CAMPAK") || u.contains("MEASLES")) {
            return new String[]{"93006986", "Vaksin Campak (Beku Kering) 1.000 CCID50/0,5 mL (10, BIO FARMA)"};
        }

        // 11. PCV / Pneumokokus
        if (hasToken(tokens, "SYNFLORIX", "PCV10") || (hasToken(tokens, "PCV") && u.contains("10"))) {
            return new String[]{"93015262", "Synflorix 0,5 mL Suspensi Injeksi (SYNFLORIX)"};
        }
        if (hasToken(tokens, "PNEUMOVAX") || u.contains("23")) {
            if (hasToken(tokens, "PNEUMOVAX") || u.contains("PNEUMO")) {
                return new String[]{"93015246", "23 Pneumococcal Polysaccharide 25 mcg / 0.5 mL (PNEUMOVAX 23)"};
            }
        }
        if (hasToken(tokens, "PREVENAR", "PCV", "PCV13", "PCV15", "PCV20") || u.contains("PNEUMOCOC") || u.contains("PNEUMOKOK")) {
            return new String[]{"93015937", "Prevenar 13 Suspensi Injeksi (1, PREVENAR 13)"};
        }

        // 12. Rotavirus
        if (hasToken(tokens, "ROTATEQ") || (u.contains("ROTAVIRUS") && u.contains("PENTA"))) {
            return new String[]{"93001653", "Vaksin Rotavirus Pentavalent Larutan Oral (1, ROTATEQ)"};
        }
        if (u.contains("ROTAVIRUS") || hasToken(tokens, "ROTARIX", "ROTAVAC")) {
            return new String[]{"93001652", "Vaksin Rotavirus Live Attenuated 1,5 mL Oral (ROTARIX, 1)"};
        }

        // 13. HPV
        if (hasToken(tokens, "GARDASIL9") || (hasToken(tokens, "GARDASIL", "HPV") && (u.contains(" 9") || u.contains("9-VAL") || u.contains("9 VAL")))) {
            return new String[]{"93015192", "Human Papillomavirus 9 Valent Recombinant Vaccine Injeksi (GARDASIL9)"};
        }
        if (hasToken(tokens, "CERVARIX")) {
            return new String[]{"93015133", "Human Papillomavirus (Types 16, 18) Suspensi Injeksi (CERVARIX)"};
        }
        if (hasToken(tokens, "HPV", "GARDASIL") || u.contains("PAPILLOMAVIRUS")) {
            return new String[]{"93001623", "Vaksin HPV quadrivalent 0,5 mL (1, GARDASIL)"};
        }

        // 14. Influenza
        if (hasToken(tokens, "VAXIGRIP")) {
            if (u.contains("TETRA") || u.contains("QUAD")) {
                return new String[]{"93014522", "Vaksin Influenza Quadrivalent 0,5 mL Suspensi Injeksi (VAXIGRIP TETRA SH)"};
            }
            return new String[]{"93004926", "Vaksin Influenza Split Virion SH 15 ug/0,5 mL Larutan Injeksi (1, VAXIGRIP SH)"};
        }
        if (hasToken(tokens, "FLUARIX")) {
            return new String[]{"93015140", "Vaksin Influenza Quadrivalent Split Virion SH 0,5 mL Suspensi Injeksi (FLUARIX)"};
        }
        if (hasToken(tokens, "FLUBIO")) {
            return new String[]{"93004601", "Vaksin Influenza Trivalent 15 ug (1, FLUBIO HL)"};
        }
        if (u.contains("INFLUENZA") || hasToken(tokens, "FLUQUADRI", "INFLUVAC")) {
            return new String[]{"93006990", "Vaksin Influenza HA Trivalent, 0.5 mL (1, BIO FARMA)"};
        }

        // 15. Varicella
        if (hasToken(tokens, "VARIVAX")) {
            return new String[]{"93015713", "Vaksin Varicella Zoster 0,5 mL Serbuk Injeksi (VARIVAX)"};
        }
        if (u.contains("VARICELLA") || u.contains("VARISELA") || hasToken(tokens, "VARILRIX", "SHINGRIX", "ZOSTAVAX")) {
            return new String[]{"93002539", "Vaksin Varicella 3.3 Log PFU 0.5 mL Serbuk Injeksi (Varicella Vaccine, Live)"};
        }

        // 16. Meningitis / Meningococcal
        if (hasToken(tokens, "MENIVAX")) {
            return new String[]{"93001278", "Vaksin Meningococcal Polysaccharide 50 ug Serbuk Injeksi (MENIVAX ACYW)"};
        }
        if (hasToken(tokens, "MENACTRA")) {
            return new String[]{"93014392", "Vaksin Meningococcal Conjugate ACYW-135 0.5 mL Injeksi (MENACTRA)"};
        }
        if (hasToken(tokens, "MENVEO")) {
            return new String[]{"93015129", "Vaksin Meningococcal Polysaccharide 0,5 mL Larutan Injeksi (MENVEO)"};
        }
        if (hasToken(tokens, "FORMENING")) {
            return new String[]{"93001279", "Vaksin Meningococcal Polysaccharide 50 ug 0,5 mL (FORMENING)"};
        }
        if (u.contains("MENINGITIS") || u.contains("MENINGOCOC") || hasToken(tokens, "NIMENRIX", "BEXSERO")) {
            return new String[]{"92000815", "Vaksin Meningococcal Polysaccharide 50 ug Serbuk Injeksi"};
        }

        // 17. Japanese Encephalitis (JE)
        if (hasToken(tokens, "IMOJEV")) {
            return new String[]{"93014199", "Live Attenuated Japanese Encephalitis Virus 0,5 mL Injeksi (IMOJEV)"};
        }
        if (u.contains("JAPANESE ENCEPHALITIS") || (hasToken(tokens, "JE") && (u.contains("VAKSIN") || u.contains("VACCINE") || u.contains("BIO")))) {
            return new String[]{"93001639", "Vaksin JE 5,4 log PFU/0,5 mL Serbuk Injeksi (5, BIO FARMA)"};
        }

        // 18. Rabies
        if (hasToken(tokens, "CHIRORAB")) {
            return new String[]{"93003763", "Vaksin Rabies Inactivated rabies virus (flury lep) 2,5 IU/mL Injeksi (CHIRORAB)"};
        }
        if (u.contains("RABIES") || hasToken(tokens, "VERORAB", "RABIPUR")) {
            return new String[]{"93001589", "Vaksin Rabies (Wistar PM/WI 38-1503-3M) 2,5 IU/0,5 mL Injeksi (VERORAB)"};
        }

        // 19. Tifoid
        if (hasToken(tokens, "TYPHIM", "TYPHOID", "TIFOID")) {
            return new String[]{"93014183", "Typhoid Vi Polysaccharide 0,025 mg Injeksi (TYPHIM Vi)"};
        }

        // 20. Dengue
        if (hasToken(tokens, "DENGVAXIA", "QDENGA", "DENGUE")) {
            return new String[]{"93014524", "Live Attenuated Dengue Virus Serotype 1-4 0.5 mL Serbuk Injeksi (DENGVAXIA)"};
        }

        // 21. Hib
        if (u.contains("ACT-HIB") || hasToken(tokens, "ACTHIB", "HIBERIX", "HIB")) {
            return new String[]{"93004922", "Vaksin Haemophillus influenzae polisakarida tipe B 10 mg 0,5 mL (1, ACT-HIB)"};
        }

        // 22. Yellow Fever
        if (hasToken(tokens, "STAMARIL") || u.contains("YELLOW FEVER")) {
            return new String[]{"93001560", "Vaksin Yellow Fever 1000 IU 0,5 mL (1, STAMARIL PASTEUR)"};
        }

        // 23. COVID-19
        if (u.contains("COVID") || hasToken(tokens, "CORONAVAC", "SINOVAC", "COMIRNATY", "SPIKEVAX",
                "VAXZEVRIA", "INDOVAC", "COVAXIN", "CONVIDECIA", "COV2BIO", "SINOPHARM", "INAVAC")) {
            if (hasToken(tokens, "INDOVAC")) {
                return new String[]{"93004052", "Vaksin COVID-19 Rekombinan, 25 ug/0.5 mL (10, INDOVAC)"};
            }
            if (hasToken(tokens, "VAXZEVRIA") || u.contains("ASTRA")) {
                return new String[]{"93004035", "Vaksin COVID-19 Recombinant Adenovirus 0.5 mL (10, ASTRAZENECA)"};
            }
            if (hasToken(tokens, "SPIKEVAX") || u.contains("MODERNA")) {
                return new String[]{"93004892", "Vaksin COVID-19 mRNA-1273, 100 ug/0.5 mL (10, SPIKEVAX)"};
            }
            if (hasToken(tokens, "COVAXIN")) {
                return new String[]{"93014531", "Vaksin COVID-19, Inactivated 6 ug/0,5 mL (0,5 mL, COVAXIN)"};
            }
            if (hasToken(tokens, "CONVIDECIA")) {
                return new String[]{"93004423", "Vaksin COVID-19 Recombinant AD-5 Vector, 100 ug/0.5 mL (3, CONVIDECIA)"};
            }
            if (u.contains("JANSSEN")) {
                return new String[]{"93013336", "Vaksin COVID-19 Adenovirus Ad-26 0.5 mL Suspensi Injeksi (JANSSEN)"};
            }
            return new String[]{"93004956", "Vaksin COVID-19, Inactivated 3 ug/0.5 mL (1, CORONAVAC)"};
        }

        return null;
    }

    /**
     * Sinkronisasi & auto-mapping seluruh master barang vaksin aktif di databarang
     * ke tabel satu_sehat_mapping_vaksin. Tidak menimpa data yang sudah dimapping manual.
     *
     * Return int[5]:
     * [0] = total barang vaksin terdeteksi di databarang
     * [1] = jumlah mapping baru berhasil ditambahkan
     * [2] = jumlah mapping lama yang dilengkapi kolom kosongnya / sudah ter-mapping
     * [3] = jumlah yang belum ditemukan kode KFA otomatis
     * [4] = jumlah yang mengambil kode KFA langsung dari satu_sehat_mapping_obat
     */
    public static int[] sinkronMappingVaksinOtomatis(Connection conn) {
        int[] stats = new int[]{0, 0, 0, 0, 0};
        if (conn == null) {
            return stats;
        }
        PreparedStatement psCari = null;
        PreparedStatement psUpsert = null;
        ResultSet rsCari = null;
        try {
            psCari = conn.prepareStatement(
                    "SELECT d.kode_brng, d.nama_brng, "
                    + "IFNULL(j.nama,'') AS nama_jenis, "
                    + "IFNULL(k.nama,'') AS nama_kategori, "
                    + "IFNULL(g.nama,'') AS nama_golongan, "
                    + "IFNULL(mo.obat_code,'') AS kfa_code_obat, "
                    + "IFNULL(mo.obat_system,'') AS kfa_system_obat, "
                    + "IFNULL(mo.obat_display,'') AS kfa_display_obat, "
                    + "IFNULL(mv.kode_brng,'') AS sudah_map "
                    + "FROM databarang d "
                    + "LEFT JOIN jenis j ON d.kdjns = j.kdjns "
                    + "LEFT JOIN kategori_barang k ON d.kode_kategori = k.kode "
                    + "LEFT JOIN golongan_barang g ON d.kode_golongan = g.kode "
                    + "LEFT JOIN satu_sehat_mapping_obat mo ON d.kode_brng = mo.kode_brng "
                    + "LEFT JOIN satu_sehat_mapping_vaksin mv ON d.kode_brng = mv.kode_brng "
                    + "WHERE d.status = '1'"
            );
            psUpsert = conn.prepareStatement(
                    "INSERT INTO satu_sehat_mapping_vaksin ("
                    + "kode_brng, vaksin_code, vaksin_system, vaksin_display, "
                    + "route_code, route_system, route_display, "
                    + "dose_quantity_code, dose_quantity_system, dose_quantity_unit"
                    + ") VALUES (?,?,?,?,?,?,?,?,?,?) "
                    + "ON DUPLICATE KEY UPDATE "
                    + "vaksin_code = IF(IFNULL(vaksin_code,'')='', VALUES(vaksin_code), vaksin_code), "
                    + "vaksin_system = IF(IFNULL(vaksin_system,'')='', VALUES(vaksin_system), vaksin_system), "
                    + "vaksin_display = IF(IFNULL(vaksin_display,'')='', VALUES(vaksin_display), vaksin_display), "
                    + "route_code = IF(IFNULL(route_code,'')='', VALUES(route_code), route_code), "
                    + "route_system = IF(IFNULL(route_system,'')='', VALUES(route_system), route_system), "
                    + "route_display = IF(IFNULL(route_display,'')='', VALUES(route_display), route_display), "
                    + "dose_quantity_code = IF(IFNULL(dose_quantity_code,'')='', VALUES(dose_quantity_code), dose_quantity_code), "
                    + "dose_quantity_system = IF(IFNULL(dose_quantity_system,'')='', VALUES(dose_quantity_system), dose_quantity_system), "
                    + "dose_quantity_unit = IF(IFNULL(dose_quantity_unit,'')='', VALUES(dose_quantity_unit), dose_quantity_unit)"
            );
            rsCari = psCari.executeQuery();
            while (rsCari.next()) {
                String kodeBrng = rsCari.getString("kode_brng");
                String namaBrng = rsCari.getString("nama_brng");
                String namaJenis = rsCari.getString("nama_jenis");
                String namaKategori = rsCari.getString("nama_kategori");
                String namaGolongan = rsCari.getString("nama_golongan");

                if (!apakahBarangVaksin(namaBrng, namaJenis, namaKategori, namaGolongan)) {
                    continue;
                }
                stats[0]++;

                String kfaCodeObat = rsCari.getString("kfa_code_obat");
                String kfaSystemObat = rsCari.getString("kfa_system_obat");
                String kfaDisplayObat = rsCari.getString("kfa_display_obat");
                boolean sudahAda = !rsCari.getString("sudah_map").trim().isEmpty();

                String[] parsed = uraikanVaksinOtomatis(namaBrng, kfaCodeObat, kfaSystemObat, kfaDisplayObat);
                if (parsed[0].isEmpty()) {
                    stats[3]++;
                    continue;
                }
                if ("OBAT_KFA".equals(parsed[9])) {
                    stats[4]++;
                }

                psUpsert.setString(1, potong(kodeBrng, 15));
                psUpsert.setString(2, parsed[0]);
                psUpsert.setString(3, parsed[1]);
                psUpsert.setString(4, parsed[2]);
                psUpsert.setString(5, parsed[3]);
                psUpsert.setString(6, parsed[4]);
                psUpsert.setString(7, parsed[5]);
                psUpsert.setString(8, parsed[6]);
                psUpsert.setString(9, parsed[7]);
                psUpsert.setString(10, parsed[8]);
                psUpsert.executeUpdate();

                if (sudahAda) {
                    stats[2]++;
                } else {
                    stats[1]++;
                }
            }
        } catch (Exception e) {
            System.out.println("Notif Sinkron Mapping Vaksin Otomatis : " + e);
        } finally {
            try {
                if (rsCari != null) rsCari.close();
            } catch (Exception ignore) {
            }
            try {
                if (psCari != null) psCari.close();
            } catch (Exception ignore) {
            }
            try {
                if (psUpsert != null) psUpsert.close();
            } catch (Exception ignore) {
            }
        }
        return stats;
    }

    /**
     * This method is called from within the constructor to
     * initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is
     * always regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        internalFrame1 = new widget.InternalFrame();
        Scroll = new widget.ScrollPane();
        tbJnsPerawatan = new widget.Table();
        jPanel3 = new javax.swing.JPanel();
        panelGlass8 = new widget.panelisi();
        BtnSimpan = new widget.Button();
        BtnBatal = new widget.Button();
        BtnHapus = new widget.Button();
        BtnEdit = new widget.Button();
        BtnAutoMap = new widget.Button();
        BtnPrint = new widget.Button();
        BtnAll = new widget.Button();
        BtnKeluar = new widget.Button();
        panelGlass9 = new widget.panelisi();
        jLabel6 = new widget.Label();
        TCari = new widget.TextBox();
        BtnCari = new widget.Button();
        jLabel7 = new widget.Label();
        LCount = new widget.Label();
        PanelInput = new javax.swing.JPanel();
        ChkInput = new widget.CekBox();
        FormInput = new widget.PanelBiasa();
        jLabelBarang = new widget.Label();
        KodeBarang = new widget.TextBox();
        NamaBarang = new widget.TextBox();
        btnBarang = new widget.Button();
        BtnKFA = new widget.Button();
        jLabelTemplateVaksin = new widget.Label();
        CmbTemplateVaksin = new widget.ComboBox();
        jLabel9 = new widget.Label();
        VaksinCode = new widget.TextBox();
        jLabel4 = new widget.Label();
        VaksinSystem = new widget.TextBox();
        jLabel10 = new widget.Label();
        VaksinDisplay = new widget.TextBox();
        jLabelTemplateRoute = new widget.Label();
        CmbTemplateRoute = new widget.ComboBox();
        jLabel5 = new widget.Label();
        RouteCode = new widget.TextBox();
        jLabel11 = new widget.Label();
        RouteSystem = new widget.TextBox();
        jLabel12 = new widget.Label();
        RouteDisplay = new widget.TextBox();
        jLabel8 = new widget.Label();
        DoseCode = new widget.TextBox();
        jLabel14 = new widget.Label();
        DoseSystem = new widget.TextBox();
        jLabel13 = new widget.Label();
        DoseUnit = new widget.TextBox();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setUndecorated(true);
        setResizable(false);
        addWindowListener(new java.awt.event.WindowAdapter() {
            public void windowOpened(java.awt.event.WindowEvent evt) {
                formWindowOpened(evt);
            }
        });

        internalFrame1.setBorder(javax.swing.BorderFactory.createTitledBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(240, 245, 235)), "::[ Data Mapping Vaksin Satu Sehat (KFA & Route Otomatis) ]::", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("Tahoma", 0, 11), new java.awt.Color(50, 50, 50))); // NOI18N
        internalFrame1.setName("internalFrame1"); // NOI18N
        internalFrame1.setLayout(new BorderLayout(1, 1));

        Scroll.setName("Scroll"); // NOI18N
        Scroll.setOpaque(true);

        tbJnsPerawatan.setToolTipText("Silahkan klik untuk memilih data yang mau diedit ataupun dihapus");
        tbJnsPerawatan.setName("tbJnsPerawatan"); // NOI18N
        tbJnsPerawatan.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tbJnsPerawatanMouseClicked(evt);
            }
        });
        tbJnsPerawatan.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                tbJnsPerawatanKeyReleased(evt);
            }
        });
        Scroll.setViewportView(tbJnsPerawatan);

        internalFrame1.add(Scroll, BorderLayout.CENTER);

        jPanel3.setName("jPanel3"); // NOI18N
        jPanel3.setOpaque(false);
        jPanel3.setPreferredSize(new Dimension(44, 100));
        jPanel3.setLayout(new BorderLayout(1, 1));

        panelGlass8.setName("panelGlass8"); // NOI18N
        panelGlass8.setPreferredSize(new Dimension(44, 44));
        panelGlass8.setLayout(new FlowLayout(FlowLayout.LEFT, 5, 9));

        BtnSimpan.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/save-16x16.png"))); // NOI18N
        BtnSimpan.setMnemonic('S');
        BtnSimpan.setText("Simpan");
        BtnSimpan.setToolTipText("Alt+S");
        BtnSimpan.setName("BtnSimpan"); // NOI18N
        BtnSimpan.setPreferredSize(new Dimension(95, 30));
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
        BtnBatal.setPreferredSize(new Dimension(85, 30));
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
        BtnHapus.setPreferredSize(new Dimension(90, 30));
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
        BtnEdit.setPreferredSize(new Dimension(90, 30));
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

        BtnAutoMap.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/refresh.png"))); // NOI18N
        BtnAutoMap.setMnemonic('A');
        BtnAutoMap.setText("Auto-Map Vaksin");
        BtnAutoMap.setToolTipText("Alt+A - Deteksi & mapping otomatis seluruh vaksin aktif di databarang ke KFA Satu Sehat");
        BtnAutoMap.setName("BtnAutoMap"); // NOI18N
        BtnAutoMap.setPreferredSize(new Dimension(150, 30));
        BtnAutoMap.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                BtnAutoMapActionPerformed(evt);
            }
        });
        panelGlass8.add(BtnAutoMap);

        BtnPrint.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/b_print.png"))); // NOI18N
        BtnPrint.setMnemonic('T');
        BtnPrint.setText("Cetak");
        BtnPrint.setToolTipText("Alt+T");
        BtnPrint.setName("BtnPrint"); // NOI18N
        BtnPrint.setPreferredSize(new Dimension(90, 30));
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

        BtnAll.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/Search-16x16.png"))); // NOI18N
        BtnAll.setMnemonic('M');
        BtnAll.setText("Semua");
        BtnAll.setToolTipText("Alt+M");
        BtnAll.setName("BtnAll"); // NOI18N
        BtnAll.setPreferredSize(new Dimension(90, 30));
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

        BtnKeluar.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/exit.png"))); // NOI18N
        BtnKeluar.setMnemonic('K');
        BtnKeluar.setText("Keluar");
        BtnKeluar.setToolTipText("Alt+K");
        BtnKeluar.setName("BtnKeluar"); // NOI18N
        BtnKeluar.setPreferredSize(new Dimension(90, 30));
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

        jPanel3.add(panelGlass8, BorderLayout.CENTER);

        panelGlass9.setName("panelGlass9"); // NOI18N
        panelGlass9.setPreferredSize(new Dimension(44, 44));
        panelGlass9.setLayout(new FlowLayout(FlowLayout.LEFT, 5, 9));

        jLabel6.setText("Key Word :");
        jLabel6.setName("jLabel6"); // NOI18N
        jLabel6.setPreferredSize(new Dimension(70, 23));
        panelGlass9.add(jLabel6);

        TCari.setName("TCari"); // NOI18N
        TCari.setPreferredSize(new Dimension(450, 23));
        TCari.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                TCariKeyPressed(evt);
            }
        });
        panelGlass9.add(TCari);

        BtnCari.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/accept.png"))); // NOI18N
        BtnCari.setMnemonic('2');
        BtnCari.setToolTipText("Alt+2");
        BtnCari.setName("BtnCari"); // NOI18N
        BtnCari.setPreferredSize(new Dimension(28, 23));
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

        jLabel7.setText("Record :");
        jLabel7.setName("jLabel7"); // NOI18N
        jLabel7.setPreferredSize(new Dimension(75, 23));
        panelGlass9.add(jLabel7);

        LCount.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        LCount.setText("0");
        LCount.setName("LCount"); // NOI18N
        LCount.setPreferredSize(new Dimension(80, 23));
        panelGlass9.add(LCount);

        jPanel3.add(panelGlass9, BorderLayout.PAGE_START);

        internalFrame1.add(jPanel3, BorderLayout.PAGE_END);

        PanelInput.setName("PanelInput"); // NOI18N
        PanelInput.setOpaque(false);
        PanelInput.setPreferredSize(new Dimension(660, 220));
        PanelInput.setLayout(new BorderLayout(1, 1));

        ChkInput.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/143.png"))); // NOI18N
        ChkInput.setMnemonic('I');
        ChkInput.setText(".: Input Data Mapping Vaksin Satu Sehat");
        ChkInput.setToolTipText("Alt+I");
        ChkInput.setBorderPainted(true);
        ChkInput.setBorderPaintedFlat(true);
        ChkInput.setFocusable(false);
        ChkInput.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        ChkInput.setHorizontalTextPosition(javax.swing.SwingConstants.RIGHT);
        ChkInput.setName("ChkInput"); // NOI18N
        ChkInput.setPreferredSize(new Dimension(192, 20));
        ChkInput.setRolloverIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/143.png"))); // NOI18N
        ChkInput.setRolloverSelectedIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/145.png"))); // NOI18N
        ChkInput.setSelectedIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/145.png"))); // NOI18N
        ChkInput.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                ChkInputActionPerformed(evt);
            }
        });
        PanelInput.add(ChkInput, BorderLayout.PAGE_END);

        FormInput.setName("FormInput"); // NOI18N
        FormInput.setPreferredSize(new Dimension(100, 198));
        FormInput.setLayout(null);

        // Baris 1: Barang / Vaksin RS + Cari KFA
        jLabelBarang.setText("Obat/Vaksin RS :");
        jLabelBarang.setName("jLabelBarang"); // NOI18N
        FormInput.add(jLabelBarang);
        jLabelBarang.setBounds(0, 10, 105, 23);

        KodeBarang.setEditable(false);
        KodeBarang.setHighlighter(null);
        KodeBarang.setName("KodeBarang"); // NOI18N
        FormInput.add(KodeBarang);
        KodeBarang.setBounds(109, 10, 95, 23);

        NamaBarang.setEditable(false);
        NamaBarang.setHighlighter(null);
        NamaBarang.setName("NamaBarang"); // NOI18N
        FormInput.add(NamaBarang);
        NamaBarang.setBounds(207, 10, 325, 23);

        btnBarang.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/190.png"))); // NOI18N
        btnBarang.setMnemonic('1');
        btnBarang.setToolTipText("Alt+1 - Pilih Obat/Vaksin RS (otomatis mendeteksi KFA, Route & Dose)");
        btnBarang.setName("btnBarang"); // NOI18N
        btnBarang.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnBarangActionPerformed(evt);
            }
        });
        btnBarang.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                btnBarangKeyPressed(evt);
            }
        });
        FormInput.add(btnBarang);
        btnBarang.setBounds(535, 10, 28, 23);

        BtnKFA.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/Search-16x16.png"))); // NOI18N
        BtnKFA.setMnemonic('3');
        BtnKFA.setText("Cari KFA");
        BtnKFA.setToolTipText("Alt+3 - Cari Referensi Kode KFA dari cache/kfa.iyem");
        BtnKFA.setName("BtnKFA"); // NOI18N
        BtnKFA.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                //BtnKFAActionPerformed(evt);
            }
        });
        FormInput.add(BtnKFA);
        BtnKFA.setBounds(570, 10, 100, 23);

        // Baris 2: Pilih Cepat Template Vaksin (KFA Resmi Kemenkes)
        jLabelTemplateVaksin.setText("Pilih Cepat Vaksin :");
        jLabelTemplateVaksin.setName("jLabelTemplateVaksin"); // NOI18N
        FormInput.add(jLabelTemplateVaksin);
        jLabelTemplateVaksin.setBounds(0, 40, 105, 23);

        CmbTemplateVaksin.setModel(new javax.swing.DefaultComboBoxModel(new String[]{
            "- Pilih Cepat Template Vaksin Resmi KFA Kemenkes -",
            "93005208 | Vaksin BCG Kering 0,375 mg/mL Serbuk Injeksi (20, BIO FARMA) | ID",
            "92003983 | Vaksin Hepatitis B Recombinant 10 ug/0.5 mL Suspensi Injeksi (HB0/Bayi) | IM",
            "93005477 | Vaksin Hepatitis B Recombinant 20 ug/1 mL Suspensi Injeksi (1, BIO FARMA) | IM",
            "93015676 | Vaksin Hepatitis B Recombinant 10 ug/0.5 mL (ENGERIX-B PEDIATRIC) | IM",
            "93014109 | Hepatitis B Surface Antigen 10 mcg/dose (EUVAX B PEDIATRIC) | IM",
            "93004968 | Vaksin Poliomyelitis Oral Bivalent Tipe 1 & 3 Tetes Oral (20, BIO FARMA) | O",
            "93014825 | Vaksin Poliomyelitis Inaktif (IPV) Injeksi (5, BIO FARMA) | IM",
            "93001282 | Vaksin DTP - HB - Hib Injeksi (1, PENTABIO) | IM",
            "93014388 | Vaksin DTaP - IPV - HB - Hib 0,5 mL Suspensi Injeksi (HEXAXIM) | IM",
            "93015113 | INFANRIX HEXA 0,5mL Suspensi Injeksi (INFANRIX HEXA) | IM",
            "93014408 | Vaksin DTaP - IPV - Hib 0,5 mL Serbuk Untuk Injeksi (PENTAXIM) | IM",
            "93005780 | Vaksin M/R 1000 CCID_50/0,5 mL Serbuk Injeksi (10, BIO FARMA) | SC",
            "93006986 | Vaksin Campak (Beku Kering) 1.000 CCID50/0,5 mL (10, BIO FARMA) | SC",
            "93015251 | Vaksin M/R 1000 CCID_50/0,5 mL Serbuk Injeksi (1, M-M-R II) | SC",
            "93015937 | Prevenar 13 Suspensi Injeksi (1, PREVENAR 13 / PCV13) | IM",
            "93015262 | Synflorix 0,5 mL Suspensi Injeksi (SYNFLORIX / PCV10) | IM",
            "93001652 | Vaksin Rotavirus Live Attenuated 1,5 mL Oral (ROTARIX, 1) | O",
            "93001653 | Vaksin Rotavirus Pentavalent Larutan Oral (1, ROTATEQ) | O",
            "93001623 | Vaksin HPV quadrivalent 0,5 mL (1, GARDASIL) | IM",
            "93015192 | Human Papillomavirus 9 Valent Recombinant Vaccine Injeksi (GARDASIL9) | IM",
            "93014522 | Vaksin Influenza Quadrivalent 0,5 mL Suspensi Injeksi (VAXIGRIP TETRA) | IM",
            "93004601 | Vaksin Influenza Trivalent 15 ug (1, FLUBIO HL) | IM",
            "93014731 | Vaksin Diphteri Toxoid 2 Lf / Tetanus toxoid 7,5 Lf/0,5 mL (1, Bio Td) | IM",
            "93008982 | Vaksin Tetanus Toxoid 10 Lf 0.5 mL (1, BIO-TT) | IM",
            "93015125 | Boostrix 0,5 mL Suspensi Injeksi (BOOSTRIX / Tdap) | IM",
            "93008362 | Human Tetanus Immunoglobulin 250 IU Injeksi (TETAGAM P) | IM",
            "93014730 | Serum Anti Tetanus Kuda 1.500 IU, 1 mL (1, BIOSAT 1.5 / ATS) | IM",
            "93015713 | Vaksin Varicella Zoster 0,5 mL Serbuk Injeksi (VARIVAX) | SC",
            "93001278 | Vaksin Meningococcal Polysaccharide 50 ug Serbuk Injeksi (MENIVAX ACYW) | SC",
            "93014392 | Vaksin Meningococcal Conjugate ACYW-135 0.5 mL Injeksi (MENACTRA) | IM",
            "93014199 | Live Attenuated Japanese Encephalitis Virus 0,5 mL Injeksi (IMOJEV / JE) | SC",
            "93001589 | Vaksin Rabies (Wistar PM/WI 38-1503-3M) 2,5 IU/0,5 mL Injeksi (VERORAB) | IM",
            "93014183 | Typhoid Vi Polysaccharide 0,025 mg Injeksi (TYPHIM Vi) | IM",
            "93014524 | Live Attenuated Dengue Virus Serotype 1-4 0.5 mL Injeksi (DENGVAXIA) | SC",
            "93004052 | Vaksin COVID-19 Rekombinan, 25 ug/0.5 mL (10, INDOVAC) | IM"
        }));
        CmbTemplateVaksin.setName("CmbTemplateVaksin"); // NOI18N
        CmbTemplateVaksin.addActionListener(evt -> terapkanTemplateVaksin());
        FormInput.add(CmbTemplateVaksin);
        CmbTemplateVaksin.setBounds(109, 40, 560, 23);

        // Baris 3: Vaksin Code, System, Display
        jLabel9.setText("Vaksin Code :");
        jLabel9.setName("jLabel9"); // NOI18N
        FormInput.add(jLabel9);
        jLabel9.setBounds(0, 70, 105, 23);

        VaksinCode.setHighlighter(null);
        VaksinCode.setName("VaksinCode"); // NOI18N
        VaksinCode.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                VaksinCodeKeyPressed(evt);
            }
        });
        FormInput.add(VaksinCode);
        VaksinCode.setBounds(109, 70, 100, 23);

        jLabel4.setText("Vaksin System :");
        jLabel4.setName("jLabel4"); // NOI18N
        FormInput.add(jLabel4);
        jLabel4.setBounds(215, 70, 90, 23);

        VaksinSystem.setHighlighter(null);
        VaksinSystem.setName("VaksinSystem"); // NOI18N
        VaksinSystem.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                VaksinSystemKeyPressed(evt);
            }
        });
        FormInput.add(VaksinSystem);
        VaksinSystem.setBounds(309, 70, 195, 23);

        jLabel10.setText("Vaksin Display :");
        jLabel10.setName("jLabel10"); // NOI18N
        FormInput.add(jLabel10);
        jLabel10.setBounds(508, 70, 88, 23);

        VaksinDisplay.setHighlighter(null);
        VaksinDisplay.setName("VaksinDisplay"); // NOI18N
        VaksinDisplay.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                VaksinDisplayKeyPressed(evt);
            }
        });
        FormInput.add(VaksinDisplay);
        VaksinDisplay.setBounds(600, 70, 265, 23);

        // Baris 4: Pilih Cepat Route Pemberian
        jLabelTemplateRoute.setText("Pilih Cepat Route :");
        jLabelTemplateRoute.setName("jLabelTemplateRoute"); // NOI18N
        FormInput.add(jLabelTemplateRoute);
        jLabelTemplateRoute.setBounds(0, 100, 105, 23);

        CmbTemplateRoute.setModel(new javax.swing.DefaultComboBoxModel(new String[]{
            "- Pilih Cepat Route Pemberian Vaksin (SATUSEHAT) -",
            "inj.intramuscular | http://www.whocc.no/atc | Injection Intramuscular (IM - Standar Playbook SATUSEHAT)",
            "inj.subcutaneous | http://www.whocc.no/atc | Injection Subcutaneous (SC - Campak / MR / MMR / Varicella / JE)",
            "inj.intradermal | http://www.whocc.no/atc | Injection Intradermal (ID - BCG)",
            "O | http://www.whocc.no/atc | Oral (Tetes Mulut - Polio OPV / Rotavirus)",
            "IM | http://terminology.hl7.org/CodeSystem/v3-RouteOfAdministration | Injection, intramuscular (HL7 v3)",
            "SQ | http://terminology.hl7.org/CodeSystem/v3-RouteOfAdministration | Injection, subcutaneous (HL7 v3)",
            "IDINJ | http://terminology.hl7.org/CodeSystem/v3-RouteOfAdministration | Injection, intradermal (HL7 v3)",
            "PO | http://terminology.hl7.org/CodeSystem/v3-RouteOfAdministration | Swallow, oral (HL7 v3)"
        }));
        CmbTemplateRoute.setName("CmbTemplateRoute"); // NOI18N
        CmbTemplateRoute.addActionListener(evt -> terapkanTemplateRoute());
        FormInput.add(CmbTemplateRoute);
        CmbTemplateRoute.setBounds(109, 100, 560, 23);

        // Baris 5: Route Code, System, Display
        jLabel5.setText("Route Code :");
        jLabel5.setName("jLabel5"); // NOI18N
        FormInput.add(jLabel5);
        jLabel5.setBounds(0, 130, 105, 23);

        RouteCode.setHighlighter(null);
        RouteCode.setName("RouteCode"); // NOI18N
        RouteCode.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                RouteCodeKeyPressed(evt);
            }
        });
        FormInput.add(RouteCode);
        RouteCode.setBounds(109, 130, 115, 23);

        jLabel11.setText("Route System :");
        jLabel11.setName("jLabel11"); // NOI18N
        FormInput.add(jLabel11);
        jLabel11.setBounds(226, 130, 82, 23);

        RouteSystem.setHighlighter(null);
        RouteSystem.setName("RouteSystem"); // NOI18N
        RouteSystem.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                RouteSystemKeyPressed(evt);
            }
        });
        FormInput.add(RouteSystem);
        RouteSystem.setBounds(312, 130, 192, 23);

        jLabel12.setText("Route Display :");
        jLabel12.setName("jLabel12"); // NOI18N
        FormInput.add(jLabel12);
        jLabel12.setBounds(508, 130, 88, 23);

        RouteDisplay.setHighlighter(null);
        RouteDisplay.setName("RouteDisplay"); // NOI18N
        RouteDisplay.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                RouteDisplayKeyPressed(evt);
            }
        });
        FormInput.add(RouteDisplay);
        RouteDisplay.setBounds(600, 130, 265, 23);

        // Baris 6: Dose Code, System, Unit
        jLabel8.setText("Dose Code :");
        jLabel8.setName("jLabel8"); // NOI18N
        FormInput.add(jLabel8);
        jLabel8.setBounds(0, 160, 105, 23);

        DoseCode.setHighlighter(null);
        DoseCode.setName("DoseCode"); // NOI18N
        DoseCode.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                DoseCodeKeyPressed(evt);
            }
        });
        FormInput.add(DoseCode);
        DoseCode.setBounds(109, 160, 115, 23);

        jLabel14.setText("Dose System :");
        jLabel14.setName("jLabel14"); // NOI18N
        FormInput.add(jLabel14);
        jLabel14.setBounds(226, 160, 82, 23);

        DoseSystem.setHighlighter(null);
        DoseSystem.setName("DoseSystem"); // NOI18N
        DoseSystem.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                DoseSystemKeyPressed(evt);
            }
        });
        FormInput.add(DoseSystem);
        DoseSystem.setBounds(312, 160, 192, 23);

        jLabel13.setText("Dose Unit :");
        jLabel13.setName("jLabel13"); // NOI18N
        FormInput.add(jLabel13);
        jLabel13.setBounds(508, 160, 88, 23);

        DoseUnit.setHighlighter(null);
        DoseUnit.setName("DoseUnit"); // NOI18N
        DoseUnit.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                DoseUnitKeyPressed(evt);
            }
        });
        FormInput.add(DoseUnit);
        DoseUnit.setBounds(600, 160, 95, 23);

        PanelInput.add(FormInput, BorderLayout.CENTER);

        internalFrame1.add(PanelInput, BorderLayout.PAGE_START);

        getContentPane().add(internalFrame1, BorderLayout.CENTER);

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void terapkanTemplateVaksin() {
        int idx = CmbTemplateVaksin.getSelectedIndex();
        if (idx <= 0) {
            return;
        }
        String item = CmbTemplateVaksin.getSelectedItem().toString();
        String[] parts = item.split("\\s*\\|\\s*");
        if (parts.length >= 2) {
            VaksinCode.setText(potong(parts[0], 15));
            VaksinSystem.setText(SYSTEM_KFA);
            VaksinDisplay.setText(potong(parts[1], 80));
            String ruteTag = parts.length >= 3 ? parts[2].trim().toUpperCase() : "IM";
            if ("ID".equals(ruteTag)) {
                RouteCode.setText("inj.intradermal");
                RouteSystem.setText(SYSTEM_ROUTE_ATC);
                RouteDisplay.setText("Injection Intradermal");
            } else if ("SC".equals(ruteTag)) {
                RouteCode.setText("inj.subcutaneous");
                RouteSystem.setText(SYSTEM_ROUTE_ATC);
                RouteDisplay.setText("Injection Subcutaneous");
            } else if ("O".equals(ruteTag)) {
                RouteCode.setText("O");
                RouteSystem.setText(SYSTEM_ROUTE_ATC);
                RouteDisplay.setText("Oral");
            } else {
                RouteCode.setText("inj.intramuscular");
                RouteSystem.setText(SYSTEM_ROUTE_ATC);
                RouteDisplay.setText("Injection Intramuscular");
            }
            DoseCode.setText("mL");
            DoseSystem.setText(SYSTEM_DOSE_UCUM);
            DoseUnit.setText("mL");
        }
    }

    private void terapkanTemplateRoute() {
        int idx = CmbTemplateRoute.getSelectedIndex();
        if (idx <= 0) {
            return;
        }
        String item = CmbTemplateRoute.getSelectedItem().toString();
        String[] parts = item.split("\\s*\\|\\s*");
        if (parts.length >= 3) {
            RouteCode.setText(potong(parts[0], 30));
            RouteSystem.setText(potong(parts[1], 100));
            String disp = parts[2].replaceAll("\\s*\\(.*\\)$", "").trim();
            RouteDisplay.setText(potong(disp, 80));
        }
    }

    private void isiOtomatisDariBarang(String kodeBrng, String namaBrng) {
        String kfaCodeObat = "";
        String kfaSystemObat = "";
        String kfaDisplayObat = "";
        PreparedStatement psCek = null;
        ResultSet rsCek = null;
        try {
            psCek = koneksi.prepareStatement(
                    "SELECT IFNULL(obat_code,'') AS obat_code, IFNULL(obat_system,'') AS obat_system, "
                    + "IFNULL(obat_display,'') AS obat_display "
                    + "FROM satu_sehat_mapping_obat WHERE kode_brng = ? LIMIT 1"
            );
            psCek.setString(1, kodeBrng);
            rsCek = psCek.executeQuery();
            if (rsCek.next()) {
                kfaCodeObat = rsCek.getString("obat_code");
                kfaSystemObat = rsCek.getString("obat_system");
                kfaDisplayObat = rsCek.getString("obat_display");
            }
        } catch (Exception ignore) {
        } finally {
            try {
                if (rsCek != null) rsCek.close();
            } catch (Exception ignore) {
            }
            try {
                if (psCek != null) psCek.close();
            } catch (Exception ignore) {
            }
        }

        String[] parsed = uraikanVaksinOtomatis(namaBrng, kfaCodeObat, kfaSystemObat, kfaDisplayObat);
        if (!parsed[0].isEmpty()) {
            VaksinCode.setText(parsed[0]);
            VaksinDisplay.setText(parsed[2]);
        } else if (VaksinDisplay.getText().trim().isEmpty()) {
            VaksinDisplay.setText(potong(namaBrng, 80));
        }
        VaksinSystem.setText(parsed[1].isEmpty() ? SYSTEM_KFA : parsed[1]);
        RouteCode.setText(parsed[3]);
        RouteSystem.setText(parsed[4]);
        RouteDisplay.setText(parsed[5]);
        DoseCode.setText(parsed[6]);
        DoseSystem.setText(parsed[7]);
        DoseUnit.setText(parsed[8]);
    }

    private void btnBarangActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnBarangActionPerformed
        DlgBarang barang = new DlgBarang(null, false);
        barang.addWindowListener(new WindowListener() {
            @Override
            public void windowOpened(WindowEvent e) {}
            @Override
            public void windowClosing(WindowEvent e) {}
            @Override
            public void windowClosed(WindowEvent e) {
                if (barang.getTable().getSelectedRow() != -1) {
                    String kd = barang.getTable().getValueAt(barang.getTable().getSelectedRow(), 1).toString();
                    String nm = barang.getTable().getValueAt(barang.getTable().getSelectedRow(), 2).toString();
                    KodeBarang.setText(kd);
                    NamaBarang.setText(nm);
                    isiOtomatisDariBarang(kd, nm);
                }
                btnBarang.requestFocus();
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

        barang.getTable().addKeyListener(new KeyListener() {
            @Override
            public void keyTyped(KeyEvent e) {}
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_SPACE) {
                    barang.dispose();
                }
            }
            @Override
            public void keyReleased(KeyEvent e) {}
        });
        barang.isCek();
        barang.setSize(internalFrame1.getWidth() - 20, internalFrame1.getHeight() - 20);
        barang.setLocationRelativeTo(internalFrame1);
        barang.setVisible(true);
    }//GEN-LAST:event_btnBarangActionPerformed

    private void btnBarangKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_btnBarangKeyPressed
        Valid.pindah(evt, VaksinSystem, VaksinDisplay);
    }//GEN-LAST:event_btnBarangKeyPressed

    /*private void BtnKFAActionPerformed(java.awt.event.ActionEvent evt) {
        SatuSehatReferensiKFA referensi = new SatuSehatReferensiKFA(null, false);
        referensi.addWindowListener(new WindowListener() {
            @Override
            public void windowOpened(WindowEvent e) {}
            @Override
            public void windowClosing(WindowEvent e) {}
            @Override
            public void windowClosed(WindowEvent e) {
                if (referensi.getTable().getSelectedRow() != -1) {
                    String code = referensi.getTable().getValueAt(referensi.getTable().getSelectedRow(), 0).toString();
                    String disp = referensi.getTable().getValueAt(referensi.getTable().getSelectedRow(), 1).toString();
                    String sys = referensi.getTable().getValueAt(referensi.getTable().getSelectedRow(), 2).toString();
                    VaksinCode.setText(potong(code, 15));
                    VaksinDisplay.setText(potong(disp, 80));
                    VaksinSystem.setText(sys.trim().isEmpty() ? SYSTEM_KFA : potong(sys, 100));
                    String[] rd = deteksiRouteDanDosisVaksin(NamaBarang.getText() + " " + disp);
                    RouteCode.setText(rd[0]);
                    RouteSystem.setText(rd[1]);
                    RouteDisplay.setText(rd[2]);
                    DoseCode.setText(rd[3]);
                    DoseSystem.setText(rd[4]);
                    DoseUnit.setText(rd[5]);
                }
                VaksinCode.requestFocus();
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

        referensi.getTable().addKeyListener(new KeyListener() {
            @Override
            public void keyTyped(KeyEvent e) {}
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_SPACE) {
                    referensi.dispose();
                }
            }
            @Override
            public void keyReleased(KeyEvent e) {}
        });
        referensi.setSize(internalFrame1.getWidth() - 20, internalFrame1.getHeight() - 20);
        referensi.setLocationRelativeTo(internalFrame1);
        String kataCari = "Vaksin";
        if (!NamaBarang.getText().trim().isEmpty()) {
            String nm = NamaBarang.getText().trim();
            kataCari = nm.contains(" ") ? nm.substring(0, nm.indexOf(" ")) : nm;
        }
        referensi.setCari(kataCari);
        referensi.setVisible(true);
    }
    */

    private boolean simpanAtauUpdateMapping() {
        try {
            PreparedStatement psUpsert = koneksi.prepareStatement(
                    "INSERT INTO satu_sehat_mapping_vaksin ("
                    + "kode_brng, vaksin_code, vaksin_system, vaksin_display, "
                    + "route_code, route_system, route_display, "
                    + "dose_quantity_code, dose_quantity_system, dose_quantity_unit"
                    + ") VALUES (?,?,?,?,?,?,?,?,?,?) "
                    + "ON DUPLICATE KEY UPDATE "
                    + "vaksin_code=VALUES(vaksin_code), "
                    + "vaksin_system=VALUES(vaksin_system), "
                    + "vaksin_display=VALUES(vaksin_display), "
                    + "route_code=VALUES(route_code), "
                    + "route_system=VALUES(route_system), "
                    + "route_display=VALUES(route_display), "
                    + "dose_quantity_code=VALUES(dose_quantity_code), "
                    + "dose_quantity_system=VALUES(dose_quantity_system), "
                    + "dose_quantity_unit=VALUES(dose_quantity_unit)"
            );
            try {
                psUpsert.setString(1, potong(KodeBarang.getText(), 15));
                psUpsert.setString(2, potong(VaksinCode.getText(), 15));
                psUpsert.setString(3, VaksinSystem.getText().trim().isEmpty() ? SYSTEM_KFA : potong(VaksinSystem.getText(), 100));
                psUpsert.setString(4, potong(VaksinDisplay.getText(), 80));
                psUpsert.setString(5, potong(RouteCode.getText(), 30));
                psUpsert.setString(6, RouteSystem.getText().trim().isEmpty() ? SYSTEM_ROUTE_ATC : potong(RouteSystem.getText(), 100));
                psUpsert.setString(7, potong(RouteDisplay.getText(), 80));
                psUpsert.setString(8, DoseCode.getText().trim().isEmpty() ? "mL" : potong(DoseCode.getText(), 15));
                psUpsert.setString(9, DoseSystem.getText().trim().isEmpty() ? SYSTEM_DOSE_UCUM : potong(DoseSystem.getText(), 80));
                psUpsert.setString(10, DoseUnit.getText().trim().isEmpty() ? "mL" : potong(DoseUnit.getText(), 15));
                psUpsert.executeUpdate();
                return true;
            } finally {
                psUpsert.close();
            }
        } catch (Exception e) {
            System.out.println("Notif Simpan Mapping Vaksin : " + e);
            JOptionPane.showMessageDialog(null, "Gagal menyimpan mapping vaksin: " + e.getMessage());
            return false;
        }
    }

    private void BtnSimpanActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BtnSimpanActionPerformed
        if (KodeBarang.getText().trim().equals("")) {
            Valid.textKosong(KodeBarang, "Obat/Vaksin");
        } else if (VaksinCode.getText().trim().equals("")) {
            Valid.textKosong(VaksinCode, "Vaksin Code");
        } else if (VaksinSystem.getText().trim().equals("")) {
            Valid.textKosong(VaksinSystem, "Vaksin System");
        } else if (VaksinDisplay.getText().trim().equals("")) {
            Valid.textKosong(VaksinDisplay, "Vaksin Display");
        } else if (RouteCode.getText().trim().equals("")) {
            Valid.textKosong(RouteCode, "Route Code");
        } else if (RouteSystem.getText().trim().equals("")) {
            Valid.textKosong(RouteSystem, "Route System");
        } else if (RouteDisplay.getText().trim().equals("")) {
            Valid.textKosong(RouteDisplay, "Route Display");
        } else if (DoseCode.getText().trim().equals("")) {
            Valid.textKosong(DoseCode, "Dose Code");
        } else if (DoseSystem.getText().trim().equals("")) {
            Valid.textKosong(DoseSystem, "Dose System");
        } else if (DoseUnit.getText().trim().equals("")) {
            Valid.textKosong(DoseUnit, "Dose Unit");
        } else {
            if (simpanAtauUpdateMapping()) {
                tampil();
                emptTeks();
            }
        }
    }//GEN-LAST:event_BtnSimpanActionPerformed

    private void BtnSimpanKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_BtnSimpanKeyPressed
        if (evt.getKeyCode() == KeyEvent.VK_SPACE) {
            BtnSimpanActionPerformed(null);
        } else {
            Valid.pindah(evt, DoseUnit, BtnBatal);
        }
    }//GEN-LAST:event_BtnSimpanKeyPressed

    private void BtnBatalActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BtnBatalActionPerformed
        emptTeks();
    }//GEN-LAST:event_BtnBatalActionPerformed

    private void BtnBatalKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_BtnBatalKeyPressed
        if (evt.getKeyCode() == KeyEvent.VK_SPACE) {
            emptTeks();
        } else {
            Valid.pindah(evt, BtnSimpan, BtnHapus);
        }
    }//GEN-LAST:event_BtnBatalKeyPressed

    private void BtnHapusActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BtnHapusActionPerformed
        if (Valid.hapusTabletf(tabMode, KodeBarang, "satu_sehat_mapping_vaksin", "kode_brng") == true) {
            if (tbJnsPerawatan.getSelectedRow() != -1) {
                tabMode.removeRow(tbJnsPerawatan.getSelectedRow());
            }
            emptTeks();
            LCount.setText("" + tabMode.getRowCount());
        }
    }//GEN-LAST:event_BtnHapusActionPerformed

    private void BtnHapusKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_BtnHapusKeyPressed
        if (evt.getKeyCode() == KeyEvent.VK_SPACE) {
            BtnHapusActionPerformed(null);
        } else {
            Valid.pindah(evt, BtnBatal, BtnEdit);
        }
    }//GEN-LAST:event_BtnHapusKeyPressed

    private void BtnEditActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BtnEditActionPerformed
        if (KodeBarang.getText().trim().equals("")) {
            Valid.textKosong(KodeBarang, "Obat/Vaksin");
        } else if (VaksinCode.getText().trim().equals("")) {
            Valid.textKosong(VaksinCode, "Vaksin Code");
        } else if (VaksinSystem.getText().trim().equals("")) {
            Valid.textKosong(VaksinSystem, "Vaksin System");
        } else if (VaksinDisplay.getText().trim().equals("")) {
            Valid.textKosong(VaksinDisplay, "Vaksin Display");
        } else if (RouteCode.getText().trim().equals("")) {
            Valid.textKosong(RouteCode, "Route Code");
        } else if (RouteSystem.getText().trim().equals("")) {
            Valid.textKosong(RouteSystem, "Route System");
        } else if (RouteDisplay.getText().trim().equals("")) {
            Valid.textKosong(RouteDisplay, "Route Display");
        } else if (DoseCode.getText().trim().equals("")) {
            Valid.textKosong(DoseCode, "Dose Code");
        } else if (DoseSystem.getText().trim().equals("")) {
            Valid.textKosong(DoseSystem, "Dose System");
        } else if (DoseUnit.getText().trim().equals("")) {
            Valid.textKosong(DoseUnit, "Dose Unit");
        } else {
            if (tbJnsPerawatan.getSelectedRow() > -1) {
                String kodeLama = tbJnsPerawatan.getValueAt(tbJnsPerawatan.getSelectedRow(), 2).toString();
                if (Sequel.mengedittf("satu_sehat_mapping_vaksin", "kode_brng=?",
                        "kode_brng=?,vaksin_code=?,vaksin_system=?,vaksin_display=?,"
                        + "route_code=?,route_system=?,route_display=?,dose_quantity_code=?,dose_quantity_system=?,dose_quantity_unit=?",
                        11, new String[]{
                            potong(KodeBarang.getText(), 15),
                            potong(VaksinCode.getText(), 15),
                            potong(VaksinSystem.getText(), 100),
                            potong(VaksinDisplay.getText(), 80),
                            potong(RouteCode.getText(), 30),
                            potong(RouteSystem.getText(), 100),
                            potong(RouteDisplay.getText(), 80),
                            potong(DoseCode.getText(), 15),
                            potong(DoseSystem.getText(), 80),
                            potong(DoseUnit.getText(), 15),
                            kodeLama
                        }) == true) {
                    int row = tbJnsPerawatan.getSelectedRow();
                    tabMode.setValueAt(potong(VaksinCode.getText(), 15), row, 0);
                    tabMode.setValueAt(potong(VaksinSystem.getText(), 100), row, 1);
                    tabMode.setValueAt(potong(KodeBarang.getText(), 15), row, 2);
                    tabMode.setValueAt(NamaBarang.getText(), row, 3);
                    tabMode.setValueAt(potong(VaksinDisplay.getText(), 80), row, 4);
                    tabMode.setValueAt(potong(RouteCode.getText(), 30), row, 5);
                    tabMode.setValueAt(potong(RouteSystem.getText(), 100), row, 6);
                    tabMode.setValueAt(potong(RouteDisplay.getText(), 80), row, 7);
                    tabMode.setValueAt(potong(DoseCode.getText(), 15), row, 8);
                    tabMode.setValueAt(potong(DoseSystem.getText(), 80), row, 9);
                    tabMode.setValueAt(potong(DoseUnit.getText(), 15), row, 10);
                    emptTeks();
                }
            } else {
                if (simpanAtauUpdateMapping()) {
                    tampil();
                    emptTeks();
                }
            }
        }
    }//GEN-LAST:event_BtnEditActionPerformed

    private void BtnEditKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_BtnEditKeyPressed
        if (evt.getKeyCode() == KeyEvent.VK_SPACE) {
            BtnEditActionPerformed(null);
        } else {
            Valid.pindah(evt, BtnHapus, BtnPrint);
        }
    }//GEN-LAST:event_BtnEditKeyPressed

    private void BtnAutoMapActionPerformed(java.awt.event.ActionEvent evt) {
        this.setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
        int[] stats = sinkronMappingVaksinOtomatis(koneksi);
        tampil();
        this.setCursor(Cursor.getDefaultCursor());
        if (stats[0] == 0) {
            JOptionPane.showMessageDialog(null,
                    "Tidak ditemukan barang dengan nama/jenis vaksin aktif pada master databarang.\n"
                    + "Anda tetap dapat memilih obat/vaksin secara manual lewat tombol pilih barang,\n"
                    + "kemudian kode KFA, Route, dan Dose akan terisi otomatis.");
        } else {
            StringBuilder msg = new StringBuilder();
            msg.append("Auto-Mapping Vaksin Satu Sehat selesai!\n\n");
            msg.append("- Total item vaksin terdeteksi di databarang : ").append(stats[0]).append("\n");
            msg.append("- Berhasil ditambahkan mapping baru         : ").append(stats[1]).append("\n");
            msg.append("- Sudah ter-mapping sebelumnya              : ").append(stats[2]).append("\n");
            if (stats[4] > 0) {
                msg.append("- Mengambil KFA dari Mapping Obat/Alkes     : ").append(stats[4]).append("\n");
            }
            if (stats[3] > 0) {
                msg.append("- Belum cocok otomatis (perlu pilih KFA)    : ").append(stats[3]).append("\n");
            }
            msg.append("\nSilakan periksa kesesuaian kode KFA, Route, dan Dose pada tabel.");
            JOptionPane.showMessageDialog(null, msg.toString());
        }
    }

    private void BtnKeluarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BtnKeluarActionPerformed
        dispose();
    }//GEN-LAST:event_BtnKeluarActionPerformed

    private void BtnKeluarKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_BtnKeluarKeyPressed
        if (evt.getKeyCode() == KeyEvent.VK_SPACE) {
            dispose();
        } else {
            Valid.pindah(evt, BtnEdit, TCari);
        }
    }//GEN-LAST:event_BtnKeluarKeyPressed

    private void BtnPrintActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BtnPrintActionPerformed
        this.setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
        if (tabMode.getRowCount() == 0) {
            JOptionPane.showMessageDialog(null, "Maaf, data sudah habis. Tidak ada data yang bisa anda print...!!!!");
            BtnBatal.requestFocus();
        } else if (tabMode.getRowCount() != 0) {
            Map<String, Object> param = new HashMap<>();
            param.put("namars", akses.getnamars());
            param.put("alamatrs", akses.getalamatrs());
            param.put("kotars", akses.getkabupatenrs());
            param.put("propinsirs", akses.getpropinsirs());
            param.put("kontakrs", akses.getkontakrs());
            param.put("emailrs", akses.getemailrs());
            param.put("logo", Sequel.cariGambar("select setting.logo from setting"));
            param.put("parameter", "%" + TCari.getText().trim() + "%");
            Valid.MyReport("rptMapingVaksinSatuSehat.jasper", "report", "::[ Mapping Vaksin Satu Sehat Kemenkes ]::", param);
        }
        this.setCursor(Cursor.getDefaultCursor());
    }//GEN-LAST:event_BtnPrintActionPerformed

    private void BtnPrintKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_BtnPrintKeyPressed
        if (evt.getKeyCode() == KeyEvent.VK_SPACE) {
            BtnPrintActionPerformed(null);
        } else {
            Valid.pindah(evt, BtnEdit, BtnKeluar);
        }
    }//GEN-LAST:event_BtnPrintKeyPressed

    private void TCariKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_TCariKeyPressed
        if (evt.getKeyCode() == KeyEvent.VK_ENTER) {
            BtnCariActionPerformed(null);
        } else if (evt.getKeyCode() == KeyEvent.VK_PAGE_DOWN) {
            BtnCari.requestFocus();
        } else if (evt.getKeyCode() == KeyEvent.VK_PAGE_UP) {
            BtnKeluar.requestFocus();
        }
    }//GEN-LAST:event_TCariKeyPressed

    private void BtnCariActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BtnCariActionPerformed
        runBackground(() -> tampil());
    }//GEN-LAST:event_BtnCariActionPerformed

    private void BtnCariKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_BtnCariKeyPressed
        if (evt.getKeyCode() == KeyEvent.VK_SPACE) {
            BtnCariActionPerformed(null);
        } else {
            Valid.pindah(evt, TCari, BtnAll);
        }
    }//GEN-LAST:event_BtnCariKeyPressed

    private void BtnAllActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BtnAllActionPerformed
        TCari.setText("");
        runBackground(() -> tampil());
    }//GEN-LAST:event_BtnAllActionPerformed

    private void BtnAllKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_BtnAllKeyPressed
        if (evt.getKeyCode() == KeyEvent.VK_SPACE) {
            TCari.setText("");
            runBackground(() -> tampil());
        } else {
            Valid.pindah(evt, BtnPrint, BtnKeluar);
        }
    }//GEN-LAST:event_BtnAllKeyPressed

    private void tbJnsPerawatanMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tbJnsPerawatanMouseClicked
        if (tabMode.getRowCount() != 0) {
            try {
                getData();
            } catch (java.lang.NullPointerException e) {
            }
        }
    }//GEN-LAST:event_tbJnsPerawatanMouseClicked

    private void tbJnsPerawatanKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_tbJnsPerawatanKeyReleased
        if (tabMode.getRowCount() != 0) {
            if ((evt.getKeyCode() == KeyEvent.VK_ENTER) || (evt.getKeyCode() == KeyEvent.VK_UP) || (evt.getKeyCode() == KeyEvent.VK_DOWN)) {
                try {
                    getData();
                } catch (java.lang.NullPointerException e) {
                }
            }
        }
    }//GEN-LAST:event_tbJnsPerawatanKeyReleased

    private void ChkInputActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_ChkInputActionPerformed
        isForm();
    }//GEN-LAST:event_ChkInputActionPerformed

    private void VaksinCodeKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_VaksinCodeKeyPressed
        Valid.pindah(evt, TCari, VaksinSystem);
    }//GEN-LAST:event_VaksinCodeKeyPressed

    private void VaksinSystemKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_VaksinSystemKeyPressed
        Valid.pindah(evt, VaksinCode, VaksinDisplay);
    }//GEN-LAST:event_VaksinSystemKeyPressed

    private void VaksinDisplayKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_VaksinDisplayKeyPressed
        Valid.pindah(evt, VaksinSystem, RouteCode);
    }//GEN-LAST:event_VaksinDisplayKeyPressed

    private void RouteCodeKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_RouteCodeKeyPressed
        Valid.pindah(evt, VaksinDisplay, RouteSystem);
    }//GEN-LAST:event_RouteCodeKeyPressed

    private void RouteSystemKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_RouteSystemKeyPressed
        Valid.pindah(evt, RouteCode, RouteDisplay);
    }//GEN-LAST:event_RouteSystemKeyPressed

    private void RouteDisplayKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_RouteDisplayKeyPressed
        Valid.pindah(evt, RouteSystem, DoseCode);
    }//GEN-LAST:event_RouteDisplayKeyPressed

    private void DoseCodeKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_DoseCodeKeyPressed
        Valid.pindah(evt, RouteDisplay, DoseSystem);
    }//GEN-LAST:event_DoseCodeKeyPressed

    private void DoseSystemKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_DoseSystemKeyPressed
        Valid.pindah(evt, DoseCode, DoseUnit);
    }//GEN-LAST:event_DoseSystemKeyPressed

    private void DoseUnitKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_DoseUnitKeyPressed
        Valid.pindah(evt, DoseSystem, BtnSimpan);
    }//GEN-LAST:event_DoseUnitKeyPressed

    private void formWindowOpened(java.awt.event.WindowEvent evt) {//GEN-FIRST:event_formWindowOpened
        runBackground(() -> {
            sinkronMappingVaksinOtomatis(koneksi);
            tampil();
        });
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
    }//GEN-LAST:event_formWindowOpened

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        java.awt.EventQueue.invokeLater(() -> {
            SatuSehatMapingVaksin dialog = new SatuSehatMapingVaksin(new javax.swing.JFrame(), true);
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
    private widget.Button BtnAutoMap;
    private widget.Button BtnBatal;
    private widget.Button BtnCari;
    private widget.Button BtnEdit;
    private widget.Button BtnHapus;
    private widget.Button BtnKFA;
    private widget.Button BtnKeluar;
    private widget.Button BtnPrint;
    private widget.Button BtnSimpan;
    private widget.CekBox ChkInput;
    private widget.ComboBox CmbTemplateRoute;
    private widget.ComboBox CmbTemplateVaksin;
    private widget.TextBox DoseCode;
    private widget.TextBox DoseSystem;
    private widget.TextBox DoseUnit;
    private widget.PanelBiasa FormInput;
    private widget.TextBox KodeBarang;
    private widget.Label LCount;
    private widget.TextBox NamaBarang;
    private javax.swing.JPanel PanelInput;
    private widget.TextBox RouteCode;
    private widget.TextBox RouteDisplay;
    private widget.TextBox RouteSystem;
    private widget.ScrollPane Scroll;
    private widget.TextBox TCari;
    private widget.TextBox VaksinCode;
    private widget.TextBox VaksinDisplay;
    private widget.TextBox VaksinSystem;
    private widget.Button btnBarang;
    private widget.InternalFrame internalFrame1;
    private widget.Label jLabel10;
    private widget.Label jLabel11;
    private widget.Label jLabel12;
    private widget.Label jLabel13;
    private widget.Label jLabel14;
    private widget.Label jLabel4;
    private widget.Label jLabel5;
    private widget.Label jLabel6;
    private widget.Label jLabel7;
    private widget.Label jLabel8;
    private widget.Label jLabel9;
    private widget.Label jLabelBarang;
    private widget.Label jLabelTemplateRoute;
    private widget.Label jLabelTemplateVaksin;
    private javax.swing.JPanel jPanel3;
    private widget.panelisi panelGlass8;
    private widget.panelisi panelGlass9;
    private widget.Table tbJnsPerawatan;
    // End of variables declaration//GEN-END:variables

    public void tampil() {
        Valid.tabelKosong(tabMode);
        try {
            ps = koneksi.prepareStatement(
                    "select satu_sehat_mapping_vaksin.kode_brng,databarang.nama_brng,satu_sehat_mapping_vaksin.vaksin_code,satu_sehat_mapping_vaksin.vaksin_system,"
                    + "satu_sehat_mapping_vaksin.vaksin_display,satu_sehat_mapping_vaksin.route_code,satu_sehat_mapping_vaksin.route_system,"
                    + "satu_sehat_mapping_vaksin.route_display,satu_sehat_mapping_vaksin.dose_quantity_code,satu_sehat_mapping_vaksin.dose_quantity_system,"
                    + "satu_sehat_mapping_vaksin.dose_quantity_unit from satu_sehat_mapping_vaksin inner join databarang "
                    + "on satu_sehat_mapping_vaksin.kode_brng=databarang.kode_brng "
                    + (TCari.getText().equals("") ? "" : "where satu_sehat_mapping_vaksin.kode_brng like ? or databarang.nama_brng like ? or "
                    + "satu_sehat_mapping_vaksin.vaksin_code like ? or satu_sehat_mapping_vaksin.vaksin_display like ? or satu_sehat_mapping_vaksin.route_display like ? ")
                    + " order by satu_sehat_mapping_vaksin.vaksin_code");
            try {
                if (!TCari.getText().equals("")) {
                    ps.setString(1, "%" + TCari.getText() + "%");
                    ps.setString(2, "%" + TCari.getText() + "%");
                    ps.setString(3, "%" + TCari.getText() + "%");
                    ps.setString(4, "%" + TCari.getText() + "%");
                    ps.setString(5, "%" + TCari.getText() + "%");
                }
                rs = ps.executeQuery();
                while (rs.next()) {
                    tabMode.addRow(new Object[]{
                        rs.getString("vaksin_code"), rs.getString("vaksin_system"), rs.getString("kode_brng"), rs.getString("nama_brng"), rs.getString("vaksin_display"),
                        rs.getString("route_code"), rs.getString("route_system"), rs.getString("route_display"), rs.getString("dose_quantity_code"), rs.getString("dose_quantity_system"),
                        rs.getString("dose_quantity_unit")
                    });
                }
            } catch (Exception e) {
                System.out.println("Notif Ketersediaan : " + e);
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
        LCount.setText("" + tabMode.getRowCount());
    }

    public void emptTeks() {
        VaksinCode.setText("");
        VaksinSystem.setText(SYSTEM_KFA);
        KodeBarang.setText("");
        NamaBarang.setText("");
        VaksinDisplay.setText("");
        RouteCode.setText("");
        RouteSystem.setText(SYSTEM_ROUTE_ATC);
        RouteDisplay.setText("");
        DoseCode.setText("mL");
        DoseSystem.setText(SYSTEM_DOSE_UCUM);
        DoseUnit.setText("mL");
        CmbTemplateVaksin.setSelectedIndex(0);
        CmbTemplateRoute.setSelectedIndex(0);
        ChkInput.setSelected(true);
        isForm();
        btnBarang.requestFocus();
    }

    private void getData() {
        if (tbJnsPerawatan.getSelectedRow() != -1) {
            VaksinCode.setText(tbJnsPerawatan.getValueAt(tbJnsPerawatan.getSelectedRow(), 0).toString());
            VaksinSystem.setText(tbJnsPerawatan.getValueAt(tbJnsPerawatan.getSelectedRow(), 1).toString());
            KodeBarang.setText(tbJnsPerawatan.getValueAt(tbJnsPerawatan.getSelectedRow(), 2).toString());
            NamaBarang.setText(tbJnsPerawatan.getValueAt(tbJnsPerawatan.getSelectedRow(), 3).toString());
            VaksinDisplay.setText(tbJnsPerawatan.getValueAt(tbJnsPerawatan.getSelectedRow(), 4).toString());
            RouteCode.setText(tbJnsPerawatan.getValueAt(tbJnsPerawatan.getSelectedRow(), 5).toString());
            RouteSystem.setText(tbJnsPerawatan.getValueAt(tbJnsPerawatan.getSelectedRow(), 6).toString());
            RouteDisplay.setText(tbJnsPerawatan.getValueAt(tbJnsPerawatan.getSelectedRow(), 7).toString());
            DoseCode.setText(tbJnsPerawatan.getValueAt(tbJnsPerawatan.getSelectedRow(), 8).toString());
            DoseSystem.setText(tbJnsPerawatan.getValueAt(tbJnsPerawatan.getSelectedRow(), 9).toString());
            DoseUnit.setText(tbJnsPerawatan.getValueAt(tbJnsPerawatan.getSelectedRow(), 10).toString());
        }
    }

    public void isCek() {
        BtnSimpan.setEnabled(akses.getsatu_sehat_mapping_vaksin());
        BtnHapus.setEnabled(akses.getsatu_sehat_mapping_vaksin());
        BtnEdit.setEnabled(akses.getsatu_sehat_mapping_vaksin());
        BtnAutoMap.setEnabled(akses.getsatu_sehat_mapping_vaksin());
        BtnPrint.setEnabled(akses.getsatu_sehat_mapping_vaksin());
    }

    public JTable getTable() {
        return tbJnsPerawatan;
    }

    private void isForm() {
        if (ChkInput.isSelected() == true) {
            ChkInput.setVisible(false);
            PanelInput.setPreferredSize(new Dimension(internalFrame1.getWidth(), 220));
            FormInput.setVisible(true);
            ChkInput.setVisible(true);
        } else if (ChkInput.isSelected() == false) {
            ChkInput.setVisible(false);
            PanelInput.setPreferredSize(new Dimension(internalFrame1.getWidth(), 20));
            FormInput.setVisible(false);
            ChkInput.setVisible(true);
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
