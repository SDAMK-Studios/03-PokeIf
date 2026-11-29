package Principal;

import Entity.Entity;

public class CollisionChecker {

    PainelDeJogo pj;

    public CollisionChecker(PainelDeJogo pj) {
        this.pj = pj;
    }

    public void checkTile(Entity entity) {
        
        // Coordenadas dos cantos da hitbox do jogador no mundo
        int entityLeftWorldX = entity.worldX + entity.solidArea.x;
        int entityRightWorldX = entity.worldX + entity.solidArea.x + entity.solidArea.width;
        int entityTopWorldY = entity.worldY + entity.solidArea.y;
        int entityBottomWorldY = entity.worldY + entity.solidArea.y + entity.solidArea.height;

        int entityLeftCol = entityLeftWorldX / pj.tileSize;
        int entityRightCol = entityRightWorldX / pj.tileSize;
        int entityTopRow = entityTopWorldY / pj.tileSize;
        int entityBottomRow = entityBottomWorldY / pj.tileSize;

        int tileNum1, tileNum2;

        switch(entity.direction) {
        case "up":
            entityTopRow = (entityTopWorldY - entity.speed) / pj.tileSize;
            if (entityTopRow >= 0 && entityLeftCol >= 0 && entityRightCol < pj.maxWorldCol) {
                tileNum1 = pj.tileM.mapTileNum[entityLeftCol][entityTopRow];
                tileNum2 = pj.tileM.mapTileNum[entityRightCol][entityTopRow];
                if(pj.tileM.tile[tileNum1].colision == true || pj.tileM.tile[tileNum2].colision == true) {
                    entity.collisionOn = true;
                }
            }
            break;
            
        case "down":
            entityBottomRow = (entityBottomWorldY + entity.speed) / pj.tileSize;
            if (entityBottomRow < pj.maxWorldRow && entityLeftCol >= 0 && entityRightCol < pj.maxWorldCol) {
                tileNum1 = pj.tileM.mapTileNum[entityLeftCol][entityBottomRow];
                tileNum2 = pj.tileM.mapTileNum[entityRightCol][entityBottomRow];
                if(pj.tileM.tile[tileNum1].colision == true || pj.tileM.tile[tileNum2].colision == true) {
                    entity.collisionOn = true;
                }
            }
            break;
            
        case "left":
            entityLeftCol = (entityLeftWorldX - entity.speed) / pj.tileSize;
            if (entityLeftCol >= 0 && entityTopRow >= 0 && entityBottomRow < pj.maxWorldRow) {
                tileNum1 = pj.tileM.mapTileNum[entityLeftCol][entityTopRow];
                tileNum2 = pj.tileM.mapTileNum[entityLeftCol][entityBottomRow];
                if(pj.tileM.tile[tileNum1].colision == true || pj.tileM.tile[tileNum2].colision == true) {
                    entity.collisionOn = true;
                }
            }
            break;
            
        case "right":
            entityRightCol = (entityRightWorldX + entity.speed) / pj.tileSize;
            if (entityRightCol < pj.maxWorldCol && entityTopRow >= 0 && entityBottomRow < pj.maxWorldRow) {
                tileNum1 = pj.tileM.mapTileNum[entityRightCol][entityTopRow];
                tileNum2 = pj.tileM.mapTileNum[entityRightCol][entityBottomRow];
                if(pj.tileM.tile[tileNum1].colision == true || pj.tileM.tile[tileNum2].colision == true) {
                    entity.collisionOn = true;
                }
            }
            break;
        }
    }
}
