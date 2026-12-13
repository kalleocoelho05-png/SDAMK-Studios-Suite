
package Pokemon;

import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;

public class SpriteChefe {

    // SPRITES PARADOS

    public BufferedImage down1;
    public BufferedImage up1;
    public BufferedImage right1;
    public BufferedImage left1;

    // SPRITES ANDANDO

    public BufferedImage down2;
    public BufferedImage up2;
    public BufferedImage right2;
    public BufferedImage left2;

    // CONSTRUTOR

    public SpriteChefe(Chefe chefe) {

        carregarSprites(chefe.pastaSprites);
    }

    // CARREGAR SPRITES

    private void carregarSprites(String pasta) {

        // PARADOS

        down1 = carregar(
            pasta + "360/sprite-1-1.png"
        );

        up1 = carregar(
            pasta + "360/sprite-1-2.png"
        );

        right1 = carregar(
            pasta + "360/sprite-1-3.png"
        );

        left1 = carregar(
            pasta + "360/sprite-1-4.png"
        );

        // ANDANDO

        down2 = carregar(
            pasta + "andando/sprite-2-1.png"
        );

        up2 = carregar(
            pasta + "andando/sprite-2-2.png"
        );

        right2 = carregar(
            pasta + "andando/sprite-2-3.png"
        );

        left2 = carregar(
            pasta + "andando/sprite-2-4.png"
        );
    }

    // CARREGAR IMAGEM INDIVIDUAL

    private BufferedImage carregar(String caminho) {

        try {

            BufferedImage imagem = ImageIO.read(
                getClass().getResource(caminho)
            );

            if (imagem == null) {

                throw new Exception(
                    "Imagem inválida"
                );
            }


            return imagem;

        } catch (Exception e) {

            System.out.println(
                "Erro ao carregar sprite: " + caminho
            );

            return null;
        }
    }

    // RETORNAR SPRITE PELA DIREÇÃO

    public BufferedImage getSprite(
            String direcao, int spriteNum) {

        switch (direcao) {

            case "up":

                return spriteNum == 2 ? up2 : up1;

            case "down":

                return spriteNum == 2 ? down2 : down1;

            case "left":

                return spriteNum == 2 ? left2 : left1;

            case "right":

                return spriteNum == 2 ? right2 : right1;

            default:

                return down1;
        }
    }
}

