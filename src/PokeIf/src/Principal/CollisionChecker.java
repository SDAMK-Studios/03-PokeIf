package Principal;

import Entity.Entity;

public class CollisionChecker {

	PainelDeJogo pj;
	
	public CollisionChecker(PainelDeJogo pj) {
		this.pj = pj;
	}
	
	public void checkTile(Entity entity) { //isso vai servir para checkar as colisões tanto o jogador, tanto os NPCs
		
		int entityLeftWorldX = entity.worldX + entity.solidArea.x;
		int entityRightWorldX = entity.worldX + entity.solidArea.x + entity.solidArea.width;
		int entityTopWorldY = entity.worldY + entity.solidArea.y;
		int entityBottomWorldY = entity.worldY + entity.solidArea.y + entity.solidArea.height;
		
		int entityLeftCol = entityLeftWorldX/pj.tileSize;
		int entityRightCol = entityRightWorldX/pj.tileSize;
		int entityTopRow = entityTopWorldY/pj.tileSize;
		int entityBottomRow = entityBottomWorldY/pj.tileSize;
		
		int tileNum1, tileNum2;
		
		switch(entity.direction) {
		case "up":
			entityTopRow = (entityTopWorldY - entity.speed)/pj.tileSize;
			tileNum1 = pj.tileM.mapTileNum[entityLeftCol][entityTopRow];
			tileNum2 = pj.tileM.mapTileNum[entityRightCol][entityTopRow];
			if(pj.tileM.tile[tileNum1].collision == true || pj.tileM.tile[tileNum2].collision == true) { //verificando que o jogador stá atingindo um bloco sólido(com colisão)
				entity.collisionOn = true;
			}
			break;
		case "down":
			entityBottomRow = (entityBottomWorldY + entity.speed)/pj.tileSize;
			tileNum1 = pj.tileM.mapTileNum[entityLeftCol][entityBottomRow];
			tileNum2 = pj.tileM.mapTileNum[entityRightCol][entityBottomRow];
			if(pj.tileM.tile[tileNum1].collision == true || pj.tileM.tile[tileNum2].collision == true) { //verificando que o jogador stá atingindo um bloco sólido(com colisão)
				entity.collisionOn = true;
			}
			break;
		case "left":
			entityLeftCol = (entityLeftWorldX - entity.speed)/pj.tileSize;
			tileNum1 = pj.tileM.mapTileNum[entityLeftCol][entityTopRow];
			tileNum2 = pj.tileM.mapTileNum[entityLeftCol][entityBottomRow];
			if(pj.tileM.tile[tileNum1].collision == true || pj.tileM.tile[tileNum2].collision == true) { //verificando que o jogador stá atingindo um bloco sólido(com colisão)
				entity.collisionOn = true;
			}
			break;
		case "right":
			entityRightCol = (entityRightWorldX + entity.speed)/pj.tileSize;
			tileNum1 = pj.tileM.mapTileNum[entityRightCol][entityTopRow];
			tileNum2 = pj.tileM.mapTileNum[entityRightCol][entityBottomRow];
			if(pj.tileM.tile[tileNum1].collision == true || pj.tileM.tile[tileNum2].collision == true) { //verificando que o jogador stá atingindo um bloco sólido(com colisão)
				entity.collisionOn = true;
			}
			break;
		}
	}
}
