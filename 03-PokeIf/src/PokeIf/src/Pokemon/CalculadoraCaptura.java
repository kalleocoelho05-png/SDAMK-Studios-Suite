
package Pokemon;

public class CalculadoraCaptura {

    // ========================================
    // CHANCE BASE POR RARIDADE
    // ========================================

    public static double getChanceBase(
            RaridadePokemon raridade) {

        return switch (raridade) {

            case COMUM -> 0.30;

            case INCOMUM -> 0.20;

            case RARO -> 0.12;

            case MUITO_RARO -> 0.05;

            case LENDARIO -> 0.01;
        };
    }

    // ========================================
    // CALCULAR CHANCE DE CAPTURA
    // ========================================

    public static double calcularChance(
            Pokemon pokemon) {

        // Impedir captura inválida

        if (pokemon == null ||
            pokemon.estaDerrotado()) {

            return 0;
        }

        // Obter chance pela raridade

        double chanceBase = getChanceBase(
            pokemon.getRaridade()
        );

        // Calcular proporção de HP restante

        double proporcaoHP =
            (double) pokemon.hpAtual
            / Math.max(1, pokemon.hpMaximo);

        proporcaoHP = Math.max(
            0, Math.min(1, proporcaoHP)
        );

        // Quanto menor o HP,
        // maior a chance de captura

        double multiplicador =
            3.0 - 2.0 * proporcaoHP;

        double chance =
            chanceBase * multiplicador;

        // Limitar a chance a 90%

        return Math.max(
            0, Math.min(0.90, chance)
        );
    }

    // ========================================
    // SORTEAR RESULTADO DA CAPTURA
    // ========================================

    public static boolean tentarCaptura(
            Pokemon pokemon) {

        double chance = calcularChance(pokemon);

        if (chance <= 0) {

            return false;
        }

        System.out.println("====================");
        System.out.println("TENTATIVA DE CAPTURA");
        System.out.println("====================");

        System.out.println(
            "Pokemon: " + pokemon.nome
        );

        System.out.println(
            "Raridade: " + pokemon.getRaridade()
        );

        System.out.println(
            "HP: " + pokemon.hpAtual
            + "/" + pokemon.hpMaximo
        );

        System.out.printf(
            "Chance de captura: %.2f%%%n",
            chance * 100
        );

        boolean capturado =
            Math.random() < chance;

        if (capturado) {

            System.out.println(
                "CAPTURA BEM-SUCEDIDA!"
            );

        } else {

            System.out.println(
                "CAPTURA FALHOU!"
            );
        }

        return capturado;
    }
    

}
