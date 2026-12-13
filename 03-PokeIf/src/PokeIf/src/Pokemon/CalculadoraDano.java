
package Pokemon;

public class CalculadoraDano {

    public static int calcularDano(
            Pokemon atacante,
            Pokemon defensor,
            Golpe golpe) {

        // GOLPES DE STATUS NÃO CAUSAM DANO DIRETO

        if (golpe.poder <= 0 ||
            golpe.categoria.equals("status")) {

            return 0;
        }

        // CALCULAR EFETIVIDADE

        double efetividade = Efetividade.calcular(
            golpe.tipo,
            defensor.tipo
        );
        
     // STRUGGLE IGNORA VANTAGENS E IMUNIDADES

        if (golpe.nome.equals("struggle")) {

            efetividade = 1.0;
        }

        // IMUNIDADE

        if (efetividade == 0) {
            return 0;
        }

        // BÔNUS DE MESMO TIPO (STAB)

        double stab = 1.0;

        for (String tipo : atacante.tipo.split("/")) {

            if (tipo.trim().equalsIgnoreCase(golpe.tipo)) {

                stab = 1.5;

                break;
            }
        }
        
     // STRUGGLE NÃO RECEBE BÔNUS STAB

        if (golpe.nome.equals("struggle")) {

            stab = 1.0;
        }
        

        // ATRIBUTOS
        int ataque = atacante.getAtaqueBatalha();
        int defesa = defensor.getDefesaBatalha();

        // FÓRMULA DE DANO

        double danoBase =
            ((2.0 * atacante.nivel / 5 + 2)
            * golpe.poder * ataque / defesa)
            / 50 + 2;

        // VARIAÇÃO ALEATÓRIA ENTRE 85% E 100%

        double aleatorio = 0.85 + Math.random() * 0.15;

        // DANO FINAL

        int dano = (int) (
            danoBase * stab * efetividade * aleatorio
        );

        return Math.max(1, dano);
    }

}
