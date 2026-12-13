
package Pokemon;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.event.KeyEvent;

public class SelecaoPokemon {

    private Pokemon[] iniciais = new Pokemon[3];

    private int selecionado = 0;

    public boolean ativo = true;

    private EquipePokemon equipe;

    // CONSTRUTOR

    public SelecaoPokemon(EquipePokemon equipe)
            throws Exception {

        this.equipe = equipe;

        carregarIniciais();
    }

    // CARREGAR POKÉMON


private void carregarIniciais() throws Exception {

    iniciais[0] = PokemonAPI.buscarPokemon("bulbasaur");

    iniciais[1] = PokemonAPI.buscarPokemon("charmander");

    iniciais[2] = PokemonAPI.buscarPokemon("squirtle");

    // CARREGAR OS GOLPES

    for (Pokemon pokemon : iniciais) {

        PokemonAPI.carregarGolpesIniciais(pokemon);
    }
}

    // CONTROLE DA SELEÇÃO

    public void controlar(int tecla) {

        if (!ativo) {
            return;
        }

        if (tecla == KeyEvent.VK_A ||
            tecla == KeyEvent.VK_LEFT) {

            selecionado--;

            if (selecionado < 0) {
                selecionado = 2;
            }
        }

        if (tecla == KeyEvent.VK_D ||
            tecla == KeyEvent.VK_RIGHT) {

            selecionado++;

            if (selecionado > 2) {
                selecionado = 0;
            }
        }

        if (tecla == KeyEvent.VK_ENTER ||
            tecla == KeyEvent.VK_E) {

            confirmarEscolha();
        }
    }

    // CONFIRMAR POKÉMON

    public void confirmarEscolha() {

        if (!ativo) {
            return;
        }

        Pokemon escolhido = iniciais[selecionado];

        if (equipe.adicionarPokemon(escolhido)) {

            ativo = false;

            System.out.println(
                "Pokémon escolhido: " + escolhido.nome
            );
        }
    }

    // DESENHAR TELA

    public void draw(Graphics2D g2,
                     int largura, int altura) {

        if (!ativo) {
            return;
        }

        // FUNDO

        g2.setColor(new Color(28, 20, 44));

        g2.fillRect(0, 0, largura, altura);

        // TÍTULO

        g2.setFont(new Font("Arial", Font.BOLD, 36));

        g2.setColor(new Color(196, 160, 255));

        centralizarTexto(g2, "PokéIF", largura, 60);

        g2.setFont(new Font("Arial", Font.BOLD, 24));

        g2.setColor(Color.WHITE);

        centralizarTexto(
            g2,
            "Escolha seu Pokémon inicial",
            largura,
            105
        );

        // CARTÕES DOS POKÉMON

        int larguraCard = 210;
        int alturaCard = 220;
        int espaco = 20;

        int total = larguraCard * 3 + espaco * 2;

        int inicioX = (largura - total) / 2;

        for (int i = 0; i < 3; i++) {

            Pokemon p = iniciais[i];

            int x = inicioX +
                i * (larguraCard + espaco);

            int y = 140;

            // FUNDO DO CARTÃO

            if (i == selecionado) {

                g2.setColor(new Color(75, 47, 110));

            } else {

                g2.setColor(new Color(45, 32, 65));
            }

            g2.fillRoundRect(
                x, y,
                larguraCard, alturaCard,
                20, 20
            );

            // BORDA

            if (i == selecionado) {

                g2.setColor(new Color(196, 160, 255));

            } else {

                g2.setColor(new Color(100, 75, 130));
            }

            g2.drawRoundRect(
                x, y,
                larguraCard, alturaCard,
                20, 20
            );

            // SPRITE

            g2.drawImage(
                p.spriteFrente,
                x + 25,
                y + 5,
                160,
                160,
                null
            );

            // NOME

            g2.setColor(Color.WHITE);

            g2.setFont(
                new Font("Arial", Font.BOLD, 20)
            );

            centralizarNoCard(
                g2,
                p.nome.toUpperCase(),
                x,
                larguraCard,
                y + 180
            );

            // TIPO

            g2.setFont(
                new Font("Arial", Font.PLAIN, 16)
            );

            centralizarNoCard(
                g2,
                traduzirTipo(p.tipo),
                x,
                larguraCard,
                y + 205
            );
        }

        // ATRIBUTOS DO SELECIONADO

        Pokemon p = iniciais[selecionado];

        g2.setFont(new Font("Arial", Font.BOLD, 18));

        g2.setColor(Color.WHITE);

        centralizarTexto(
            g2,
            "Nível: " + p.nivel +
            "    HP: " + p.hpMaximo,
            largura,
            400
        );

        centralizarTexto(
            g2,
            "Ataque: " + p.ataque +
            "    Defesa: " + p.defesa +
            "    Velocidade: " + p.velocidade,
            largura,
            435
        );

        // INSTRUÇÕES

        g2.setFont(new Font("Arial", Font.PLAIN, 17));

        g2.setColor(new Color(196, 160, 255));

        centralizarTexto(
            g2,
            "A / D - Selecionar",
            largura,
            altura - 70
        );

        centralizarTexto(
            g2,
            "ENTER ou E - Confirmar",
            largura,
            altura - 40
        );
    }

    // CENTRALIZAR TEXTO NA TELA

    private void centralizarTexto(
            Graphics2D g2, String texto,
            int largura, int y) {

        int x = (largura -
            g2.getFontMetrics().stringWidth(texto)) / 2;

        g2.drawString(texto, x, y);
    }

    // CENTRALIZAR TEXTO NO CARTÃO

    private void centralizarNoCard(
            Graphics2D g2, String texto,
            int x, int largura, int y) {

        int textoX = x + (largura -
            g2.getFontMetrics().stringWidth(texto)) / 2;

        g2.drawString(texto, textoX, y);
    }

    // TRADUZIR TIPOS

    private String traduzirTipo(String tipo) {

        return tipo
            .replace("grass", "Planta")
            .replace("poison", "Veneno")
            .replace("fire", "Fogo")
            .replace("water", "Água");
    }
}
