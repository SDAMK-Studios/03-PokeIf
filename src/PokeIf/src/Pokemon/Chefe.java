
package Pokemon;

public class Chefe {

    // ========================================
    // 1. INFORMAÇÕES DO CHEFE
    // ========================================

    public final String nome;

    public final int ordem;

    public final int nivelRecompensa;

    public final String pastaSprites;

    // ========================================
    // 2. CONTROLE DA CAMPANHA
    // ========================================

    // Indica se o chefe já foi derrotado
    public boolean derrotado = false;

    // ========================================
    // 3. POKÉMON ADVERSÁRIO
    // ========================================

    // Nome utilizado para consultar a PokéAPI
    public String pokemonAdversario;

    // Nível do Pokémon adversário
    public int nivelAdversario;
    
	    
	// Golpes do Pokémon adversário
    public String[] golpesAdversario = new String[0];

    // ========================================
    // 4. SISTEMA DE DIÁLOGOS
    // ========================================

    // Mensagem antes da batalha
    public String dialogoInicial;

    // Mensagem após a vitória do jogador
    public String dialogoVitoria;

    // Mensagem caso o jogador perca
    public String dialogoDerrota;

    // Mensagem caso o chefe esteja bloqueado
    public String dialogoBloqueado;

    // ========================================
    // 5. CONSTRUTOR
    // ========================================

    public Chefe(String nome,
                 int ordem,
                 int nivelRecompensa,
                 String pastaSprites) {

        this.nome = nome;
        this.ordem = ordem;
        this.nivelRecompensa = nivelRecompensa;
        this.pastaSprites = pastaSprites;

        // Configurações iniciais
        pokemonAdversario = "bulbasaur";

        nivelAdversario = 5;

        // Diálogos padrões
        dialogoInicial =
            "Vamos iniciar uma batalha Pokémon!";

        dialogoVitoria =
            "Parabéns, Felipe! Você me derrotou!";

        dialogoDerrota =
            "Continue treinando e tente novamente!";

        dialogoBloqueado =
            "Você precisa derrotar o chefe anterior!";
    }

    // ========================================
    // 6. CONFIGURAR POKÉMON ADVERSÁRIO
    // ========================================

    public void definirPokemon(String pokemon,
                               int nivel) {

        this.pokemonAdversario = pokemon;

        this.nivelAdversario =
            Math.max(1, Math.min(100, nivel));
    }
    
    
	 // ========================================
	 // CONFIGURAR GOLPES DO ADVERSÁRIO
	 // ========================================
	
	 public void definirGolpes(String... golpes) {
	
	     if (golpes.length > 4) {
	
	         throw new IllegalArgumentException(
	             "Um Pokémon pode possuir até quatro golpes!"
	         );
	     }
	
	     this.golpesAdversario = golpes.clone();
	 }

    // ========================================
    // 7. CONFIGURAR DIÁLOGOS
    // ========================================

    public void definirDialogos(
            String inicial,
            String vitoria,
            String derrota,
            String bloqueado) {

        this.dialogoInicial = inicial;

        this.dialogoVitoria = vitoria;

        this.dialogoDerrota = derrota;

        this.dialogoBloqueado = bloqueado;
    }

    // ========================================
    // 8. REGISTRAR VITÓRIA
    // ========================================

    public void registrarVitoria() {

        // Evita registrar a mesma vitória duas vezes
        if (derrotado) {

            return;
        }

        derrotado = true;

        System.out.println(
            nome + " foi derrotado!"
        );
    }

    // ========================================
    // 9. VERIFICAR SE FOI DERROTADO
    // ========================================

    public boolean foiDerrotado() {

        return derrotado;
    }
}
