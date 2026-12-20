package chipforge.core;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;

/** Três slots de save em ~/.chipforge/saves. */
public final class Saves {
    private Saves() {}

    public static final int SLOTS = 3;

    public static File dir() {
        File d = new File(Settings.dir(), "saves");
        if (!d.exists()) d.mkdirs();
        return d;
    }

    public static File file(int slot) {
        return new File(dir(), "slot" + slot + ".sav");
    }

    public static boolean exists(int slot) {
        return file(slot).isFile();
    }

    public static void write(int slot, GameState st) {
        try (ObjectOutputStream out = new ObjectOutputStream(
                new BufferedOutputStream(new FileOutputStream(file(slot))))) {
            out.writeObject(st);
        } catch (Exception e) {
            System.err.println("Falha ao salvar: " + e);
        }
    }

    public static GameState read(int slot) {
        if (!exists(slot)) return null;
        GameState st = null;
        try (ObjectInputStream in = new ObjectInputStream(
                new BufferedInputStream(new FileInputStream(file(slot))))) {
            Object o = in.readObject();
            if (o instanceof GameState) st = (GameState) o;
        } catch (Exception e) {
            return null;
        }
        if (st != null && st.saveVersion != GameState.SAVE_VERSION) return null;
        return st;
    }

    public static void delete(int slot) {
        File f = file(slot);
        if (f.isFile()) f.delete();
    }

    public static void deleteAll() {
        for (int i = 1; i <= SLOTS; i++) delete(i);
    }

    /** linha de resumo do slot (ou null se vazio) */
    public static String info(int slot) {
        GameState st = read(slot);
        if (st == null) return null;
        return I18n.t("saves.slotInfo",
                "day", I18n.dayLabel(st.day),
                "lvl", st.level,
                "money", I18n.moneyShort(st.cash),
                "score", I18n.num(st.score));
    }
}
