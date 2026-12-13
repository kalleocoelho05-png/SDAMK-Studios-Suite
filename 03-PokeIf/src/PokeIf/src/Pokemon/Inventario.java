package Pokemon;

public class Inventario {

    // ========================================
    // CONFIGURAÇÕES INICIAIS
    // ========================================

    public static final int POKEBOLAS_INICIAIS = 5;

    public static final int LIMITE_REPOSICAO = 5;

    private int pokebolas;

    // ========================================
    // CONSTRUTOR
    // ========================================

    public Inventario() {

        pokebolas = POKEBOLAS_INICIAIS;
    }

    // ========================================
    // CONSULTAR QUANTIDADE
    // ========================================

    public int getPokebolas() {

        return pokebolas;
    }

    // ========================================
    // VERIFICAR DISPONIBILIDADE
    // ========================================

    public boolean possuiPokebolas() {

        return pokebolas > 0;
    }

    // ========================================
    // UTILIZAR POKÉBOLA
    // ========================================

    public boolean usarPokebola() {

        if (!possuiPokebolas()) {

            System.out.println(
                "Voce nao possui Pokebolas!"
            );

            return false;
        }

        pokebolas--;

        System.out.println(
            "Pokebola utilizada!"
        );

        System.out.println(
            "Pokebolas restantes: " + pokebolas
        );

        return true;
    }

    // ========================================
    // ADICIONAR POKÉBOLAS
    // ========================================

    public void adicionarPokebolas(int quantidade) {

        if (quantidade <= 0) {

            return;
        }

        pokebolas += quantidade;

        System.out.println(
            quantidade + " Pokebolas recebidas!"
        );
    }

    // ========================================
    // REPOR POKÉBOLAS
    // V7.9.0
    // ========================================

    public int reporPokebolas() {

        // Calcular quantas Pokébolas faltam

        int quantidade =
            LIMITE_REPOSICAO - pokebolas;

        // Impedir reposição desnecessária

        if (quantidade <= 0) {

            System.out.println(
                "Estoque de Pokebolas suficiente!"
            );

            return 0;
        }

        // Adicionar somente a quantidade necessária

        adicionarPokebolas(quantidade);

        System.out.println("====================");
        System.out.println("REPOSICAO DE POKEBOLAS");
        System.out.println("====================");

        System.out.println(
            "Pokebolas recebidas: " + quantidade
        );

        System.out.println(
            "Estoque atual: " + pokebolas
        );

        System.out.println("====================");

        return quantidade;
    }

    // ========================================
    // VERIFICAR NECESSIDADE DE REPOSIÇÃO
    // ========================================

    public boolean precisaReposicao() {

        return pokebolas < LIMITE_REPOSICAO;
    }

    // ========================================
    // DEFINIR ESTOQUE (RESTAURAÇÃO DE SAVE)
    // ========================================

    public void definirPokebolas(int quantidade) {

        this.pokebolas = Math.max(0, quantidade);
    }

    // ========================================
    // REINICIAR INVENTÁRIO
    // ========================================

    public void reiniciar() {

        pokebolas = POKEBOLAS_INICIAIS;
    }
}