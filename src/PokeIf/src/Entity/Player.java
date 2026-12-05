package Entity;

import java.awt.Color;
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
	public void setDefaultValues() { //Vamos transferir as coisas que fazemos no painel de jogo para essa nova classe, por motivos de organização
		
		worldX = pj.tileSize * 23; //posição do jogador no mapa, 24 é a linha que eu quero spawnar no jogo
		worldY = pj.tileSize * 21;
		speed = 4;
		direction = "down"; //definindo a direção como baixo(qualquer uma daria certo)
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
		// Esse if só vai aumentar e acionar o contador depois que eu pressionar alguma tecla (fazendo o movimento)
		if(KeyH.upPressed == true || KeyH.downPressed == true || 
				KeyH.leftPressed == true || KeyH.rightPressed == true) {
			
			if(KeyH.upPressed == true) {
				direction = "up"; //se pressionar para cima(w), a direção é pra cima
				
			}
			else if(KeyH.downPressed == true) {
				direction = "down";
				
			}
			else if(KeyH.leftPressed == true) {
				direction = "left";
				
			}
			
			else if(KeyH.rightPressed == true) {
				direction = "right";
				
			}

			// VERIFICANDO TILE DE COLISÃO
			collisionOn = false;
			pj.cChecker.checkTile(this);
			
			// SE A COLISÃO FOR FALSA O JOGADOR SE MOVE (ou seja, só pode se mover se o bloco não for sólido)
			if(collisionOn == false) {
				
				switch(direction) {
				case "up": worldY -= speed; break;//para a posição ser alterada e causar a impressão que o player tá se movendo
				case "down": worldY += speed; break;	
				case "left": worldX -= speed; break;
				case "right": worldX += speed; break;
				}
			}
			spriteCounter++; //isso varia os sprites depois do contador chegar até 12(um valor padrão, para o nosso FPS) e depois alterna o num do sprite, que lá no draw vai desenhar a imagem de acordo com a digitação das nossas teclas
			if(spriteCounter > 12) {
				if(spriteNum == 1) {
					spriteNum = 2;
				}
				else if(spriteNum == 2) {
					spriteNum = 1;
				}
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
		g2.drawImage(image, screenX, screenY, pj.tileSize, pj.tileSize, null); //definindo imagem, posição e tamanho
	}
}
