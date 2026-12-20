package chipforge.core;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ConcurrentLinkedQueue;

import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.DataLine;
import javax.sound.sampled.SourceDataLine;

/**
 * Motor de áudio procedural (sem arquivos): efeitos e um chiptune de fundo.
 * Tudo sintetizado em PCM 16-bit mono por uma thread própria.
 */
public final class Audio {
    private Audio() {}

    private static final int RATE = 22050;
    private static volatile boolean sfxOn = true;
    private static volatile boolean musicOn = false;
    private static volatile boolean available = false;
    private static volatile boolean started = false;

    private static final ConcurrentLinkedQueue<int[]> CMDS = new ConcurrentLinkedQueue<>();

    /* comandos: {tipo, a, b, c} */
    private static final int CMD_TONE = 1;

    /* ondas */
    private static final int SINE = 0, SQUARE = 1, TRI = 2, NOISE = 3;

    private static final class Voice {
        double phase, step;
        int life, total, wave;
        double vol;
        boolean noiseSeed;
        double rnd = 0;
    }

    public static void setSfx(boolean on) { sfxOn = on; }
    public static void setMusic(boolean on) { musicOn = on; }
    public static boolean isAvailable() { return available; }

    public static void init() {
        if (started) return;
        started = true;
        Thread t = new Thread(Audio::loop, "chipforge-audio");
        t.setDaemon(true);
        t.start();
    }

    private static void tone(double freq, int ms, double vol, int wave) {
        if (!sfxOn || !available) return;
        int hz = (int) Math.max(30, Math.min(8000, freq));
        CMDS.add(new int[]{CMD_TONE, hz, ms, (int) (vol * 1000), wave});
    }

    /* ------------------------- efeitos ------------------------- */

    public static void click() { tone(660, 45, 0.16, SQUARE); }
    public static void hover() { tone(880, 22, 0.06, TRI); }
    public static void accept() {
        tone(523, 70, 0.14, TRI);
        schedule(60, 698, 70, 0.14, TRI);
        schedule(120, 880, 110, 0.14, TRI);
    }
    public static void coin() {
        tone(988, 60, 0.14, SQUARE);
        schedule(60, 1319, 130, 0.13, SQUARE);
    }
    public static void error() { tone(180, 160, 0.18, SQUARE); }
    public static void warn() { tone(320, 110, 0.14, TRI); }
    public static void bench() { tone(1200, 35, 0.12, SQUARE); }
    public static void levelUp() {
        int[] notes = {523, 659, 784, 1047};
        for (int i = 0; i < notes.length; i++) schedule(i * 90, notes[i], 130, 0.13, SQUARE);
    }
    public static void blackout() {
        tone(90, 320, 0.20, NOISE);
        schedule(120, 60, 260, 0.16, SQUARE);
    }

    private static void schedule(int delayMs, double freq, int ms, double vol, int wave) {
        if (!sfxOn || !available) return;
        Thread t = new Thread(() -> {
            try {
                Thread.sleep(delayMs);
            } catch (InterruptedException ignored) {
            }
            tone(freq, ms, vol, wave);
        });
        t.setDaemon(true);
        t.start();
    }

    /* ------------------------- loop de áudio ------------------------- */

    private static final int[] MUSIC_BASS = {55, 55, 65, 73, 55, 55, 49, 65};
    private static final int[] MUSIC_LEAD = {440, 523, 659, 523, 587, 494, 440, 392,
                                             523, 659, 784, 659, 587, 523, 494, 440};

    private static void loop() {
        AudioFormat fmt = new AudioFormat(RATE, 16, 1, true, false);
        SourceDataLine line = null;
        try {
            DataLine.Info info = new DataLine.Info(SourceDataLine.class, fmt);
            line = (SourceDataLine) AudioSystem.getLine(info);
            line.open(fmt, RATE / 4);
            line.start();
            available = true;
        } catch (Exception e) {
            available = false;
            return;
        }

        List<Voice> voices = new ArrayList<>();
        byte[] buf = new byte[1024];
        int musicStep = 0;
        int musicSample = 0;
        int stepLen = (int) (RATE * 0.28);   // ~107 BPM de colcheias

        while (true) {
            // comandos da thread do jogo
            int[] c;
            while ((c = CMDS.poll()) != null) {
                if (c[0] == CMD_TONE) {
                    Voice v = new Voice();
                    v.step = 2 * Math.PI * c[1] / RATE;
                    v.total = Math.max(20, c[2] * RATE / 1000);
                    v.life = v.total;
                    v.vol = c[3] / 1000.0;
                    v.wave = c.length > 4 ? c[4] : SQUARE;
                    voices.add(v);
                }
            }

            // agenda música
            if (musicSample >= stepLen) {
                musicSample -= stepLen;
                if (musicOn) {
                    addMusic(voices, MUSIC_LEAD[musicStep % MUSIC_LEAD.length], 0.055, SQUARE, 260);
                    if (musicStep % 2 == 0) {
                        addMusic(voices, MUSIC_BASS[(musicStep / 2) % MUSIC_BASS.length], 0.075, TRI, 420);
                    }
                    if (musicStep % 4 == 2) addMusic(voices, 1760, 0.02, NOISE, 40);
                }
                musicStep++;
            }

            for (int i = 0; i < buf.length; i += 2) {
                double mix = 0;
                for (int vi = voices.size() - 1; vi >= 0; vi--) {
                    Voice v = voices.get(vi);
                    double s;
                    switch (v.wave) {
                        case SINE: s = Math.sin(v.phase); break;
                        case TRI: s = 1 - 4 * Math.abs(((v.phase / (2 * Math.PI)) % 1) - 0.5); break;
                        case NOISE:
                            v.rnd = v.rnd * 0.72 + (Math.random() - 0.5) * 0.9;
                            s = v.rnd;
                            break;
                        default: s = Math.sin(v.phase) > 0 ? 0.6 : -0.6;
                    }
                    double env = (double) v.life / v.total;
                    if (env > 0.7) env = 1 - (env - 0.7) * 0.6;
                    mix += s * v.vol * Math.max(0, Math.min(1, env));
                    v.phase += v.step;
                    if (v.phase > Math.PI * 2) v.phase -= Math.PI * 2;
                    v.life--;
                    if (v.life <= 0) voices.remove(vi);
                }
                mix = Math.max(-1, Math.min(1, mix));
                short val = (short) (mix * 12000);
                buf[i] = (byte) (val & 0xFF);
                buf[i + 1] = (byte) ((val >> 8) & 0xFF);
                musicSample++;
            }
            line.write(buf, 0, buf.length);
        }
    }

    private static void addMusic(List<Voice> voices, double freq, double vol, int wave, int ms) {
        Voice v = new Voice();
        v.step = 2 * Math.PI * freq / RATE;
        v.total = ms * RATE / 1000;
        v.life = v.total;
        v.vol = vol;
        v.wave = wave;
        voices.add(v);
    }
}
