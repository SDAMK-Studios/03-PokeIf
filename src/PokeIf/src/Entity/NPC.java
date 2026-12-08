
package Entity;

import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.io.IOException;

import javax.imageio.ImageIO;

import Principal.PainelDeJogo;

public class NPC extends Entity {

    PainelDeJogo pj;

    public String nome;
    public int mapa;

    public NPC(PainelDeJogo pj) {

        this.pj = pj;

        nome = "Tio da recepção";

        mapa = 2;

        direction = "down";

        speed = 0;

        // Posição atrás do balcão
        worldX = 216;
        worldY = 112;

        // Área de colisão
        solidArea = new Rectangle(8, 16, 32, 32);

        carregarSprite();
    }

    // CARREGAR SPRITE

    public void carregarSprite() {

        try {

            down1 = ImageIO.read(
                getClass().getResourceAsStream(
                    "/npc/tiodarecpcao/sprite-1-1.png"
                )
            );

        } catch (IOException | IllegalArgumentException e) {

            e.printStackTrace();
        }
    }

    // DESENHAR NPC

    public void draw(Graphics2D g2) {

        if (pj.mapaAtual != mapa || down1 == null) {

            return;
        }

        int npcSize = 72;

        int drawX = worldX - pj.tileM.cameraX;
        int drawY = worldY - pj.tileM.cameraY;

        drawX -= (npcSize - pj.tileSize) / 2;
        drawY -= npcSize - pj.tileSize;

        g2.drawImage(
            down1,
            drawX,
            drawY,
            npcSize,
            npcSize,
            null
        );
    }
}
