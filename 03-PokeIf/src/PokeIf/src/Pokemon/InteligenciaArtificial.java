
package Pokemon;

public class InteligenciaArtificial {

    // ESCOLHER MELHOR GOLPE

    public static Golpe escolherGolpe(
            Pokemon atacante, Pokemon defensor) {

        Golpe melhorGolpe = null;

        double melhorPontuacao = -1;

        for (Golpe golpe : atacante.getGolpes()) {

            // IGNORAR GOLPES SEM PP

            if (!golpe.podeUsar()) {
                continue;
            }

            double pontuacao;

            if (golpe.categoria.equals("status")) {

                pontuacao = 15;

            } else {

                double efetividade =
                    Efetividade.calcular(
                        golpe.tipo,
                        defensor.tipo
                    );

                pontuacao = golpe.poder
                    * efetividade
                    * (golpe.precisao / 100.0);

                // BÔNUS DE MESMO TIPO

                for (String tipo : atacante.tipo.split("/")) {

                    if (tipo.trim().equalsIgnoreCase(golpe.tipo)) {

                        pontuacao *= 1.5;

                        break;
                    }
                }
            }

            // PEQUENA VARIAÇÃO ALEATÓRIA

            pontuacao *= 0.85 + Math.random() * 0.15;

            if (pontuacao > melhorPontuacao) {

                melhorPontuacao = pontuacao;

                melhorGolpe = golpe;
            }
        }

     // TODOS OS GOLPES ESTÃO SEM PP

        if (melhorGolpe == null) {

            return atacante.criarStruggle();
        }

        return melhorGolpe;
    }
}
