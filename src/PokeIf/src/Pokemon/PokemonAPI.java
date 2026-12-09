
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


 // BUSCAR GOLPE NA POKEAPI

 public static Golpe buscarGolpe(String nome)
         throws Exception {

     HttpRequest request = HttpRequest.newBuilder()
         .uri(URI.create(
             "https://pokeapi.co/api/v2/move/"
             + nome.toLowerCase()
         ))
         .timeout(Duration.ofSeconds(20))
         .GET()
         .build();

     HttpResponse<String> response = client.send(
         request,
         HttpResponse.BodyHandlers.ofString()
     );

     if (response.statusCode() != 200) {

         throw new Exception(
             "Erro ao carregar golpe: " + nome
         );
     }

     JsonObject dados = JsonParser
         .parseString(response.body())
         .getAsJsonObject();

     int id = dados.get("id").getAsInt();

     String nomeGolpe = dados.get("name").getAsString();

     String tipo = dados.getAsJsonObject("type")
         .get("name").getAsString();

     String categoria = dados
         .getAsJsonObject("damage_class")
         .get("name").getAsString();

     int poder = dados.get("power").isJsonNull()
         ? 0
         : dados.get("power").getAsInt();

     int precisao = dados.get("accuracy").isJsonNull()
         ? 100
         : dados.get("accuracy").getAsInt();

     int pp = dados.get("pp").isJsonNull()
         ? 0
         : dados.get("pp").getAsInt();

     return new Golpe(
         id,
         nomeGolpe,
         tipo,
         categoria,
         poder,
         precisao,
         pp
     );
 }


//CARREGAR GOLPES INICIAIS

public static void carregarGolpesIniciais(Pokemon pokemon)
      throws Exception {

  String[] golpes;

  switch (pokemon.nome.toLowerCase()) {

      case "bulbasaur":

          golpes = new String[] {
              "tackle",
              "growl",
              "vine-whip",
              "leech-seed"
          };

          break;

      case "charmander":

          golpes = new String[] {
              "scratch",
              "growl",
              "ember",
              "smokescreen"
          };

          break;

      case "squirtle":

          golpes = new String[] {
              "tackle",
              "tail-whip",
              "water-gun",
              "withdraw"
          };

          break;

      default:

          return;
  }

  for (String nomeGolpe : golpes) {

      Golpe golpe = buscarGolpe(nomeGolpe);

      pokemon.aprenderGolpe(golpe);
  }
}


//TESTAR POKÉMON COM GOLPES

public static void main(String[] args) {

 try {

     Pokemon pokemon = buscarPokemon("charmander");

     carregarGolpesIniciais(pokemon);

     System.out.println("Pokémon: " + pokemon.nome);

     System.out.println("Quantidade de golpes: "
         + pokemon.getGolpes().size());

     for (Golpe golpe : pokemon.getGolpes()) {

         System.out.println("====================");
         System.out.println("ID: " + golpe.id);
         System.out.println("Golpe: " + golpe.nome);
         System.out.println("Tipo: " + golpe.tipo);
         System.out.println("Categoria: " + golpe.categoria);
         System.out.println("Poder: " + golpe.poder);
         System.out.println("Precisão: " + golpe.precisao);
         System.out.println("PP: " + golpe.ppAtual
             + "/" + golpe.ppMaximo);
     }

 } catch (Exception e) {

     e.printStackTrace();
 }
}


}
