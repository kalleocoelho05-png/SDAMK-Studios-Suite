
package Principal;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.event.KeyEvent;

public class TelaGameOver {

    // ========================================
    // 1. ATRIBUTOS
    // ========================================

    private final PainelDeJogo pj;

    public volatile boolean ativo = false;

    private int opcaoSelecionada = 0;

    private final String[] opcoes = {
        "Reiniciar campanha",
        "Sair do jogo"
    };

    // ========================================
    // 2. CONSTRUTOR
    // ========================================

    public TelaGameOver(PainelDeJogo pj) {

        this.pj = pj;
    }

    // ========================================
    // 3. ABRIR GAME OVER
    // ========================================

    public void abrir() {

        opcaoSelecionada = 0;

        ativo = true;

        System.out.println("====================");
        System.out.println("GAME OVER");
        System.out.println("====================");
    }

    // ========================================
    // 4. FECHAR GAME OVER
    // ========================================

    public void fechar() {

        ativo = false;
    }

    // ========================================
    // 5. DESENHAR TELA
    // ========================================

    public void draw(Graphics2D g2,
                     int largura, int altura) {

        if (!ativo) {

            return;
        }

        // FUNDO ROXO ESCURO

        g2.setColor(new Color(23, 16, 32));

        g2.fillRect(0, 0, largura, altura);

        // TÍTULO DO JOGO

        g2.setFont(
            new Font("Arial", Font.BOLD, 28)
        );

        g2.setColor(new Color(196, 160, 255));

        centralizarTexto(
            g2, "PokéIF", largura, 70
        );

        // TÍTULO GAME OVER

        g2.setFont(
            new Font("Arial", Font.BOLD, 64)
        );

        g2.setColor(new Color(228, 98, 98));

        centralizarTexto(
            g2, "GAME OVER", largura, 170
        );

        // MENSAGENS

        g2.setFont(
            new Font("Arial", Font.PLAIN, 20)
        );

        g2.setColor(Color.WHITE);

        centralizarTexto(
            g2,
            "Felipe perdeu o primeiro desafio!",
            largura,
            220
        );

        g2.setColor(new Color(196, 160, 255));

        centralizarTexto(
            g2,
            "Tente novamente e derrote Igor Pain.",
            largura,
            255
        );

        // ====================================
        // 6. DESENHAR OPÇÕES
        // ====================================

        int larguraBotao = 360;
        int alturaBotao = 60;

        int x = (largura - larguraBotao) / 2;

        for (int i = 0; i < opcoes.length; i++) {

            int y = 310 + i * 85;

            boolean selecionado =
                i == opcaoSelecionada;

            // Fundo do botão

            if (selecionado) {

                g2.setColor(
                    new Color(100, 65, 155)
                );

            } else {

                g2.setColor(
                    new Color(45, 32, 65)
                );
            }

            g2.fillRoundRect(
                x, y,
                larguraBotao, alturaBotao,
                18, 18
            );

            // Borda

            g2.setColor(
                new Color(145, 101, 216)
            );

            g2.drawRoundRect(
                x, y,
                larguraBotao, alturaBotao,
                18, 18
            );

            // Texto da opção

            g2.setColor(Color.WHITE);

            g2.setFont(
                new Font("Arial", Font.BOLD, 20)
            );

            String texto = opcoes[i];

            if (selecionado) {

                texto = "> " + texto;
            }

            centralizarTexto(
                g2, texto, largura, y + 37
            );
        }

        // INSTRUÇÕES

        g2.setFont(
            new Font("Arial", Font.PLAIN, 16)
        );

        g2.setColor(new Color(196, 160, 255));

        centralizarTexto(
            g2,
            "W / S - Selecionar | E - Confirmar",
            largura,
            altura - 35
        );
    }

    // ========================================
    // 7. CENTRALIZAR TEXTO
    // ========================================

    private void centralizarTexto(
            Graphics2D g2,
            String texto,
            int largura,
            int y) {

        int larguraTexto =
            g2.getFontMetrics().stringWidth(texto);

        int x = (largura - larguraTexto) / 2;

        g2.drawString(texto, x, y);
    }

    // ========================================
    // 8. CONTROLES
    // ========================================

    public void controlar(int tecla) {

        if (!ativo) {

            return;
        }

        // Selecionar opção anterior

        if (tecla == KeyEvent.VK_W ||
            tecla == KeyEvent.VK_UP) {

            opcaoSelecionada = Math.max(
                0, opcaoSelecionada - 1
            );
        }

        // Selecionar próxima opção

        if (tecla == KeyEvent.VK_S ||
            tecla == KeyEvent.VK_DOWN) {

            opcaoSelecionada = Math.min(
                opcoes.length - 1,
                opcaoSelecionada + 1
            );
        }

        // Confirmar opção

        if (tecla == KeyEvent.VK_E ||
            tecla == KeyEvent.VK_ENTER) {

            if (opcaoSelecionada == 0) {

                pj.solicitarReinicioCampanha();

            } else {

                System.exit(0);
            }
        }
    }
}
