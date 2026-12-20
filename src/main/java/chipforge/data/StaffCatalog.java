package chipforge.data;

import java.util.Arrays;
import java.util.List;
import java.util.Random;

/** Geração de candidatos e regras de salário/capacidade. */
public final class StaffCatalog {
    private StaffCatalog() {}

    public static final String[] ROLES = {"builder", "tech", "sales", "researcher", "electrician"};

    private static final List<String> NAMES = Arrays.asList(
            "Ana", "Bruno", "Carla", "Diego", "Eduarda", "Felipe", "Gabi", "Heitor",
            "Igor", "Julia", "Kauã", "Larissa", "Marcos", "Naiara", "Otávio", "Paula",
            "Rafael", "Sofia", "Thiago", "Vitor", "Yasmin", "Bia", "Caio", "Duda",
            "Enzo", "Fábio", "Luan", "Maria", "Nina", "Zeca");

    private static final List<String> SUR = Arrays.asList(
            "Silva", "Souza", "Costa", "Alves", "Lima", "Pinto", "Rocha", "Moraes",
            "Freitas", "Barros", "Duarte", "Nunes", "Ramos", "Teixeira", "Pires");

    private static double baseSalary(String role) {
        switch (role) {
            case "builder": return 58;
            case "tech": return 52;
            case "sales": return 46;
            case "researcher": return 62;
            case "electrician": return 42;
            default: return 50;
        }
    }

    public static Staff random(int level, Random rnd) {
        String role = ROLES[rnd.nextInt(ROLES.length)];
        int skill = 1 + rnd.nextInt(Math.min(5, 2 + level / 2));
        String name = NAMES.get(rnd.nextInt(NAMES.size())) + " " + SUR.get(rnd.nextInt(SUR.size()));
        double salary = Math.round(baseSalary(role) * (0.65 + 0.24 * skill));
        return new Staff("st" + rnd.nextInt(999999), name, role, skill, salary);
    }

    public static double hireFee(Staff s) {
        return Math.round(s.salary * 3);
    }

    /** capacidade de trabalho = 2 + bancadas + automação */
    public static int capacity(int benches, boolean automation) {
        return 2 + benches + (automation ? 1 : 0);
    }
}
