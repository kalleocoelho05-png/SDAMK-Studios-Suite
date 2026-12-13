
package Principal;

import java.awt.Component;
import java.awt.Rectangle;
import javax.swing.JOptionPane;
import Pokemon.Campanha;

public class Catraca {

    // Controle da autorização de entrada
    private boolean entradaLiberada = false;

    // Áreas da catraca
    private Rectangle areaInteracao;
    private Rectangle areaPassagem;

    public Catraca(int escala) {

        // Área de interação na recepção
        areaInteracao = new Rectangle(
            380 * escala,
            144 * escala,
            145 * escala,
            48 * escala
        );

        // Área das catracas funcionais
        areaPassagem = new Rectangle(
            380 * escala,
            96 * escala,
            145 * escala,
            48 * escala
        );
    }

    // Verifica se Felipe está próximo da catraca
    public boolean estaProximo(Rectangle jogador) {

        return areaInteracao.intersects(jogador);
    }

    // Retorna a área de passagem
    public Rectangle getAreaPassagem() {

        return areaPassagem;
    }

    // Valida a senha digitada
    public boolean validarSenha(String senhaDigitada) {

        // Permitir espaços de agrupamento e o ponto da antiga fala de Igor.
        String codigo = senhaDigitada == null ? ""
                : senhaDigitada.strip().replace(" ", "").replaceFirst("\\.$", "");
        entradaLiberada = Campanha.SENHA_CATRACA.equals(codigo);

        return entradaLiberada;
    }

    // Verifica se a entrada está liberada
    public boolean isEntradaLiberada() {

        return entradaLiberada;
    }

    // Bloqueia novamente a entrada
    public void bloquearEntrada() {

        entradaLiberada = false;
    }

    public void solicitarSenha(Component painel) {
        String aviso = "Digite os oito números da senha de Igor Pain.";
        String tentativa = "";
        while (!entradaLiberada) {
            // O código é uma pista do jogo. Deixe os dígitos visíveis para conferência.
            tentativa = (String) JOptionPane.showInputDialog(
                    painel, aviso, "Catraca", JOptionPane.QUESTION_MESSAGE,
                    null, null, tentativa);
            if (tentativa == null) return;
            if (validarSenha(tentativa)) {
                JOptionPane.showMessageDialog(painel, "Acesso liberado!");
                return;
            }
            aviso = "Senha incorreta. Confira os oito números e tente novamente.\n"
                    + "Se esqueceu a senha, cancele e fale com o Tio da recepção.";
        }
    }
}
