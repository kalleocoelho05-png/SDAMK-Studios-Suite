package Persistencia;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.List;

import Pokemon.Chefe;
import Pokemon.EquipePokemon;
import Pokemon.FinalJogo;
import Pokemon.Golpe;
import Pokemon.MenuPokemon;
import Pokemon.Pokemon;
import Pokemon.PokemonAPI;
import Principal.PainelDeJogo;

public class SaveDAO {

    private static volatile boolean colunasVerificadas = false;

    public static class DadosSave {
        public final int mapaAtual;
        public final int posX;
        public final int posY;
        public final int pokebolas;
        public final boolean igorOk;
        public final boolean godtheusOk;
        public final boolean thoOk;
        public final boolean ogerOk;
        public final FinalJogo finalJogo;
        public final EquipePokemon equipe;
        public final Pokemon mewtwoRecompensa;

        public DadosSave(int mapaAtual, int posX, int posY, int pokebolas,
                         boolean igorOk, boolean godtheusOk, boolean thoOk, boolean ogerOk,
                         FinalJogo finalJogo, EquipePokemon equipe, Pokemon mewtwoRecompensa) {
            this.mapaAtual = mapaAtual;
            this.posX = posX;
            this.posY = posY;
            this.pokebolas = pokebolas;
            this.igorOk = igorOk;
            this.godtheusOk = godtheusOk;
            this.thoOk = thoOk;
            this.ogerOk = ogerOk;
            this.finalJogo = finalJogo;
            this.equipe = equipe;
            this.mewtwoRecompensa = mewtwoRecompensa;
        }
    }

    // Garante automaticamente que as colunas novas (pokebolas, final_jogo, wilson_derrotado) existam
    private static synchronized void garantirColunasAtualizadas(Connection conn) throws SQLException {
        if (colunasVerificadas) {
            return;
        }

        garantirColuna(conn, "pokebolas", "INT NOT NULL DEFAULT 5");
        garantirColuna(conn, "final_jogo", "VARCHAR(30) NOT NULL DEFAULT 'NENHUM'");
        garantirColuna(conn, "wilson_derrotado", "BOOLEAN NOT NULL DEFAULT FALSE");

        colunasVerificadas = true;
    }

    private static void garantirColuna(Connection conn, String coluna, String definicao) throws SQLException {
        String sqlCheck =
            "SELECT COLUMN_NAME FROM INFORMATION_SCHEMA.COLUMNS " +
            "WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'pokeif_progresso' AND COLUMN_NAME = ?";

        try (PreparedStatement ps = conn.prepareStatement(sqlCheck)) {
            ps.setString(1, coluna);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    try (Statement st = conn.createStatement()) {
                        st.executeUpdate("ALTER TABLE pokeif_progresso ADD COLUMN " + coluna + " " + definicao);
                        System.out.println("[PokeIF-DB] Coluna '" + coluna + "' adicionada em pokeif_progresso.");
                    }
                }
            }
        }
    }

    // Salva progresso da campanha, inventario, finais e equipe atual no MySQL
    public static void salvarProgresso(int usuarioId, PainelDeJogo pj) {
        if (pj == null
                || pj.equipePokemon == null
                || pj.equipePokemon.getQuantidade() == 0
                || !ConexaoDB.testarConexao()) {
            return;
        }

        boolean inicialEscolhido = (pj.selecaoPokemon != null && !pj.selecaoPokemon.ativo)
                                   && pj.equipePokemon.getQuantidade() > 0;

        Chefe igor = pj.campanha.getGerenciadorChefes().buscarChefe("Igor Pain");
        Chefe godtheus = pj.campanha.getGerenciadorChefes().buscarChefe("Godtheus");
        Chefe tho = pj.campanha.getGerenciadorChefes().buscarChefe("Tho+");
        Chefe oger = pj.campanha.getGerenciadorChefes().buscarChefe("Oger");

        String sqlProgresso =
            "INSERT INTO pokeif_progresso " +
            "  (usuario_id, inicial_escolhido, mapa_atual, pos_x, pos_y, corredor_liberado, " +
            "   chefe_igor_derrotado, chefe_godtheus_derrotado, chefe_tho_derrotado, chefe_oger_derrotado, " +
            "   pokebolas, final_jogo, wilson_derrotado) " +
            "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?) " +
            "ON DUPLICATE KEY UPDATE " +
            "  inicial_escolhido = VALUES(inicial_escolhido), " +
            "  mapa_atual = VALUES(mapa_atual), " +
            "  pos_x = VALUES(pos_x), " +
            "  pos_y = VALUES(pos_y), " +
            "  corredor_liberado = VALUES(corredor_liberado), " +
            "  chefe_igor_derrotado = VALUES(chefe_igor_derrotado), " +
            "  chefe_godtheus_derrotado = VALUES(chefe_godtheus_derrotado), " +
            "  chefe_tho_derrotado = VALUES(chefe_tho_derrotado), " +
            "  chefe_oger_derrotado = VALUES(chefe_oger_derrotado), " +
            "  pokebolas = VALUES(pokebolas), " +
            "  final_jogo = VALUES(final_jogo), " +
            "  wilson_derrotado = VALUES(wilson_derrotado)";

        String sqlLimparEquipe = "DELETE FROM pokeif_equipe WHERE usuario_id = ?";
        String sqlInserirPokemon =
            "INSERT INTO pokeif_equipe (usuario_id, slot, nome_pokemon, nivel, xp, hp_atual, hp_max) " +
            "VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = ConexaoDB.conectar()) {
            garantirColunasAtualizadas(conn);
            conn.setAutoCommit(false);

            try {
                try (PreparedStatement psProg = conn.prepareStatement(sqlProgresso)) {
                    psProg.setInt(1, usuarioId);
                    psProg.setBoolean(2, inicialEscolhido);
                    psProg.setInt(3, pj.mapaAtual);
                    psProg.setInt(4, pj.player.worldX);
                    psProg.setInt(5, pj.player.worldY);
                    psProg.setBoolean(6, pj.campanha.isCorredorLiberado());
                    psProg.setBoolean(7, igor != null && igor.foiDerrotado());
                    psProg.setBoolean(8, godtheus != null && godtheus.foiDerrotado());
                    psProg.setBoolean(9, tho != null && tho.foiDerrotado());
                    psProg.setBoolean(10, oger != null && oger.foiDerrotado());
                    psProg.setInt(11, pj.inventario.getPokebolas());
                    psProg.setString(12, pj.campanha.getFinalJogo().name());
                    psProg.setBoolean(13, pj.campanha.isWilsonDerrotado());
                    psProg.executeUpdate();
                }

                try (PreparedStatement psDel = conn.prepareStatement(sqlLimparEquipe)) {
                    psDel.setInt(1, usuarioId);
                    psDel.executeUpdate();
                }

                List<Pokemon> equipe = pj.equipePokemon.getEquipe();
                try (PreparedStatement psEq = conn.prepareStatement(sqlInserirPokemon)) {
                    for (int i = 0; i < equipe.size(); i++) {
                        Pokemon p = equipe.get(i);
                        psEq.setInt(1, usuarioId);
                        psEq.setInt(2, i + 1);
                        psEq.setString(3, p.nome.toLowerCase());
                        psEq.setInt(4, p.nivel);
                        psEq.setInt(5, p.experiencia);
                        psEq.setInt(6, p.hpAtual);
                        psEq.setInt(7, p.hpMaximo);
                        psEq.addBatch();
                    }
                    psEq.executeBatch();
                }

                conn.commit();
                System.out.println("[PokeIF-DB] Progresso salvo no MySQL para usuario_id=" + usuarioId);

            } catch (SQLException exTx) {
                conn.rollback();
                throw exTx;
            }

        } catch (SQLException e) {
            System.err.println("[PokeIF-DB] Erro ao salvar progresso: " + e.getMessage());
        }
    }

    // Le o save no MySQL e busca os Pokemon na PokeAPI (seguro para rodar em thread de carregamento)
    public static DadosSave carregarDadosSave(int usuarioId) {
        if (!ConexaoDB.testarConexao()) {
            return null;
        }

        String sqlProgresso =
            "SELECT inicial_escolhido, mapa_atual, pos_x, pos_y, pokebolas, " +
            "       chefe_igor_derrotado, chefe_godtheus_derrotado, chefe_tho_derrotado, chefe_oger_derrotado, " +
            "       final_jogo " +
            "FROM pokeif_progresso WHERE usuario_id = ?";

        String sqlEquipe =
            "SELECT slot, nome_pokemon, nivel, xp, hp_atual FROM pokeif_equipe " +
            "WHERE usuario_id = ? ORDER BY slot ASC";

        try (Connection conn = ConexaoDB.conectar()) {
            garantirColunasAtualizadas(conn);

            try (PreparedStatement psProg = conn.prepareStatement(sqlProgresso)) {
                psProg.setInt(1, usuarioId);

                try (ResultSet rs = psProg.executeQuery()) {
                    if (!rs.next() || !rs.getBoolean("inicial_escolhido")) {
                        return null;
                    }

                    int mapaSalvo = rs.getInt("mapa_atual");
                    int posX = rs.getInt("pos_x");
                    int posY = rs.getInt("pos_y");
                    int pokebolas = rs.getInt("pokebolas");
                    boolean igorOk = rs.getBoolean("chefe_igor_derrotado");
                    boolean godtheusOk = rs.getBoolean("chefe_godtheus_derrotado");
                    boolean thoOk = rs.getBoolean("chefe_tho_derrotado");
                    boolean ogerOk = rs.getBoolean("chefe_oger_derrotado");
                    FinalJogo finalJogo = parseFinalJogo(rs.getString("final_jogo"));

                    EquipePokemon equipeRestaurada = new EquipePokemon();
                    try (PreparedStatement psEq = conn.prepareStatement(sqlEquipe)) {
                        psEq.setInt(1, usuarioId);
                        try (ResultSet rsEq = psEq.executeQuery()) {
                            while (rsEq.next()) {
                                int slot = rsEq.getInt("slot");
                                String nomePoke = rsEq.getString("nome_pokemon");
                                int nivel = rsEq.getInt("nivel");
                                int xp = rsEq.getInt("xp");
                                int hpAtual = rsEq.getInt("hp_atual");

                                try {
                                    Pokemon p = PokemonAPI.buscarPokemon(nomePoke.toLowerCase());
                                    p.definirNivel(nivel);
                                    p.experiencia = xp;
                                    carregarGolpesSalvos(p, godtheusOk && slot == 1);
                                    p.hpAtual = Math.max(0, Math.min(hpAtual, p.hpMaximo));
                                    equipeRestaurada.adicionarPokemon(p);
                                } catch (Exception exApi) {
                                    System.err.println("[PokeIF-DB] Falha ao restaurar Pokemon " + nomePoke + ": " + exApi.getMessage());
                                }
                            }
                        }
                    }

                    if (equipeRestaurada.getQuantidade() == 0) {
                        return null;
                    }

                    Pokemon mewtwoRecompensa = null;
                    if (finalJogo == FinalJogo.VITORIA_WILSON) {
                        try {
                            mewtwoRecompensa = PokemonAPI.buscarPokemon("mewtwo");
                            mewtwoRecompensa.definirNivel(55);
                        } catch (Exception exMewtwo) {
                            System.err.println("[PokeIF-DB] Falha ao restaurar Mewtwo: " + exMewtwo.getMessage());
                        }
                    }

                    return new DadosSave(
                        mapaSalvo, posX, posY, pokebolas,
                        igorOk, godtheusOk, thoOk, ogerOk,
                        finalJogo, equipeRestaurada, mewtwoRecompensa
                    );
                }
            }

        } catch (SQLException e) {
            System.err.println("[PokeIF-DB] Erro ao carregar progresso: " + e.getMessage());
            return null;
        }
    }

    // Aplica o save carregado no PainelDeJogo (executar na fila de eventos do Swing)
    public static void aplicarSaveNoPainel(DadosSave dados, PainelDeJogo pj) {
        if (dados == null || pj == null) {
            return;
        }

        // 1. Restaurar equipe e inventario
        pj.equipePokemon = dados.equipe;
        pj.menuPokemon = new MenuPokemon(pj.equipePokemon);
        pj.inventario.definirPokebolas(dados.pokebolas);

        // 2. Restaurar chefes derrotados na ordem da campanha
        if (dados.igorOk) {
            Chefe c = pj.campanha.getGerenciadorChefes().buscarChefe("Igor Pain");
            if (c != null) pj.campanha.registrarVitoria(c);
        }
        if (dados.godtheusOk) {
            Chefe c = pj.campanha.getGerenciadorChefes().buscarChefe("Godtheus");
            if (c != null) pj.campanha.registrarVitoria(c);
        }
        if (dados.thoOk) {
            Chefe c = pj.campanha.getGerenciadorChefes().buscarChefe("Tho+");
            if (c != null) pj.campanha.registrarVitoria(c);
        }
        if (dados.ogerOk) {
            Chefe c = pj.campanha.getGerenciadorChefes().buscarChefe("Oger");
            if (c != null) pj.campanha.registrarVitoria(c);
        }

        // 3. Restaurar mapa e coordenadas do jogador
        switch (dados.mapaAtual) {
            case 2:
                pj.mapaAtual = 2;
                pj.tileM.loadMap("/maps/Map002.png");
                pj.cChecker.loadMap002Collisions();
                break;
            case 3:
                pj.mapaAtual = 3;
                pj.tileM.loadMap("/maps/Map003.png");
                pj.cChecker.loadMap003Collisions();
                break;
            case 4:
                pj.mapaAtual = 4;
                pj.tileM.loadMap("/maps/Map004.png");
                pj.cChecker.loadMap004Collisions();
                break;
            default:
                pj.mapaAtual = 1;
                pj.tileM.loadMap("/maps/Map001.png");
                pj.cChecker.loadMap001Collisions();
                break;
        }

        pj.player.worldX = dados.posX;
        pj.player.worldY = dados.posY;
        pj.tileM.updateCamera();

        // 4. Restaurar final da campanha (Wilson), se ja encerrado
        if (dados.finalJogo == FinalJogo.DESAFIO_RECUSADO) {
            pj.campanha.recusarDesafioWilson();
            pj.telaFinal.abrir();
        } else if (dados.finalJogo == FinalJogo.DERROTA_WILSON) {
            pj.campanha.registrarDerrotaWilson();
            pj.telaFinal.abrir();
        } else if (dados.finalJogo == FinalJogo.VITORIA_WILSON && dados.mewtwoRecompensa != null) {
            pj.campanha.registrarVitoriaWilson(dados.mewtwoRecompensa);
            pj.telaFinal.abrir();
        }

        System.out.println("[PokeIF-DB] Save carregado com sucesso para usuario_id=" + pj.usuarioId);
    }

    private static FinalJogo parseFinalJogo(String valor) {
        if (valor == null || valor.isBlank()) {
            return FinalJogo.NENHUM;
        }
        try {
            return FinalJogo.valueOf(valor);
        } catch (IllegalArgumentException e) {
            return FinalJogo.NENHUM;
        }
    }

    // Restaura golpes de iniciais (incluindo evolucoes e golpe especial de Godtheus) ou selvagens
    private static void carregarGolpesSalvos(Pokemon p, boolean golpeEspecialGodtheus) throws Exception {
        String nome = p.nome.toLowerCase();
        String[] golpes;

        switch (nome) {
            case "bulbasaur":
            case "ivysaur":
            case "venusaur":
                golpes = new String[] {
                    "tackle",
                    "growl",
                    golpeEspecialGodtheus ? "razor-leaf" : "vine-whip",
                    "leech-seed"
                };
                break;

            case "charmander":
            case "charmeleon":
            case "charizard":
                golpes = new String[] {
                    "scratch",
                    "growl",
                    golpeEspecialGodtheus ? "flamethrower" : "ember",
                    "smokescreen"
                };
                break;

            case "squirtle":
            case "wartortle":
            case "blastoise":
                golpes = new String[] {
                    "tackle",
                    "tail-whip",
                    golpeEspecialGodtheus ? "water-pulse" : "water-gun",
                    "withdraw"
                };
                break;

            default:
                PokemonAPI.carregarGolpesSelvagens(p);
                return;
        }

        for (String nomeGolpe : golpes) {
            Golpe golpe = PokemonAPI.buscarGolpe(nomeGolpe);
            p.aprenderGolpe(golpe);
        }
    }

    // Apaga o save do usuario ao reiniciar campanha (Game Over ou Tela Final)
    public static void resetarProgresso(int usuarioId) {
        if (!ConexaoDB.testarConexao()) {
            return;
        }

        try (Connection conn = ConexaoDB.conectar()) {
            try (PreparedStatement ps1 = conn.prepareStatement("DELETE FROM pokeif_equipe WHERE usuario_id = ?")) {
                ps1.setInt(1, usuarioId);
                ps1.executeUpdate();
            }
            try (PreparedStatement ps2 = conn.prepareStatement("DELETE FROM pokeif_progresso WHERE usuario_id = ?")) {
                ps2.setInt(1, usuarioId);
                ps2.executeUpdate();
            }
            System.out.println("[PokeIF-DB] Save resetado no MySQL para usuario_id=" + usuarioId);
        } catch (SQLException e) {
            System.err.println("[PokeIF-DB] Erro ao resetar progresso: " + e.getMessage());
        }
    }
}