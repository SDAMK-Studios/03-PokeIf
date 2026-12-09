
package Pokemon;

import java.util.Queue;
import java.util.ArrayDeque;

public class Batalha {

    // POKÉMON DA BATALHA

    public Pokemon jogador;
    public Pokemon adversario;

    // ESTADO DA BATALHA

    public boolean ativa = true;
    public boolean vitoria = false;

    public int turno = 1;

    // SISTEMA DE MENSAGENS

    public String mensagem = "Escolha um golpe!";

    private Queue<String> filaMensagens = new ArrayDeque<>();

    // CONSTRUTOR

    public Batalha(Pokemon jogador, Pokemon adversario) {

        this.jogador = jogador;
        this.adversario = adversario;

        // LIMPAR EFEITOS DE BATALHAS ANTERIORES

        jogador.resetarStatusBatalha();
        adversario.resetarStatusBatalha();

        System.out.println("====================");
        System.out.println("BATALHA INICIADA");

        System.out.println(
            jogador.nome + " Nv. " + jogador.nivel
        );

        System.out.println("VS");

        System.out.println(
            adversario.nome + " Nv. " + adversario.nivel
        );

        System.out.println("====================");
    }

    // ========================================
    // SISTEMA DE MENSAGENS
    // ========================================

    // REGISTRAR MENSAGEM

    private void registrarMensagem(String texto) {

        filaMensagens.offer(texto);

        System.out.println(texto);
    }

    // VERIFICAR MENSAGENS PENDENTES

    public boolean possuiMensagens() {

        return !filaMensagens.isEmpty();
    }

    // AVANÇAR MENSAGEM

    public void avancarMensagem() {

        if (possuiMensagens()) {

            mensagem = filaMensagens.poll();

        } else {

            mensagem = "Escolha um golpe!";
        }
    }

    // ========================================
    // VERIFICAR FIM DA BATALHA
    // ========================================

    public void verificarFim() {

        if (!ativa) {

            return;
        }

        if (jogador.estaDerrotado()) {

            ativa = false;
            vitoria = false;

            registrarMensagem(
                "Você perdeu a batalha!"
            );

        } else if (adversario.estaDerrotado()) {

            ativa = false;
            vitoria = true;

            registrarMensagem(
                "Você venceu a batalha!"
            );
        }
    }

    // ========================================
    // EXECUTAR GOLPE
    // ========================================

    public void executarGolpe(Pokemon atacante,
                              Pokemon defensor,
                              Golpe golpe) {

        if (!ativa || golpe == null ||
            atacante.estaDerrotado() ||
            defensor.estaDerrotado()) {

            return;
        }

        // VERIFICAR PP

        if (!golpe.podeUsar()) {

            registrarMensagem(
                "O golpe está sem PP!"
            );

            return;
        }

        // CONSUMIR PP

        golpe.usar();

        registrarMensagem(
            atacante.nome + " usou " + golpe.nome + "!"
        );

        // VERIFICAR PRECISÃO

        double precisaoFinal = Math.min(
            100,
            golpe.precisao *
            atacante.getMultiplicadorPrecisao()
        );

        if (Math.random() * 100 >= precisaoFinal) {

            registrarMensagem(
                atacante.nome + " errou o golpe!"
            );

            return;
        }

        // GOLPES DE STATUS

        if (golpe.categoria.equals("status")) {

            aplicarStatus(atacante, defensor, golpe);

            return;
        }

        // CALCULAR DANO

        int dano = CalculadoraDano.calcularDano(
            atacante, defensor, golpe
        );

        // DESCONTAR HP

        defensor.hpAtual = Math.max(
            0, defensor.hpAtual - dano
        );

        registrarMensagem(
            "Dano causado: " + dano
        );

        // VERIFICAR EFETIVIDADE

        double efetividade = Efetividade.calcular(
            golpe.tipo, defensor.tipo
        );

        if (efetividade == 0) {

            registrarMensagem(
                "Não teve efeito!"
            );

        } else if (efetividade > 1) {

            registrarMensagem(
                "É super efetivo!"
            );

        } else if (efetividade < 1) {

            registrarMensagem(
                "Não é muito efetivo..."
            );
        }

        // EXIBIR HP RESTANTE

        System.out.println(
            defensor.nome + " HP: "
            + defensor.hpAtual + "/" + defensor.hpMaximo
        );

        // VERIFICAR FIM DA BATALHA

        verificarFim();
    }

    // ========================================
    // SISTEMA DE TURNOS COM IA
    // ========================================

    public void executarTurno(Golpe golpeJogador) {

        if (!ativa) {

            return;
        }

        Golpe golpeAdversario =
            InteligenciaArtificial.escolherGolpe(
                adversario, jogador
            );

        if (golpeAdversario == null) {

            registrarMensagem(
                "O adversário não possui golpes disponíveis!"
            );

            return;
        }

        executarTurno(golpeJogador, golpeAdversario);
    }

    // ========================================
    // EXECUTAR TURNO
    // ========================================

    public void executarTurno(Golpe golpeJogador,
                              Golpe golpeAdversario) {

        if (!ativa) {

            return;
        }

        // VERIFICAR DISPONIBILIDADE DOS GOLPES

        if (golpeJogador == null ||
            golpeAdversario == null ||
            !golpeJogador.podeUsar() ||
            !golpeAdversario.podeUsar()) {

            registrarMensagem(
                "Golpe indisponível!"
            );

            return;
        }

        System.out.println("====================");
        System.out.println("TURNO " + turno);
        System.out.println("====================");

        // VERIFICAR QUEM ATACA PRIMEIRO

        boolean jogadorPrimeiro =
            jogador.velocidade > adversario.velocidade;

        // DESEMPATE DE VELOCIDADE

        if (jogador.velocidade == adversario.velocidade) {

            jogadorPrimeiro = Math.random() < 0.5;
        }

        // JOGADOR ATACA PRIMEIRO

        if (jogadorPrimeiro) {

            executarGolpe(
                jogador, adversario, golpeJogador
            );

            if (ativa) {

                executarGolpe(
                    adversario, jogador, golpeAdversario
                );
            }

        } else {

            // ADVERSÁRIO ATACA PRIMEIRO

            executarGolpe(
                adversario, jogador, golpeAdversario
            );

            if (ativa) {

                executarGolpe(
                    jogador, adversario, golpeJogador
                );
            }
        }

        // APLICAR EFEITOS DE FIM DE TURNO

        aplicarEfeitosFimTurno();

        turno++;
    }

    // ========================================
    // GOLPES DE STATUS
    // ========================================

    private void aplicarStatus(Pokemon atacante,
                               Pokemon defensor,
                               Golpe golpe) {

        switch (golpe.nome) {

            // REDUZIR ATAQUE

            case "growl":

                if (defensor.estagioAtaque > -6) {

                    defensor.estagioAtaque--;

                    registrarMensagem(
                        "O ataque de " + defensor.nome
                        + " diminuiu!"
                    );

                } else {

                    registrarMensagem(
                        "O ataque não pode diminuir mais!"
                    );
                }

                break;

            // REDUZIR DEFESA

            case "tail-whip":

                if (defensor.estagioDefesa > -6) {

                    defensor.estagioDefesa--;

                    registrarMensagem(
                        "A defesa de " + defensor.nome
                        + " diminuiu!"
                    );

                } else {

                    registrarMensagem(
                        "A defesa não pode diminuir mais!"
                    );
                }

                break;

            // REDUZIR PRECISÃO

            case "smokescreen":

                if (defensor.estagioPrecisao > -6) {

                    defensor.estagioPrecisao--;

                    registrarMensagem(
                        "A precisão de " + defensor.nome
                        + " diminuiu!"
                    );

                } else {

                    registrarMensagem(
                        "A precisão não pode diminuir mais!"
                    );
                }

                break;

            // AUMENTAR DEFESA

            case "withdraw":

                if (atacante.estagioDefesa < 6) {

                    atacante.estagioDefesa++;

                    registrarMensagem(
                        "A defesa de " + atacante.nome
                        + " aumentou!"
                    );

                } else {

                    registrarMensagem(
                        "A defesa não pode aumentar mais!"
                    );
                }

                break;

            // APLICAR LEECH SEED

            case "leech-seed":

                boolean tipoPlanta = false;

                for (String tipo : defensor.tipo.split("/")) {

                    if (tipo.trim().equalsIgnoreCase("grass")) {

                        tipoPlanta = true;

                        break;
                    }
                }

                if (tipoPlanta || defensor.comSemente) {

                    registrarMensagem(
                        "O golpe falhou!"
                    );

                } else {

                    defensor.comSemente = true;

                    registrarMensagem(
                        defensor.nome
                        + " foi atingido pela semente!"
                    );
                }

                break;

            default:

                registrarMensagem(
                    "Efeito ainda não implementado!"
                );
        }
    }

    // ========================================
    // DRENAGEM DE HP - LEECH SEED
    // ========================================

    private void aplicarSemente(Pokemon alvo,
                                Pokemon beneficiado) {

        if (!alvo.comSemente ||
            alvo.estaDerrotado() ||
            beneficiado.estaDerrotado()) {

            return;
        }

        // DRENAR 1/8 DO HP MÁXIMO

        int dano = Math.max(
            1, alvo.hpMaximo / 8
        );

        dano = Math.min(
            dano, alvo.hpAtual
        );

        alvo.hpAtual -= dano;

        // RECUPERAR HP

        int hpAnterior = beneficiado.hpAtual;

        beneficiado.hpAtual = Math.min(
            beneficiado.hpMaximo,
            beneficiado.hpAtual + dano
        );

        int recuperado =
            beneficiado.hpAtual - hpAnterior;

        registrarMensagem(
            alvo.nome + " perdeu " + dano
            + " HP por causa do Leech Seed!"
        );

        if (recuperado > 0) {

            registrarMensagem(
                beneficiado.nome + " recuperou "
                + recuperado + " HP!"
            );
        }

        verificarFim();
    }

    // ========================================
    // EFEITOS DE FIM DE TURNO
    // ========================================

    private void aplicarEfeitosFimTurno() {

        if (!ativa) {

            return;
        }

        aplicarSemente(jogador, adversario);

        if (ativa) {

            aplicarSemente(adversario, jogador);
        }
    }

    // ========================================
    // TESTE DE BATALHA
    // ========================================

    public static void main(String[] args) {

        try {

            Pokemon jogador =
                PokemonAPI.buscarPokemon("bulbasaur");

            Pokemon adversario =
                PokemonAPI.buscarPokemon("charmander");

            PokemonAPI.carregarGolpesIniciais(jogador);

            PokemonAPI.carregarGolpesIniciais(adversario);

            Batalha batalha = new Batalha(
                jogador, adversario
            );

            // GOLPE DO JOGADOR

            Golpe tackle =
                jogador.getGolpes().get(0);

            // EXECUTAR TURNOS COM IA

            for (int i = 0;
                 i < 3 && batalha.ativa;
                 i++) {

                batalha.executarTurno(tackle);
            }

            // RESULTADO FINAL

            System.out.println("====================");
            System.out.println("RESULTADO FINAL");

            System.out.println(
                jogador.nome + " HP: "
                + jogador.hpAtual + "/" + jogador.hpMaximo
            );

            System.out.println(
                adversario.nome + " HP: "
                + adversario.hpAtual + "/" + adversario.hpMaximo
            );

            System.out.println(
                "Batalha ativa: " + batalha.ativa
            );

            System.out.println(
                "Vitória do jogador: " + batalha.vitoria
            );

            // TESTAR FILA DE MENSAGENS

            System.out.println("====================");
            System.out.println("FILA DE MENSAGENS");

            while (batalha.possuiMensagens()) {

                batalha.avancarMensagem();

                System.out.println(
                    batalha.mensagem
                );
            }

        } catch (Exception e) {

            e.printStackTrace();
        }
    }
}
