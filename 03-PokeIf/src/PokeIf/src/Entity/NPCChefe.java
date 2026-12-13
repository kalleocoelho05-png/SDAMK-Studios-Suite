
package Entity;

// ============================================
// IMPORTAÇÕES
// ============================================

import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.image.BufferedImage;

import Pokemon.Chefe;
import Pokemon.SpriteChefe;
import Principal.PainelDeJogo;

public class NPCChefe {

    // ========================================
    // 1. ATRIBUTOS DO PERSONAGEM
    // ========================================

    // Referência ao painel principal
    private final PainelDeJogo pj;

    // Informações do chefe na campanha
    public final Chefe chefe;

    // Sprites do personagem
    public final SpriteChefe sprites;

    // Mapa onde o chefe estará localizado
    public int mapa;

    // Coordenadas dentro do mundo
    public int worldX;
    public int worldY;

    // Tamanho visual do personagem
    public int npcSize = 72;

    // Direção inicial do personagem
    public String direcao = "down";

    // Controla o sprite utilizado
    public int spriteNum = 1;

    // Controla a visibilidade do chefe
    public boolean visivel = true;
    
 // Área de colisão ampliada do chefe
    public Rectangle solidArea =
        new Rectangle(-8, -16, 64, 64);

    // ========================================
    // 2. CONSTRUTOR
    // ========================================

    public NPCChefe(PainelDeJogo pj,
                    Chefe chefe,
                    int mapa,
                    int worldX,
                    int worldY) {

        this.pj = pj;
        this.chefe = chefe;
        this.mapa = mapa;
        this.worldX = worldX;
        this.worldY = worldY;

        // Carrega os oito sprites do chefe
        sprites = new SpriteChefe(chefe);
    }

    // ========================================
    // 3. VERIFICAR VISIBILIDADE
    // ========================================

    public boolean estaNoMapaAtual() {

        return visivel && mapa == pj.mapaAtual;
    }

    // ========================================
    // 4. ÁREA DE COLISÃO NO MUNDO
    // ========================================

    public Rectangle getAreaColisao() {

        return new Rectangle(
            worldX + solidArea.x,
            worldY + solidArea.y,
            solidArea.width,
            solidArea.height
        );
    }

    // ========================================
    // 5. VERIFICAR PROXIMIDADE DO JOGADOR
    // ========================================

    public boolean estaProximo() {

        // Ignora chefes de outros mapas
        if (!estaNoMapaAtual()) {

            return false;
        }

        // Área de interação ao redor do chefe
        Rectangle areaInteracao = getAreaColisao();

        areaInteracao.grow(32, 32);

        // Área ocupada pelo jogador
        Rectangle areaJogador = new Rectangle(

            pj.player.worldX + pj.player.solidArea.x,

            pj.player.worldY + pj.player.solidArea.y,

            pj.player.solidArea.width,

            pj.player.solidArea.height
        );

        // Verifica se Felipe está próximo
        return areaInteracao.intersects(areaJogador);
    }

    // ========================================
    // 6. VERIFICAR SE FOI DERROTADO
    // ========================================

    public boolean foiDerrotado() {

        return chefe.foiDerrotado();
    }

    // ========================================
    // 7. DESENHAR O CHEFE NO MAPA
    // ========================================

    public void draw(Graphics2D g2,
                     int cameraX,
                     int cameraY) {

        // Não desenhar em outros mapas
        if (!estaNoMapaAtual()) {

            return;
        }

        // Converter coordenadas do mundo
        // em coordenadas da tela

        int screenX = worldX - cameraX;
        int screenY = worldY - cameraY;

        // ====================================
        // CENTRALIZAR O PERSONAGEM
        // ====================================

        // Ajusta horizontalmente o sprite
        screenX -= (npcSize - pj.tileSize) / 2;

        // Mantém os pés na posição original
        screenY -= npcSize - pj.tileSize;

        // ====================================
        // SELECIONAR O SPRITE
        // ====================================

        BufferedImage imagem = sprites.getSprite(
            direcao,
            spriteNum
        );

        // Verifica se a imagem foi carregada
        if (imagem == null) {

            return;
        }

        // ====================================
        // DESENHAR O PERSONAGEM
        // ====================================

        // Utiliza o novo tamanho de 72 pixels
        g2.drawImage(
            imagem,
            screenX,
            screenY,
            npcSize,
            npcSize,
            null
        );
    }
}
