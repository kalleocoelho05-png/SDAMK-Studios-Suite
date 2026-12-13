
package Pokemon;

public class Efetividade {

    // CALCULAR EFETIVIDADE

    public static double calcular(
            String tipoGolpe, String tipoPokemon) {

        double multiplicador = 1.0;

        for (String tipo : tipoPokemon.split("/")) {

            multiplicador *= calcularTipo(
                tipoGolpe.trim().toLowerCase(),
                tipo.trim().toLowerCase()
            );
        }

        return multiplicador;
    }

    // TABELA DOS 18 TIPOS

    private static double calcularTipo(
            String ataque, String defesa) {

        return switch (ataque) {

            case "normal" -> multiplicador(defesa,
                "", "rock steel", "ghost");

            case "fire" -> multiplicador(defesa,
                "grass ice bug steel",
                "fire water rock dragon", "");

            case "water" -> multiplicador(defesa,
                "fire ground rock",
                "water grass dragon", "");

            case "electric" -> multiplicador(defesa,
                "water flying",
                "electric grass dragon", "ground");

            case "grass" -> multiplicador(defesa,
                "water ground rock",
                "fire grass poison flying bug dragon steel", "");

            case "ice" -> multiplicador(defesa,
                "grass ground flying dragon",
                "fire water ice steel", "");

            case "fighting" -> multiplicador(defesa,
                "normal ice rock dark steel",
                "poison flying psychic bug fairy", "ghost");

            case "poison" -> multiplicador(defesa,
                "grass fairy",
                "poison ground rock ghost", "steel");

            case "ground" -> multiplicador(defesa,
                "fire electric poison rock steel",
                "grass bug", "flying");

            case "flying" -> multiplicador(defesa,
                "grass fighting bug",
                "electric rock steel", "");

            case "psychic" -> multiplicador(defesa,
                "fighting poison",
                "psychic steel", "dark");

            case "bug" -> multiplicador(defesa,
                "grass psychic dark",
                "fire fighting poison flying ghost steel fairy", "");

            case "rock" -> multiplicador(defesa,
                "fire ice flying bug",
                "fighting ground steel", "");

            case "ghost" -> multiplicador(defesa,
                "psychic ghost",
                "dark", "normal");

            case "dragon" -> multiplicador(defesa,
                "dragon", "steel", "fairy");

            case "dark" -> multiplicador(defesa,
                "psychic ghost",
                "fighting dark fairy", "");

            case "steel" -> multiplicador(defesa,
                "ice rock fairy",
                "fire water electric steel", "");

            case "fairy" -> multiplicador(defesa,
                "fighting dragon dark",
                "fire poison steel", "");

            default -> 1.0;
        };
    }

    // VERIFICAR MULTIPLICADOR

    private static double multiplicador(
            String defesa, String fortes,
            String fracos, String imunes) {

        if (contem(imunes, defesa)) {
            return 0.0;
        }

        if (contem(fortes, defesa)) {
            return 2.0;
        }

        if (contem(fracos, defesa)) {
            return 0.5;
        }

        return 1.0;
    }

    // VERIFICAR SE O TIPO ESTÁ NA LISTA

    private static boolean contem(
            String lista, String tipo) {

        for (String elemento : lista.split(" ")) {

            if (elemento.equals(tipo)) {
                return true;
            }
        }

        return false;
    }

}
