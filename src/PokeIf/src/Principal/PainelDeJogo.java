package Principal;
import Pokemon.MenuPokemon;
import Pokemon.Golpe;
import Pokemon.TelaEvolucao;
import Entity.GerenciadorNPC;
import Pokemon.EquipePokemon;
import Pokemon.SelecaoPokemon;
import Entity.NPC;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import Pokemon.Pokemon;
import Pokemon.PokemonAPI;
import Pokemon.TelaBatalha;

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

    KeyHandler KeyH = new KeyHandler(this);

    Thread gameThread;
    
    
 // SISTEMA DE POKÉMON

    public EquipePokemon equipePokemon = new EquipePokemon();
 // MENU DA EQUIPE POKÉMON

    public TelaBatalha telaBatalha = new TelaBatalha();
    
    public TelaEvolucao telaEvolucao = new TelaEvolucao();
    
    public MenuPokemon menuPokemon =
        new MenuPokemon(equipePokemon);

    public SelecaoPokemon selecaoPokemon;

    public CollisionChecker cChecker = new CollisionChecker(this);

    public Player player = new Player(this, KeyH);
 // SISTEMA DE NPCs
    public NPC tioRecepcao = new NPC(this);
    
    public GerenciadorNPC gerenciadorNPC =
    	    new GerenciadorNPC(this);

 // SISTEMA DE DIÁLOGOS
    public Dialogo dialogo = new Dialogo(this);
    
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
        
     // INICIALIZAR SELEÇÃO DO POKÉMON

        try {

            selecaoPokemon = new SelecaoPokemon(equipePokemon);

        } catch (Exception e) {

            System.err.println("Erro ao carregar os Pokémon iniciais.");

            e.printStackTrace();
        }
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
	 

	// ATUALIZAR TELA DE EVOLUÇÃO

	if (telaEvolucao.ativo) {

	    telaEvolucao.update();

	    return;
	}

	// ATUALIZAR TELA DE BATALHA

	if (telaBatalha.ativo) {

	    telaBatalha.update();

	    return;
	}


	// VERIFICAR EVOLUÇÃO APÓS A BATALHA

	if (telaBatalha.batalha != null &&
	    !telaBatalha.batalha.ativa) {

	    if (telaBatalha.batalha.vitoria &&
	        telaBatalha.batalha.jogador.evolucaoPendente) {

	        telaEvolucao.iniciar(
	            telaBatalha.batalha.jogador
	        );
	    }

	    // LIMPAR BATALHA ENCERRADA

	    telaBatalha.batalha = null;

	    if (telaEvolucao.ativo) {

	        return;
	    }
	}



     // VERIFICAR SE O JOGADOR ESCOLHEU O POKÉMON

     if (selecaoPokemon == null || selecaoPokemon.ativo) {
         return;
     }

     // BLOQUEAR MOVIMENTAÇÃO COM MENU POKÉMON ABERTO

     if (menuPokemon.ativo) {
         return;
     }

     // CONTROLE DE DIÁLOGO ABERTO

     if (dialogo.ativo) {

         if (KeyH.interactPressed) {

             dialogo.fechar();

             KeyH.interactPressed = false;
         }

         return;
     }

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

             player.worldX = 792;
             player.worldY = 320;

             break;

         case 4:

             mapaAtual = 4;

             tileM.loadMap("/maps/Map004.png");

             cChecker.loadMap004Collisions();

             player.worldX = 648;
             player.worldY = 336;

             break;
     }

     KeyH.mapToLoad = 0;

     // INTERAÇÃO COM CATRACAS E NPCs

     if (KeyH.interactPressed) {

         KeyH.interactPressed = false;

         Rectangle areaJogador = new Rectangle(

             player.worldX + player.solidArea.x,

             player.worldY + player.solidArea.y,

             player.solidArea.width,

             player.solidArea.height
         );

         // PRIORIDADE PARA A CATRACA

         if (mapaAtual == 2
                 && catraca.estaProximo(areaJogador)
                 && !catraca.isEntradaLiberada()) {

             catraca.solicitarSenha();

             KeyH.upPressed = false;
             KeyH.downPressed = false;
             KeyH.leftPressed = false;
             KeyH.rightPressed = false;
             KeyH.interactPressed = false;

             requestFocusInWindow();

         } else {

             // INTERAÇÃO COM NPCs

             NPC npc = gerenciadorNPC.buscarNPCProximo();

             if (npc != null) {

                 dialogo.abrir(
                     npc.nome,
                     npc.mensagem
                 );

                 KeyH.upPressed = false;
                 KeyH.downPressed = false;
                 KeyH.leftPressed = false;
                 KeyH.rightPressed = false;

                 return;
             }
         }
     }

     // ATUALIZAÇÃO DO JOGADOR

     player.update();

     // VERIFICAÇÃO DE TRANSIÇÕES ENTRE MAPAS

     transicao.verificarTransicao();

     // ATUALIZAÇÃO DA CÂMERA

     tileM.updateCamera();
 }





@Override
protected void paintComponent(Graphics g) {

    super.paintComponent(g);

    Graphics2D g2 = (Graphics2D) g.create();
    

 // DESENHAR TELA DE EVOLUÇÃO

 if (telaEvolucao.ativo) {

     telaEvolucao.draw(
         g2, screenWidth, screenHeight
     );

     g2.dispose();

     return;
 }

    

 // DESENHAR TELA DE BATALHA

 if (telaBatalha.ativo) {

     telaBatalha.draw(
         g2,
         screenWidth,
         screenHeight
     );

     g2.dispose();

     return;
 }


    // ERRO NO CARREGAMENTO

    if (selecaoPokemon == null) {

        g2.setColor(Color.WHITE);

        g2.drawString(
            "Erro ao carregar Pokémon. Verifique a conexão.",
            50, 100
        );

    // SELEÇÃO DO POKÉMON INICIAL

    } else if (selecaoPokemon.ativo) {

        selecaoPokemon.draw(
            g2,
            screenWidth,
            screenHeight
        );

    // MENU DA EQUIPE

    } else if (menuPokemon.ativo) {

        menuPokemon.draw(
            g2,
            screenWidth,
            screenHeight
        );

    // EXPLORAÇÃO NORMAL

    } else {

        tileM.draw(g2);

        gerenciadorNPC.draw(g2);

        player.draw(g2);

        dialogo.draw(g2);
    }

    g2.dispose();
}


//INICIAR BATALHA DE TESTE

public void iniciarBatalhaTeste() {

 if (telaBatalha.ativo) {
     return;
 }

 Pokemon jogador = equipePokemon.getPokemonPrincipal();

 if (jogador == null) {
     return;
 }

 try {

     Pokemon adversario =
         PokemonAPI.buscarPokemon("bulbasaur");

     PokemonAPI.carregarGolpesIniciais(adversario);
     
     
     
     telaBatalha.iniciar(jogador, adversario);

     // INTERROMPER MOVIMENTAÇÃO

     KeyH.upPressed = false;
     KeyH.downPressed = false;
     KeyH.leftPressed = false;
     KeyH.rightPressed = false;
     KeyH.interactPressed = false;
     KeyH.mapToLoad = 0;

 } catch (Exception e) {

     e.printStackTrace();
 }
}

}