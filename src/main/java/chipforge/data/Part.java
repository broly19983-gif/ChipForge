package chipforge.data;

/** Peça de hardware do catálogo (imutável, compartilhada entre partidas). */
public final class Part {

    public final String id;
    public final String cat;
    public final String brand;
    public final String name;
    public final int tier;      // 1=C 2=B 3=A 4=S
    public final int level;     // nível mínimo para aparecer no mercado
    public final int gen;       // geração de mercado
    public final double price;  // preço base

    /* atributos de compatibilidade (0/vazio quando não se aplica) */
    public final String socket;
    public final String ramType;
    public final String formFactor;
    public final int tdp;        // consumo estimado (cpu/gpu)
    public final int watts;      // capacidade da fonte
    public final int coolerTdp;  // capacidade de refrigeração
    public final int gb;
    public final int hz;
    public final String extra;   // texto curto de especificação

    private Part(B b) {
        this.id = b.id;
        this.cat = b.cat;
        this.brand = b.brand;
        this.name = b.name;
        this.tier = b.tier;
        this.level = b.level;
        this.gen = b.gen;
        this.price = b.price;
        this.socket = b.socket;
        this.ramType = b.ramType;
        this.formFactor = b.formFactor;
        this.tdp = b.tdp;
        this.watts = b.watts;
        this.coolerTdp = b.coolerTdp;
        this.gb = b.gb;
        this.hz = b.hz;
        this.extra = b.extra;
    }

    public String fullName() {
        return brand + " " + name;
    }

    public static B b(String id, String cat) {
        return new B(id, cat);
    }

    /** builder fluente para deixar o catálogo legível */
    public static final class B {
        private final String id, cat;
        private String brand = "";
        private String name = "";
        private int tier = 1, level = 1, gen = 1;
        private double price = 0;
        private String socket = "", ramType = "", formFactor = "";
        private int tdp = 0, watts = 0, coolerTdp = 0, gb = 0, hz = 0;
        private String extra = "";

        B(String id, String cat) { this.id = id; this.cat = cat; }

        public B brand(String v) { brand = v; return this; }
        public B name(String v) { name = v; return this; }
        public B tier(int v) { tier = v; return this; }
        public B level(int v) { level = v; return this; }
        public B gen(int v) { gen = v; return this; }
        public B price(double v) { price = v; return this; }
        public B socket(String v) { socket = v; return this; }
        public B ramType(String v) { ramType = v; return this; }
        public B form(String v) { formFactor = v; return this; }
        public B tdp(int v) { tdp = v; return this; }
        public B watts(int v) { watts = v; return this; }
        public B coolerTdp(int v) { coolerTdp = v; return this; }
        public B gb(int v) { gb = v; return this; }
        public B hz(int v) { hz = v; return this; }
        public B extra(String v) { extra = v; return this; }
        public Part build() { return new Part(this); }
    }
}
