
package Pokemon;

import java.util.ArrayList;
import java.util.List;

public class EquipePokemon {

    private List<Pokemon> equipe = new ArrayList<>();

    public static final int LIMITE_EQUIPE = 6;

    // ADICIONAR POKÉMON

    public boolean adicionarPokemon(Pokemon pokemon) {

        if (pokemon == null) {
            return false;
        }

        if (equipe.size() >= LIMITE_EQUIPE) {

            System.out.println("Equipe cheia!");

            return false;
        }

        equipe.add(pokemon);

        return true;
    }

    // BUSCAR POKÉMON PRINCIPAL

    public Pokemon getPokemonPrincipal() {

        if (equipe.isEmpty()) {
            return null;
        }

        return equipe.get(0);
    }

    // RETORNAR EQUIPE

    public List<Pokemon> getEquipe() {

        return List.copyOf(equipe);
    }

    // QUANTIDADE DE POKÉMON

    public int getQuantidade() {

        return equipe.size();
    }

    // VERIFICAR SE POSSUI POKÉMON

    public boolean possuiPokemon() {

        return !equipe.isEmpty();
    }
}
