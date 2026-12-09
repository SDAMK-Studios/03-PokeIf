
package Principal;

// ============================================
// IMPORTAÇÕES
// ============================================

import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.util.ArrayList;
import java.util.List;

public class Dialogo {

    // ========================================
    // 1. ATRIBUTOS DO DIÁLOGO
    // ========================================

    private final PainelDeJogo pj;

    public boolean ativo = false;

    private String nome;
    private String mensagem;

    // ========================================
    // 2. CONSTRUTOR
    // ========================================

    public Dialogo(PainelDeJogo pj) {

        this.pj = pj;
    }

    // ========================================
    // 3. ABRIR DIÁLOGO
    // ========================================

    public void abrir(String nome, String mensagem) {

        this.nome = nome;
        this.mensagem = mensagem;

        ativo = true;
    }

    // ========================================
    // 4. FECHAR DIÁLOGO
    // ========================================

    public void fechar() {

        ativo = false;
    }

    // ========================================
    // 5. QUEBRA AUTOMÁTICA DE LINHAS
    // ========================================

    private List<String> quebrarLinhas(
            String texto,
            FontMetrics fm,
            int larguraMaxima) {

        List<String> linhas = new ArrayList<>();

        // Preserva as quebras de linha manuais
        String[] paragrafos = texto.split("\n", -1);

        for (String paragrafo : paragrafos) {

            String[] palavras = paragrafo.split(" ");

            String linhaAtual = "";

            for (String palavra : palavras) {

                String tentativa = linhaAtual.isEmpty()
                    ? palavra
                    : linhaAtual + " " + palavra;

                // Verifica se o texto cabe na caixa
                if (fm.stringWidth(tentativa)
                        > larguraMaxima
                        && !linhaAtual.isEmpty()) {

                    linhas.add(linhaAtual);

                    linhaAtual = palavra;

                } else {

                    linhaAtual = tentativa;
                }
            }

            // Adiciona a última linha do parágrafo
            linhas.add(linhaAtual);
        }

        return linhas;
    }

    // ========================================
    // 6. DESENHAR DIÁLOGO
    // ========================================

    public void draw(Graphics2D g2) {

        if (!ativo) {

            return;
        }

        // ====================================
        // 6.1 - DIMENSÕES DA CAIXA
        // ====================================

        int x = 24;

        int largura = pj.screenWidth - 48;

        int larguraTexto = largura - 40;

        // Define a fonte da mensagem
        Font fonteMensagem =
            new Font("Arial", Font.PLAIN, 18);

        g2.setFont(fonteMensagem);

        FontMetrics fm = g2.getFontMetrics();

        // Divide a mensagem em linhas
        List<String> linhas = quebrarLinhas(
            mensagem,
            fm,
            larguraTexto
        );

        int espacamento = 24;

        // Ajusta a altura conforme a mensagem
        int altura = Math.max(
            156,
            90 + linhas.size() * espacamento
        );

        int y = pj.screenHeight - altura - 24;

        // ====================================
        // 6.2 - FUNDO ROXO ESCURO
        // ====================================

        g2.setColor(new Color(32, 21, 47));

        g2.fillRoundRect(
            x, y, largura, altura, 20, 20
        );

        // ====================================
        // 6.3 - BORDA ROXA
        // ====================================

        g2.setColor(new Color(145, 101, 216));

        g2.drawRoundRect(
            x, y, largura, altura, 20, 20
        );

        // ====================================
        // 6.4 - NOME DO NPC
        // ====================================

        g2.setFont(
            new Font("Arial", Font.BOLD, 22)
        );

        g2.setColor(new Color(196, 160, 255));

        g2.drawString(
            nome,
            x + 20,
            y + 32
        );

        // Linha separadora
        g2.drawLine(
            x + 20,
            y + 45,
            x + largura - 20,
            y + 45
        );

        // ====================================
        // 6.5 - MENSAGEM DO NPC
        // ====================================

        g2.setFont(fonteMensagem);

        g2.setColor(Color.WHITE);

        int textoY = y + 72;

        // Desenha cada linha separadamente
        for (String linha : linhas) {

            g2.drawString(
                linha,
                x + 20,
                textoY
            );

            textoY += espacamento;
        }

        // ====================================
        // 6.6 - INSTRUÇÃO PARA CONTINUAR
        // ====================================

        g2.setFont(
            new Font("Arial", Font.PLAIN, 14)
        );

        g2.setColor(new Color(196, 160, 255));

        String instrucao =
            "Pressione E para continuar";

        // Alinha a instrução à direita
        int larguraInstrucao = g2
            .getFontMetrics()
            .stringWidth(instrucao);

        g2.drawString(
            instrucao,
            x + largura - larguraInstrucao - 20,
            y + altura - 15
        );
    }
}
