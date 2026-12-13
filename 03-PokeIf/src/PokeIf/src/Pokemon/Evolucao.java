
package Pokemon;

public class Evolucao {

    // ========================================
    // 1. VERIFICAR SE PODE EVOLUIR
    // ========================================

    public static String verificarEvolucao(
            Pokemon pokemon) {

        if (pokemon == null) {

            return null;
        }

        if (!pokemon.podeEvoluir()) {

            return null;
        }

        return pokemon.getProximaEvolucao();
    }

    // ========================================
    // 2. REALIZAR EVOLUÇÃO UNIVERSAL
    // V7.5.0
    // ========================================

    public static boolean evoluir(Pokemon pokemon)
            throws Exception {

        String proximaForma =
            verificarEvolucao(pokemon);

        if (proximaForma == null) {

            return false;
        }

        // ====================================
        // 2.1 - BUSCAR EVOLUÇÃO NA POKEAPI
        // ====================================

        return aplicar(pokemon, PokemonAPI.buscarPokemon(proximaForma));
    }

    // A tela só chama este método após receber todos os dados da nova forma.
    static boolean aplicar(Pokemon pokemon, Pokemon evoluido) {
        if (evoluido == null || !evoluido.nome.equals(verificarEvolucao(pokemon))) {
            return false;
        }

        // Impedir evolução para a mesma espécie

        if (evoluido.id == pokemon.id) {

            return false;
        }

        // ====================================
        // 2.2 - SALVAR INFORMAÇÕES ANTERIORES
        // ====================================

        String nomeAnterior = pokemon.nome;

        int hpAnterior = pokemon.hpAtual;

        int hpMaximoAnterior = pokemon.hpMaximo;

        double proporcaoHP =
            (double) hpAnterior / hpMaximoAnterior;

        // ====================================
        // 2.3 - ATUALIZAR INFORMAÇÕES
        // ====================================

        pokemon.id = evoluido.id;

        pokemon.nome = evoluido.nome;

        pokemon.tipo = evoluido.tipo;

        // ====================================
        // 2.4 - ATUALIZAR ATRIBUTOS BASE
        // ====================================

        pokemon.hpBase = evoluido.hpBase;

        pokemon.ataqueBase = evoluido.ataqueBase;

        pokemon.defesaBase = evoluido.defesaBase;

        pokemon.velocidadeBase = evoluido.velocidadeBase;

        // ====================================
        // 2.5 - ATUALIZAR SPRITES
        // ====================================

        pokemon.spriteFrente = evoluido.spriteFrente;

        pokemon.spriteCostas = evoluido.spriteCostas;

        // ====================================
        // 2.6 - RECALCULAR ATRIBUTOS
        // ====================================

        pokemon.calcularAtributos();

        // Preservar a proporção de HP

        if (hpAnterior <= 0) {

            pokemon.hpAtual = 0;

        } else {

            pokemon.hpAtual = Math.max(
                1,
                Math.min(
                    pokemon.hpMaximo,
                    (int) Math.round(
                        pokemon.hpMaximo * proporcaoHP
                    )
                )
            );
        }

        // ====================================
        // 2.7 - CONFIGURAR PRÓXIMA EVOLUÇÃO
        // ====================================

        pokemon.configurarEvolucao(
            evoluido.getProximaEvolucao(),
            evoluido.getNivelEvolucao()
        );

        // Limpar efeitos temporários

        pokemon.resetarStatusBatalha();

        // Verificar se existe outra evolução pendente

        pokemon.evolucaoPendente =
            pokemon.podeEvoluir();

        // ====================================
        // 2.8 - INFORMAÇÕES NO CONSOLE
        // ====================================

        System.out.println("====================");
        System.out.println("EVOLUCAO CONCLUIDA");
        System.out.println("====================");

        System.out.println(
            nomeAnterior + " evoluiu para "
            + pokemon.nome + "!"
        );

        System.out.println(
            "Nivel: " + pokemon.nivel
        );

        System.out.println(
            "Experiencia: " + pokemon.experiencia
        );

        System.out.println(
            "HP: " + pokemon.hpAtual
            + "/" + pokemon.hpMaximo
        );

        System.out.println(
            "Ataque: " + pokemon.ataque
        );

        System.out.println(
            "Defesa: " + pokemon.defesa
        );

        System.out.println(
            "Velocidade: " + pokemon.velocidade
        );

        System.out.println(
            "Golpes preservados: "
            + pokemon.getGolpes().size()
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
                "Ultimo estagio evolutivo!"
            );
        }

        System.out.println("====================");

        return true;
    }

}
