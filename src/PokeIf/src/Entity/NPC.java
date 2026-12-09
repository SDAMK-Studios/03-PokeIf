
package Entity;

// ============================================
// IMPORTAÇÕES
// ============================================

import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.io.IOException;
import java.io.InputStream;

import javax.imageio.ImageIO;

import Principal.PainelDeJogo;

public class NPC extends Entity {

    // ========================================
    // 1. ATRIBUTOS DO NPC
    // ========================================

    // Referência ao painel principal do jogo
    PainelDeJogo pj;

    // Nome do personagem
    public String nome;

    // Mapa onde o personagem está localizado
    public int mapa;

    // Tamanho visual do NPC
    public int npcSize = 72;

    // Mensagem padrão do personagem
    public String mensagem = "Olá, Felipe!";

    // ========================================
    // 2. CONSTRUTOR GENÉRICO DOS NPCs
    // ========================================

    public NPC(PainelDeJogo pj,
               String nome,
               int mapa,
               int x,
               int y,
               String sprite) {

        this.pj = pj;
        this.nome = nome;
        this.mapa = mapa;

        // Coordenadas no mundo
        worldX = x;
        worldY = y;

        // Direção inicial do personagem
        direction = "down";

        // NPC permanece parado
        speed = 0;

        // Área de colisão do personagem
        solidArea = new Rectangle(8, 16, 32, 32);

        // Carrega a imagem do NPC
        carregarSprite(sprite);
    }

    // ========================================
    // 3. CONSTRUTOR DO TIO DA RECEPÇÃO
    // ========================================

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

    // ========================================
    // 4. CARREGAMENTO DO SPRITE
    // ========================================

    public void carregarSprite(String caminho) {

        try (InputStream arquivo =
                getClass().getResourceAsStream(caminho)) {

            // Verifica se o arquivo existe
            if (arquivo == null) {

                throw new IOException(
                    "Sprite não encontrado: " + caminho
                );
            }

            // Carrega a imagem do NPC
            down1 = ImageIO.read(arquivo);

            // Verifica se a imagem é válida
            if (down1 == null) {

                throw new IOException(
                    "Imagem inválida: " + caminho
                );
            }

        } catch (IOException | IllegalArgumentException e) {

            System.err.println(
                "Erro ao carregar NPC: " + nome
            );

            System.err.println(
                "Caminho: " + caminho
            );

            e.printStackTrace();
        }
    }

    // ========================================
    // 5. DEFINIR DIÁLOGO PERSONALIZADO
    // ========================================

    public void definirDialogo(String mensagem) {

        this.mensagem = mensagem;
    }

    // ========================================
    // 6. DIÁLOGOS DINÂMICOS DA CAMPANHA
    // V7.4.0 - NOVO SISTEMA
    // ========================================

    public String getDialogo() {

        // NPCs comuns continuam utilizando
        // suas mensagens personalizadas

        if (!"Tio da recepção".equalsIgnoreCase(nome)) {

            return mensagem;
        }

        // Obtém a quantidade de chefes derrotados
        int derrotados = pj.campanha
            .getGerenciadorChefes()
            .getQuantidadeDerrotados();

        switch (derrotados) {

            // =================================
            // 6.1 - INÍCIO DA CAMPANHA
            // =================================

        case 0:

            return "Felipe! Você está atrasado!\n"
                 + "Procure Igor Pain perto das plantas, na área externa.\n"
                 + "Ele possui a senha da catraca.";
            // =================================
            // 6.2 - APÓS DERROTAR IGOR PAIN
            // =================================

            case 1:

                return "Muito bem, Felipe! "
                     + "Agora procure Godtheus "
                     + "depois das catracas.";

            // =================================
            // 6.3 - APÓS DERROTAR GODTHEUS
            // =================================

            case 2:

                return "Godtheus pode recuperar seus "
                     + "Pokémon gratuitamente. "
                     + "Procure Tho+ na entrada "
                     + "do corredor.";

            // =================================
            // 6.4 - APÓS DERROTAR THO+
            // =================================

            case 3:

                return "Falta pouco, Felipe! "
                     + "Oger está na segunda porta "
                     + "azul do corredor.";

            // =================================
            // 6.5 - CAMPANHA CONCLUÍDA
            // =================================

            default:

                return "Parabéns, Felipe! "
                     + "Agora você pode entrar na sala. "
                     + "Boa aula!";
        }
    }

    // ========================================
    // 7. RENDERIZAÇÃO DO NPC
    // ========================================

    public void draw(Graphics2D g2) {

        // Desenha somente se o NPC estiver
        // localizado no mapa atual

        if (pj.mapaAtual != mapa || down1 == null) {

            return;
        }

        // Converte coordenadas do mundo
        // para coordenadas da tela

        int drawX = worldX - pj.tileM.cameraX;
        int drawY = worldY - pj.tileM.cameraY;

        // Centraliza o personagem
        drawX -= (npcSize - pj.tileSize) / 2;
        drawY -= npcSize - pj.tileSize;

        // Desenha o sprite do NPC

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
