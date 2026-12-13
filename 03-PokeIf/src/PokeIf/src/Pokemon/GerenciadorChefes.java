
package Pokemon;

import java.util.ArrayList;
import java.util.List;

public class GerenciadorChefes {

    // ========================================
    // 1. LISTA DOS CHEFES
    // ========================================

    private final List<Chefe> chefes =
        new ArrayList<>();
    
    // Chefe secreto da campanha

    private Chefe wilson;
    

    // ========================================
    // 2. CONSTRUTOR
    // ========================================

    public GerenciadorChefes() {

        cadastrarChefes();

        cadastrarWilson();
    }

    // ========================================
    // 3. CADASTRAR OS QUATRO CHEFES
    // ========================================

    private void cadastrarChefes() {

        // ====================================
        // CHEFE 01 - IGOR PAIN
        // Professor de Biologia
        // Tipo Planta
        // ====================================

        Chefe igor = new Chefe(
            "Igor Pain",
            1,
            16,
            "/bosses/igorpainp/"
        );

        igor.definirPokemon(
            "ivysaur",
            3
        );

        igor.definirGolpes(
            "tackle",
            "growl",
            "vine-whip",
            "leech-seed"
        );
        
        
     // Segundo Pokémon de Igor Pain

        igor.definirSegundoPokemon(
            "pidgey",
            5
        );

        igor.definirSegundosGolpes(
            "tackle",
            "gust",
            "quick-attack",
            "sand-attack"
        );

		
		igor.definirDialogos(
		
		    // Antes da batalha
		    "Felipe! Está atrasado novamente?\n"
		    + "Para conseguir a senha da catraca, "
		    + "você precisa me vencer!\n"
		    + "Pressione E para iniciar a batalha!",
		
		    // Após a vitória
		    "Parabéns, Felipe! Você me derrotou!\n"
            + Campanha.LEMBRETE_CATRACA + "\n"
		    + "Recuperei o HP e o PP do seu Pokémon.\n"
		    + "Agora procure Godtheus após as catracas!",
		
		    // Após a derrota
		    "Você não conseguiu superar o primeiro desafio.\n"
		    + "Reinicie a campanha para tentar novamente!",
		
		    // Chefe bloqueado
		    "Prepare seu Pokémon antes da batalha!"
		);


        chefes.add(igor);

        // ====================================
        // CHEFE 02 - GODTHEUS
        // Tipo Elétrico
        // ====================================

        Chefe godtheus = new Chefe(
            "Godtheus",
            2,
            25,
            "/bosses/godtheus/"
        );

        godtheus.definirPokemon(
            "electabuzz",
            12
        );

        godtheus.definirGolpes(
            "quick-attack",
            "thunder-punch",
            "shock-wave",
            "swift"
        );
        
        
     // Segundo Pokémon de Godtheus

        godtheus.definirSegundoPokemon(
            "pikachu",
            14
        );

        godtheus.definirSegundosGolpes(
            "thunder-shock",
            "quick-attack",
            "electro-ball",
            "tail-whip"
        );

        godtheus.definirDialogos(

            // Antes da batalha
            "Então você conseguiu derrotar Igor Pain?\n"
            + "Vamos descobrir se está preparado "
            + "para o próximo desafio!\n"
            + "Prepare-se para uma batalha eletrizante!",

            // Após a vitória
            "Excelente trabalho, Felipe!\n"
            + "A partir de agora, posso recuperar "
            + "seus Pokémon gratuitamente.\n"
            + "Procure Tho+ no corredor!",

            // Após a derrota
            "Ainda não foi dessa vez, Felipe!\n"
            + "Tente novamente quando estiver preparado.",

            // Chefe bloqueado
            "Primeiro você precisa derrotar Igor Pain!"
        );

        chefes.add(godtheus);

        // ====================================
        // CHEFE 03 - THO+
        // Tipo Psíquico
        // ====================================

        Chefe thomas = new Chefe(
            "Tho+",
            3,
            36,
            "/bosses/tho+/"
        );

        thomas.definirPokemon(
            "kadabra",
            22
        );

        thomas.definirGolpes(
            "confusion",
            "psybeam",
            "psycho-cut",
            "swift"
        );
        
     // Segundo Pokémon de Tho+

        thomas.definirSegundoPokemon(
            "hypno",
            24
        );

        thomas.definirSegundosGolpes(
            "confusion",
            "psybeam",
            "psychic",
            "headbutt"
        );
        

        thomas.definirDialogos(

            // Antes da batalha
            "Felipe! Parece que você está atrasado.\n"
            + "Para avançar pelo corredor, precisará "
            + "demonstrar sua inteligência em batalha.\n"
            + "Vamos testar sua estratégia!",

            // Após a vitória
            "Impressionante, Felipe!\n"
            + "Você demonstrou uma excelente estratégia.\n"
            + "Pode avançar. Oger está esperando por você!",

            // Após a derrota
            "A força nem sempre é suficiente.\n"
            + "Repense sua estratégia e tente novamente!",

            // Chefe bloqueado
            "Você precisa derrotar Godtheus primeiro!"
        );

        chefes.add(thomas);

        // ====================================
        // CHEFE 04 - OGER
        // Tipo Sombrio
        // Chefe final da campanha
        // ====================================

        Chefe oger = new Chefe(
            "Oger",
            4,
            50,
            "/bosses/oger/"
        );

        oger.definirPokemon(
            "umbreon",
            32
        );

        oger.definirGolpes(
            "bite",
            "quick-attack",
            "feint-attack",
            "shadow-ball"
        );
        
        
     // Segundo Pokémon de Oger

        oger.definirSegundoPokemon(
            "absol",
            34
        );

        oger.definirSegundosGolpes(
            "bite",
            "slash",
            "night-slash",
            "quick-attack"
        );

        oger.definirDialogos(

            // Antes da batalha
            "Felipe! Finalmente chegou!\n"
            + "Você enfrentou todos os outros professores.\n"
            + "Mas ainda falta superar o último desafio!",

         // Após a vitória

            "Parabéns, Felipe! Você conseguiu!\n"
            + "Chegou a hora da aula!\n"
            + "Entre na sala e vá se sentar!",

            // Após a derrota
            "Você chegou longe, Felipe!\n"
            + "Não desista agora. Tente novamente!",

            // Chefe bloqueado
            "Primeiro você precisa derrotar Tho+!"
        );

        chefes.add(oger);

        System.out.println(
            "Chefes da campanha configurados: "
            + chefes.size()
        );
        
        System.out.println("====================");
        System.out.println("EQUIPES DOS CHEFES");
        System.out.println("====================");

        for (Chefe chefe : chefes) {

            System.out.println(
                chefe.nome + ": "
                + chefe.getQuantidadePokemon()
                + " Pokemons"
            );

            System.out.println(
                "1 - " + chefe.pokemonAdversario
                + " | Nv. " + chefe.nivelAdversario
            );

            if (chefe.possuiSegundoPokemon()) {

                System.out.println(
                    "2 - " + chefe.segundoPokemonAdversario
                    + " | Nv. " + chefe.segundoNivelAdversario
                );
            }

            System.out.println("--------------------");
        }
    }

    // ========================================
    // 4. RETORNAR TODOS OS CHEFES
    // ========================================

    public List<Chefe> getChefes() {

        return List.copyOf(chefes);
    }

    // ========================================
    // 5. BUSCAR CHEFE PELO NOME
    // ========================================

    public Chefe buscarChefe(String nome) {

        for (Chefe chefe : chefes) {

            if (chefe.nome.equalsIgnoreCase(nome)) {

                return chefe;
            }
        }

        return null;
    }

    // ========================================
    // 6. RETORNAR PRÓXIMO CHEFE
    // ========================================

    public Chefe getProximoChefe() {

        for (Chefe chefe : chefes) {

            if (!chefe.foiDerrotado()) {

                return chefe;
            }
        }

        return null;
    }

    // ========================================
    // 7. VERIFICAR SE PODE ENFRENTAR
    // ========================================

    public boolean podeEnfrentar(Chefe chefe) {

        return chefe != null &&
               chefe == getProximoChefe();
    }

    // ========================================
    // 8. REGISTRAR VITÓRIA
    // ========================================

    public void registrarVitoria(Chefe chefe) {

        if (podeEnfrentar(chefe)) {

            chefe.registrarVitoria();
        }
    }

    // ========================================
    // 9. QUANTIDADE DE CHEFES DERROTADOS
    // ========================================

    public int getQuantidadeDerrotados() {

        int quantidade = 0;

        for (Chefe chefe : chefes) {

            if (chefe.foiDerrotado()) {

                quantidade++;
            }
        }

        return quantidade;
    }

    // ========================================
    // 10. VERIFICAR CAMPANHA CONCLUÍDA
    // ========================================

    public boolean todosDerrotados() {

        return getQuantidadeDerrotados()
               == chefes.size();
    }
    

 // ========================================
 // 11. CONFIGURAR IGOR PAIN ADAPTÁVEL
 // V7.5.0
 // ========================================

 public void configurarIgorAdaptavel(Pokemon inicial) {

     if (inicial == null) {

         return;
     }

     Chefe igor = buscarChefe("Igor Pain");

     if (igor == null || igor.foiDerrotado()) {

         return;
     }

     // ====================================
     // 11.1 - IDENTIFICAR INICIAL DE FELIPE
     // ====================================

     switch (inicial.nome.toLowerCase()) {

         // FELIPE ESCOLHEU CHARMANDER

         case "charmander":
         case "charmeleon":
         case "charizard":

             igor.definirPokemon("ivysaur", 3);

             igor.definirGolpes(
                 "tackle",
                 "growl",
                 "vine-whip",
                 "leech-seed"
             );

             break;

         // FELIPE ESCOLHEU BULBASAUR

         case "bulbasaur":
         case "ivysaur":
         case "venusaur":

             igor.definirPokemon("wartortle", 3);

             igor.definirGolpes(
                 "tackle",
                 "tail-whip",
                 "water-gun",
                 "withdraw"
             );

             break;

         // FELIPE ESCOLHEU SQUIRTLE

         case "squirtle":
         case "wartortle":
         case "blastoise":

             igor.definirPokemon("charmeleon", 3);

             igor.definirGolpes(
                 "scratch",
                 "growl",
                 "ember",
                 "smokescreen"
             );

             break;

         default:

             return;
     }

     // ====================================
     // 11.2 - INFORMAÇÕES NO CONSOLE
     // ====================================

     System.out.println("====================");
     System.out.println("IGOR PAIN ADAPTAVEL");
     System.out.println("====================");

     System.out.println(
         "Inicial de Felipe: " + inicial.nome
     );

     System.out.println(
         "Primeiro adversario: "
         + igor.pokemonAdversario
         + " | Nv. " + igor.nivelAdversario
     );

     System.out.println(
         "Segundo adversario: "
         + igor.segundoPokemonAdversario
         + " | Nv. " + igor.segundoNivelAdversario
     );

     System.out.println("====================");
 }


//========================================
//12. CADASTRAR WILSON
//V7.10.0 - CHEFE SECRETO
//========================================

private void cadastrarWilson() {

  wilson = new Chefe(
      "Wilson",
      5,
      0,
      "/bosses/wilson/"
  );

  // Pokemon lendario

  wilson.definirPokemon(
      "mewtwo",
      55
  );

  // Golpes de Mewtwo

  wilson.definirGolpes(
      "psychic",
      "aura-sphere",
      "shadow-ball",
      "swift"
  );

  // Dialogos exclusivos

  wilson.definirDialogos(

      // Antes da batalha

      "Olá, Felipe! Finalmente chegou!\n"
      + "Que tal uma última batalha Pokémon?",

      // Felipe venceu

      "Impressionante, Felipe!\n"
      + "Você conseguiu me derrotar!\n"
      + "Meu Mewtwo agora pertence a você!",

      // Felipe perdeu

      "Não foi dessa vez, Felipe!\n"
      + "Agora vá se sentar. Boa aula!",

      // Wilson bloqueado

      "Você precisa concluir os desafios "
      + "dos professores primeiro!"
  );

  System.out.println("====================");
  System.out.println("CHEFE SECRETO CONFIGURADO");
  System.out.println("====================");

  System.out.println("Nome: " + wilson.nome);

  System.out.println(
      "Pokemon: " + wilson.pokemonAdversario
  );

  System.out.println(
      "Nivel: " + wilson.nivelAdversario
  );

  System.out.println("Batalha opcional: SIM");

  System.out.println("====================");
}

//========================================
//13. RETORNAR WILSON
//========================================

public Chefe getWilson() {

  return wilson;
}

}
