
package Principal;

import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;

public class KeyHandler implements KeyListener {

    PainelDeJogo pj;

    public KeyHandler(PainelDeJogo pj) {

        this.pj = pj;
    }

    // MOVIMENTAÇÃO

    public boolean upPressed, downPressed,
                   leftPressed, rightPressed;

    // INTERAÇÃO

    public boolean interactPressed = false;

    private boolean eHeld = false;

    // MENU POKÉMON

    private boolean pHeld = false;
    
    private boolean gHeld = false;

    // TROCA DE MAPAS

    public int mapToLoad = 0;

    @Override
    public void keyTyped(KeyEvent e) {

    }

    @Override
    public void keyPressed(KeyEvent e) {

        int code = e.getKeyCode();

        // SELEÇÃO DO POKÉMON INICIAL

        if (pj.selecaoPokemon == null) {
            return;
        }

        if (pj.selecaoPokemon.ativo) {

            pj.selecaoPokemon.controlar(code);

            return;
        }

        // MENU DA EQUIPE POKÉMON

        if (code == KeyEvent.VK_P) {

            if (!pHeld) {

                pHeld = true;

                if (!pj.dialogo.ativo) {

                    pj.menuPokemon.alternar();

                    // Limpar comandos anteriores

                    upPressed = false;
                    downPressed = false;
                    leftPressed = false;
                    rightPressed = false;

                    interactPressed = false;
                    mapToLoad = 0;
                }
            }

            return;
        }

     // CONTROLES DO MENU POKÉMON

        if (pj.menuPokemon.ativo) {

            if (code == KeyEvent.VK_G && !gHeld) {

                gHeld = true;

                pj.menuPokemon.alternarGolpes();
            }

            return;
        
        }

        // CONTROLE DURANTE DIÁLOGOS

        if (pj.dialogo.ativo) {

            if (code == KeyEvent.VK_E && !eHeld) {

                interactPressed = true;
                eHeld = true;
            }

            return;
        }

        // MOVIMENTAÇÃO

        if (code == KeyEvent.VK_W) {
            upPressed = true;
        }

        if (code == KeyEvent.VK_S) {
            downPressed = true;
        }

        if (code == KeyEvent.VK_A) {
            leftPressed = true;
        }

        if (code == KeyEvent.VK_D) {
            rightPressed = true;
        }

        // INTERAÇÃO COM CATRACAS E NPCs

        if (code == KeyEvent.VK_E && !eHeld) {

            interactPressed = true;
            eHeld = true;
        }

        // TROCA DE MAPAS

        if (code == KeyEvent.VK_1) {
            mapToLoad = 1;
        }

        if (code == KeyEvent.VK_2) {
            mapToLoad = 2;
        }

        if (code == KeyEvent.VK_3) {
            mapToLoad = 3;
        }

        if (code == KeyEvent.VK_4) {
            mapToLoad = 4;
        }
    }

    @Override
    public void keyReleased(KeyEvent e) {

        int code = e.getKeyCode();

        if (code == KeyEvent.VK_W) {
            upPressed = false;
        }

        if (code == KeyEvent.VK_S) {
            downPressed = false;
        }

        if (code == KeyEvent.VK_A) {
            leftPressed = false;
        }

        if (code == KeyEvent.VK_D) {
            rightPressed = false;
        }

        if (code == KeyEvent.VK_E) {
            eHeld = false;
        }

        if (code == KeyEvent.VK_P) {
            pHeld = false;
        }
        
        if (code == KeyEvent.VK_G) {

            gHeld = false;
        }
    }
}
