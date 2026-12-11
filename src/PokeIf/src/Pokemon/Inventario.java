
package Pokemon;

public class Inventario {

    // ========================================
    // CONFIGURAÇÕES INICIAIS
    // ========================================

    public static final int POKEBOLAS_INICIAIS = 5;

    private int pokebolas;

    // ========================================
    // CONSTRUTOR
    // ========================================

    public Inventario() {

        pokebolas = POKEBOLAS_INICIAIS;
    }

    // ========================================
    // CONSULTAR QUANTIDADE
    // ========================================

    public int getPokebolas() {

        return pokebolas;
    }

    // ========================================
    // VERIFICAR DISPONIBILIDADE
    // ========================================

    public boolean possuiPokebolas() {

        return pokebolas > 0;
    }

    // ========================================
    // UTILIZAR POKÉBOLA
    // ========================================

    public boolean usarPokebola() {

        if (!possuiPokebolas()) {

            System.out.println(
                "Voce nao possui Pokebolas!"
            );

            return false;
        }

        pokebolas--;

        System.out.println(
            "Pokebola utilizada!"
        );

        System.out.println(
            "Pokebolas restantes: " + pokebolas
        );

        return true;
    }

    // ========================================
    // ADICIONAR POKÉBOLAS
    // ========================================

    public void adicionarPokebolas(int quantidade) {

        if (quantidade <= 0) {

            return;
        }

        pokebolas += quantidade;

        System.out.println(
            quantidade + " Pokebolas recebidas!"
        );
    }

    // ========================================
    // REINICIAR INVENTÁRIO
    // ========================================

    public void reiniciar() {

        pokebolas = POKEBOLAS_INICIAIS;
    }
    

public static void main(String[] args) {

    Inventario inventario = new Inventario();

    System.out.println(
        "Quantidade inicial: "
        + inventario.getPokebolas()
    );

    // Tentar utilizar seis Pokébolas

    for (int i = 0; i < 6; i++) {

        inventario.usarPokebola();
    }

    // Adicionar duas Pokébolas

    inventario.adicionarPokebolas(2);

    System.out.println(
        "Quantidade atual: "
        + inventario.getPokebolas()
    );

    // Reiniciar inventário

    inventario.reiniciar();

    System.out.println(
        "Quantidade apos reiniciar: "
        + inventario.getPokebolas()
    );
}

}
