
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
    public int npcSize = 72;
    
 // SISTEMA DE DIÁLOGOS
    public String mensagem = "Olá, Felipe!";

    // CONSTRUTOR GENÉRICO DOS NPCs

    public NPC(PainelDeJogo pj, String nome, int mapa,
               int x, int y, String sprite) {

        this.pj = pj;
        this.nome = nome;
        this.mapa = mapa;

        worldX = x;
        worldY = y;

        direction = "down";
        speed = 0;

        // Área de colisão

        solidArea = new Rectangle(8, 16, 32, 32);

        carregarSprite(sprite);
    }

    // CONSTRUTOR DO TIO DA RECEPÇÃO

    public NPC(PainelDeJogo pj) {

        this(
            pj,
            "Tio da recepção",
            2,
            216,
            112,
            "/NPC/tiodarecpcao/sprite-1-1.png"
        );
    }

    // CARREGAR SPRITE

    public void carregarSprite(String caminho) {

        try {

            down1 = ImageIO.read(
                getClass().getResourceAsStream(caminho)
            );

        } catch (IOException | IllegalArgumentException e) {

            System.out.println(
                "Erro ao carregar NPC: " + nome
            );

            System.out.println(
                "Caminho: " + caminho
            );

            e.printStackTrace();
        }
    }
    
 // DEFINIR DIÁLOGO
    public void definirDialogo(String mensagem) {

        this.mensagem = mensagem;
    }

    // DESENHAR NPC

    public void draw(Graphics2D g2) {

        if (pj.mapaAtual != mapa || down1 == null) {
            return;
        }

        // Posição em relação à câmera

        int drawX = worldX - pj.tileM.cameraX;
        int drawY = worldY - pj.tileM.cameraY;

        // Centralizar o personagem

        drawX -= (npcSize - pj.tileSize) / 2;
        drawY -= npcSize - pj.tileSize;

        // Desenhar personagem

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
