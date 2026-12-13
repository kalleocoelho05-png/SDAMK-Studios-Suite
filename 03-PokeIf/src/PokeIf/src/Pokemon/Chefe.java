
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

    public boolean derrotado = false;

    // ========================================
    // 3. PRIMEIRO POKÉMON ADVERSÁRIO
    // ========================================

    public String pokemonAdversario;

    public int nivelAdversario;

    public String[] golpesAdversario = new String[0];

    // ========================================
    // 4. SEGUNDO POKÉMON ADVERSÁRIO
    // V7.5.0
    // ========================================

    public String segundoPokemonAdversario;

    public int segundoNivelAdversario;

    public String[] segundosGolpesAdversario =
        new String[0];

    // ========================================
    // 5. SISTEMA DE DIÁLOGOS
    // ========================================

    public String dialogoInicial;

    public String dialogoVitoria;

    public String dialogoDerrota;

    public String dialogoBloqueado;

    // ========================================
    // 6. CONSTRUTOR
    // ========================================

    public Chefe(String nome,
                 int ordem,
                 int nivelRecompensa,
                 String pastaSprites) {

        this.nome = nome;

        this.ordem = ordem;

        this.nivelRecompensa = nivelRecompensa;

        this.pastaSprites = pastaSprites;

        // Primeiro Pokémon padrão

        pokemonAdversario = "bulbasaur";

        nivelAdversario = 5;

        // Segundo Pokémon opcional

        segundoPokemonAdversario = null;

        segundoNivelAdversario = 5;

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
    // 7. CONFIGURAR PRIMEIRO POKÉMON
    // ========================================

    public void definirPokemon(String pokemon,
                               int nivel) {

        this.pokemonAdversario = pokemon;

        this.nivelAdversario =
            Math.max(1, Math.min(100, nivel));
    }

    // ========================================
    // 8. CONFIGURAR GOLPES DO PRIMEIRO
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
    // 9. CONFIGURAR SEGUNDO POKÉMON
    // ========================================

    public void definirSegundoPokemon(
            String pokemon, int nivel) {

        if (pokemon == null || pokemon.isBlank()) {

            throw new IllegalArgumentException(
                "Nome do segundo Pokémon inválido!"
            );
        }

        this.segundoPokemonAdversario = pokemon;

        this.segundoNivelAdversario =
            Math.max(1, Math.min(100, nivel));
    }

    // ========================================
    // 10. CONFIGURAR GOLPES DO SEGUNDO
    // ========================================

    public void definirSegundosGolpes(
            String... golpes) {

        if (golpes.length > 4) {

            throw new IllegalArgumentException(
                "Um Pokémon pode possuir até quatro golpes!"
            );
        }

        this.segundosGolpesAdversario =
            golpes.clone();
    }

    // ========================================
    // 11. VERIFICAR SEGUNDO POKÉMON
    // ========================================

    public boolean possuiSegundoPokemon() {

        return segundoPokemonAdversario != null
            && !segundoPokemonAdversario.isBlank();
    }

    // ========================================
    // 12. QUANTIDADE DE POKÉMON DO CHEFE
    // ========================================

    public int getQuantidadePokemon() {

        return possuiSegundoPokemon() ? 2 : 1;
    }

    // ========================================
    // 13. CONFIGURAR DIÁLOGOS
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
    // 14. REGISTRAR VITÓRIA
    // ========================================

    public void registrarVitoria() {

        // Impede registrar a mesma vitória duas vezes

        if (derrotado) {

            return;
        }

        derrotado = true;

        System.out.println(
            nome + " foi derrotado!"
        );
    }

    // ========================================
    // 15. VERIFICAR SE FOI DERROTADO
    // ========================================

    public boolean foiDerrotado() {

        return derrotado;
    }
}
