package chipforge.data;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Catálogo de peças. Marcas fictícias por área, do nível C ao S.
 * Gerações: 1-2 = DDR4/AM4, 3 = DDR5/AM5, 4-5 = geração nova.
 */
public final class PartCatalog {
    private PartCatalog() {}

    private static final List<Part> ALL = new ArrayList<>();
    private static final Map<String, Part> ID = new HashMap<>();

    private static void add(Part p) {
        ALL.add(p);
        ID.put(p.id, p);
    }

    /** aceita o builder para o catálogo ficar enxuto */
    private static void add(Part.B b) {
        add(b.build());
    }

    static {
        /* ------------------------------- CPUs ------------------------------- */
        add(Part.b("cpu-v3-3200", Cats.CPU).brand("Vertex").name("V3 3200").tier(1).level(1).gen(1)
                .price(380).socket("AM4").tdp(65).extra("4c/4t · 3.6 GHz"));
        add(Part.b("cpu-v5-5600", Cats.CPU).brand("Vertex").name("V5 5600").tier(2).level(1).gen(2)
                .price(780).socket("AM4").tdp(95).extra("6c/12t · 4.2 GHz"));
        add(Part.b("cpu-a3-3600", Cats.CPU).brand("Aetheon").name("A3 3600").tier(2).level(2).gen(2)
                .price(860).socket("AM4").tdp(105).extra("6c/12t · 4.0 GHz"));
        add(Part.b("cpu-v7-7600", Cats.CPU).brand("Vertex").name("V7 7600").tier(3).level(3).gen(3)
                .price(1650).socket("AM5").tdp(105).extra("8c/16t · 5.0 GHz"));
        add(Part.b("cpu-a7-7800", Cats.CPU).brand("Aetheon").name("A7 7800X").tier(3).level(4).gen(3)
                .price(2100).socket("AM5").tdp(120).extra("8c/16t · 5.2 GHz"));
        add(Part.b("cpu-v9-1590", Cats.CPU).brand("Vertex").name("V9 15900K").tier(4).level(5).gen(4)
                .price(3800).socket("LGA1851").tdp(190).extra("20c/28t · 5.8 GHz"));
        add(Part.b("cpu-a9-9600", Cats.CPU).brand("Aetheon").name("A9 9600").tier(3).level(5).gen(4)
                .price(2900).socket("AM5").tdp(120).extra("12c/24t · 5.4 GHz"));
        add(Part.b("cpu-z9-9900", Cats.CPU).brand("Zenith Core").name("Z9 9900X").tier(4).level(6).gen(5)
                .price(4200).socket("AM5").tdp(170).extra("16c/32t · 5.7 GHz"));

        /* ------------------------------- GPUs ------------------------------- */
        add(Part.b("gpu-nf-3050", Cats.GPU).brand("NovaForce").name("NF 3050").tier(1).level(1).gen(1)
                .price(620).tdp(130).extra("6 GB · 1080p"));
        add(Part.b("gpu-px-4060", Cats.GPU).brand("Prism").name("PX 4060").tier(2).level(1).gen(2)
                .price(1180).tdp(150).extra("8 GB · 1080p alto"));
        add(Part.b("gpu-nf-4060", Cats.GPU).brand("NovaForce").name("NF 4060").tier(2).level(2).gen(2)
                .price(1250).tdp(160).extra("8 GB · DLSS"));
        add(Part.b("gpu-rz-6600", Cats.GPU).brand("Ryzeon").name("RZ 6600").tier(2).level(2).gen(2)
                .price(1400).tdp(180).extra("8 GB · 1440p leve"));
        add(Part.b("gpu-nf-4070", Cats.GPU).brand("NovaForce").name("NF 4070").tier(3).level(3).gen(3)
                .price(2600).tdp(200).extra("12 GB · 1440p"));
        add(Part.b("gpu-rz-7800", Cats.GPU).brand("Ryzeon").name("RZ 7800").tier(3).level(4).gen(3)
                .price(3100).tdp(240).extra("12 GB · 1440p alto"));
        add(Part.b("gpu-px-4900", Cats.GPU).brand("Prism").name("PX 4900").tier(4).level(5).gen(4)
                .price(6200).tdp(350).extra("16 GB · 4K"));
        add(Part.b("gpu-nf-5080", Cats.GPU).brand("NovaForce").name("NF 5080").tier(4).level(6).gen(5)
                .price(7200).tdp(360).extra("16 GB · 4K alto"));

        /* ----------------------------- Placas-mãe --------------------------- */
        add(Part.b("mobo-a520", Cats.MOBO).brand("IronRock").name("A520M").tier(1).level(1).gen(1)
                .price(300).socket("AM4").ramType("DDR4").form("MATX"));
        add(Part.b("mobo-b550", Cats.MOBO).brand("IronRock").name("B550M").tier(2).level(1).gen(2)
                .price(620).socket("AM4").ramType("DDR4").form("MATX"));
        add(Part.b("mobo-b760", Cats.MOBO).brand("Nexus Board").name("B760 ITX").tier(2).level(2).gen(3)
                .price(900).socket("LGA1700").ramType("DDR5").form("ITX"));
        add(Part.b("mobo-z790", Cats.MOBO).brand("Nexus Board").name("Z790 ATX").tier(3).level(3).gen(3)
                .price(1500).socket("LGA1700").ramType("DDR5").form("ATX"));
        add(Part.b("mobo-b650", Cats.MOBO).brand("Aureus").name("B650M").tier(3).level(3).gen(3)
                .price(1150).socket("AM5").ramType("DDR5").form("MATX"));
        add(Part.b("mobo-x670", Cats.MOBO).brand("Aureus").name("X670E").tier(4).level(4).gen(3)
                .price(2200).socket("AM5").ramType("DDR5").form("ATX"));
        add(Part.b("mobo-b860", Cats.MOBO).brand("Aureus").name("B860M").tier(3).level(5).gen(4)
                .price(1400).socket("LGA1851").ramType("DDR5").form("MATX"));
        add(Part.b("mobo-z890", Cats.MOBO).brand("Nexus Board").name("Z890").tier(4).level(5).gen(4)
                .price(2400).socket("LGA1851").ramType("DDR5").form("ATX"));
        add(Part.b("mobo-x870", Cats.MOBO).brand("IronRock").name("X870E").tier(4).level(6).gen(5)
                .price(2600).socket("AM5").ramType("DDR5").form("ATX"));

        /* ------------------------------- RAM -------------------------------- */
        add(Part.b("ram-g8-2666", Cats.RAM).brand("Ghostline").name("G8 2666").tier(1).level(1).gen(1)
                .price(180).ramType("DDR4").gb(8).extra("2×4 GB · 2666 MHz"));
        add(Part.b("ram-g16-3200", Cats.RAM).brand("Ghostline").name("G16 3200").tier(2).level(1).gen(2)
                .price(330).ramType("DDR4").gb(16).extra("2×8 GB · 3200 MHz"));
        add(Part.b("ram-p16-3600", Cats.RAM).brand("PrismMem").name("P16 3600").tier(2).level(2).gen(2)
                .price(390).ramType("DDR4").gb(16).extra("2×8 GB · 3600 CL16"));
        add(Part.b("ram-p16-5200", Cats.RAM).brand("PrismMem").name("P16 5200").tier(2).level(3).gen(3)
                .price(420).ramType("DDR5").gb(16).extra("2×8 GB · 5200 MHz"));
        add(Part.b("ram-t32-6000", Cats.RAM).brand("Trident X").name("T32 6000").tier(3).level(3).gen(3)
                .price(780).ramType("DDR5").gb(32).extra("2×16 GB · 6000 CL30"));
        add(Part.b("ram-g32-5600", Cats.RAM).brand("Ghostline").name("G32 5600").tier(3).level(4).gen(3)
                .price(720).ramType("DDR5").gb(32).extra("2×16 GB · 5600 MHz"));
        add(Part.b("ram-t64-6400", Cats.RAM).brand("Trident X").name("T64 6400").tier(4).level(5).gen(4)
                .price(1650).ramType("DDR5").gb(64).extra("2×32 GB · 6400 CL32"));

        /* ------------------------------ Coolers ----------------------------- */
        add(Part.b("cool-a90", Cats.COOLER).brand("Aeris").name("A90 Low").tier(1).level(1).gen(1)
                .price(90).coolerTdp(70).extra("92 mm · 30 dB"));
        add(Part.b("cool-a120", Cats.COOLER).brand("Aeris").name("A120 Air").tier(1).level(1).gen(1)
                .price(120).coolerTdp(95).extra("120 mm · 32 dB"));
        add(Part.b("cool-f240", Cats.COOLER).brand("Frostbyte").name("F240 AIO").tier(2).level(2).gen(2)
                .price(380).coolerTdp(180).extra("240 mm AIO · 28 dB"));
        add(Part.b("cool-n15", Cats.COOLER).brand("Nocturne").name("N15 Tower").tier(3).level(3).gen(3)
                .price(620).coolerTdp(220).extra("torre dupla · 24 dB"));
        add(Part.b("cool-f360", Cats.COOLER).brand("Frostbyte").name("F360 AIO").tier(3).level(4).gen(3)
                .price(780).coolerTdp(260).extra("360 mm AIO · 26 dB"));
        add(Part.b("cool-n15x", Cats.COOLER).brand("Nocturne").name("N15X Extreme").tier(4).level(5).gen(4)
                .price(1150).coolerTdp(320).extra("torre premium · 22 dB"));

        /* ------------------------------- Fontes ----------------------------- */
        add(Part.b("psu-v500", Cats.PSU).brand("Voltaris").name("V500 80+").tier(1).level(1).gen(1)
                .price(210).watts(500).extra("80+ Bronze"));
        add(Part.b("psu-s550", Cats.PSU).brand("SeaVolt").name("S550 80+").tier(1).level(1).gen(1)
                .price(260).watts(550).extra("80+ Bronze · modular"));
        add(Part.b("psu-s650", Cats.PSU).brand("SeaVolt").name("S650 Gold").tier(2).level(2).gen(2)
                .price(420).watts(650).extra("80+ Gold"));
        add(Part.b("psu-v750", Cats.PSU).brand("Voltaris").name("V750 Gold").tier(3).level(3).gen(3)
                .price(620).watts(750).extra("80+ Gold · modular"));
        add(Part.b("psu-t850", Cats.PSU).brand("Titan Watt").name("T850 Platinum").tier(3).level(4).gen(3)
                .price(780).watts(850).extra("80+ Platinum"));
        add(Part.b("psu-t1200", Cats.PSU).brand("Titan Watt").name("T1200 Platinum").tier(4).level(6).gen(5)
                .price(1450).watts(1200).extra("80+ Platinum · 1200 W"));

        /* ---------------------------- Armazenamento ------------------------- */
        add(Part.b("ssd-n480", Cats.STORAGE).brand("NanoDisk").name("N480 SATA").tier(1).level(1).gen(1)
                .price(180).gb(480).extra("SATA · 550 MB/s"));
        add(Part.b("ssd-sv1t", Cats.STORAGE).brand("StarVault").name("SV1T NVMe").tier(2).level(1).gen(2)
                .price(380).gb(1000).extra("NVMe · 3500 MB/s"));
        add(Part.b("ssd-n1t", Cats.STORAGE).brand("NanoDisk").name("N1T SATA").tier(2).level(2).gen(1)
                .price(290).gb(1000).extra("SATA · 550 MB/s"));
        add(Part.b("ssd-cx2t", Cats.STORAGE).brand("Chromex").name("CX2T NVMe").tier(3).level(3).gen(3)
                .price(620).gb(2000).extra("NVMe Gen4 · 7000 MB/s"));
        add(Part.b("ssd-sv2t", Cats.STORAGE).brand("StarVault").name("SV2T NVMe").tier(3).level(4).gen(3)
                .price(540).gb(2000).extra("NVMe Gen4 · 5000 MB/s"));
        add(Part.b("ssd-cx4t", Cats.STORAGE).brand("Chromex").name("CX4T Pro").tier(4).level(5).gen(4)
                .price(1250).gb(4000).extra("NVMe Gen5 · 12000 MB/s"));

        /* ------------------------------ Gabinetes --------------------------- */
        add(Part.b("case-o100", Cats.CASE).brand("Obsidian").name("O100").tier(1).level(1).gen(1)
                .price(200).form("MATX").extra("mATX · 2 fans"));
        add(Part.b("case-af-itx", Cats.CASE).brand("AeroFrame").name("AF ITX").tier(2).level(2).gen(2)
                .price(330).form("ITX").extra("ITX compacto · 3 fans"));
        add(Part.b("case-lm", Cats.CASE).brand("LumenWorks").name("LM Mesh").tier(2).level(1).gen(2)
                .price(420).form("ATX").extra("ATX · mesh · 4 fans"));
        add(Part.b("case-o700", Cats.CASE).brand("Obsidian").name("O700 Glass").tier(3).level(3).gen(3)
                .price(650).form("ATX").extra("ATX · vidro · RGB"));
        add(Part.b("case-lp", Cats.CASE).brand("LumenWorks").name("LP Pro").tier(4).level(5).gen(4)
                .price(980).form("ATX").extra("ATX full tower · 6 fans"));

        /* ------------------------------- Monitores -------------------------- */
        add(Part.b("mon-pp24", Cats.MONITOR).brand("PixelPro").name("PP24 75Hz").tier(1).level(1).gen(1)
                .price(480).hz(75).extra("24\" IPS · 75 Hz"));
        add(Part.b("mon-av27", Cats.MONITOR).brand("Aureus View").name("AV27 144Hz").tier(2).level(2).gen(2)
                .price(900).hz(144).extra("27\" IPS · 144 Hz"));
        add(Part.b("mon-pp32", Cats.MONITOR).brand("PixelPro").name("PP32 165Hz").tier(3).level(3).gen(3)
                .price(1450).hz(165).extra("32\" · 165 Hz"));
        add(Part.b("mon-nb34", Cats.MONITOR).brand("Nebula").name("NB34 240Hz").tier(4).level(5).gen(4)
                .price(2400).hz(240).extra("34\" ultrawide · 240 Hz"));
    }

    public static List<Part> all() {
        return ALL;
    }

    public static Part get(String id) {
        return ID.get(id);
    }

    public static List<Part> byCat(String cat) {
        List<Part> out = new ArrayList<>();
        for (Part p : ALL) if (p.cat.equals(cat)) out.add(p);
        return out;
    }

    /** peças disponíveis no nível atual (e geração de mercado) */
    public static List<Part> visible(String cat, int level, int genMax) {
        List<Part> out = new ArrayList<>();
        for (Part p : ALL) {
            if (cat != null && !p.cat.equals(cat)) continue;
            if (p.level <= level && p.gen <= genMax) out.add(p);
        }
        return out;
    }

    public static int count() {
        return ALL.size();
    }
}
