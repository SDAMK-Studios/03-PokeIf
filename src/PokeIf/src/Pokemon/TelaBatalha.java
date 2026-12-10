
package Pokemon;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.awt.event.KeyEvent;
import java.util.List;

public class TelaBatalha {

    public Batalha batalha;

    public boolean ativo = false;

    private int golpeSelecionado = 0;

    private boolean exibindoMensagens = false;
    
    private int contadorAnimacao = 0;
    
    
    private double hpVisualJogador;
    private double hpVisualAdversario;
    
    
    private double xpVisual;

    private int nivelVisual;
    
    
    
    private int quedaJogador = 0;
    private int quedaAdversario = 0;

    private final int LIMITE_QUEDA = 180;
    
    
    
    private int ultimoAtaqueAnimado = 0;

    private int tempoAnimacaoAtaque = 0;

    private Pokemon pokemonAtacando;

    // ========================================
    // INICIAR BATALHA
    // ========================================

    public void iniciar(Pokemon jogador,
                        Pokemon adversario) {
    	
    	quedaJogador = 0;
    	quedaAdversario = 0;

        batalha = new Batalha(jogador, adversario);
        
        xpVisual = jogador.experiencia;

        nivelVisual = jogador.nivel;
        
        hpVisualJogador = jogador.hpAtual;
        hpVisualAdversario = adversario.hpAtual;

        golpeSelecionado = 0;

        exibindoMensagens = false;

        ativo = true;
        
        contadorAnimacao = 0;
        
        ultimoAtaqueAnimado = 0;

        tempoAnimacaoAtaque = 0;

        pokemonAtacando = null;
    }

    // ========================================
    // FECHAR TELA DE BATALHA
    // ========================================

    public void fechar() {

        exibindoMensagens = false;

        ativo = false;
    }

    // ========================================
    // DESENHAR TELA
    // ========================================

    public void draw(Graphics2D g2,
                     int largura, int altura) {

        if (!ativo || batalha == null) {
            return;
        }

        // FUNDO

        g2.setColor(new Color(28, 20, 44));

        g2.fillRect(0, 0, largura, altura);

        // TÍTULO

        g2.setColor(new Color(196, 160, 255));

        g2.setFont(new Font("Arial", Font.BOLD, 28));

        g2.drawString("PokéIF - Batalha", 25, 40);

        // TURNO

        g2.setColor(Color.WHITE);

        g2.setFont(new Font("Arial", Font.PLAIN, 18));

        g2.drawString(
            "Turno: " + batalha.turno,
            largura - 115, 40
        );

        // POKÉMON ADVERSÁRIO

        desenharPokemon(
            g2,
            batalha.adversario,
            largura - 240, 55,
            false
        );

        desenharInformacoes(
            g2,
            batalha.adversario,
            30, 85
        );

        // POKÉMON DO JOGADOR

        desenharPokemon(
            g2,
            batalha.jogador,
            60, 205,
            true
        );

        desenharInformacoes(
            g2,
            batalha.jogador,
            largura - 320, 245
        );

        // EXIBIR MENSAGENS OU GOLPES

        if (exibindoMensagens) {

            desenharMensagem(g2, largura, altura);

        } else if (!batalha.ativa) {

            desenharResultado(g2, largura, altura);

        } else {

            desenharGolpes(g2, largura, altura);
        }
    }

    // ========================================
    // DESENHAR POKÉMON
    // ========================================



private void desenharPokemon(Graphics2D g2,
                             Pokemon pokemon,
                             int x, int y,
                             boolean costas) {

    // MOVIMENTO DO ATAQUE

    if (pokemon == pokemonAtacando &&
        tempoAnimacaoAtaque > 0) {

        double progresso =
            (20.0 - tempoAnimacaoAtaque) / 20.0;

        int deslocamento = (int) (
            Math.sin(progresso * Math.PI) * 35
        );

        if (pokemon == batalha.jogador) {

            x += deslocamento;
            y -= deslocamento;

        } else {

            x -= deslocamento;
            y += deslocamento;
        }
    }

    // IDENTIFICAR HP VISUAL

    double hpVisual;

    if (pokemon == batalha.jogador) {

        hpVisual = hpVisualJogador;

    } else {

        hpVisual = hpVisualAdversario;
    }

    // PISCAR DEPOIS DA ANIMAÇÃO DE ATAQUE

    boolean recebendoDano =
        hpVisual > pokemon.hpAtual;

    if (recebendoDano &&
        tempoAnimacaoAtaque == 0 &&
        contadorAnimacao % 12 < 6) {

        return;
    }

    // SELECIONAR SPRITE

    BufferedImage sprite;

    if (costas) {

        sprite = pokemon.spriteCostas;

    } else {

        sprite = pokemon.spriteFrente;
    }

    // DESENHAR POKÉMON

    if (sprite != null) { // ANIMAÇÃO DE QUEDA

int queda;

if (pokemon == batalha.jogador) {

    queda = quedaJogador;

} else {

    queda = quedaAdversario;
}

if (queda >= LIMITE_QUEDA) {
    return;
}

y += queda;

        g2.drawImage(
            sprite,
            x, y, 180, 180,
            null
        );
    }
}



    // ========================================
    // DESENHAR INFORMAÇÕES E HP
    // ========================================

    private void desenharInformacoes(Graphics2D g2,
                                     Pokemon pokemon,
                                     int x, int y) {

        // FUNDO DO PAINEL

        g2.setColor(new Color(45, 32, 65));

        g2.fillRoundRect(
            x, y, 290, 110, 20, 20
        );

        // BORDA

        g2.setColor(new Color(145, 101, 216));

        g2.drawRoundRect(
            x, y, 290, 110, 20, 20
        );

        // NOME DO POKÉMON

        g2.setColor(Color.WHITE);

        g2.setFont(new Font("Arial", Font.BOLD, 20));

        g2.drawString(
            pokemon.nome.toUpperCase(),
            x + 15, y + 25
        );

        // NÍVEL

        g2.setFont(new Font("Arial", Font.PLAIN, 16));

        int nivelExibido = pokemon == batalha.jogador
        	    ? nivelVisual
        	    : pokemon.nivel;

        	g2.drawString(
        	    "Nv. " + nivelExibido,
        	    x + 220, y + 25
        	);

     // IDENTIFICAR HP VISUAL DO POKÉMON

        double hpVisual;

        if (pokemon == batalha.jogador) {

            hpVisual = hpVisualJogador;

        } else {

            hpVisual = hpVisualAdversario;
        }

        // CALCULAR PORCENTAGEM DA BARRA

        double porcentagem =
            hpVisual / Math.max(1, pokemon.hpMaximo);
        porcentagem = Math.max(
            0, Math.min(1, porcentagem)
        );

        // FUNDO DA BARRA

        g2.setColor(new Color(75, 60, 95));

        g2.fillRoundRect(
            x + 15, y + 45,
            260, 16, 10, 10
        );

        // COR DA BARRA

        if (porcentagem > 0.5) {

            g2.setColor(new Color(50, 190, 100));

        } else if (porcentagem > 0.2) {

            g2.setColor(new Color(240, 190, 50));

        } else {

            g2.setColor(new Color(220, 65, 65));
        }

        // HP ATUAL

        g2.fillRoundRect(
            x + 15, y + 45,
            (int) (260 * porcentagem),
            16, 10, 10
        );

        // TEXTO DO HP

        g2.setColor(Color.WHITE);

        g2.drawString(
        	    "HP: " + (int) Math.ceil(hpVisual)
        	    + "/" + pokemon.hpMaximo,
        	    x + 15, y + 88
        	);
        


     // BARRA DE EXPERIÊNCIA DO JOGADOR

     if (pokemon == batalha.jogador) {

         double porcentagemXP =
             xpVisual / Math.max(1, nivelVisual * 100);

         porcentagemXP = Math.max(
             0, Math.min(1, porcentagemXP)
         );

         // FUNDO DA BARRA

         g2.setColor(new Color(75, 60, 95));

         g2.fillRoundRect(
             x + 15, y + 95,
             260, 6, 5, 5
         );

         // EXPERIÊNCIA VISUAL

         g2.setColor(new Color(100, 170, 255));

         g2.fillRoundRect(
             x + 15, y + 95,
             (int) (260 * porcentagemXP),
             6, 5, 5
         );
     }


    }

    // ========================================
    // DESENHAR MENU DE GOLPES
    // ========================================

    private void desenharGolpes(Graphics2D g2,
                                int largura, int altura) {

        List<Golpe> golpes = batalha.jogador.getGolpes();

        int larguraCard = (largura - 75) / 2;
        int alturaCard = 65;

        for (int i = 0; i < 4; i++) {

            int coluna = i % 2;
            int linha = i / 2;

            int x = 25 + coluna * (larguraCard + 25);
            int y = altura - 175 + linha * 75;

            boolean selecionado = i == golpeSelecionado;

            // FUNDO DO CARTÃO

            if (selecionado) {

                g2.setColor(new Color(100, 65, 155));

            } else {

                g2.setColor(new Color(45, 32, 65));
            }

            g2.fillRoundRect(
                x, y,
                larguraCard, alturaCard,
                15, 15
            );

            // BORDA DO CARTÃO

            if (selecionado) {

                g2.setColor(new Color(210, 180, 255));

            } else {

                g2.setColor(new Color(100, 75, 140));
            }

            g2.drawRoundRect(
                x, y,
                larguraCard, alturaCard,
                15, 15
            );

            if (i < golpes.size()) {

                Golpe golpe = golpes.get(i);

                // NOME DO GOLPE

                g2.setColor(
                    golpe.podeUsar()
                    ? Color.WHITE : Color.GRAY
                );

                g2.setFont(
                    new Font("Arial", Font.BOLD, 18)
                );

                String nome = golpe.nome.toUpperCase();

                if (selecionado) {

                    nome = "> " + nome;
                }

                g2.drawString(
                    nome, x + 15, y + 25
                );

                // TIPO E PP

                g2.setFont(
                    new Font("Arial", Font.PLAIN, 14)
                );

                g2.drawString(
                    "Tipo: " + golpe.tipo.toUpperCase(),
                    x + 15, y + 48
                );

                g2.drawString(
                    "PP: " + golpe.ppAtual
                    + "/" + golpe.ppMaximo,
                    x + larguraCard - 100,
                    y + 48
                );

            } else {

                g2.setColor(Color.GRAY);

                g2.setFont(
                    new Font("Arial", Font.PLAIN, 16)
                );

                g2.drawString(
                    "Golpe vazio", x + 15, y + 35
                );
            }
        }

        // INSTRUÇÕES

        g2.setColor(new Color(196, 160, 255));

        g2.setFont(new Font("Arial", Font.PLAIN, 14));

        g2.drawString(
            "W A S D - Selecionar | E - Confirmar",
            25, altura - 8
        );
    }


 // ========================================
 // CONTROLES DA BATALHA
 // ========================================

 public void controlar(int tecla) {

     if (!ativo || batalha == null) {

         return;
     }

     // AGUARDAR ANIMAÇÃO DE ATAQUE

     if (tempoAnimacaoAtaque > 0 ||
         ultimoAtaqueAnimado != batalha.contadorAtaques) {

         return;
     }

     // AGUARDAR ANIMAÇÃO DO HP

     if (hpVisualJogador != batalha.jogador.hpAtual ||
         hpVisualAdversario != batalha.adversario.hpAtual) {

         return;
     }

     // AGUARDAR ANIMAÇÃO DE DERROTA DO JOGADOR

     if (batalha.jogador.estaDerrotado() &&
         quedaJogador < LIMITE_QUEDA) {

         return;
     }

     // AGUARDAR ANIMAÇÃO DE DERROTA DO ADVERSÁRIO

     if (batalha.adversario.estaDerrotado() &&
         quedaAdversario < LIMITE_QUEDA) {

         return;
     }
     
     
  // AGUARDAR ANIMAÇÃO DA EXPERIÊNCIA

     if (!batalha.ativa && batalha.vitoria) {

         if (nivelVisual != batalha.jogador.nivel ||
             xpVisual != batalha.jogador.experiencia) {

             return;
         }
     }

     // AVANÇAR MENSAGENS E AÇÕES

     if (exibindoMensagens) {

         if (tecla == KeyEvent.VK_E ||
             tecla == KeyEvent.VK_ENTER) {

             // AVANÇAR MENSAGENS PENDENTES

             if (batalha.possuiMensagens()) {

                 batalha.avancarMensagem();

             } else {

                 // EXECUTAR PRÓXIMA AÇÃO

                 while (batalha.turnoEmAndamento &&
                        !batalha.possuiMensagens()) {

                     batalha.executarProximaAcao();
                 }

                 // EXIBIR NOVAS MENSAGENS

                 if (batalha.possuiMensagens()) {

                     batalha.avancarMensagem();

                 } else {

                     exibindoMensagens = false;

                     batalha.mensagem = "Escolha um golpe!";
                 }
             }
         }

         return;
     }

     // VERIFICAR SE A BATALHA TERMINOU

     if (!batalha.ativa) {

         if (tecla == KeyEvent.VK_E ||
             tecla == KeyEvent.VK_ENTER) {

             fechar();
         }

         return;
     }

     // IMPEDIR UM NOVO TURNO DURANTE O ATUAL

     if (batalha.turnoEmAndamento) {

         return;
     }

     // MOVIMENTAR PARA CIMA

     if (tecla == KeyEvent.VK_W ||
         tecla == KeyEvent.VK_UP) {

         if (golpeSelecionado >= 2) {

             golpeSelecionado -= 2;
         }
     }

     // MOVIMENTAR PARA BAIXO

     if (tecla == KeyEvent.VK_S ||
         tecla == KeyEvent.VK_DOWN) {

         if (golpeSelecionado < 2) {

             golpeSelecionado += 2;
         }
     }

     // MOVIMENTAR PARA ESQUERDA

     if (tecla == KeyEvent.VK_A ||
         tecla == KeyEvent.VK_LEFT) {

         if (golpeSelecionado % 2 == 1) {

             golpeSelecionado--;
         }
     }

     // MOVIMENTAR PARA DIREITA

     if (tecla == KeyEvent.VK_D ||
         tecla == KeyEvent.VK_RIGHT) {

         if (golpeSelecionado % 2 == 0) {

             golpeSelecionado++;
         }
     }

     // CONFIRMAR GOLPE

     if (tecla == KeyEvent.VK_E ||
         tecla == KeyEvent.VK_ENTER) {

         confirmarGolpe();
     }
 }

    // ========================================
    // CONFIRMAR GOLPE SELECIONADO
    // ========================================

 private void confirmarGolpe() {

     // UTILIZAR STRUGGLE AUTOMATICAMENTE

     if (!batalha.jogador.possuiGolpesDisponiveis()) {

         Golpe struggle = batalha.jogador.criarStruggle();

         batalha.executarTurno(struggle);

         if (batalha.possuiMensagens()) {

             batalha.avancarMensagem();

             exibindoMensagens = true;
         }

         return;
     }

     // BUSCAR GOLPES

     List<Golpe> golpes = batalha.jogador.getGolpes();

     if (golpeSelecionado >= golpes.size()) {

         batalha.mensagem = "Nenhum golpe disponível!";

         exibindoMensagens = true;

         return;
     }

     Golpe golpe = golpes.get(golpeSelecionado);

     // VERIFICAR PP

     if (!golpe.podeUsar()) {

         batalha.mensagem = "Este golpe está sem PP!";

         exibindoMensagens = true;

         return;
     }

     // EXECUTAR TURNO COM A IA

     batalha.executarTurno(golpe);

     // INICIAR EXIBIÇÃO DAS MENSAGENS

     if (batalha.possuiMensagens()) {

         batalha.avancarMensagem();

         exibindoMensagens = true;
     }
 }


    // ========================================
    // DESENHAR CAIXA DE MENSAGENS
    // ========================================

    private void desenharMensagem(Graphics2D g2,
                                  int largura, int altura) {

        int x = 25;
        int y = altura - 175;

        int larguraCaixa = largura - 50;
        int alturaCaixa = 140;

        // FUNDO

        g2.setColor(new Color(45, 32, 65));

        g2.fillRoundRect(
            x, y,
            larguraCaixa, alturaCaixa,
            20, 20
        );

        // BORDA

        g2.setColor(new Color(145, 101, 216));

        g2.drawRoundRect(
            x, y,
            larguraCaixa, alturaCaixa,
            20, 20
        );

        // MENSAGEM

        g2.setColor(Color.WHITE);

        g2.setFont(new Font("Arial", Font.BOLD, 20));

        g2.drawString(
            batalha.mensagem,
            x + 20, y + 45
        );

        // INSTRUÇÕES

        g2.setColor(new Color(196, 160, 255));

        g2.setFont(new Font("Arial", Font.PLAIN, 16));

        g2.drawString(
            "Pressione E para continuar",
            x + 20, y + 110
        );
    }

    // ========================================
    // DESENHAR RESULTADO DA BATALHA
    // ========================================

    private void desenharResultado(Graphics2D g2,
                                   int largura, int altura) {

        // ESCURECER FUNDO

        g2.setColor(new Color(0, 0, 0, 180));

        g2.fillRect(0, 0, largura, altura);

        // DIMENSÕES DA JANELA

        int larguraJanela = 500;
        int alturaJanela = 220;

        int x = (largura - larguraJanela) / 2;
        int y = (altura - alturaJanela) / 2;

        // FUNDO ROXO

        g2.setColor(new Color(45, 32, 65));

        g2.fillRoundRect(
            x, y,
            larguraJanela, alturaJanela,
            25, 25
        );

        // BORDA

        g2.setColor(new Color(145, 101, 216));

        g2.drawRoundRect(
            x, y,
            larguraJanela, alturaJanela,
            25, 25
        );

        // RESULTADO

        String titulo;
        String mensagem;

        if (batalha.vitoria) {

            titulo = "VITÓRIA!";

            mensagem = "Você venceu a batalha Pokémon!";

            g2.setColor(new Color(233, 192, 92));

        } else {

            titulo = "DERROTA!";

            mensagem = "Seu Pokémon foi derrotado!";

            g2.setColor(new Color(228, 98, 98));
        }

        // TÍTULO CENTRALIZADO

        g2.setFont(new Font("Arial", Font.BOLD, 36));

        int larguraTitulo =
            g2.getFontMetrics().stringWidth(titulo);

        g2.drawString(
            titulo,
            (largura - larguraTitulo) / 2,
            y + 65
        );

        // MENSAGEM

        g2.setColor(Color.WHITE);

        g2.setFont(new Font("Arial", Font.PLAIN, 20));

        int larguraMensagem =
            g2.getFontMetrics().stringWidth(mensagem);

        g2.drawString(
            mensagem,
            (largura - larguraMensagem) / 2,
            y + 120
        );

        // INSTRUÇÕES

        g2.setColor(new Color(196, 160, 255));

        g2.setFont(new Font("Arial", Font.PLAIN, 16));

        String instrucao = "Pressione E para continuar";

        int larguraInstrucao =
            g2.getFontMetrics().stringWidth(instrucao);

        g2.drawString(
            instrucao,
            (largura - larguraInstrucao) / 2,
            y + 185
        );
    }
    

 // ATUALIZAR ANIMAÇÃO DO HP



public void update() {

    if (!ativo || batalha == null) {
        return;
    }

    // CONTADOR DA ANIMAÇÃO

    contadorAnimacao++;

    if (contadorAnimacao >= 60) {
        contadorAnimacao = 0;
    }

    // IDENTIFICAR NOVO ATAQUE

    if (ultimoAtaqueAnimado != batalha.contadorAtaques) {

        ultimoAtaqueAnimado = batalha.contadorAtaques;

        pokemonAtacando = batalha.ultimoAtacante;

        tempoAnimacaoAtaque = 20;
    }

    // EXECUTAR ANIMAÇÃO DO ATAQUE

    if (tempoAnimacaoAtaque > 0) {

        tempoAnimacaoAtaque--;

        return;
    }

    // ANIMAÇÃO DO HP

    hpVisualJogador = animarHP(
        hpVisualJogador,
        batalha.jogador.hpAtual
    );

    hpVisualAdversario = animarHP(
        hpVisualAdversario,
        batalha.adversario.hpAtual
    );
    
 // ANIMAÇÃO DE DERROTA DO JOGADOR

    if (batalha.jogador.estaDerrotado() &&
        hpVisualJogador <= 0) {

        quedaJogador = Math.min(
            LIMITE_QUEDA, quedaJogador + 6
        );
    }

    // ANIMAÇÃO DE DERROTA DO ADVERSÁRIO

    if (batalha.adversario.estaDerrotado() &&
        hpVisualAdversario <= 0) {

        quedaAdversario = Math.min(
            LIMITE_QUEDA, quedaAdversario + 6
        );
    }
    
 // ANIMAR EXPERIÊNCIA APÓS A VITÓRIA

    if (!batalha.ativa && batalha.vitoria &&
        quedaAdversario >= LIMITE_QUEDA) {

        animarExperiencia();
    }
}


 private double animarHP(double atual, double destino) {

     double velocidade = 0.25;

     if (atual > destino) {

         return Math.max(destino, atual - velocidade);

     } else if (atual < destino) {

         return Math.min(destino, atual + velocidade);
     }

     return atual;
 }
 


//========================================
//ANIMAR BARRA DE EXPERIÊNCIA
//========================================

private void animarExperiencia() {

  Pokemon jogador = batalha.jogador;

  // ====================================
  // ANIMAR SUBIDAS DE NÍVEL
  // ====================================

  if (nivelVisual < jogador.nivel) {

      int xpNecessario = nivelVisual * 100;

      // A barra enche em aproximadamente
      // 15 atualizações por nível
      double velocidadeXP = Math.max(
          5.0, xpNecessario / 15.0
      );

      xpVisual = Math.min(
          xpNecessario,
          xpVisual + velocidadeXP
      );

      // Passa para o próximo nível
      if (xpVisual >= xpNecessario) {

          nivelVisual++;

          xpVisual = 0;
      }

      return;
  }

  // ====================================
  // VERIFICAR NÍVEL MÁXIMO
  // ====================================

  if (nivelVisual >= Pokemon.NIVEL_MAXIMO) {

      xpVisual = jogador.experiencia;

      return;
  }

  // ====================================
  // ANIMAR EXPERIÊNCIA RESTANTE
  // ====================================

  double velocidadeXP = Math.max(
      5.0, nivelVisual * 100 / 30.0
  );

  if (xpVisual < jogador.experiencia) {

      xpVisual = Math.min(
          jogador.experiencia,
          xpVisual + velocidadeXP
      );

  } else if (xpVisual > jogador.experiencia) {

      xpVisual = jogador.experiencia;
  }
}


}
