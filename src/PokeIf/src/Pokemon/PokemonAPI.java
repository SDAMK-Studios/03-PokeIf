
package Pokemon;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

import javax.imageio.ImageIO;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.JsonElement;

public class PokemonAPI {

    private static final String API_URL =
        "https://pokeapi.co/api/v2/pokemon/";

    private static final HttpClient client =
        HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(10))
            .build();

    // BUSCAR POKÉMON NA API

    public static Pokemon buscarPokemon(String nome)
            throws Exception {

        HttpRequest request = HttpRequest.newBuilder()
            .uri(URI.create(API_URL + nome.toLowerCase()))
            .timeout(Duration.ofSeconds(20))
            .GET()
            .build();

        HttpResponse<String> response = client.send(
            request,
            HttpResponse.BodyHandlers.ofString()
        );

        if (response.statusCode() != 200) {

            throw new Exception(
                "Erro na API: " + response.statusCode()
            );
        }

        JsonObject dados = JsonParser
            .parseString(response.body())
            .getAsJsonObject();

        // INFORMAÇÕES PRINCIPAIS

        int id = dados.get("id").getAsInt();

        String nomePokemon =
            dados.get("name").getAsString();

        String tipo = "";

        for (JsonElement elemento :
                dados.getAsJsonArray("types")) {

            if (!tipo.isEmpty()) {
                tipo += " / ";
            }

            tipo += elemento.getAsJsonObject()
                .getAsJsonObject("type")
                .get("name").getAsString();
        }

        // ATRIBUTOS

        int hp = buscarAtributo(dados, "hp");
        int ataque = buscarAtributo(dados, "attack");
        int defesa = buscarAtributo(dados, "defense");
        int velocidade = buscarAtributo(dados, "speed");

        // CRIAR POKÉMON

        Pokemon pokemon = new Pokemon(
            id,
            nomePokemon,
            tipo,
            hp,
            ataque,
            defesa,
            velocidade
        );

        // CARREGAR SPRITES

        JsonObject sprites =
            dados.getAsJsonObject("sprites");

        if (!sprites.get("front_default").isJsonNull()) {

            pokemon.spriteFrente = ImageIO.read(
                URI.create(
                    sprites.get("front_default")
                        .getAsString()
                ).toURL()
            );
        }

        if (!sprites.get("back_default").isJsonNull()) {

            pokemon.spriteCostas = ImageIO.read(
                URI.create(
                    sprites.get("back_default")
                        .getAsString()
                ).toURL()
            );
        }

        return pokemon;
    }

    // BUSCAR ATRIBUTO ESPECÍFICO

    private static int buscarAtributo(
            JsonObject dados, String atributo) {

        for (JsonElement elemento :
                dados.getAsJsonArray("stats")) {

            JsonObject stat = elemento.getAsJsonObject();

            String nome = stat.getAsJsonObject("stat")
                .get("name").getAsString();

            if (nome.equals(atributo)) {

                return stat.get("base_stat").getAsInt();
            }
        }

        return 0;
    }

    // TESTE DA API



public static void main(String[] args) {

    try {

        EquipePokemon equipe = new EquipePokemon();

        Pokemon inicial = buscarPokemon("charmander");

        equipe.adicionarPokemon(inicial);

        System.out.println("Pokémon inicial escolhido!");

        System.out.println("Nome: " +
            equipe.getPokemonPrincipal().nome);

        System.out.println("Quantidade na equipe: " +
            equipe.getQuantidade());

        System.out.println("Possui Pokémon: " +
            equipe.possuiPokemon());

    } catch (Exception e) {

        e.printStackTrace();
    }
}

}