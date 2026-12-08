
package Principal;

import java.awt.Rectangle;

public class TransicaoMapa {

    private final PainelDeJogo pj;

    private final Rectangle portaEsquerda;
    private final Rectangle portaDireita;
    private final Rectangle portaSaida;
    private final Rectangle entradaCorredor;
    private final Rectangle saidaCorredor;
    private final Rectangle entradaLaboratorio;
    private final Rectangle saidaLaboratorio;

    // CONSTRUTOR

    public TransicaoMapa(PainelDeJogo pj) {

        this.pj = pj;

        int escala = pj.tileM.mapScale;

        // Porta esquerda do Map001
        portaEsquerda = new Rectangle(
            303 * escala,
            232 * escala,
            64 * escala,
            2 * escala
        );

        // Porta direita do Map001
        portaDireita = new Rectangle(
            397 * escala,
            232 * escala,
            64 * escala,
            2 * escala
        );

        // Porta de saída do Map002
        portaSaida = new Rectangle(
            240 * escala,
            526 * escala,
            96 * escala,
            2 * escala
        );
        
     // Entrada do corredor de salas
        entradaCorredor = new Rectangle(
            288 * escala,
            0 * escala,
            240 * escala,
            2 * escala
        );
        
     // Saída do corredor para a recepção
        saidaCorredor = new Rectangle(
            0 * escala,
            96 * escala,
            2 * escala,
            192 * escala
        );
     // Segunda porta azul do corredor
        entradaLaboratorio = new Rectangle(
            336 * escala,
            48 * escala,
            48 * escala,
            2 * escala
        );
        
     // Porta de saída do laboratório
        saidaLaboratorio = new Rectangle(
            48 * escala,
            48 * escala,
            2 * escala,
            96 * escala
        );
    }

    // VERIFICAR TRANSIÇÕES

    public void verificarTransicao() {

        Rectangle areaJogador = new Rectangle(
            pj.player.worldX + pj.player.solidArea.x,
            pj.player.worldY + pj.player.solidArea.y,
            pj.player.solidArea.width,
            pj.player.solidArea.height
        );

	        // =====================================
	        // MAP001 PARA MAP002
	        // =====================================
	
	        if (pj.mapaAtual == 1) {
	
	            if ("up".equals(pj.player.direction)) {
	
	                if (areaJogador.intersects(portaEsquerda)
	                        || areaJogador.intersects(portaDireita)) {
	
	                    pj.tileM.loadMap("/maps/Map002.png");
	
	                    pj.mapaAtual = 2;
	
	                    pj.cChecker.loadMap002Collisions();
	
	                    pj.catraca.bloquearEntrada();
	
	                    // Posição inicial na recepção
	
	                    pj.player.worldX = 552;
	                    pj.player.worldY = 960;
	
	                    pj.player.direction = "up";
	
	                    return;
	                }
	            }
	        }

        // =====================================
	        // MAP002 PARA MAP001
	        // =====================================
	
	        if (pj.mapaAtual == 2) {
	
	            if ("down".equals(pj.player.direction)) {
	
	                if (areaJogador.intersects(portaSaida)) {
	
	                    pj.tileM.loadMap("/maps/Map001.png");
	
	                    pj.mapaAtual = 1;
	
	                    pj.cChecker.loadMap001Collisions();
	
	                    pj.catraca.bloquearEntrada();
	
	                    // Posição em frente ao IFCE
	
	                    pj.player.worldX = 648;
	                    pj.player.worldY = 480;
	
	                    pj.player.direction = "down";
	
	                    return;
	                }
	            }
	        }
	        

		     // =====================================
		     // MAP002 PARA MAP003
		     // =====================================
		
		     if (pj.mapaAtual == 2) {
		
		         if ("up".equals(pj.player.direction)) {
		
		             if (areaJogador.intersects(entradaCorredor)) {
		
		                 pj.tileM.loadMap("/maps/Map003.png");
		
		                 pj.mapaAtual = 3;
		
		                 pj.cChecker.loadMap003Collisions();
		
		                 pj.catraca.bloquearEntrada();
		
		                 // Posição inicial no corredor
		                 pj.player.worldX = 0;
		                 pj.player.worldY = 320;

		                 pj.player.direction = "right";
	
		
		                 return;
		             }
		         }
		     }
		     

		  // =====================================
		  // MAP003 PARA MAP002
		  // =====================================
		
		  if (pj.mapaAtual == 3) {
		
		      if ("left".equals(pj.player.direction)) {
		
		          if (areaJogador.intersects(saidaCorredor)) {
		
		              pj.tileM.loadMap("/maps/Map002.png");
		
		              pj.mapaAtual = 2;
		
		              pj.cChecker.loadMap002Collisions();
		
		              pj.catraca.bloquearEntrada();
		
		              // Posição atrás das catracas
		              pj.player.worldX = 808;
		              pj.player.worldY = 64;
		
		              pj.player.direction = "down";
		
		              return;
		          }
		      }
		  }
		  

		// =====================================
		// MAP003 PARA MAP004
		// =====================================

		if (pj.mapaAtual == 3) {

		    if ("up".equals(pj.player.direction)) {

		        if (areaJogador.intersects(entradaLaboratorio)) {

		            pj.tileM.loadMap("/maps/Map004.png");

		            pj.mapaAtual = 4;

		            pj.cChecker.loadMap004Collisions();

		            // Posição próxima à porta do laboratório
		            pj.player.worldX = 112;
		            pj.player.worldY = 160;

		            pj.player.direction = "right";

		            return;
		        }
		    }
		}
		


		// =====================================
		// MAP004 PARA MAP003
		// =====================================

		if (pj.mapaAtual == 4) {

		    if ("left".equals(pj.player.direction)) {

		        if (areaJogador.intersects(saidaLaboratorio)) {

		            pj.tileM.loadMap("/maps/Map003.png");

		            pj.mapaAtual = 3;

		            pj.cChecker.loadMap003Collisions();

		         // Posição em frente à segunda porta azul
		            pj.player.worldX = 696;
		            pj.player.worldY = 80;

		            pj.player.direction = "down";

		            return;
		        }
		    }
		}



   }
}
