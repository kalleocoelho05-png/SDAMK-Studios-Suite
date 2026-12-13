package Entity;

import java.awt.Rectangle;
import java.awt.image.BufferedImage;

public class Entity { //superclasse ou classe pai de todas as entidades, todos os personagens vão partir dessa
	
	public int worldX, worldY;
	public int speed;
	
	public BufferedImage up1, up2, down1, down2, left1, left2, right1, right2;
	public String direction;
	
	public int spriteCounter = 0;
	public int spriteNum = 1;
	public Rectangle solidArea; // retângulo para deixar parte do corpo do personagem sólido(com colisão), evitando futuros bugs
	public boolean collisionOn = false;
}
