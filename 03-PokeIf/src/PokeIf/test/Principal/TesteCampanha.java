package Principal;

import Pokemon.Batalha;
import Pokemon.Campanha;
import Pokemon.Chefe;
import Pokemon.EquipePokemon;
import Pokemon.FinalJogo;
import Pokemon.Inventario;
import Pokemon.Pokemon;

import java.util.List;

// Testes locais sem rede nem dependências adicionais. Executar com java -ea.
public final class TesteCampanha {
    public static void main(String[] args) {
        if (!TesteCampanha.class.desiredAssertionStatus()) {
            throw new IllegalStateException("Execute com -ea para habilitar os testes.");
        }
        verificarCatraca();
        verificarChefes();
        verificarEquipe();
        verificarInventario();
        verificarFinais();
        System.out.println("Testes da campanha concluídos.");
    }

    private static Pokemon criar(String nome, int nivel) {
        Pokemon pokemon = new Pokemon(1, nome, "normal", 50, 50, 50, 50);
        pokemon.definirNivel(nivel);
        return pokemon;
    }

    private static void verificarCatraca() {
        Campanha campanha = new Campanha();
        Catraca catraca = new Catraca(2);
        Chefe igor = campanha.getGerenciadorChefes().getProximoChefe();
        assert !campanha.isCatracaLiberada();
        assert !igor.dialogoInicial.contains(Campanha.SENHA_CATRACA);
        campanha.registrarVitoria(igor);
        assert campanha.isCatracaLiberada();
        assert igor.dialogoVitoria.lines().anyMatch(Campanha.LEMBRETE_CATRACA::equals);
        assert catraca.validarSenha(Campanha.SENHA_CATRACA);
        catraca.bloquearEntrada();
        assert !catraca.isEntradaLiberada();
        assert catraca.validarSenha(" 2251 2067. ");
        for (String invalida : new String[] {null, "", "2251206", "22512068", "225120670", "2251O067"}) {
            assert !catraca.validarSenha(invalida);
            assert !catraca.isEntradaLiberada();
        }
    }

    private static void verificarChefes() {
        var gerenciador = new Campanha().getGerenciadorChefes();
        int[][] niveis = {{3, 5, 16}, {12, 14, 25}, {22, 24, 36}, {32, 34, 50}};
        List<Chefe> chefes = gerenciador.getChefes();
        assert chefes.size() == niveis.length;
        for (int i = 0; i < niveis.length; i++) {
            Chefe chefe = chefes.get(i);
            assert chefe.nivelAdversario == niveis[i][0];
            assert chefe.segundoNivelAdversario == niveis[i][1];
            assert chefe.nivelRecompensa == niveis[i][2];
        }
        assert gerenciador.getWilson().nivelAdversario == 55;
        assert gerenciador.getWilson().nivelRecompensa == 0;
        for (String[] dupla : new String[][] {
                {"bulbasaur", "wartortle"}, {"charmander", "ivysaur"}, {"squirtle", "charmeleon"}}) {
            gerenciador.configurarIgorAdaptavel(criar(dupla[0], 5));
            assert chefes.get(0).pokemonAdversario.equals(dupla[1]);
        }
    }

    private static void verificarEquipe() {
        EquipePokemon equipe = new EquipePokemon();
        Pokemon ativo = criar("charmander", 5);
        Pokemon reserva = criar("reserva", 3);
        Pokemon veterano = criar("veterano", 20);
        reserva.configurarEvolucao("evolucao", 16);
        reserva.ganharExperiencia(50);
        veterano.ganharExperiencia(70);
        assert equipe.adicionarPokemon(ativo);
        assert equipe.adicionarPokemon(reserva);
        assert equipe.adicionarPokemon(veterano);
        assert !equipe.adicionarPokemon(criar("quarto", 3));

        Batalha oficial = new Batalha(equipe, criar("oponente", 5));
        oficial.definirNivelRecompensa(16);
        oficial.definirInventario(new Inventario());
        assert !oficial.podeFugir() && !oficial.podeCapturar();
        oficial.adversario.hpAtual = 0;
        oficial.verificarFim();
        assert oficial.vitoria && ativo.nivel == 16;
        assert reserva.nivel == 16 && reserva.experiencia == 0;
        assert reserva.evolucaoPendente && reserva.nome.equals("reserva");
        assert veterano.nivel == 20 && veterano.experiencia == 70;
        oficial.verificarFim();
        assert ativo.experiencia == 0;

        Batalha treino = new Batalha(equipe, criar("treino", 16));
        treino.definirMultiplicadorExperiencia(100);
        treino.adversario.hpAtual = 0;
        treino.verificarFim();
        assert ativo.nivel == 17 && reserva.nivel == 16;
        assert veterano.experiencia == 70;

        Batalha selvagem = new Batalha(equipe, criar("selvagem", 4));
        selvagem.definirSelvagem(true);
        selvagem.definirInventario(new Inventario());
        assert selvagem.podeFugir() && !selvagem.podeCapturar();
        ativo.hpAtual = 0;
        selvagem.verificarFim();
        assert selvagem.trocaObrigatoria;
        while (selvagem.possuiMensagens()) selvagem.avancarMensagem();
        assert selvagem.trocarPokemon(1);
        assert !selvagem.trocaObrigatoria && selvagem.jogador == reserva;
    }

    private static void verificarInventario() {
        var inventario = new Inventario();
        assert inventario.getPokebolas() == 5;
        assert inventario.usarPokebola() && inventario.reporPokebolas() == 1;
        inventario.adicionarPokebolas(2);
        assert inventario.reporPokebolas() == 0 && inventario.getPokebolas() == 7;
        inventario.reiniciar();
        assert inventario.getPokebolas() == 5;
    }

    private static void verificarFinais() {
        for (FinalJogo fim : FinalJogo.values()) {
            if (fim == FinalJogo.NENHUM) continue;
            Campanha campanha = new Campanha();
            var chefes = campanha.getGerenciadorChefes().getChefes();
            campanha.registrarVitoria(chefes.get(3));
            assert !campanha.isLaboratorioLiberado();
            for (Chefe chefe : chefes) {
                campanha.recusarDesafioWilson();
                assert !campanha.isWilsonLiberado() && !campanha.jogoEncerrado();
                campanha.registrarVitoria(chefe);
            }
            assert campanha.isWilsonLiberado();
            Pokemon premio = criar("mewtwo", 55);
            switch (fim) {
                case DESAFIO_RECUSADO -> campanha.recusarDesafioWilson();
                case DERROTA_WILSON -> campanha.registrarDerrotaWilson();
                case VITORIA_WILSON -> campanha.registrarVitoriaWilson(premio);
                default -> throw new AssertionError(fim);
            }
            assert campanha.jogoEncerrado() && !campanha.isWilsonLiberado();
            campanha.registrarVitoriaWilson(premio);
            campanha.recusarDesafioWilson();
            assert campanha.getFinalJogo() == fim;
            assert campanha.getRecompensaFinal() == (fim == FinalJogo.VITORIA_WILSON ? premio : null);
        }
    }
}
