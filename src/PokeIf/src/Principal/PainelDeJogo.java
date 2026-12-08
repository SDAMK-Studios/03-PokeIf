
package Principal;
import Entity.GerenciadorNPC;
import Entity.NPC;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;

import javax.swing.JPanel;

import Entity.Player;
import tile.TileManager;

    public class PainelDeJogo extends JPanel implements Runnable {

    private static final long serialVersionUID = 1L;

    final int originalTileSize = 16;
    final int scale = 3;

    // Restante do código...


    public final int tileSize = originalTileSize * scale;

    public final int maxScreenCol = 16;
    public final int maxScreenRow = 12;

    public final int screenWidth = tileSize * maxScreenCol;
    public final int screenHeight = tileSize * maxScreenRow;

    // CONFIGURAÇÕES DO MUNDO

    public final int maxWorldCol = 50;
    public final int maxWorldRow = 50;

    public final int worldWidth = tileSize * maxWorldCol;
    public final int worldHeight = tileSize * maxWorldRow;

    // FPS

    int FPS = 60;

    // SISTEMAS DO JOGO

    public TileManager tileM = new TileManager(this);

    KeyHandler KeyH = new KeyHandler();

    Thread gameThread;

    public CollisionChecker cChecker = new CollisionChecker(this);

    public Player player = new Player(this, KeyH);
 // SISTEMA DE NPCs
    public NPC tioRecepcao = new NPC(this);
    
    public GerenciadorNPC gerenciadorNPC =
    	    new GerenciadorNPC(this);

    // SISTEMA DE CATRACA

    public Catraca catraca = new Catraca(tileM.mapScale);
    
    public TransicaoMapa transicao = new TransicaoMapa(this);

    public int mapaAtual = 1;

    // CONSTRUTOR

    public PainelDeJogo() {

        this.setPreferredSize(new Dimension(screenWidth, screenHeight));

        this.setBackground(Color.black);

        this.setDoubleBuffered(true);

        this.addKeyListener(KeyH);

        this.setFocusable(true);

        cChecker.loadMap001Collisions();
    }

    // INICIALIZAÇÃO DO JOGO

    public void startGameThread() {

        gameThread = new Thread(this);

        gameThread.start();
    }

    // LOOP PRINCIPAL

    @Override
    public void run() {

        double drawInterval = 1000000000.0 / FPS;

        double delta = 0;

        long lastTime = System.nanoTime();

        long currentTime;

        long timer = 0;

        int drawCount = 0;

        while (gameThread != null) {

            currentTime = System.nanoTime();

            delta += (currentTime - lastTime) / drawInterval;

            timer += currentTime - lastTime;

            lastTime = currentTime;

            if (delta >= 1) {

                update();

                repaint();

                delta--;

                drawCount++;
            }

            if (timer >= 1000000000) {

                System.out.println("FPS: " + drawCount);

                drawCount = 0;

                timer = 0;
            }
        }
    }

    // ATUALIZAÇÃO DO JOGO

    public void update() {

        // TROCA DE MAPAS

        if (KeyH.mapToLoad != 0) {

            catraca.bloquearEntrada();
        }

        switch (KeyH.mapToLoad) {

            case 1:

                mapaAtual = 1;

                tileM.loadMap("/maps/Map001.png");

                cChecker.loadMap001Collisions();

                player.setDefaultValues();

                break;

            case 2:

                mapaAtual = 2;

                tileM.loadMap("/maps/Map002.png");

                cChecker.loadMap002Collisions();

                player.worldX = 552;
                player.worldY = 960;

                break;


			case 3:
			
			    mapaAtual = 3;
			
			    tileM.loadMap("/maps/Map003.png");
			
			    cChecker.loadMap003Collisions();
			
			    // Posição inicial do Felipe
			    player.worldX = 792;
			    player.worldY = 320;
			
			    break;



			case 4:
			
			    mapaAtual = 4;
			
			    tileM.loadMap("/maps/Map004.png");
			
			    cChecker.loadMap004Collisions();
			
			    // Posição inicial do Felipe
			    player.worldX = 648;
			    player.worldY = 336;
			
			    break;

        }

        KeyH.mapToLoad = 0;

        // INTERAÇÃO COM A CATRACA

        if (KeyH.interactPressed) {

            KeyH.interactPressed = false;

            if (mapaAtual == 2) {

                Rectangle areaJogador = new Rectangle(

                    player.worldX + player.solidArea.x,

                    player.worldY + player.solidArea.y,

                    player.solidArea.width,

                    player.solidArea.height
                );

                if (catraca.estaProximo(areaJogador)
                        && !catraca.isEntradaLiberada()) {

                    catraca.solicitarSenha();

                    // Evita movimentação involuntária

                    KeyH.upPressed = false;
                    KeyH.downPressed = false;
                    KeyH.leftPressed = false;
                    KeyH.rightPressed = false;

                    KeyH.interactPressed = false;

                    requestFocusInWindow();
                }
            }
        }

     // Atualização do jogador
        player.update();

        // Verificação de transições entre mapas
        transicao.verificarTransicao();

        // Atualização da câmera
        tileM.updateCamera();
    }

    // DESENHO DO JOGO



@Override
protected void paintComponent(Graphics g) {

    super.paintComponent(g);

    Graphics2D g2 = (Graphics2D) g.create();

    // Desenhar mapa
    tileM.draw(g2);

    // Desenhar todos os NPCs
    gerenciadorNPC.draw(g2);

    // Desenhar Felipe
    player.draw(g2);

    g2.dispose();
}


}
