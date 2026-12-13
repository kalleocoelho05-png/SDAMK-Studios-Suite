package Principal;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

import Pokemon.FinalJogo;
import Pokemon.Pokemon;

public final class TelaFinal {
    private static final Color LILAS = new Color(204, 177, 255);
    private static final Color OURO = new Color(255, 213, 112);
    private static final Color FUNDO = new Color(28, 19, 46);
    private static final Color CARTAO = new Color(54, 36, 84);

    private final PainelDeJogo painel;
    private boolean ativa;

    public TelaFinal(PainelDeJogo painel) {
        this.painel = painel;
    }

    public boolean isAtiva() {
        return ativa;
    }

    public void abrir() {
        ativa = painel.campanha.jogoEncerrado() && !painel.dialogo.ativo;
    }

    public void fechar() {
        ativa = false;
    }

    public void draw(Graphics2D g, int largura, int altura) {
        if (!ativa) return;

        FinalJogo resultado = painel.campanha.getFinalJogo();
        boolean venceu = resultado == FinalJogo.VITORIA_WILSON;
        int centro = largura / 2;
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
                RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
        g.setColor(FUNDO);
        g.fillRect(0, 0, largura, altura);

        texto(g, "PokéIF", centro, 64, 28, LILAS);
        texto(g, venceu ? "CONGRATULATIONS!" : "JOGO TERMINADO",
                centro, 151, 46, venceu ? OURO : Color.WHITE);
        texto(g, "4 de 4 chefes derrotados", centro, 195, 18, LILAS);

        g.setColor(CARTAO);
        g.fillRoundRect(centro - 262, 236, 524, 162, 22, 22);
        if (venceu) {
            desenharRecompensa(g, painel.campanha.getRecompensaFinal(), centro);
        } else {
            boolean recusou = resultado == FinalJogo.DESAFIO_RECUSADO;
            texto(g, recusou ? "Hora da aula!" : "Não foi dessa vez, Felipe!",
                    centro, 304, 25, Color.WHITE);
            texto(g, recusou ? "Você escolheu voltar para a sua carteira."
                    : "Wilson venceu o último desafio.", centro, 348, 18, LILAS);
        }

        g.setColor(new Color(105, 69, 165));
        g.fillRoundRect(centro - 155, altura - 111, 310, 56, 16, 16);
        texto(g, "ENTER   •   Jogar novamente", centro, altura - 76, 19, Color.WHITE);
    }

    private void desenharRecompensa(Graphics2D g, Pokemon premio, int centro) {
        int x = centro;
        if (premio.spriteFrente != null) {
            g.drawImage(premio.spriteFrente, centro - 234, 221, 192, 192, null);
            x += 78;
        }
        texto(g, "RECOMPENSA FINAL", x, 282, 16, OURO);
        texto(g, premio.nome.toUpperCase(), x, 329, 30, Color.WHITE);
        texto(g, "Nível " + premio.nivel, x, 366, 20, LILAS);
    }

    private static void texto(Graphics2D g, String texto, int x, int y, int tamanho, Color cor) {
        g.setColor(cor);
        g.setFont(new Font("Arial", Font.BOLD, tamanho));
        g.drawString(texto, x - g.getFontMetrics().stringWidth(texto) / 2, y);
    }
}
