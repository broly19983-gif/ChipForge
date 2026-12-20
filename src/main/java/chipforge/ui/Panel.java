package chipforge.ui;

/** Seção da oficina (aba). */
public interface Panel {

    String id();

    String titleKey();

    String subKey();

    /** chave curta usada na barra de abas (padrão: título) */
    default String shortKey() { return titleKey(); }

    void render(Ui ui, int x, int y, int w, int h);

    default void update(double dt) {}

    default void key(int code) {}
}
