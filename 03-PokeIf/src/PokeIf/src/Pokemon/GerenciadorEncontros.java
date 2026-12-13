
package Pokemon;

import java.awt.Rectangle;
import java.util.Random;

public class GerenciadorEncontros {

    // ========================================
    // 1. CONFIGURAÇÕES DOS ENCONTROS
    // ========================================

    private final AreaEncontro areaIgor;

    private final int distanciaPorPasso;

    private int distanciaPercorrida = 0;

    private int passosProtegidos = 0;
    
    private final Random random = new Random();

    // ========================================
    // 2. CONSTRUTOR
    // ========================================

    public GerenciadorEncontros(int escala) {

        distanciaPorPasso = 24 * escala;

        // Arbustos próximos ao Igor Pain

        areaIgor = new AreaEncontro(
            1,
            625,
            195,
            191,
            44,
            escala,
            0.10
        );
    }

    // ========================================
    // 3. VERIFICAR ENCONTRO SELVAGEM
    // ========================================

    public boolean verificarEncontro(
            int mapaAtual,
            Rectangle areaJogador,
            int deslocamentoX,
            int deslocamentoY) {

        // Verificar se Felipe está nos arbustos

        if (!areaIgor.estaDentro(
                mapaAtual, areaJogador)) {

            distanciaPercorrida = 0;

            return false;
        }

        // Calcular distância percorrida

        int distancia =
            Math.abs(deslocamentoX)
            + Math.abs(deslocamentoY);

        // Não sortear enquanto estiver parado

        if (distancia == 0) {

            return false;
        }

        distanciaPercorrida += distancia;

        // Aguardar um passo completo

        if (distanciaPercorrida <
            distanciaPorPasso) {

            return false;
        }

        distanciaPercorrida -= distanciaPorPasso;

        // Proteção após uma batalha

        if (passosProtegidos > 0) {

            passosProtegidos--;

            return false;
        }

        // Sortear encontro

        if (areaIgor.sortearEncontro()) {

            distanciaPercorrida = 0;

            System.out.println("====================");
            System.out.println("ENCONTRO SELVAGEM!");
            System.out.println("====================");

            return true;
        }

        return false;
    }

    // ========================================
    // 4. PROTEÇÃO APÓS BATALHA
    // ========================================

    public void protegerAposBatalha() {

        distanciaPercorrida = 0;

        passosProtegidos = 3;
    }

    // ========================================
    // 5. REINICIAR SISTEMA
    // ========================================

    public void reiniciar() {

        distanciaPercorrida = 0;

        passosProtegidos = 0;
    }

    // ========================================
    // 6. RETORNAR ÁREA DE ENCONTRO
    // ========================================

    public AreaEncontro getAreaIgor() {

        return areaIgor;
    }
    

 // ========================================
 // 7. SORTEAR RARIDADE
 // ========================================

 public RaridadePokemon sortearRaridade() {

     int numero = random.nextInt(100);

     if (numero < 60) {

         return RaridadePokemon.COMUM;

     } else if (numero < 85) {

         return RaridadePokemon.INCOMUM;

     } else if (numero < 95) {

         return RaridadePokemon.RARO;

     } else if (numero < 99) {

         return RaridadePokemon.MUITO_RARO;

     } else {

         return RaridadePokemon.LENDARIO;
     }
 }

 // ========================================
 // 8. SORTEAR NÍVEL DO POKÉMON SELVAGEM
 // ========================================

 public int sortearNivel() {

     return 3 + random.nextInt(3);
 }

    public Pokemon gerarPokemonSelvagem() throws Exception {
        return PokemonAPI.carregarPokemonSelvagem(sortearRaridade(), sortearNivel());
    }
}
