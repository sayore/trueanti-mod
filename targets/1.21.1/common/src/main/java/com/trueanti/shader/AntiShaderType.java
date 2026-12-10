package com.trueanti.shader;

public enum AntiShaderType {
    // 0-7: PURE & CHROMATIC
    PURE_FLAT(0, Category.PURE, "Pure Flat", 0xFFFFFF),
    CHROMATIC_GRADIENT(1, Category.PURE, "Chromatic Gradient", 0xFF44AA),
    IRIDESCENT_PEARL(2, Category.PURE, "Iridescent Pearl", 0xDDEEFF),
    NEON_PULSE(3, Category.PURE, "Neon Pulse", 0x00FFCC),
    VANTABLACK_VOID(4, Category.PURE, "Vantablack Void", 0x111118),
    PASTEL_DREAM(5, Category.PURE, "Pastel Dream", 0xFFB8E6),
    HOLOGRAM_SCAN(6, Category.PURE, "Hologram Scan", 0x22EEFF),
    PRISM_REFRACTION(7, Category.PURE, "Prism Refraction", 0xFFFFFF),

    // 8-15: SKYBOXES & WEATHER
    DAY_SKYBOX(8, Category.SKY, "Day Skybox", 0x88CCFF),
    NIGHT_STARFIELD(9, Category.SKY, "Night Starfield", 0x99BBFF),
    SUNSET_HORIZON(10, Category.SKY, "Sunset Horizon", 0xFF7744),
    AURORA_BOREALIS(11, Category.SKY, "Aurora Borealis", 0x44FFAA),
    STORM_LIGHTNING(12, Category.SKY, "Storm Lightning", 0x6688BB),
    END_VOID_PORTAL(13, Category.SKY, "End Void Portal", 0xAA44FF),
    OVERCAST_MIST(14, Category.SKY, "Overcast Mist", 0xBCC6D0),
    BLOOD_MOON_ECLIPSE(15, Category.SKY, "Blood Moon Eclipse", 0xFF2233),

    // 16-23: COSMIC & SCI-FI
    DEEP_NEBULA(16, Category.COSMIC, "Deep Nebula", 0xCC55FF),
    BLACK_HOLE(17, Category.COSMIC, "Black Hole", 0xFF9933),
    WARP_HYPERSPACE(18, Category.COSMIC, "Warp Hyperspace", 0x66CCFF),
    CYBER_GRID_INFINITY(19, Category.COSMIC, "Cyber Grid Infinity", 0xFF22CC),
    MATRIX_RAIN(20, Category.COSMIC, "Matrix Rain", 0x22FF55),
    QUANTUM_FOAM(21, Category.COSMIC, "Quantum Foam", 0x44AAFF),
    SOLAR_PLASMA(22, Category.COSMIC, "Solar Plasma", 0xFFAA22),
    WORMSPACE_TUNNEL(23, Category.COSMIC, "Wormspace Tunnel", 0x8855FF),

    // 24-31: LIMINAL & OPTICAL ILLUSIONS
    INFINITE_HALLWAY(24, Category.ILLUSION, "Infinite Hallway", 0xFFEEDD),
    CHECKER_INFINITY(25, Category.ILLUSION, "Checker Infinity", 0xFFFFFF),
    MIRROR_WATER(26, Category.ILLUSION, "Mirror Water", 0x33BBEE),
    LAVA_MAGMA_CORE(27, Category.ILLUSION, "Lava Magma Core", 0xFF5511),
    SAKURA_PETALS(28, Category.ILLUSION, "Sakura Petals", 0xFFAACC),
    FIREFLY_FOREST(29, Category.ILLUSION, "Firefly Forest", 0xAAFF44),
    SNOWFALL_BLIZZARD(30, Category.ILLUSION, "Snowfall Blizzard", 0xDDEEFF),
    KALEIDOSCOPE_MANDALA(31, Category.ILLUSION, "Kaleidoscope Mandala", 0xFFCC44);

    public enum Category {
        PURE("Pure"),
        SKY("Sky"),
        COSMIC("Cosmic"),
        ILLUSION("Illusion");

        private final String label;

        Category(String label) {
            this.label = label;
        }

        public String label() {
            return label;
        }
    }

    private final int id;
    private final Category category;
    private final String displayName;
    private final int defaultRgb;

    AntiShaderType(int id, Category category, String displayName, int defaultRgb) {
        this.id = id;
        this.category = category;
        this.displayName = displayName;
        this.defaultRgb = defaultRgb;
    }

    public int id() {
        return id;
    }

    public Category category() {
        return category;
    }

    public String displayName() {
        return displayName;
    }

    public int defaultRgb() {
        return defaultRgb;
    }

    public static AntiShaderType byId(int id) {
        AntiShaderType[] values = values();
        if (id < 0 || id >= values.length) {
            return PURE_FLAT;
        }
        return values[id];
    }
}
