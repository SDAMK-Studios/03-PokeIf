
package Principal;

// ============================================
// IMPORTAÇÕES DO JAVA
// ============================================

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.util.List;
import javax.swing.JPanel;
import java.util.Queue;
import java.util.ArrayDeque;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;

// ============================================
// IMPORTAÇÕES DAS ENTIDADES
// ============================================

import Entity.Player;
import Entity.NPC;
import Entity.NPCChefe;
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
import Pokemon.Golpe;
import Pokemon.GerenciadorEncontros;
import Pokemon.Inventario;
import Pokemon.MenuMochila;


// ============================================
// IMPORTAÇÕES DO SISTEMA DE CAMPANHA
// ============================================

import Pokemon.Campanha;
import Pokemon.Chefe;

// ============================================
// IMPORTAÇÃO DOS MAPAS
// ============================================

import tile.TileManager;

public class PainelDeJogo extends JPanel implements Runnable {

    private static final long serialVersionUID = 1L;

    // ========================================
    // 1. CONFIGURAÇÕES DA TELA
    // ========================================

    final int originalTileSize = 16;
    final int scale = 3;

    public final int tileSize = originalTileSize * scale;

    public final int maxScreenCol = 16;
    public final int maxScreenRow = 12;

    // Resolução: 768 x 576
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

    int FPS = 60;

    Thread gameThread;

    // ========================================
    // 4. SISTEMAS PRINCIPAIS
    // ========================================

    public TileManager tileM =
        new TileManager(this);

    KeyHandler KeyH =
        new KeyHandler(this);

    // ========================================
    // 5. SISTEMA DE CAMPANHA
    // ========================================

    public Campanha campanha =
        new Campanha();

    // ========================================
    // 6. SISTEMA DE POKÉMON
    // ========================================

    public EquipePokemon equipePokemon =
        new EquipePokemon();
	 // ========================================
	 // INVENTÁRIO DE FELIPE
	 // ========================================
	
	 public final Inventario inventario =
	     new Inventario();
	 

	// ========================================
	// MENU DA MOCHILA
	// ========================================

	public final MenuMochila menuMochila =
	    new MenuMochila(inventario);


    public TelaBatalha telaBatalha =
        new TelaBatalha();

    public TelaEvolucao telaEvolucao =
        new TelaEvolucao();
    
	 // ========================================
	 // SISTEMA DE ENCONTROS SELVAGENS
	 // ========================================
	
	 public final GerenciadorEncontros gerenciadorEncontros =
	     new GerenciadorEncontros(tileM.mapScale);
	
	 private volatile CompletableFuture<Pokemon>
	     carregamentoSelvagem = null;
	
	 private boolean batalhaSelvagem = false;
	    
 // Fila de Pokémon aguardando evolução

    private final Queue<Pokemon> filaEvolucoes =
        new ArrayDeque<>();

    public MenuPokemon menuPokemon =
        new MenuPokemon(equipePokemon);

    public SelecaoPokemon selecaoPokemon;

    // ========================================
    // 7. SISTEMA DE COLISÕES E JOGADOR
    // ========================================

    public CollisionChecker cChecker =
        new CollisionChecker(this);

    public Player player =
        new Player(this, KeyH);

    // ========================================
    // 8. SISTEMA DE NPCs
    // ========================================

    public NPC tioRecepcao =
        new NPC(this);

    public GerenciadorNPC gerenciadorNPC =
        new GerenciadorNPC(this);

    public GerenciadorNPCChefes gerenciadorNPCChefes =
        new GerenciadorNPCChefes(this);

    // ========================================
    // 9. SISTEMA DE DIÁLOGOS E GAME OVER
    // ========================================

    public Dialogo dialogo =
        new Dialogo(this);

    // Tela de Game Over
    public TelaGameOver telaGameOver =
        new TelaGameOver(this);

    // Solicitação de reinício da campanha
    private volatile boolean reiniciarSolicitado = false;

    // Chefe aguardando o início da batalha
    private Chefe chefePendente = null;

    // Chefe enfrentado na batalha atual
    private Chefe chefeEmBatalha = null;

    // ========================================
    // 10. CATRACAS E TRANSIÇÕES
    // ========================================

    public Catraca catraca =
        new Catraca(tileM.mapScale);

    public TransicaoMapa transicao =
        new TransicaoMapa(this);

    public int mapaAtual = 1;

    // ========================================
    // 11. CONSTRUTOR
    // ========================================

    public PainelDeJogo() {

        // Define o tamanho da janela
        this.setPreferredSize(
            new Dimension(screenWidth, screenHeight)
        );

        this.setBackground(Color.BLACK);

        this.setDoubleBuffered(true);

        this.addKeyListener(KeyH);

        this.setFocusable(true);

        // Carrega as colisões iniciais
        cChecker.loadMap001Collisions();

        // Inicializa a seleção de Pokémon

        try {

            selecaoPokemon =
                new SelecaoPokemon(equipePokemon);

        } catch (Exception e) {

            System.err.println(
                "Erro ao carregar os Pokémon iniciais."
            );

            e.printStackTrace();
        }

        // Carrega os quatro chefes
        carregarChefes();
    }

    // ========================================
    // 12. INICIALIZAÇÃO DA THREAD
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

        double drawInterval = 1000000000.0 / FPS;

        double delta = 0;

        long lastTime = System.nanoTime();
        long currentTime;

        long timer = 0;

        int drawCount = 0;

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

            // Exibe FPS no console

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
    // 14. ATUALIZAÇÃO PRINCIPAL
    // ========================================

    public void update() {

        // ====================================
        // 14.0 - GAME OVER
        // ====================================

        // Processa a solicitação de reinício
        if (reiniciarSolicitado) {

            reiniciarSolicitado = false;

            reiniciarCampanha();

            return;
        }

        // Bloqueia a exploração durante Game Over
        if (telaGameOver.ativo) {

            return;
        }
        

	     // ========================================
	     // 14.0.1 - CARREGAMENTO SELVAGEM
	     // ========================================
	
	     if (carregamentoSelvagem != null) {
	
	         atualizarCarregamentoSelvagem();
	
	         return;
	     }
	


	     // ====================================
	     // 14.1 - SISTEMA DE EVOLUÇÃO UNIVERSAL
	     // ====================================
	
	     if (telaEvolucao.ativo) {
	
	         telaEvolucao.update();
	
	         return;
	     }
	
	     // Verificar próxima evolução da fila
	
	     if (!filaEvolucoes.isEmpty()) {
	
	         iniciarProximaEvolucao();
	
	         if (telaEvolucao.ativo) {
	
	             return;
	         }
	     }


        // ====================================
        // 14.2 - TELA DE BATALHA
        // ====================================

        if (telaBatalha.ativo) {

            telaBatalha.update();

            return;
        }


     // ====================================
     // 14.3 - RESULTADO E EVOLUÇÃO DA EQUIPE
     // V7.5.0
     // ====================================

     if (telaBatalha.batalha != null &&
         !telaBatalha.batalha.ativa) {

         boolean venceu =
             telaBatalha.batalha.vitoria;

         // Processar resultados da campanha


	      // Processar resultado da batalha
	

			if (chefeEmBatalha != null) {
			
			    processarResultadoChefe();
			
			} else if (batalhaSelvagem) {
			
			    processarResultadoSelvagem(
			        venceu,
			        telaBatalha.batalha.fugiu,
			        telaBatalha.batalha.capturado
			    );
			}


         // Limpar batalha encerrada

         telaBatalha.batalha = null;

         // Limpar efeitos temporários da equipe

         equipePokemon.resetarStatusEquipe();

         // Impedir evolução durante Game Over

         if (telaGameOver.ativo) {

             return;
         }

         // Verificar evoluções após a vitória

         if (venceu) {

             verificarEvolucoesEquipe();

             iniciarProximaEvolucao();

         } else {

             // Restaurar evolução automática

             for (Pokemon pokemon :
                  equipePokemon.getEquipe()) {

                 pokemon.evolucaoAutomatica = true;
             }
         }

         limparComandos();

         // Aguardar todas as evoluções

         if (telaEvolucao.ativo) {

             return;
         }
     }


        // ====================================
        // 14.4 - SELEÇÃO DO POKÉMON INICIAL
        // ====================================

        if (selecaoPokemon == null ||
            selecaoPokemon.ativo) {

            return;
        }

        // ====================================
        // 14.5 - MENU DA EQUIPE
        // ====================================

        if (menuPokemon.ativo) {

            return;
        }
        

	     // ====================================
	     // 14.5.1 - MENU DA MOCHILA
	     // ====================================
	
	     if (menuMochila.ativo) {
	
	         return;
	     }


        // ====================================
        // 14.6 - SISTEMA DE DIÁLOGOS
        // ====================================

        if (dialogo.ativo) {

            if (KeyH.interactPressed) {

                dialogo.fechar();

                KeyH.interactPressed = false;

                // Inicia batalha após o diálogo

                if (chefePendente != null) {

                    Chefe chefe = chefePendente;

                    chefePendente = null;

                    iniciarBatalhaChefe(chefe);
                }
            }

            return;
        }

        // ====================================
        // 14.7 - TROCA MANUAL DE MAPAS
        // ====================================

        if (KeyH.mapToLoad != 0) {
        	
        	gerenciadorEncontros.reiniciar();

            catraca.bloquearEntrada();
        }

        switch (KeyH.mapToLoad) {

            // MAP001 - ÁREA EXTERNA

            case 1:

                mapaAtual = 1;

                tileM.loadMap("/maps/Map001.png");

                cChecker.loadMap001Collisions();

                player.setDefaultValues();

                break;

            // MAP002 - RECEPÇÃO

            case 2:

                mapaAtual = 2;

                tileM.loadMap("/maps/Map002.png");

                cChecker.loadMap002Collisions();

                player.worldX = 552;
                player.worldY = 960;

                break;

            // MAP003 - CORREDOR

            case 3:

                mapaAtual = 3;

                tileM.loadMap("/maps/Map003.png");

                cChecker.loadMap003Collisions();

                player.worldX = 792;
                player.worldY = 320;

                break;

            // MAP004 - LABORATÓRIO

            case 4:

                mapaAtual = 4;

                tileM.loadMap("/maps/Map004.png");

                cChecker.loadMap004Collisions();

                player.worldX = 648;
                player.worldY = 336;

                break;
        }

        KeyH.mapToLoad = 0;

        // ====================================
        // 14.8 - SISTEMA DE INTERAÇÕES
        // ====================================

        if (KeyH.interactPressed) {

            KeyH.interactPressed = false;

            Rectangle areaJogador = new Rectangle(

                player.worldX + player.solidArea.x,

                player.worldY + player.solidArea.y,

                player.solidArea.width,

                player.solidArea.height
            );

            // ================================
            // INTERAÇÃO COM A CATRACA
            // ================================

            if (mapaAtual == 2 &&
                catraca.estaProximo(areaJogador) &&
                !catraca.isEntradaLiberada()) {

                // Exige a vitória contra Igor Pain

                if (!campanha.isCatracaLiberada()) {

                    dialogo.abrir(
                        "Catraca",
                        "Acesso bloqueado!\n"
                        + "Derrote Igor Pain para conseguir "
                        + "a senha da catraca."
                    );

                } else {

                    // Solicita a senha

                    catraca.solicitarSenha();
                }

                limparComandos();

                requestFocusInWindow();

                return;
            }

            // ================================
            // INTERAÇÃO COM OS CHEFES
            // ================================

            NPCChefe npcChefe =
                gerenciadorNPCChefes.buscarChefeProximo();

            if (npcChefe != null) {

                interagirComChefe(npcChefe);

                return;
            }


         // ================================
         // INTERAÇÃO COM NPCs COMUNS
         // V7.9.0 - REPOSIÇÃO DE POKÉBOLAS
         // ================================

         NPC npc =
             gerenciadorNPC.buscarNPCProximo();

         if (npc != null) {

             String mensagem = npc.getDialogo();

             // =================================
             // TIO DA RECEPÇÃO
             // =================================

             if (npc == tioRecepcao) {

                 // Repor estoque até cinco Pokébolas

                 int recebidas =
                     inventario.reporPokebolas();

                 // Acrescentar diálogo de reposição

                 mensagem +=
                     npc.getDialogoReposicao(recebidas);

                 System.out.println("====================");

                 System.out.println(
                     "INTERACAO COM TIO DA RECEPCAO"
                 );

                 System.out.println(
                     "Pokebolas recebidas: "
                     + recebidas
                 );

                 System.out.println(
                     "Estoque atual: "
                     + inventario.getPokebolas()
                 );

                 System.out.println("====================");
             }

             // Exibir diálogo do NPC

             dialogo.abrir(
                 npc.nome,
                 mensagem
             );

             limparComandos();

             return;
         }
         
        }


		     // ========================================
		     // 14.9 - ATUALIZAÇÃO DO JOGADOR
		     // ========================================
		
		     // Guardar posição anterior
		
		     int xAnterior = player.worldX;
		     int yAnterior = player.worldY;
		
		     // Atualizar movimentação
		
		     player.update();
		
		     // Calcular deslocamento real
		
		     int deslocamentoX =
		         player.worldX - xAnterior;
		
		     int deslocamentoY =
		         player.worldY - yAnterior;
		
		     // Verificar encontros selvagens
		
		     if (!dialogo.ativo &&
		         verificarEncontroSelvagem(
		             deslocamentoX,
		             deslocamentoY
		         )) {
		
		         tileM.updateCamera();
		
		         return;
		     }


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

        super.paintComponent(g);

        Graphics2D g2 =
            (Graphics2D) g.create();
        

     // ========================================
     // TELA DE CARREGAMENTO SELVAGEM
     // ========================================

     if (carregamentoSelvagem != null) {

         g2.setColor(new Color(30, 16, 48));

         g2.fillRect(
             0, 0,
             screenWidth, screenHeight
         );

         g2.setColor(new Color(190, 145, 255));

         g2.setFont(
             g2.getFont().deriveFont(30f)
         );

         String titulo = "ENCONTRO SELVAGEM!";

         int larguraTitulo =
             g2.getFontMetrics().stringWidth(titulo);

         g2.drawString(
             titulo,
             (screenWidth - larguraTitulo) / 2,
             screenHeight / 2 - 20
         );

         g2.setColor(Color.WHITE);

         g2.setFont(
             g2.getFont().deriveFont(18f)
         );

         String mensagem =
             "Carregando Pokemon...";

         int larguraMensagem =
             g2.getFontMetrics().stringWidth(mensagem);

         g2.drawString(
             mensagem,
             (screenWidth - larguraMensagem) / 2,
             screenHeight / 2 + 25
         );

         g2.dispose();

         return;
     }


        // ====================================
        // 15.0 - GAME OVER
        // ====================================

        if (telaGameOver.ativo) {

            telaGameOver.draw(
                g2,
                screenWidth,
                screenHeight
            );

            g2.dispose();

            return;
        }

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
        // 15.4 - SELEÇÃO DO POKÉMON
        // ====================================

        } else if (selecaoPokemon.ativo) {

            selecaoPokemon.draw(
                g2,
                screenWidth,
                screenHeight
            );


         // ========================================
         // 15.5 - MENU DA EQUIPE
         // ========================================

         } else if (menuPokemon.ativo) {

             menuPokemon.draw(
                 g2,
                 screenWidth,
                 screenHeight
             );

         // ========================================
         // 15.5.1 - MENU DA MOCHILA
         // ========================================

         } else if (menuMochila.ativo) {

             menuMochila.draw(
                 g2,
                 screenWidth,
                 screenHeight
             );

         // ========================================
         // 15.6 - EXPLORAÇÃO NORMAL
         // ========================================

         } else {


            // Desenha o mapa
            tileM.draw(g2);

            // Desenha NPCs comuns
            gerenciadorNPC.draw(g2);

            // Desenha os chefes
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

        g2.dispose();
    }

   

    // ========================================
    // 17. CARREGAMENTO DOS CHEFES
    // ========================================

    private void carregarChefes() {

        System.out.println("====================");
        System.out.println("CARREGANDO CHEFES");
        System.out.println("====================");

        // ====================================
        // 17.1 - IGOR PAIN
        // ====================================

        // Próximo às plantas do Map001

        gerenciadorNPCChefes.adicionarChefe(
            "Igor Pain",
            1,
            1392,
            480
        );

        // ====================================
        // 17.2 - GODTHEUS
        // ====================================

        // Depois das catracas do Map002

        gerenciadorNPCChefes.adicionarChefe(
            "Godtheus",
            2,
            864,
            96
        );

        // ====================================
        // 17.3 - THO+
        // ====================================

        // Próximo à primeira porta azul

        gerenciadorNPCChefes.adicionarChefe(
            "Tho+",
            3,
            240,
            240
        );

        // ====================================
        // 17.4 - OGER
        // ====================================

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

    // ========================================
    // 18. INTERAÇÃO COM OS CHEFES
    // ========================================

    private void interagirComChefe(NPCChefe npc) {

        Chefe chefe = npc.chefe;

        chefePendente = null;

        limparComandos();


     // ========================================
     // 18.1 - CHEFE JÁ DERROTADO
     // ========================================

     if (chefe.foiDerrotado()) {

         // ====================================
         // IGOR PAIN - TREINAMENTO
         // ====================================

         if (chefe.ordem == 1) {

             chefePendente = chefe;

             dialogo.abrir(
                 chefe.nome,
                 "Voltou para treinar, Felipe?\n"
                 + "Posso recuperar seu Pokemon "
                 + "e ajuda-lo a ficar mais forte.\n"
                 + "Pressione E para iniciar o treinamento!"
             );

         // ====================================
         // GODTHEUS - RECUPERAÇÃO
         // ====================================

         } else if (chefe.ordem == 2 &&
                    campanha.isRecuperacaoLiberada()) {

             Pokemon jogador =
                 equipePokemon.getPokemonPrincipal();

             if (jogador != null) {

            	// Recupera toda a equipe
            	 equipePokemon.recuperarEquipe();

                 dialogo.abrir(
                     chefe.nome,
                     "Ola, Felipe!\n"
                     + "Recuperei completamente seu Pokemon!\n"
                     + "Sempre que precisar, volte aqui."
                 );

                 System.out.println("====================");
                 System.out.println("RECUPERACAO COM GODTHEUS");
                 System.out.println("HP: " + jogador.hpAtual
                     + "/" + jogador.hpMaximo);
                 System.out.println("PP completamente restaurados!");
                 System.out.println("====================");
             }

         // ====================================
         // DEMAIS CHEFES DERROTADOS
         // ====================================

         } else {

             dialogo.abrir(
                 chefe.nome,
                 chefe.dialogoVitoria
             );
         }

         return;
     }

        // ====================================
        // 18.2 - CHEFE BLOQUEADO
        // ====================================

        if (!campanha.getGerenciadorChefes()
                .podeEnfrentar(chefe)) {

            dialogo.abrir(
                chefe.nome,
                chefe.dialogoBloqueado
            );

            return;
        }

        // ====================================
        // 18.3 - CHEFE DISPONÍVEL
        // ====================================

        chefePendente = chefe;

        dialogo.abrir(
            chefe.nome,
            chefe.dialogoInicial
        );

        System.out.println(
            "Interacao com chefe: " + chefe.nome
        );
    }


 // ========================================
 // 19. INICIAR BATALHA CONTRA CHEFE
 // V7.5.0 - BATALHA ENTRE EQUIPES
 // ========================================

 private void iniciarBatalhaChefe(Chefe chefe) {

     if (chefe == null ||
         telaGameOver.ativo ||
         telaBatalha.ativo ||
         telaEvolucao.ativo ||
         telaBatalha.batalha != null) {

         return;
     }

     // ====================================
     // 19.1 - IDENTIFICAR TREINAMENTO
     // ====================================

     boolean treinamento =
         chefe.ordem == 1 &&
         chefe.foiDerrotado();

     // Verificar ordem da campanha

     if (!treinamento &&
         !campanha.getGerenciadorChefes()
             .podeEnfrentar(chefe)) {

         return;
     }

     Pokemon jogador =
         equipePokemon.getPokemonAtivo();

     if (jogador == null) {

         return;
     }

     // ====================================
     // 19.2 - VERIFICAR EQUIPE DISPONÍVEL
     // ====================================

     if (!treinamento &&
         jogador.estaDerrotado()) {

         int indice =
             equipePokemon.buscarProximoDisponivel();

         if (indice == -1) {

             dialogo.abrir(
                 chefe.nome,
                 "Sua equipe esta sem energia!\n"
                 + "Recupere seus Pokemon antes de batalhar."
             );

             return;
         }

         if (!equipePokemon.trocarPokemon(indice)) {

             return;
         }

         jogador =
             equipePokemon.getPokemonAtivo();
     }

     try {

         // =================================
         // 19.3 - TREINAMENTO COM IGOR PAIN
         // =================================

         if (treinamento) {

             // Carregar somente um adversário

             Pokemon adversario =
                 PokemonAPI.carregarPokemonChefe(chefe);

             // Acompanhar nível do jogador

             adversario.definirNivel(
                 jogador.nivel
             );

             // Recuperar equipe antes da batalha

             equipePokemon.recuperarEquipe();

             jogador =
                 equipePokemon.getPokemonAtivo();

             // Iniciar treinamento individual

             telaBatalha.iniciar(
                 equipePokemon,
                 adversario
             );

             // Multiplicador especial de XP

             telaBatalha.batalha
                 .definirMultiplicadorExperiencia(50);

             System.out.println("====================");
             System.out.println("TREINAMENTO COM IGOR PAIN");
             System.out.println("====================");

             System.out.println(
                 "Nivel adversario: "
                 + adversario.nivel
             );

             System.out.println(
                 "Bonus de XP ativado!"
             );

         // =================================
         // 19.4 - BATALHA OFICIAL
         // =================================

		
		} else {
		
		    // =================================
		    // CONFIGURAR IGOR PAIN ADAPTÁVEL
		    // =================================
		
		    if (chefe.ordem == 1) {
		
		        campanha.getGerenciadorChefes()
		            .configurarIgorAdaptavel(
		                equipePokemon.getPokemonPrincipal()
		            );
		    }
		
		    // Carregar equipe completa do chefe
		
		    List<Pokemon> adversarios =
		        PokemonAPI.carregarEquipeChefe(chefe);
		;

             // Verificar carregamento

             if (adversarios.isEmpty()) {

                 throw new Exception(
                     "Equipe adversaria vazia!"
                 );
             }

             // Iniciar batalha entre equipes

             telaBatalha.iniciar(
                 equipePokemon,
                 adversarios
             );

             // Configurar recompensa especial

             telaBatalha.batalha
                 .definirNivelRecompensa(
                     chefe.nivelRecompensa
                 );

             System.out.println("====================");
             System.out.println("BATALHA OFICIAL");
             System.out.println("====================");

             System.out.println(
                 "Chefe: " + chefe.nome
             );

             System.out.println(
                 "Equipe de Felipe: "
                 + equipePokemon.getQuantidade()
             );

             System.out.println(
                 "Equipe adversaria: "
                 + adversarios.size()
             );

             for (Pokemon adversario : adversarios) {

                 System.out.println(
                     adversario.nome
                     + " | Nv. "
                     + adversario.nivel
                 );
             }

             System.out.println(
                 "Nivel recompensa: "
                 + chefe.nivelRecompensa
             );
         }

         // =================================
         // 19.5 - FINALIZAR INICIALIZAÇÃO
         // =================================

      // Compartilhar inventário da campanha

         telaBatalha.batalha.definirInventario(
             inventario
         );
         
         chefeEmBatalha = chefe;

         limparComandos();

         System.out.println("====================");

     } catch (Exception e) {

         chefeEmBatalha = null;

         System.err.println(
             "Erro ao iniciar batalha contra "
             + chefe.nome
         );

         e.printStackTrace();

         dialogo.abrir(
             chefe.nome,
             "Nao foi possivel iniciar a batalha.\n"
             + "Verifique a conexao e tente novamente."
         );
     }
 }


    // ========================================
    // 20. PROCESSAR RESULTADO CONTRA CHEFE
    // ========================================

    private void processarResultadoChefe() {

        if (chefeEmBatalha == null ||
            telaBatalha.batalha == null) {

            return;
        }

        Chefe chefe = chefeEmBatalha;

        Pokemon jogador =
            telaBatalha.batalha.jogador;

        // Impede processamento duplicado

        chefeEmBatalha = null;

        jogador.resetarStatusBatalha();
        

     // ========================================
     // RECUPERAÇÃO APÓS TREINAMENTO
     // ========================================

     if (chefe.ordem == 1 && chefe.foiDerrotado()) {

    	 equipePokemon.recuperarEquipe();

         System.out.println(
             "HP e PP recuperados apos treinamento!"
         );
     }


        // ====================================
        // 20.1 - VITÓRIA CONTRA O CHEFE
        // ====================================

        if (telaBatalha.batalha.vitoria) {

            boolean primeiraVitoria =
                !chefe.foiDerrotado();

            if (primeiraVitoria) {

                // Registra a vitória na campanha

                campanha.registrarVitoria(chefe);

                // ============================
                // BÔNUS DA PRIMEIRA VITÓRIA
                // CONTRA IGOR PAIN
                // ============================

                if (chefe.ordem == 1) {

                    equipePokemon.recuperarEquipe();

                    System.out.println(
                        "Bonus da primeira vitoria!"
                    );

                    System.out.println(
                        "HP e PP completamente recuperados!"
                    );
                }


             // ========================================
             // RECOMPENSA ESPECIAL DE GODTHEUS
             // ========================================

             String mensagemVitoria = chefe.dialogoVitoria;

             if (chefe.ordem == 2) {

            	 mensagemVitoria += aprenderGolpeEspecial(
            			    equipePokemon.getPokemonPrincipal()
            			);
             }

             // Exibe o diálogo de vitória atualizado

             dialogo.abrir(
                 chefe.nome,
                 mensagemVitoria
             );


            } else {

                // Vitória durante treinamento
                // Recompensa normal de XP


			dialogo.abrir(
			    chefe.nome,
			    "Excelente treinamento, Felipe!\n"
			    + "Recuperei completamente seu Pokemon!\n"
			    + "Continue fortalecendo sua equipe!"
			);

            }

            System.out.println(
                "Objetivo atual: "
                + campanha.getObjetivoAtual()
            );

        // ====================================
        // 20.2 - DERROTA CONTRA O CHEFE
        // ====================================

        } else {

            // ================================
            // GAME OVER
            // Derrota antes da primeira vitória
            // contra Igor Pain
            // ================================

            if (chefe.ordem == 1 &&
                !chefe.foiDerrotado()) {

                dialogo.fechar();

                chefePendente = null;

                limparComandos();

                telaGameOver.abrir();

            // ================================
            // DERROTA DURANTE TREINAMENTO
            // ================================

            } else if (chefe.ordem == 1 &&
                       chefe.foiDerrotado()) {

                dialogo.abrir(
                    chefe.nome,
                    "Ainda precisamos treinar mais, Felipe!\n"
                    + "Volte a falar comigo para tentar novamente."
                );

            // ================================
            // DERROTA CONTRA OUTROS CHEFES
            // ================================

            } else {

                dialogo.abrir(
                    chefe.nome,
                    chefe.dialogoDerrota
                    + "\nVolte para treinar com Igor Pain!"
                );
            }
        }

        // Restabelece a evolução automática

        if (!jogador.evolucaoPendente) {

            jogador.evolucaoAutomatica = true;
        }

        limparComandos();
    }

    // ========================================
    // 21. SOLICITAR REINÍCIO DA CAMPANHA
    // ========================================

    public void solicitarReinicioCampanha() {

        reiniciarSolicitado = true;
    }

    // ========================================
    // 22. REINICIAR CAMPANHA
    // ========================================

    private void reiniciarCampanha() {

        System.out.println("====================");
        System.out.println("REINICIANDO CAMPANHA");
        System.out.println("====================");

        // ====================================
        // 22.1 - LIMPAR COMANDOS
        // ====================================

        limparComandos();

        // ====================================
        // 22.2 - REINICIAR CAMPANHA
        // ====================================

        campanha = new Campanha();
        
     // Restaurar as cinco Pokébolas iniciais

        inventario.reiniciar();
        
     // Fechar mochila da campanha anterior

        menuMochila.fechar();

        chefePendente = null;

        chefeEmBatalha = null;
          
     // Reiniciar encontros selvagens

        gerenciadorEncontros.reiniciar();

        batalhaSelvagem = false;

        carregamentoSelvagem = null;

        // ====================================
        // 22.3 - REINICIAR EQUIPE POKÉMON
        // ====================================
          
        // Limpar evoluções da campanha anterior

        filaEvolucoes.clear();  
        
        equipePokemon = new EquipePokemon();

        menuPokemon =
            new MenuPokemon(equipePokemon);

        // ====================================
        // 22.4 - REINICIAR TELAS
        // ====================================

        telaBatalha = new TelaBatalha();

        telaEvolucao = new TelaEvolucao();

        dialogo.fechar();

        // ====================================
        // 22.5 - REINICIAR MAPA
        // ====================================

        mapaAtual = 1;

        tileM.loadMap("/maps/Map001.png");

        cChecker.loadMap001Collisions();

        player.setDefaultValues();

        player.collisionOn = false;

        catraca.bloquearEntrada();

        // ====================================
        // 22.6 - REINICIAR NPCs
        // ====================================

        gerenciadorNPCChefes =
            new GerenciadorNPCChefes(this);

        carregarChefes();

        gerenciadorNPC =
            new GerenciadorNPC(this);

        // ====================================
        // 22.7 - SELECIONAR NOVO POKÉMON
        // ====================================

        selecaoPokemon = null;

        try {

            selecaoPokemon =
                new SelecaoPokemon(equipePokemon);

        } catch (Exception e) {

            System.err.println(
                "Erro ao reiniciar seleção de Pokémon."
            );

            e.printStackTrace();

            // Mantém a tela de Game Over aberta
            // para permitir uma nova tentativa

            return;
        }

        // ====================================
        // 22.8 - FINALIZAR REINÍCIO
        // ====================================

        tileM.updateCamera();

        limparComandos();

        telaGameOver.fechar();

        requestFocusInWindow();

        System.out.println(
            "Campanha reiniciada com sucesso!"
        );
    }

    // ========================================
    // 23. LIMPAR COMANDOS DO TECLADO
    // ========================================

    private void limparComandos() {

        KeyH.upPressed = false;

        KeyH.downPressed = false;

        KeyH.leftPressed = false;

        KeyH.rightPressed = false;

        KeyH.interactPressed = false;

        KeyH.mapToLoad = 0;
    }
    

 // ========================================
 // 24. APRENDER GOLPE ESPECIAL
 // V7.4.0 - RECOMPENSA DE GODTHEUS
 // ========================================

 private String aprenderGolpeEspecial(Pokemon jogador) {

     if (jogador == null) {

         return "";
     }

     String novoGolpe;

     // ====================================
     // 24.1 - IDENTIFICAR POKÉMON
     // ====================================

     switch (jogador.nome.toLowerCase()) {

         case "bulbasaur":
         case "ivysaur":
         case "venusaur":

             novoGolpe = "razor-leaf";

             break;

         case "charmander":
         case "charmeleon":
         case "charizard":

             novoGolpe = "flamethrower";

             break;

         case "squirtle":
         case "wartortle":
         case "blastoise":

             novoGolpe = "water-pulse";

             break;

         default:

             return "";
     }

     // ====================================
     // 24.2 - CARREGAR NOVO GOLPE
     // ====================================

     try {

         // Verifica se existe o terceiro golpe

         if (jogador.getGolpes().size() < 3) {

             return "\nNão foi possível substituir o golpe.";
         }

         Golpe golpeAntigo =
             jogador.getGolpes().get(2);

         // Evita aprender novamente o mesmo golpe

         if (golpeAntigo.nome.equalsIgnoreCase(novoGolpe)) {

             return "";
         }

         // Busca o novo golpe pela PokéAPI

         Golpe golpe =
             PokemonAPI.buscarGolpe(novoGolpe);

         if (golpe == null) {

             return "\nNão foi possível carregar o novo golpe.";
         }

         // Substitui o terceiro golpe
         // Índice 2, pois a lista começa em 0

         jogador.substituirGolpe(2, golpe);

         // Confirma se a substituição aconteceu

         if (!jogador.getGolpes().get(2).nome
                 .equalsIgnoreCase(novoGolpe)) {

             return "\nNão foi possível aprender o novo golpe.";
         }

         // =================================
         // 24.3 - REGISTRAR APRENDIZADO
         // =================================

         System.out.println("====================");
         System.out.println("NOVO GOLPE APRENDIDO");
         System.out.println("====================");

         System.out.println(
             "Pokemon: " + jogador.nome
         );

         System.out.println(
             "Golpe antigo: " + golpeAntigo.nome
         );

         System.out.println(
             "Novo golpe: " + golpe.nome
         );

         System.out.println("====================");

         return "\n" + jogador.nome
             + " esqueceu " + golpeAntigo.nome
             + " e aprendeu " + golpe.nome + "!";

     } catch (Exception e) {

         System.err.println(
             "Erro ao carregar novo golpe."
         );

         e.printStackTrace();

         return "\nNão foi possível carregar o novo golpe.";
     }
 }
 

//========================================
//25. SISTEMA DE EVOLUÇÃO UNIVERSAL
//V7.5.0
//========================================

//========================================
//25.1 - VERIFICAR EVOLUÇÕES DA EQUIPE
//========================================

private void verificarEvolucoesEquipe() {

  filaEvolucoes.clear();

  System.out.println("====================");
  System.out.println("VERIFICANDO EVOLUCOES");
  System.out.println("====================");

  for (Pokemon pokemon :
       equipePokemon.getEquipe()) {

      pokemon.evolucaoPendente =
          pokemon.podeEvoluir();

      if (pokemon.evolucaoPendente) {

          pokemon.evolucaoAutomatica = false;

          filaEvolucoes.offer(pokemon);

          System.out.println(
              pokemon.nome
              + " | Nv. " + pokemon.nivel
              + " | Evolucao: "
              + pokemon.getProximaEvolucao()
          );

      } else {

          pokemon.evolucaoAutomatica = true;
      }
  }

  System.out.println(
      "Pokemons aguardando evolucao: "
      + filaEvolucoes.size()
  );

  System.out.println("====================");
}

//========================================
//25.2 - INICIAR PRÓXIMA EVOLUÇÃO
//========================================

private void iniciarProximaEvolucao() {

  if (telaEvolucao.ativo ||
      telaGameOver.ativo ||
      telaBatalha.ativo ||
      telaBatalha.batalha != null) {

      return;
  }

  while (!filaEvolucoes.isEmpty()) {

      Pokemon pokemon =
          filaEvolucoes.poll();

      if (!pokemon.podeEvoluir()) {

          pokemon.evolucaoPendente = false;

          pokemon.evolucaoAutomatica = true;

          continue;
      }

      limparComandos();

      telaEvolucao.iniciar(pokemon);

      if (telaEvolucao.ativo) {

          return;
      }
  }
}


//========================================
//26. SISTEMA DE ENCONTROS SELVAGENS
//========================================

//========================================
//26.1 - VERIFICAR ENCONTRO
//========================================

private boolean verificarEncontroSelvagem(
     int deslocamentoX,
     int deslocamentoY) {

 if (telaBatalha.ativo ||
     telaBatalha.batalha != null ||
     telaEvolucao.ativo ||
     telaGameOver.ativo ||
     dialogo.ativo ||
     menuPokemon.ativo ||
     carregamentoSelvagem != null) {

     return false;
 }

 // Obter área de colisão de Felipe

 Rectangle areaJogador = new Rectangle(

     player.worldX + player.solidArea.x,

     player.worldY + player.solidArea.y,

     player.solidArea.width,

     player.solidArea.height
 );

 // Verificar se ocorreu um encontro

 boolean encontro =
     gerenciadorEncontros.verificarEncontro(

         mapaAtual,

         areaJogador,

         deslocamentoX,

         deslocamentoY
     );

 if (!encontro) {

     return false;
 }

 return iniciarCarregamentoSelvagem();
}


//========================================
//26.2 - INICIAR CARREGAMENTO SELVAGEM
//========================================

private boolean iniciarCarregamentoSelvagem() {

 Pokemon jogador =
     equipePokemon.getPokemonAtivo();

 if (jogador == null) {

     return false;
 }

 // Verificar Pokémon disponível

 if (jogador.estaDerrotado()) {

     int indice =
         equipePokemon.buscarProximoDisponivel();

     if (indice == -1) {

         return false;
     }

     if (!equipePokemon.trocarPokemon(indice)) {

         return false;
     }
 }

 // Limpar comandos do teclado

 limparComandos();

 System.out.println("====================");
 System.out.println("CARREGANDO ENCONTRO SELVAGEM");
 System.out.println("====================");

 // Carregar em uma thread separada

 carregamentoSelvagem =
     CompletableFuture.supplyAsync(() -> {

         try {

             return gerenciadorEncontros
                 .gerarPokemonSelvagem();

         } catch (Exception e) {

             throw new CompletionException(e);
         }
     });

 return true;
}


//========================================
//26.3 - FINALIZAR CARREGAMENTO SELVAGEM
//========================================

private void atualizarCarregamentoSelvagem() {

 limparComandos();

 if (!carregamentoSelvagem.isDone()) {

     return;
 }

 try {

     Pokemon adversario =
         carregamentoSelvagem.join();

     if (adversario == null) {

         throw new Exception(
             "Pokemon selvagem invalido!"
         );
     }

     // Não pertence à campanha

     chefeEmBatalha = null;
     chefePendente = null;

     menuPokemon.ativo = false;

     // Iniciar batalha

     telaBatalha.iniciarSelvagem(
    		    equipePokemon,
    		    adversario,
    		    inventario
    		);

     batalhaSelvagem = true;

     System.out.println("====================");
     System.out.println("BATALHA SELVAGEM INICIADA");

     System.out.println(
         "Adversario: " + adversario.nome
     );

     System.out.println(
         "Nivel: " + adversario.nivel
     );

     System.out.println("====================");

 } catch (Exception e) {

     batalhaSelvagem = false;

     gerenciadorEncontros.protegerAposBatalha();

     System.err.println(
         "Erro ao carregar Pokemon selvagem!"
     );

     e.printStackTrace();

     dialogo.abrir(
         "Encontro selvagem",
         "Nao foi possivel carregar o Pokemon.\n"
         + "Verifique sua conexao."
     );

 } finally {

     carregamentoSelvagem = null;

     limparComandos();
 }
}


//========================================
//26.4 - PROCESSAR RESULTADO SELVAGEM
//========================================



//========================================
//26.4 - PROCESSAR RESULTADO SELVAGEM
//========================================

private void processarResultadoSelvagem(
     boolean venceu,
     boolean fugiu,
     boolean capturado) {

 batalhaSelvagem = false;

 // Proteção de três passos

 gerenciadorEncontros.protegerAposBatalha();

 // ====================================
 // CAPTURA BEM-SUCEDIDA
 // ====================================

 if (capturado) {

     Pokemon novoPokemon =
         telaBatalha.batalha.adversario;

     System.out.println("====================");
     System.out.println("CAPTURA SELVAGEM CONCLUIDA");
     System.out.println("====================");

     System.out.println(
         "Pokemon capturado: "
         + novoPokemon.nome
     );

     System.out.println(
         "Nivel: " + novoPokemon.nivel
     );

     System.out.println(
         "Raridade: "
         + novoPokemon.getRaridade()
     );

     System.out.println(
         "Equipe: "
         + equipePokemon.getQuantidade()
         + "/" + EquipePokemon.LIMITE_EQUIPE
     );

     System.out.println(
         "Pokebolas restantes: "
         + inventario.getPokebolas()
     );

     System.out.println(
         "Felipe retornou ao mapa!"
     );

     System.out.println("====================");

 // ====================================
 // FUGA BEM-SUCEDIDA
 // ====================================

 } else if (fugiu) {

     System.out.println("====================");
     System.out.println("FUGA SELVAGEM CONCLUIDA");
     System.out.println("====================");

     System.out.println(
         "Felipe retornou ao mapa!"
     );

     System.out.println(
         "Nenhuma experiencia recebida."
     );

 // ====================================
 // VITÓRIA
 // ====================================

 } else if (venceu) {

     System.out.println(
         "Vitoria contra Pokemon selvagem!"
     );

 // ====================================
 // DERROTA
 // ====================================

 } else {

     System.out.println(
         "Derrota contra Pokemon selvagem!"
     );

     if (equipePokemon.todosDerrotados()) {

         equipePokemon.recuperarEquipe();

         player.setDefaultValues();

         tileM.updateCamera();

         dialogo.abrir(
             "Recuperacao",
             "Sua equipe ficou sem energia!\n"
             + "Seus Pokemon foram recuperados."
         );
     }
 }

 limparComandos();
}


//========================================
//27. SISTEMA DE MOCHILA
//V7.9.0
//========================================

//========================================
//27.1 - VERIFICAR CARREGAMENTO SELVAGEM
//========================================

public boolean estaCarregandoSelvagem() {

 return carregamentoSelvagem != null;
}

//========================================
//27.2 - VERIFICAR SE PODE ABRIR MOCHILA
//========================================

public boolean podeAbrirMochila() {

 return !telaGameOver.ativo
     && !reiniciarSolicitado
     && !telaBatalha.ativo
     && telaBatalha.batalha == null
     && !telaEvolucao.ativo
     && filaEvolucoes.isEmpty()
     && !dialogo.ativo
     && !menuPokemon.ativo
     && selecaoPokemon != null
     && !selecaoPokemon.ativo
     && !estaCarregandoSelvagem();
}

//========================================
//27.3 - ABRIR OU FECHAR MOCHILA
//========================================

public void alternarMochila() {

 if (menuMochila.ativo) {

     fecharMochila();

     return;
 }

 if (!podeAbrirMochila()) {

     return;
 }

 limparComandos();

 menuMochila.abrir();
}

//========================================
//27.4 - FECHAR MOCHILA
//========================================

public void fecharMochila() {

 menuMochila.fechar();

 limparComandos();
}


}
