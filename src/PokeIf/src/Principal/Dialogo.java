
package Principal;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;

public class Dialogo {

    PainelDeJogo pj;

    public boolean ativo = false;

    private String nome;
    private String mensagem;

    // CONSTRUTOR

    public Dialogo(PainelDeJogo pj) {

        this.pj = pj;
    }

    // ABRIR DIÁLOGO

    public void abrir(String nome, String mensagem) {

        this.nome = nome;
        this.mensagem = mensagem;

        ativo = true;
    }

    // FECHAR DIÁLOGO

    public void fechar() {

        ativo = false;
    }

    // DESENHAR DIÁLOGO

    public void draw(Graphics2D g2) {

        if (!ativo) {
            return;
        }

        int x = 24;
        int y = pj.screenHeight - 180;

        int largura = pj.screenWidth - 48;
        int altura = 156;

        // FUNDO ROXO ESCURO

        g2.setColor(new Color(32, 21, 47));

        g2.fillRoundRect(
            x, y, largura, altura, 20, 20
        );

        // BORDA ROXA

        g2.setColor(new Color(145, 101, 216));

        g2.drawRoundRect(
            x, y, largura, altura, 20, 20
        );

        // NOME DO NPC

        g2.setFont(new Font("Arial", Font.BOLD, 22));

        g2.setColor(new Color(196, 160, 255));

        g2.drawString(nome, x + 20, y + 32);

        // LINHA SEPARADORA

        g2.drawLine(
            x + 20, y + 45,
            x + largura - 20, y + 45
        );

        // MENSAGEM

        g2.setFont(new Font("Arial", Font.PLAIN, 18));

        g2.setColor(Color.WHITE);

        int textoY = y + 72;

        for (String linha : mensagem.split("\n")) {

            g2.drawString(linha, x + 20, textoY);

            textoY += 24;
        }

        // INSTRUÇÃO

        g2.setFont(new Font("Arial", Font.PLAIN, 14));

        g2.setColor(new Color(196, 160, 255));

        g2.drawString(
            "Pressione E para continuar",
            x + largura - 205,
            y + altura - 15
        );
    }
}
