
package Principal;

// ============================================
// IMPORTAÇÕES DO JAVA
// ============================================

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;

import javax.swing.JPanel;

// ============================================
// IMPORTAÇÕES DAS ENTIDADES
// ============================================

import Entity.Player;
import Entity.NPC;
import Entity.GerenciadorNPC;
import Entity.GerenciadorNPCChefes;

// ============================================
// IMPORTAÇÕES DO SISTEMA POKÉMON
// ============================================

import Pokemon.Pokemon;
import Pokemon.PokemonAPI;
import Pokemon.EquipePokemon;
import Pokemon.MenuPokemon;
import Pokemon.SelecaoPokemon;
import Pokemon.TelaBatalha;
import Pokemon.TelaEvolucao;

// ============================================
// IMPORTAÇÕES DO SISTEMA DE CAMPANHA
// ============================================

import Pokemon.Campanha;

// ============================================
// IMPORTAÇÃO DOS MAPAS
// ============================================

import tile.TileManager;


public class PainelDeJogo extends JPanel implements Runnable {

    private static final long serialVersionUID = 1L;

    // ========================================
    // 1. CONFIGURAÇÕES DA TELA
    // ========================================

    // Tamanho original de cada tile em pixels
    final int originalTileSize = 16;

    // Escala de ampliação dos tiles
    final int scale = 3;

    // Tamanho final de cada tile: 48 pixels
    public final int tileSize = originalTileSize * scale;

    // Quantidade de colunas e linhas da tela
    public final int maxScreenCol = 16;
    public final int maxScreenRow = 12;

    // Resolução da janela: 768 x 576
    public final int screenWidth = tileSize * maxScreenCol;
    public final int screenHeight = tileSize * maxScreenRow;

    // ========================================
    // 2. CONFIGURAÇÕES DO MUNDO
    // ========================================

    public final int maxWorldCol = 50;
    public final int maxWorldRow = 50;

    public final int worldWidth = tileSize * maxWorldCol;
    public final int worldHeight = tileSize * maxWorldRow;

    // ========================================
    // 3. CONFIGURAÇÕES DE FPS
    // ========================================

    // Quantidade desejada de atualizações por segundo
    int FPS = 60;

    // Thread responsável pelo loop do jogo
    Thread gameThread;

    // ========================================
    // 4. SISTEMAS PRINCIPAIS DO JOGO
    // ========================================

    // Gerenciador dos mapas
    public TileManager tileM = new TileManager(this);

    // Gerenciador dos comandos do teclado
    KeyHandler KeyH = new KeyHandler(this);

    // ========================================
    // 5. SISTEMA DE CAMPANHA - V7.4.0
    // ========================================

    // Controla os quatro chefes e os desbloqueios
    public Campanha campanha = new Campanha();

    // ========================================
    // 6. SISTEMA DE POKÉMON
    // ========================================

    // Armazena os Pokémon do jogador
    public EquipePokemon equipePokemon =
        new EquipePokemon();

    // Tela das batalhas Pokémon
    public TelaBatalha telaBatalha =
        new TelaBatalha();

    // Tela de transformação dos Pokémon
    public TelaEvolucao telaEvolucao =
        new TelaEvolucao();

    // Menu de informações da equipe
    public MenuPokemon menuPokemon =
        new MenuPokemon(equipePokemon);

    // Tela de escolha do Pokémon inicial
    public SelecaoPokemon selecaoPokemon;

    // ========================================
    // 7. SISTEMA DE COLISÕES E JOGADOR
    // ========================================

    // Responsável por impedir passagem por obstáculos
    public CollisionChecker cChecker =
        new CollisionChecker(this);

    // Felipe, personagem principal do jogo
    public Player player =
        new Player(this, KeyH);

    // ========================================
    // 8. SISTEMA DE NPCs
    // ========================================

    // NPC da recepção
    public NPC tioRecepcao = new NPC(this);

    // Gerencia os NPCs comuns presentes nos mapas
    public GerenciadorNPC gerenciadorNPC =
        new GerenciadorNPC(this);

    // Gerencia os quatro NPCs chefes da campanha
    // Novo sistema da V7.4.0
    public GerenciadorNPCChefes gerenciadorNPCChefes =
        new GerenciadorNPCChefes(this);

    // ========================================
    // 9. SISTEMA DE DIÁLOGOS
    // ========================================

    public Dialogo dialogo = new Dialogo(this);

    // ========================================
    // 10. CATRACAS E TRANSIÇÕES
    // ========================================

    // Sistema de acesso às catracas
    public Catraca catraca =
        new Catraca(tileM.mapScale);

    // Gerencia as passagens entre os mapas
    public TransicaoMapa transicao =
        new TransicaoMapa(this);

    // Identificador do mapa atual
    public int mapaAtual = 1;

    // ========================================
    // 11. CONSTRUTOR
    // ========================================

    public PainelDeJogo() {

        // Define o tamanho da janela
        this.setPreferredSize(
            new Dimension(screenWidth, screenHeight)
        );

        // Define a cor de fundo
        this.setBackground(Color.BLACK);

        // Reduz problemas visuais na renderização
        this.setDoubleBuffered(true);

        // Adiciona os controles do teclado
        this.addKeyListener(KeyH);

        // Permite que o painel receba comandos
        this.setFocusable(true);

        // Carrega as colisões do mapa inicial
        cChecker.loadMap001Collisions();

        // ====================================
        // INICIALIZAR SELEÇÃO DE POKÉMON
        // ====================================

        try {

            selecaoPokemon =
                new SelecaoPokemon(equipePokemon);

        } catch (Exception e) {

            System.err.println(
                "Erro ao carregar os Pokémon iniciais."
            );

            e.printStackTrace();
        }

        // ====================================
        // CARREGAR OS CHEFES DA CAMPANHA
        // ====================================

        // Carrega os sprites e cadastra os quatro
        // chefes em suas respectivas posições
        carregarChefes();
    }

    // ========================================
    // 12. INICIALIZAÇÃO DA THREAD DO JOGO
    // ========================================

    public void startGameThread() {

        gameThread = new Thread(this);

        gameThread.start();
    }

    // ========================================
    // 13. LOOP PRINCIPAL DO JOGO
    // ========================================

    @Override
    public void run() {

        // Intervalo entre atualizações em nanossegundos
        double drawInterval = 1000000000.0 / FPS;

        // Controla quando o jogo deve ser atualizado
        double delta = 0;

        long lastTime = System.nanoTime();
        long currentTime;

        // Variáveis utilizadas para calcular o FPS
        long timer = 0;
        int drawCount = 0;

        // Mantém o jogo funcionando
        while (gameThread != null) {

            currentTime = System.nanoTime();

            delta +=
                (currentTime - lastTime) / drawInterval;

            timer += currentTime - lastTime;

            lastTime = currentTime;

            // Atualiza e redesenha o jogo
            if (delta >= 1) {

                update();

                repaint();

                delta--;

                drawCount++;
            }

            // Exibe o FPS a cada segundo
            if (timer >= 1000000000) {

                System.out.println(
                    "FPS: " + drawCount
                );

                drawCount = 0;

                timer = 0;
            }
        }
    }

    // ========================================
    // 14. ATUALIZAÇÃO PRINCIPAL DO JOGO
    // ========================================

    public void update() {

        // ====================================
        // 14.1 - TELA DE EVOLUÇÃO
        // ====================================

        // Suspende a exploração durante a evolução
        if (telaEvolucao.ativo) {

            telaEvolucao.update();

            return;
        }

        // ====================================
        // 14.2 - TELA DE BATALHA
        // ====================================

        // Suspende a exploração durante a batalha
        if (telaBatalha.ativo) {

            telaBatalha.update();

            return;
        }

        // ====================================
        // 14.3 - EVOLUÇÃO APÓS A BATALHA
        // ====================================

        if (telaBatalha.batalha != null &&
            !telaBatalha.batalha.ativa) {

            // Verifica se o jogador venceu
            // e possui uma evolução pendente
            if (telaBatalha.batalha.vitoria &&
                telaBatalha.batalha.jogador.evolucaoPendente) {

                telaEvolucao.iniciar(
                    telaBatalha.batalha.jogador
                );
            }

            // Limpa a batalha encerrada para
            // evitar repetir a evolução
            telaBatalha.batalha = null;

            if (telaEvolucao.ativo) {

                return;
            }
        }

        // ====================================
        // 14.4 - SELEÇÃO DO POKÉMON INICIAL
        // ====================================

        // Impede movimentação antes da escolha
        if (selecaoPokemon == null ||
            selecaoPokemon.ativo) {

            return;
        }

        // ====================================
        // 14.5 - MENU DA EQUIPE POKÉMON
        // ====================================

        // Bloqueia a exploração com o menu aberto
        if (menuPokemon.ativo) {

            return;
        }

        // ====================================
        // 14.6 - SISTEMA DE DIÁLOGOS
        // ====================================

        if (dialogo.ativo) {

            // Fecha o diálogo ao pressionar E
            if (KeyH.interactPressed) {

                dialogo.fechar();

                KeyH.interactPressed = false;
            }

            return;
        }

        // ====================================
        // 14.7 - TROCA DE MAPAS
        // ====================================

        // Bloqueia novamente a entrada da catraca
        // durante uma troca manual de mapa
        if (KeyH.mapToLoad != 0) {

            catraca.bloquearEntrada();
        }

        switch (KeyH.mapToLoad) {

            // MAPA 1 - ÁREA EXTERNA
            // Localização de Igor Pain

            case 1:

                mapaAtual = 1;

                tileM.loadMap("/maps/Map001.png");

                cChecker.loadMap001Collisions();

                player.setDefaultValues();

                break;

            // MAPA 2 - RECEPÇÃO E CATRACAS
            // Localização de Godtheus

            case 2:

                mapaAtual = 2;

                tileM.loadMap("/maps/Map002.png");

                cChecker.loadMap002Collisions();

                player.worldX = 552;
                player.worldY = 960;

                break;

            // MAPA 3 - CORREDOR
            // Localização de Tho+ e Oger

            case 3:

                mapaAtual = 3;

                tileM.loadMap("/maps/Map003.png");

                cChecker.loadMap003Collisions();

                player.worldX = 792;
                player.worldY = 320;

                break;

            // MAPA 4 - SALA DE AULA / LABORATÓRIO
            // Objetivo final da campanha

            case 4:

                mapaAtual = 4;

                tileM.loadMap("/maps/Map004.png");

                cChecker.loadMap004Collisions();

                player.worldX = 648;
                player.worldY = 336;

                break;
        }

        // Limpa a solicitação de troca de mapa
        KeyH.mapToLoad = 0;

        // ====================================
        // 14.8 - INTERAÇÕES
        // ====================================

        if (KeyH.interactPressed) {

            KeyH.interactPressed = false;

            // Calcula a área de colisão do jogador
            Rectangle areaJogador = new Rectangle(

                player.worldX + player.solidArea.x,

                player.worldY + player.solidArea.y,

                player.solidArea.width,

                player.solidArea.height
            );

            // ================================
            // INTERAÇÃO COM A CATRACA
            // ================================

            // A catraca possui prioridade sobre os NPCs
            if (mapaAtual == 2 &&
                catraca.estaProximo(areaJogador) &&
                !catraca.isEntradaLiberada()) {

                // Abre a janela de senha da catraca
                catraca.solicitarSenha();

                // Interrompe a movimentação
                KeyH.upPressed = false;
                KeyH.downPressed = false;
                KeyH.leftPressed = false;
                KeyH.rightPressed = false;

                KeyH.interactPressed = false;

                // Devolve o foco ao jogo
                requestFocusInWindow();

            } else {

                // ============================
                // INTERAÇÃO COM NPCs COMUNS
                // ============================

                NPC npc =
                    gerenciadorNPC.buscarNPCProximo();

                if (npc != null) {

                	// Abre o diálogo conforme o progresso da campanha

                	dialogo.abrir(
                	    npc.nome,
                	    npc.getDialogo()
                	);

                    // Interrompe a movimentação
                    KeyH.upPressed = false;
                    KeyH.downPressed = false;
                    KeyH.leftPressed = false;
                    KeyH.rightPressed = false;

                    return;
                }
            }
        }

        // ====================================
        // 14.9 - ATUALIZAÇÃO DO JOGADOR
        // ====================================

        player.update();

        // ====================================
        // 14.10 - TRANSIÇÕES AUTOMÁTICAS
        // ====================================

        transicao.verificarTransicao();

        // ====================================
        // 14.11 - ATUALIZAÇÃO DA CÂMERA
        // ====================================

        tileM.updateCamera();
    }

    // ========================================
    // 15. RENDERIZAÇÃO DO JOGO
    // ========================================

    @Override
    protected void paintComponent(Graphics g) {

        // Limpa o painel antes de desenhar
        super.paintComponent(g);

        // Cria um contexto gráfico independente
        Graphics2D g2 = (Graphics2D) g.create();

        // ====================================
        // 15.1 - TELA DE EVOLUÇÃO
        // ====================================

        if (telaEvolucao.ativo) {

            telaEvolucao.draw(
                g2,
                screenWidth,
                screenHeight
            );

            g2.dispose();

            return;
        }

        // ====================================
        // 15.2 - TELA DE BATALHA
        // ====================================

        if (telaBatalha.ativo) {

            telaBatalha.draw(
                g2,
                screenWidth,
                screenHeight
            );

            g2.dispose();

            return;
        }

        // ====================================
        // 15.3 - ERRO NO CARREGAMENTO
        // ====================================

        if (selecaoPokemon == null) {

            g2.setColor(Color.WHITE);

            g2.drawString(
                "Erro ao carregar Pokémon. Verifique a conexão.",
                50,
                100
            );

        // ====================================
        // 15.4 - SELEÇÃO DO POKÉMON INICIAL
        // ====================================

        } else if (selecaoPokemon.ativo) {

            selecaoPokemon.draw(
                g2,
                screenWidth,
                screenHeight
            );

        // ====================================
        // 15.5 - MENU DA EQUIPE
        // ====================================

        } else if (menuPokemon.ativo) {

            menuPokemon.draw(
                g2,
                screenWidth,
                screenHeight
            );

         // ====================================
         // 15.6 - EXPLORAÇÃO NORMAL
         // ====================================

         } else {

             // Desenha o cenário do mapa atual
             tileM.draw(g2);

             // Desenha os NPCs comuns
             gerenciadorNPC.draw(g2);

             // Desenha os quatro chefes
             gerenciadorNPCChefes.draw(
                 g2,
                 tileM.cameraX,
                 tileM.cameraY
             );

             // Desenha Felipe
             player.draw(g2);

             // Desenha os diálogos
             dialogo.draw(g2);
         }

         // Libera os recursos gráficos
         g2.dispose();
         }

    // ========================================
    // 16. INICIAR BATALHA DE TESTE
    // ========================================

    // Método temporário acionado pela tecla B
    public void iniciarBatalhaTeste() {

        // Impede iniciar outra batalha durante
        // uma batalha ou evolução
        if (telaBatalha.ativo ||
            telaEvolucao.ativo) {

            return;
        }

        // Obtém o Pokémon principal da equipe
        Pokemon jogador =
            equipePokemon.getPokemonPrincipal();

        if (jogador == null) {

            return;
        }

        try {

            // Carrega o adversário pela PokéAPI
            Pokemon adversario =
                PokemonAPI.buscarPokemon("bulbasaur");

            // Carrega os golpes iniciais do adversário
            PokemonAPI.carregarGolpesIniciais(adversario);

            // Inicia a batalha
            telaBatalha.iniciar(
                jogador,
                adversario
            );

            // Interrompe a movimentação do personagem
            KeyH.upPressed = false;
            KeyH.downPressed = false;
            KeyH.leftPressed = false;
            KeyH.rightPressed = false;

            KeyH.interactPressed = false;
            KeyH.mapToLoad = 0;

        } catch (Exception e) {

            System.err.println(
                "Erro ao iniciar batalha de teste."
            );

            e.printStackTrace();
        }
    }

    // ========================================
    // 17. CARREGAMENTO DOS CHEFES
    // V7.4.0 - SISTEMA DE CAMPANHA
    // ========================================

    private void carregarChefes() {

        System.out.println("====================");
        System.out.println("CARREGANDO CHEFES");
        System.out.println("====================");

        // ====================================
        // 17.1 - IGOR PAIN
        // ====================================

        // Primeiro chefe da campanha
        // Mapa: Map001
        // Local: próximo às plantas
        // Recompensas planejadas:
        // Nível 16, primeira evolução e senha
        
        

        gerenciadorNPCChefes.adicionarChefe(
            "Igor Pain",
            1,
            1392,
            480
        );

        // ====================================
        // 17.2 - GODTHEUS
        // ====================================

        // Segundo chefe da campanha
        // Mapa: Map002
        // Local: depois das catracas
        // Recompensas planejadas:
        // Nível 25, novo golpe e recuperação

        gerenciadorNPCChefes.adicionarChefe(
            "Godtheus",
            2,
            864,
            96
        );

	     // THO+ - MAP003
	     // Próximo à primeira porta azul do corredor
	
	     gerenciadorNPCChefes.adicionarChefe(
	         "Tho+",
	         3,
	         240,
	         240
	     );

        // ====================================
        // 17.4 - OGER
	        // ====================================
	    // OGER - MAP003
		// Ao lado direito da segunda porta azul
	
		gerenciadorNPCChefes.adicionarChefe(
		     "Oger",
		      3,
		      768,
		      96
		  );

        // ====================================
        // RESULTADO DO CARREGAMENTO
        // ====================================

        int quantidade =
            gerenciadorNPCChefes.getChefes().size();

        System.out.println("====================");

        System.out.println(
            "Chefes cadastrados: " + quantidade + "/4"
        );

        if (quantidade == 4) {

            System.out.println(
                "Todos os chefes foram cadastrados!"
            );

        } else {

            System.err.println(
                "Erro no cadastro dos chefes."
            );
        }

        System.out.println("====================");
    }
}
