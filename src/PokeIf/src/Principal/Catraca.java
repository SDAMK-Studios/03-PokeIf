
package Principal;

import java.awt.Rectangle;
import javax.swing.JOptionPane;
import javax.swing.JPasswordField;
public class Catraca {

    // Senha fictícia de acesso
    private static final String SENHA = "22512067";

    // Controle da autorização de entrada
    private boolean entradaLiberada = false;

    // Áreas da catraca
    private Rectangle areaInteracao;
    private Rectangle areaPassagem;

    public Catraca(int escala) {

        // Área de interação na recepção
        areaInteracao = new Rectangle(
            380 * escala,
            144 * escala,
            145 * escala,
            48 * escala
        );

        // Área das catracas funcionais
        areaPassagem = new Rectangle(
            380 * escala,
            96 * escala,
            145 * escala,
            48 * escala
        );
    }

    // Verifica se Felipe está próximo da catraca
    public boolean estaProximo(Rectangle jogador) {

        return areaInteracao.intersects(jogador);
    }

    // Retorna a área de passagem
    public Rectangle getAreaPassagem() {

        return areaPassagem;
    }

    // Valida a senha digitada
    public boolean validarSenha(String senhaDigitada) {

        entradaLiberada = SENHA.equals(senhaDigitada);

        return entradaLiberada;
    }

    // Verifica se a entrada está liberada
    public boolean isEntradaLiberada() {

        return entradaLiberada;
    }

    // Bloqueia novamente a entrada
    public void bloquearEntrada() {

        entradaLiberada = false;        
    }
    

public void solicitarSenha() {

    JPasswordField campoSenha = new JPasswordField();

    int opcao = JOptionPane.showConfirmDialog(
        null,
        campoSenha,
        "Digite a senha da catraca",
        JOptionPane.OK_CANCEL_OPTION,
        JOptionPane.QUESTION_MESSAGE
    );

    if (opcao == JOptionPane.OK_OPTION) {

        String senhaDigitada = new String(
            campoSenha.getPassword()
        );

        if (validarSenha(senhaDigitada)) {

            JOptionPane.showMessageDialog(
                null,
                "Acesso liberado!"
            );

        } else {

            JOptionPane.showMessageDialog(
                null,
                "Senha incorreta!",
                "Acesso negado",
                JOptionPane.ERROR_MESSAGE
            );
        }
    }
}

}
