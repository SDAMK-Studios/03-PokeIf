
package Pokemon;

public class Evolucao {

    // VERIFICAR SE PODE EVOLUIR

    public static String verificarEvolucao(Pokemon pokemon) {

        switch (pokemon.nome.toLowerCase()) {

            case "bulbasaur":

                if (pokemon.nivel >= 16) {
                    return "ivysaur";
                }

                break;

            case "ivysaur":

                if (pokemon.nivel >= 36) {
                    return "venusaur";
                }

                break;

            case "charmander":

                if (pokemon.nivel >= 16) {
                    return "charmeleon";
                }

                break;

            case "charmeleon":

                if (pokemon.nivel >= 36) {
                    return "charizard";
                }

                break;

            case "squirtle":

                if (pokemon.nivel >= 16) {
                    return "wartortle";
                }

                break;

            case "wartortle":

                if (pokemon.nivel >= 36) {
                    return "blastoise";
                }

                break;
        }

        return null;
    }

    // REALIZAR EVOLUÇÃO

    public static boolean evoluir(Pokemon pokemon)
            throws Exception {

        String proximaForma = verificarEvolucao(pokemon);

        if (proximaForma == null) {
            return false;
        }

        // BUSCAR EVOLUÇÃO NA POKEAPI

        Pokemon evoluido =
            PokemonAPI.buscarPokemon(proximaForma);

        String nomeAnterior = pokemon.nome;

        // ATUALIZAR INFORMAÇÕES

        pokemon.id = evoluido.id;
        pokemon.nome = evoluido.nome;
        pokemon.tipo = evoluido.tipo;

        // ATUALIZAR ATRIBUTOS BASE

        pokemon.hpBase = evoluido.hpBase;
        pokemon.ataqueBase = evoluido.ataqueBase;
        pokemon.defesaBase = evoluido.defesaBase;
        pokemon.velocidadeBase = evoluido.velocidadeBase;

        // ATUALIZAR SPRITES

        pokemon.spriteFrente = evoluido.spriteFrente;
        pokemon.spriteCostas = evoluido.spriteCostas;

        // RECALCULAR ATRIBUTOS

        pokemon.calcularAtributos();

        // MENSAGEM DE EVOLUÇÃO

        System.out.println("====================");

        System.out.println(
            nomeAnterior + " evoluiu para " + pokemon.nome + "!"
        );

        System.out.println("====================");

        return true;
    }
}
