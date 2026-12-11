package Principal;

import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import javax.swing.JFrame;
import Persistencia.SaveDAO;

public class Principal {

	public static void main(String[] args) {
        int usuarioId = 1;
        if (args != null && args.length > 0) {
            try {
                usuarioId = Integer.parseInt(args[0]);
            } catch (NumberFormatException ignored) {}
        }
        abrirJogo(usuarioId, true);
    }

    public static void abrirJogo(int usuarioId, boolean fecharSistemaAoSair) {
        JFrame window = new JFrame();
        window.setDefaultCloseOperation(
            fecharSistemaAoSair ? JFrame.EXIT_ON_CLOSE : JFrame.DISPOSE_ON_CLOSE
        );
        window.setResizable(false);
        window.setTitle("PokeIF");

        PainelDeJogo painelDeJogo = new PainelDeJogo(usuarioId);
        window.add(painelDeJogo);

        window.pack();
        window.setLocationRelativeTo(null);

        // Salva automaticamente no MySQL e encerra a thread quando o jogador fecha a janela no X
        window.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                if (painelDeJogo.selecaoPokemon != null
                        && !painelDeJogo.selecaoPokemon.ativo
                        && !painelDeJogo.telaGameOver.ativo) {
                    SaveDAO.salvarProgresso(painelDeJogo.usuarioId, painelDeJogo);
                }
                painelDeJogo.pararJogo();
            }
        });

        window.setVisible(true);
        painelDeJogo.requestFocusInWindow();
        painelDeJogo.startGameThread();
    }
}