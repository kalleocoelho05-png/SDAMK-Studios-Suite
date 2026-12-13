
package tile;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.IOException;

import javax.imageio.ImageIO;

import Principal.PainelDeJogo;

public class TileManager {

    PainelDeJogo pj;

    public BufferedImage mapImage;

    // Configurações do mapa
    public int mapWidth;
    public int mapHeight;
    public int mapScale = 2;

    // Posição da câmera
    public int cameraX = 0;
    public int cameraY = 0;

    public TileManager(PainelDeJogo pj) {
        this.pj = pj;
        loadMap("/maps/Map001.png");
    }

    // CARREGAMENTO DOS MAPAS
    public void loadMap(String filePath) {

        try {

            BufferedImage newMap = ImageIO.read(getClass().getResource(filePath));

            if (newMap == null) {
                throw new IOException(
                    "Imagem não encontrada: " + filePath
                );
            }

            mapImage = newMap;

            mapWidth = mapImage.getWidth() * mapScale;
            mapHeight = mapImage.getHeight() * mapScale;

            cameraX = 0;
            cameraY = 0;

            System.out.println("Mapa carregado: " + filePath);

        } catch (IOException | IllegalArgumentException e) {

            System.err.println("Erro ao carregar mapa: " + filePath);
            e.printStackTrace();
        }
    }

    // ATUALIZAÇÃO DA CÂMERA
    public void updateCamera() {

        cameraX = pj.player.worldX
                + pj.tileSize / 2
                - pj.screenWidth / 2;

        cameraY = pj.player.worldY
                + pj.tileSize / 2
                - pj.screenHeight / 2;

        // Limites horizontais
        cameraX = Math.max(0, cameraX);
        cameraX = Math.min(
            cameraX,
            Math.max(0, mapWidth - pj.screenWidth)
        );

        // Limites verticais
        cameraY = Math.max(0, cameraY);
        cameraY = Math.min(
            cameraY,
            Math.max(0, mapHeight - pj.screenHeight)
        );
    }

    // DESENHAR MAPA
    public void draw(Graphics2D g2) {

        g2.setColor(Color.BLACK);
        g2.fillRect(0, 0, pj.screenWidth, pj.screenHeight);

        if (mapImage == null) {
            return;
        }

        // Preservar a qualidade da pixel art
        g2.setRenderingHint(
            RenderingHints.KEY_INTERPOLATION,
            RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR
        );

        g2.drawImage(
            mapImage,
            -cameraX,
            -cameraY,
            mapWidth,
            mapHeight,
            null
        );
    }
}
