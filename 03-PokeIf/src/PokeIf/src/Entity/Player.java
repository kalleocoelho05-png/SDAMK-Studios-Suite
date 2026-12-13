package Entity;

import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.image.BufferedImage;
import java.io.IOException;

import javax.imageio.ImageIO;

import Principal.KeyHandler;
import Principal.PainelDeJogo;

public class Player extends Entity {
	
	PainelDeJogo pj;
	KeyHandler KeyH;
	
	public final int screenX; //screenx e y mostra a posição que será desenhada o jogador na tela
	public final int screenY;
	
	public Player(PainelDeJogo pj, KeyHandler KeyH) {
		
		this.pj = pj;
		this.KeyH = KeyH;
		
		screenX = pj.screenWidth/2 - (pj.tileSize/2); // faz o jogador nascer exatamente no centro da tela
		screenY = pj.screenHeight/2 - (pj.tileSize/2);
		
		solidArea = new Rectangle(); // x, y, width, height
		solidArea.x = 8; //pequena área de colisão dentro do nosso personagem
		solidArea.y = 16;
		solidArea.width = 32;
		solidArea.height = 32;
		setDefaultValues();
		getPlayerImage();
		
	}
	public void setDefaultValues() {

	    worldX = 740;
	    worldY = 840;

	    speed = 4;
	    direction = "down";
	}
	public void getPlayerImage() {
		
		try { //Mostrar o caminho de cada sprite
			
			up1 = ImageIO.read(getClass().getResourceAsStream("/player/sprite parado-cima.png"));
			up2 = ImageIO.read(getClass().getResourceAsStream("/player/sprite andando-cima.png"));
			down1 = ImageIO.read(getClass().getResourceAsStream("/player/sprite parado-baixo.png"));
			down2 = ImageIO.read(getClass().getResourceAsStream("/player/sprite andando-baixo.png"));
			left1 = ImageIO.read(getClass().getResourceAsStream("/player/sprite parado-esquerda.png"));
			left2 = ImageIO.read(getClass().getResourceAsStream("/player/sprite andando-esquerda.png"));
			right1 = ImageIO.read(getClass().getResourceAsStream("/player/sprite parado-direita.png"));
			right2 = ImageIO.read(getClass().getResourceAsStream("/player/sprite andando-direita.png"));
			
			
		}catch(IOException e) {
			e.printStackTrace();
		}
	}
	

public void update() {

    if (KeyH.upPressed || KeyH.downPressed ||
        KeyH.leftPressed || KeyH.rightPressed) {

        if (KeyH.upPressed) {
            direction = "up";
        }
        else if (KeyH.downPressed) {
            direction = "down";
        }
        else if (KeyH.leftPressed) {
            direction = "left";
        }
        else if (KeyH.rightPressed) {
            direction = "right";
        }

        // Verifica colisão
        collisionOn = false;
        pj.cChecker.checkTile(this);

        // Movimento somente se não houver colisão
        if (!collisionOn) {

            switch(direction) {

                case "up":
                    worldY -= speed;
                    break;

                case "down":
                    worldY += speed;
                    break;

                case "left":
                    worldX -= speed;
                    break;

                case "right":
                    worldX += speed;
                    break;
            }
        }

        // Animação
        spriteCounter++;

        if (spriteCounter > 12) {
            spriteNum = (spriteNum == 1) ? 2 : 1;
            spriteCounter = 0;
        }
    }
}

	public void draw(Graphics2D g2) {
		
		//g2.setColor(Color.white); //definindo a cor como branca, agora não usaremos mais isso
		//g2.fillRect(x, y, pj.titleSize, pj.titleSize); //criando um retangulo com x = 100, y = 100, largura e tamanho 48x48 
	
		BufferedImage image = null;
		
		switch(direction) {
		case "up":
			if(spriteNum == 1) {
				image = up1;
			}
			if(spriteNum == 2) {
				image = up2;
			}
			break;
		case "down":
			if(spriteNum == 1) {
				image = down1;
			}
			if(spriteNum == 2) {
				image = down2;
			}
			break;
		case "left":
			if(spriteNum == 1) {
				image = left1;;
			}
			if(spriteNum == 2) {
				image = left2;
			}
			break;
		case "right":
			if(spriteNum == 1) {
				image = right1;;
			}
			if(spriteNum == 2) {
				image = right2;
			}
			break;
		}
		// Tamanho visual do Felipe
		int playerSize = 72;

		// Posição em relação à câmera
		int drawX = worldX - pj.tileM.cameraX;
		int drawY = worldY - pj.tileM.cameraY;

		// Centralizar e manter os pés alinhados
		drawX -= (playerSize - pj.tileSize) / 2;
		drawY -= playerSize - pj.tileSize;

		// Desenhar personagem
		g2.drawImage(
		    image,
		    drawX,
		    drawY,
		    playerSize,
		    playerSize,
		    null
		);
	}
}
