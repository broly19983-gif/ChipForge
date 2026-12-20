package chipforge.core;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.util.Properties;

/** Preferências persistidas (idioma, som, música). */
public final class Settings {

    public I18n.Lang lang = I18n.Lang.PT;
    public boolean sfx = true;
    public boolean music = false;

    public static File dir() {
        File d = new File(System.getProperty("user.home"), ".chipforge");
        if (!d.exists()) d.mkdirs();
        return d;
    }

    public static File file() {
        return new File(dir(), "settings.properties");
    }

    public static Settings load() {
        Settings s = new Settings();
        s.lang = I18n.detect();
        File f = file();
        if (!f.isFile()) return s;
        Properties p = new Properties();
        try (FileInputStream in = new FileInputStream(f)) {
            p.load(in);
            s.lang = I18n.Lang.of(p.getProperty("lang", s.lang.code));
            s.sfx = Boolean.parseBoolean(p.getProperty("sfx", "true"));
            s.music = Boolean.parseBoolean(p.getProperty("music", "false"));
        } catch (Exception ignored) {
        }
        return s;
    }

    public void save() {
        Properties p = new Properties();
        p.setProperty("lang", lang.code);
        p.setProperty("sfx", String.valueOf(sfx));
        p.setProperty("music", String.valueOf(music));
        try (FileOutputStream out = new FileOutputStream(file())) {
            p.store(out, "ChipForge settings");
        } catch (Exception ignored) {
        }
    }
}
