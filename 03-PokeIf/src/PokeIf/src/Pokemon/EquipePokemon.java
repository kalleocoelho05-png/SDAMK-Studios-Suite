
package Pokemon;

import java.util.ArrayList;
import java.util.List;

public class EquipePokemon {

    // ========================================
    // 1. ATRIBUTOS
    // ========================================

    private final List<Pokemon> equipe = new ArrayList<>();

    // Limite de Pokémon do protagonista

    public static final int LIMITE_EQUIPE = 3;

    // Índice do Pokémon ativo

    private int indiceAtivo = 0;

    // ========================================
    // 2. ADICIONAR POKÉMON
    // ========================================

    public boolean adicionarPokemon(Pokemon pokemon) {

        if (pokemon == null) {

            return false;
        }

        if (equipe.size() >= LIMITE_EQUIPE) {

            System.out.println("Equipe cheia!");

            return false;
        }

        // Impede adicionar o mesmo objeto duas vezes

        if (equipe.contains(pokemon)) {

            return false;
        }

        equipe.add(pokemon);

        System.out.println(
            pokemon.nome + " foi adicionado a equipe!"
        );

        System.out.println(
            "Equipe: " + equipe.size() + "/" + LIMITE_EQUIPE
        );

        return true;
    }

    // ========================================
    // 3. BUSCAR POKÉMON PRINCIPAL
    // ========================================

    public Pokemon getPokemonPrincipal() {

        if (equipe.isEmpty()) {

            return null;
        }

        return equipe.get(0);
    }

    // ========================================
    // 4. BUSCAR POKÉMON ATIVO
    // ========================================

    public Pokemon getPokemonAtivo() {

        if (equipe.isEmpty()) {

            return null;
        }

        return equipe.get(indiceAtivo);
    }

    // ========================================
    // 5. BUSCAR POKÉMON PELO ÍNDICE
    // ========================================

    public Pokemon getPokemon(int indice) {

        if (indice < 0 || indice >= equipe.size()) {

            return null;
        }

        return equipe.get(indice);
    }

    // ========================================
    // 6. TROCAR POKÉMON ATIVO
    // ========================================

    public boolean trocarPokemon(int indice) {

        Pokemon pokemon = getPokemon(indice);

        if (pokemon == null) {

            return false;
        }

        // Impede selecionar o Pokémon atual

        if (indice == indiceAtivo) {

            return false;
        }

        // Impede selecionar Pokémon derrotado

        if (pokemon.estaDerrotado()) {

            System.out.println(
                pokemon.nome + " esta derrotado!"
            );

            return false;
        }

        indiceAtivo = indice;

        System.out.println(
            "Pokemon ativo: " + pokemon.nome
        );

        return true;
    }

    // ========================================
    // 7. RETORNAR ÍNDICE ATIVO
    // ========================================

    public int getIndiceAtivo() {

        return indiceAtivo;
    }

    // ========================================
    // 8. RETORNAR EQUIPE
    // ========================================

    public List<Pokemon> getEquipe() {

        return List.copyOf(equipe);
    }

    // ========================================
    // 9. QUANTIDADE DE POKÉMON
    // ========================================

    public int getQuantidade() {

        return equipe.size();
    }

    // ========================================
    // 10. VERIFICAR SE POSSUI POKÉMON
    // ========================================

    public boolean possuiPokemon() {

        return !equipe.isEmpty();
    }

    // ========================================
    // 11. VERIFICAR SE A EQUIPE ESTÁ CHEIA
    // ========================================

    public boolean equipeCheia() {

        return equipe.size() >= LIMITE_EQUIPE;
    }

    // ========================================
    // 12. QUANTIDADE DE ESPAÇOS DISPONÍVEIS
    // ========================================

    public int getEspacosDisponiveis() {

        return LIMITE_EQUIPE - equipe.size();
    }

    // ========================================
    // 13. VERIFICAR POKÉMON DISPONÍVEIS
    // ========================================

    public boolean possuiPokemonDisponivel() {

        for (Pokemon pokemon : equipe) {

            if (!pokemon.estaDerrotado()) {

                return true;
            }
        }

        return false;
    }

    // ========================================
    // 14. VERIFICAR DERROTA DA EQUIPE
    // ========================================

    public boolean todosDerrotados() {

        return !equipe.isEmpty()
            && !possuiPokemonDisponivel();
    }

    // ========================================
    // 15. QUANTIDADE DE POKÉMON DISPONÍVEIS
    // ========================================

    public int getQuantidadeDisponiveis() {

        int quantidade = 0;

        for (Pokemon pokemon : equipe) {

            if (!pokemon.estaDerrotado()) {

                quantidade++;
            }
        }

        return quantidade;
    }

    // ========================================
    // 16. BUSCAR PRÓXIMO POKÉMON DISPONÍVEL
    // ========================================

    public int buscarProximoDisponivel() {

        for (int i = 0; i < equipe.size(); i++) {

            if (i != indiceAtivo &&
                !equipe.get(i).estaDerrotado()) {

                return i;
            }
        }

        return -1;
    }

    // ========================================
    // 17. RECUPERAR TODA A EQUIPE
    // ========================================

    public void recuperarEquipe() {

        for (Pokemon pokemon : equipe) {

            pokemon.recuperarTudo();

            pokemon.resetarStatusBatalha();
        }

        System.out.println("====================");
        System.out.println("EQUIPE RECUPERADA");
        System.out.println("====================");

        for (Pokemon pokemon : equipe) {

            System.out.println(
                pokemon.nome + " | HP: "
                + pokemon.hpAtual + "/"
                + pokemon.hpMaximo
            );
        }

        System.out.println("====================");
    }

    // ========================================
    // 18. REINICIAR STATUS DE BATALHA
    // ========================================

    public void resetarStatusEquipe() {

        for (Pokemon pokemon : equipe) {

            pokemon.resetarStatusBatalha();
        }
    }

    // ========================================
    // 19. LIMPAR EQUIPE
    // ========================================

    public void limparEquipe() {

        equipe.clear();

        indiceAtivo = 0;
    }
}
