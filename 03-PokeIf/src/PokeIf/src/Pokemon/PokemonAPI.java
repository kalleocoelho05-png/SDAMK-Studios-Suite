
package Pokemon;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.Random;
import java.util.Collections;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

import java.util.ArrayList;
import java.util.List;

import javax.imageio.ImageIO;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.JsonElement;

public class PokemonAPI {

    private static final String API_URL =
        "https://pokeapi.co/api/v2/pokemon/";
    
 // ========================================
 // SISTEMA DE POKÉMON SELVAGENS
 // ========================================

 private static final String API_ESPECIES =
     "https://pokeapi.co/api/v2/pokemon-species/";

 private static final Random random =
     new Random();

 private static final List<String> especies =
     new ArrayList<>();

    // Compartilhamos só dados de leitura. HP, PP e atributos pertencem a cada partida.
    private static final Map<String, JsonObject> respostas = cacheLimitado(128);
    private static final Map<String, BufferedImage> sprites = cacheLimitado(64);

    private static <T> Map<String, T> cacheLimitado(int limite) {
        return Collections.synchronizedMap(new LinkedHashMap<>(limite, 0.75f, true) {
            @Override
            protected boolean removeEldestEntry(Map.Entry<String, T> entrada) {
                return size() > limite;
            }
        });
    }

    private static final HttpClient client =
        HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(10))
            .build();

    // BUSCAR POKÉMON NA API

    public static Pokemon buscarPokemon(String nome)
            throws Exception {

        JsonObject dados = consultarJSON(API_URL + nome.toLowerCase(Locale.ROOT) + "/");
        return criarPokemon(dados);
    }

    private static Pokemon criarPokemon(JsonObject dados) throws Exception {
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

        JsonObject imagens = dados.getAsJsonObject("sprites");
        pokemon.spriteFrente = buscarSprite(imagens.get("front_default"));
        pokemon.spriteCostas = buscarSprite(imagens.get("back_default"));

        // Uma resposta incompleta não deve eliminar a evolução de uma espécie.
        carregarDadosEvolucao(pokemon, dados.getAsJsonObject("species").get("url").getAsString());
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


 // BUSCAR GOLPE NA POKEAPI

 public static Golpe buscarGolpe(String nome)
         throws Exception {

     JsonObject dados = consultarJSON("https://pokeapi.co/api/v2/move/"
             + nome.toLowerCase(Locale.ROOT) + "/");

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


//========================================
//CARREGAR POKÉMON DO CHEFE
//V7.4.0 - SISTEMA DE CAMPANHA
//========================================

public static Pokemon carregarPokemonChefe(
     Chefe chefe) throws Exception {

 if (chefe == null) {

     throw new IllegalArgumentException(
         "Chefe inválido!"
     );
 }

 // Carrega o Pokémon pela PokéAPI
 Pokemon pokemon = buscarPokemon(
     chefe.pokemonAdversario
 );

 // Define o nível do adversário
 pokemon.definirNivel(
     chefe.nivelAdversario
 );

 // Impede evoluções automáticas do adversário
 pokemon.evolucaoAutomatica = false;

 // Carrega os golpes personalizados
 for (String nomeGolpe :
      chefe.golpesAdversario) {

     Golpe golpe = buscarGolpe(nomeGolpe);

     if (!pokemon.aprenderGolpe(golpe)) {

         throw new Exception(
             "Não foi possível carregar o golpe: "
             + nomeGolpe
         );
     }
 }

 // Verifica se o Pokémon possui golpes
 if (pokemon.getGolpes().isEmpty()) {

     throw new Exception(
         "O Pokémon do chefe está sem golpes!"
     );
 }

 // Recupera HP e PP
 pokemon.recuperarTudo();

 // ====================================
 // INFORMAÇÕES NO CONSOLE
 // ====================================

 System.out.println("====================");
 System.out.println("POKEMON DO CHEFE");
 System.out.println("====================");

 System.out.println("Chefe: " + chefe.nome);

 System.out.println("Pokemon: " + pokemon.nome);

 System.out.println("Tipo: " + pokemon.tipo);

 System.out.println("Nivel: " + pokemon.nivel);

 System.out.println(
     "HP: " + pokemon.hpAtual
     + "/" + pokemon.hpMaximo
 );

 System.out.println("Ataque: " + pokemon.ataque);

 System.out.println("Defesa: " + pokemon.defesa);

 System.out.println(
     "Velocidade: " + pokemon.velocidade
 );

 System.out.println("====================");
 System.out.println("GOLPES");
 System.out.println("====================");

 for (Golpe golpe : pokemon.getGolpes()) {

     System.out.println(
         golpe.nome + " | PP: "
         + golpe.ppAtual + "/" + golpe.ppMaximo
     );
 }

 return pokemon;
}


//========================================
//CARREGAR SEGUNDO POKÉMON DO CHEFE
//V7.5.0 - SISTEMA DE EQUIPES
//========================================

public static Pokemon carregarSegundoPokemonChefe(
     Chefe chefe) throws Exception {

 if (chefe == null) {

     throw new IllegalArgumentException(
         "Chefe invalido!"
     );
 }

 if (!chefe.possuiSegundoPokemon()) {

     throw new IllegalArgumentException(
         "O chefe nao possui segundo Pokemon!"
     );
 }

 // Buscar Pokémon na API

 Pokemon pokemon = buscarPokemon(
     chefe.segundoPokemonAdversario
 );

 // Definir nível

 pokemon.definirNivel(
     chefe.segundoNivelAdversario
 );

 // Impedir evolução automática

 pokemon.evolucaoAutomatica = false;

 // Carregar golpes personalizados

 for (String nomeGolpe :
      chefe.segundosGolpesAdversario) {

     Golpe golpe = buscarGolpe(nomeGolpe);

     if (!pokemon.aprenderGolpe(golpe)) {

         throw new Exception(
             "Erro ao carregar golpe: "
             + nomeGolpe
         );
     }
 }

 // Verificar golpes

 if (pokemon.getGolpes().isEmpty()) {

     throw new Exception(
         "Segundo Pokemon sem golpes!"
     );
 }

 // Recuperar HP e PP

 pokemon.recuperarTudo();

 pokemon.resetarStatusBatalha();

 // Informações no console

 System.out.println("====================");
 System.out.println("SEGUNDO POKEMON DO CHEFE");
 System.out.println("====================");

 System.out.println("Chefe: " + chefe.nome);

 System.out.println("Pokemon: " + pokemon.nome);

 System.out.println("Tipo: " + pokemon.tipo);

 System.out.println("Nivel: " + pokemon.nivel);

 System.out.println(
     "HP: " + pokemon.hpAtual
     + "/" + pokemon.hpMaximo
 );

 for (Golpe golpe : pokemon.getGolpes()) {

     System.out.println(
         golpe.nome + " | PP: "
         + golpe.ppAtual + "/"
         + golpe.ppMaximo
     );
 }

 System.out.println("====================");

 return pokemon;
}

//========================================
//CARREGAR EQUIPE COMPLETA DO CHEFE
//========================================

public static List<Pokemon> carregarEquipeChefe(
     Chefe chefe) throws Exception {

 if (chefe == null) {

     throw new IllegalArgumentException(
         "Chefe invalido!"
     );
 }

 List<Pokemon> equipe = new ArrayList<>();

 equipe.add(carregarPokemonChefe(chefe));

 if (chefe.possuiSegundoPokemon()) {

     equipe.add(
         carregarSegundoPokemonChefe(chefe)
     );
 }

 System.out.println(
     "Equipe adversaria carregada: "
     + equipe.size() + " Pokemons"
 );

 return equipe;
}



//========================================
// CONSULTAS À POKÉAPI
//========================================

    private static byte[] baixar(String url) throws IOException, InterruptedException {
        HttpRequest pedido = HttpRequest.newBuilder(URI.create(url))
                .timeout(Duration.ofSeconds(12)).build();
        HttpResponse<byte[]> resposta = client.send(pedido, HttpResponse.BodyHandlers.ofByteArray());
        if (resposta.statusCode() != 200) {
            throw new IOException("HTTP " + resposta.statusCode() + " ao consultar " + url);
        }
        return resposta.body();
    }

    private static JsonObject consultarJSON(String url) throws IOException, InterruptedException {
        JsonObject dados = respostas.get(url);
        if (dados == null) {
            String json = new String(baixar(url), java.nio.charset.StandardCharsets.UTF_8);
            dados = JsonParser.parseString(json).getAsJsonObject();
            respostas.put(url, dados);
        }
        return dados;
    }

    private static BufferedImage buscarSprite(JsonElement endereco) throws InterruptedException {
        if (endereco == null || endereco.isJsonNull()) return null;
        String url = endereco.getAsString();
        BufferedImage imagem = sprites.get(url);
        if (imagem == null) {
            try {
                imagem = ImageIO.read(new ByteArrayInputStream(baixar(url)));
                if (imagem != null) sprites.put(url, imagem);
            } catch (IOException e) {
                // A falha de uma imagem opcional não impede o carregamento da equipe.
                System.err.println("Sprite indisponível: " + e.getMessage());
            }
        }
        return imagem;
    }

//========================================
//CARREGAR DADOS DE EVOLUÇÃO
//V7.5.0 - EVOLUÇÃO UNIVERSAL
//========================================

public static void carregarDadosEvolucao(
     Pokemon pokemon,
     String urlEspecie) throws Exception {

 // Buscar informações da espécie

 JsonObject especie = consultarJSON(urlEspecie);

 String nomeEspecie =
     especie.get("name").getAsString();

 // Buscar endereço da cadeia evolutiva

 JsonElement cadeiaElemento =
     especie.get("evolution_chain");

 if (cadeiaElemento == null ||
     cadeiaElemento.isJsonNull()) {

     pokemon.configurarEvolucao(null, 0);

     return;
 }

 String urlCadeia = cadeiaElemento
     .getAsJsonObject()
     .get("url")
     .getAsString();

 // Consultar cadeia evolutiva

 JsonObject dadosCadeia =
     consultarJSON(urlCadeia);

 JsonObject cadeia =
     dadosCadeia.getAsJsonObject("chain");

 // Procurar Pokémon na cadeia

 boolean encontrado = buscarEvolucaoNaCadeia(
     pokemon,
     nomeEspecie,
     cadeia,
     0
 );

 if (!encontrado) {

     throw new Exception(
         "Especie nao encontrada na cadeia: "
         + nomeEspecie
     );
 }

 // Informações no console

 System.out.println("====================");
 System.out.println("DADOS DE EVOLUCAO");
 System.out.println("====================");

 System.out.println(
     "Pokemon: " + pokemon.nome
 );

 if (pokemon.possuiEvolucao()) {

     System.out.println(
         "Proxima evolucao: "
         + pokemon.getProximaEvolucao()
     );

     System.out.println(
         "Nivel necessario: "
         + pokemon.getNivelEvolucao()
     );

 } else {

     System.out.println(
         "Pokemon sem proxima evolucao."
     );
 }

 System.out.println("====================");
}



//========================================
//BUSCAR POKÉMON NA CADEIA EVOLUTIVA
//========================================

private static boolean buscarEvolucaoNaCadeia(
     Pokemon pokemon,
     String nomeEspecie,
     JsonObject cadeia,
     int estagio) throws Exception {

 String nomeAtual = cadeia
     .getAsJsonObject("species")
     .get("name")
     .getAsString();

 // Verificar se encontrou a espécie

 if (nomeAtual.equalsIgnoreCase(nomeEspecie)) {

     // Verificar se existe próxima evolução

     if (cadeia.getAsJsonArray("evolves_to")
             .isEmpty()) {

         pokemon.configurarEvolucao(null, 0);

         return true;
     }

     // Selecionar próxima evolução

     JsonObject proxima = cadeia
         .getAsJsonArray("evolves_to")
         .get(0)
         .getAsJsonObject();

     String urlProximaEspecie = proxima
         .getAsJsonObject("species")
         .get("url")
         .getAsString();

     // Buscar variedade padrão do Pokémon

     JsonObject proximaEspecie =
         consultarJSON(urlProximaEspecie);

     String nomeEvolucao = null;

     for (JsonElement elemento :
             proximaEspecie.getAsJsonArray("varieties")) {

         JsonObject variedade =
             elemento.getAsJsonObject();

         if (variedade.get("is_default")
                 .getAsBoolean()) {

             nomeEvolucao = variedade
                 .getAsJsonObject("pokemon")
                 .get("name")
                 .getAsString();

             break;
         }
     }

     if (nomeEvolucao == null) {

         throw new Exception(
             "Variedade padrao nao encontrada!"
         );
     }

     // Definir nível personalizado do PokéIF

     int nivelNecessario = estagio == 0
         ? Pokemon.NIVEL_PRIMEIRA_EVOLUCAO
         : Pokemon.NIVEL_SEGUNDA_EVOLUCAO;

     pokemon.configurarEvolucao(
         nomeEvolucao,
         nivelNecessario
     );

     return true;
 }

 // Continuar procurando na cadeia

 for (JsonElement elemento :
         cadeia.getAsJsonArray("evolves_to")) {

     boolean encontrado = buscarEvolucaoNaCadeia(
         pokemon,
         nomeEspecie,
         elemento.getAsJsonObject(),
         estagio + 1
     );

     if (encontrado) {

         return true;
     }
 }

 return false;
}


//========================================
//CARREGAR LISTA DE ESPÉCIES
//========================================

private static synchronized void carregarListaEspecies()
     throws Exception {

 if (!especies.isEmpty()) {

     return;
 }

 String url = API_ESPECIES + "?limit=200";

 List<String> lista = new ArrayList<>();

 while (url != null) {

     JsonObject dados = consultarJSON(url);

     for (JsonElement elemento :
             dados.getAsJsonArray("results")) {

         lista.add(
             elemento.getAsJsonObject()
                 .get("url")
                 .getAsString()
         );
     }

     JsonElement proxima = dados.get("next");

     url = proxima == null ||
           proxima.isJsonNull()
         ? null
         : proxima.getAsString();
 }

 especies.addAll(lista);

 System.out.println(
     "Especies disponiveis: " + especies.size()
 );
}

//========================================
//CLASSIFICAR RARIDADE DO POKÉMON
//========================================

private static RaridadePokemon classificarRaridade(
     JsonObject especie,
     JsonObject dadosPokemon) {

 // LENDÁRIOS E MÍTICOS

 if (especie.get("is_legendary").getAsBoolean() ||
     especie.get("is_mythical").getAsBoolean()) {

     return RaridadePokemon.LENDARIO;
 }

 // SOMAR OS SEIS ATRIBUTOS BASE

 int total = 0;

 for (JsonElement elemento :
         dadosPokemon.getAsJsonArray("stats")) {

     total += elemento.getAsJsonObject()
         .get("base_stat")
         .getAsInt();
 }

 // CLASSIFICAR

 if (total <= 300) {

     return RaridadePokemon.COMUM;

 } else if (total <= 400) {

     return RaridadePokemon.INCOMUM;

 } else if (total <= 500) {

     return RaridadePokemon.RARO;

 } else {

     return RaridadePokemon.MUITO_RARO;
 }
}



//========================================
//CARREGAR GOLPES SELVAGENS
//========================================

public static void carregarGolpesSelvagens(
     Pokemon pokemon) throws Exception {

 JsonObject dados = consultarJSON(
     API_URL + pokemon.nome + "/"
 );

 List<String> golpesDisponiveis =
     new ArrayList<>();

 // PROCURAR GOLPES APRENDIDOS POR NÍVEL

 for (JsonElement elemento :
         dados.getAsJsonArray("moves")) {

     JsonObject movimento =
         elemento.getAsJsonObject();

     String nomeGolpe = movimento
         .getAsJsonObject("move")
         .get("name")
         .getAsString();

     for (JsonElement detalhe :
             movimento.getAsJsonArray(
                 "version_group_details")) {

         JsonObject versao =
             detalhe.getAsJsonObject();

         String metodo = versao
             .getAsJsonObject("move_learn_method")
             .get("name")
             .getAsString();

         int nivelNecessario = versao
             .get("level_learned_at")
             .getAsInt();

         if (metodo.equals("level-up") &&
             nivelNecessario <= pokemon.nivel) {

             golpesDisponiveis.add(nomeGolpe);

             break;
         }
     }
 }

 // EMBARALHAR GOLPES

 Collections.shuffle(
     golpesDisponiveis, random
 );

 List<Golpe> golpesSuporte =
     new ArrayList<>();

 // PRIORIZAR GOLPES QUE CAUSAM DANO

 for (String nome : golpesDisponiveis) {

     if (pokemon.getGolpes().size() >= 4) {

         break;
     }

     Golpe golpe = buscarGolpe(nome);

     if (golpe.ppMaximo <= 0) {

         continue;
     }

     if (golpe.poder > 0) {

         pokemon.aprenderGolpe(golpe);

     } else {

         golpesSuporte.add(golpe);
     }
 }

 // GARANTIR PELO MENOS UM GOLPE DE DANO

 if (pokemon.getGolpes().isEmpty()) {

     pokemon.aprenderGolpe(
         buscarGolpe("tackle")
     );
 }

 // COMPLETAR COM GOLPES DE SUPORTE

 for (Golpe golpe : golpesSuporte) {

     if (pokemon.getGolpes().size() >= 4) {

         break;
     }

     pokemon.aprenderGolpe(golpe);
 }
}



//========================================
//CARREGAR POKÉMON SELVAGEM
//========================================

public static Pokemon carregarPokemonSelvagem(
     RaridadePokemon raridade,
     int nivel) throws Exception {

 carregarListaEspecies();

 // Embaralhar espécies sem alterar a lista original

 List<String> candidatos =
     new ArrayList<>(especies);

 Collections.shuffle(candidatos, random);

 int tentativas = 0;

 for (String urlEspecie : candidatos) {

     // Limitar consultas por encontro

     if (++tentativas > 80) {

         break;
     }

     JsonObject especie =
         consultarJSON(urlEspecie);

     boolean lendario =
         especie.get("is_legendary").getAsBoolean()
         || especie.get("is_mythical").getAsBoolean();

     // Evitar consultas desnecessárias

     if (lendario !=
         (raridade == RaridadePokemon.LENDARIO)) {

         continue;
     }

     String urlPokemon = null;

     // BUSCAR VARIEDADE PADRÃO

     for (JsonElement elemento :
             especie.getAsJsonArray("varieties")) {

         JsonObject variedade =
             elemento.getAsJsonObject();

         if (variedade.get("is_default")
                 .getAsBoolean()) {

             urlPokemon = variedade
                 .getAsJsonObject("pokemon")
                 .get("url")
                 .getAsString();

             break;
         }
     }

     if (urlPokemon == null) {

         continue;
     }

     JsonObject dadosPokemon =
         consultarJSON(urlPokemon);

     // VERIFICAR RARIDADE

     RaridadePokemon raridadeEncontrada =
         classificarRaridade(
             especie, dadosPokemon
         );

     if (raridadeEncontrada != raridade) {

         continue;
     }

     // VERIFICAR SPRITES

     JsonObject sprites =
         dadosPokemon.getAsJsonObject("sprites");

     if (sprites.get("front_default").isJsonNull() ||
         sprites.get("back_default").isJsonNull()) {

         continue;
     }

     // CARREGAR POKÉMON

     Pokemon pokemon = criarPokemon(dadosPokemon);

     pokemon.definirRaridade(raridade);

     pokemon.definirNivel(nivel);

     pokemon.evolucaoAutomatica = false;

     carregarGolpesSelvagens(pokemon);

     pokemon.recuperarTudo();

     pokemon.resetarStatusBatalha();

     // INFORMAÇÕES NO CONSOLE

     System.out.println("====================");
     System.out.println("POKEMON SELVAGEM");
     System.out.println("====================");

     System.out.println("Nome: " + pokemon.nome);

     
     System.out.println(
    		    "Raridade: " + pokemon.getRaridade()
    		);

     System.out.println("Nivel: " + pokemon.nivel);

     System.out.println("Tipo: " + pokemon.tipo);

     System.out.println("HP: " + pokemon.hpMaximo);

     System.out.println("====================");
     System.out.println("GOLPES");
     System.out.println("====================");

     for (Golpe golpe : pokemon.getGolpes()) {

         System.out.println(
             golpe.nome + " | PP: "
             + golpe.ppAtual + "/"
             + golpe.ppMaximo
         );
     }

     System.out.println("====================");

     return pokemon;
 }

 throw new Exception(
     "Nao foi encontrado Pokemon disponivel da raridade "
     + raridade
 );
}

}
