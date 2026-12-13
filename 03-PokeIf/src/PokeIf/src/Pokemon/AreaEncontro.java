
package Pokemon;

import java.awt.Rectangle;

public class AreaEncontro {

    // ========================================
    // 1. ATRIBUTOS DA ÁREA
    // ========================================

    private final int mapa;

    private final Rectangle area;

    private final double chanceEncontro;

    // ========================================
    // 2. CONSTRUTOR
    // ========================================

    public AreaEncontro(
            int mapa,
            int x,
            int y,
            int largura,
            int altura,
            int escala,
            double chanceEncontro) {

        this.mapa = mapa;

        this.area = new Rectangle(
            x * escala,
            y * escala,
            largura * escala,
            altura * escala
        );

        this.chanceEncontro = Math.max(
            0.0,
            Math.min(1.0, chanceEncontro)
        );
    }

    // ========================================
    // 3. VERIFICAR POSIÇÃO DO JOGADOR
    // ========================================

    public boolean estaDentro(
            int mapaAtual,
            Rectangle areaJogador) {

        if (mapaAtual != mapa ||
            areaJogador == null) {

            return false;
        }

        // Utilizar o centro da área de colisão

        return area.contains(
            areaJogador.getCenterX(),
            areaJogador.getCenterY()
        );
    }

    // ========================================
    // 4. SORTEAR ENCONTRO
    // ========================================

    public boolean sortearEncontro() {

        return Math.random() < chanceEncontro;
    }

    // ========================================
    // 5. GETTERS
    // ========================================

    public int getMapa() {

        return mapa;
    }

    public Rectangle getArea() {

        return new Rectangle(area);
    }

    public double getChanceEncontro() {

        return chanceEncontro;
    }
}
