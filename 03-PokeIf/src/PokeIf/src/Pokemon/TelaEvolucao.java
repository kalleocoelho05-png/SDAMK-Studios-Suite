
package Pokemon;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.event.KeyEvent;
import java.awt.image.BufferedImage;
import java.util.concurrent.CompletableFuture;

public class TelaEvolucao {

    public boolean ativo = false;

    private Pokemon pokemon;
    private CompletableFuture<Pokemon> proximaForma;

    private String nomeAnterior;

    private BufferedImage spriteAnterior;

    private int fase = 0;

    private int contador = 0;

    private boolean evoluiu = false;


 // ========================================
 // INICIAR EVOLUÇÃO UNIVERSAL
 // V7.5.0
 // ========================================

 public void iniciar(Pokemon pokemon) {

     if (pokemon == null ||
         !pokemon.podeEvoluir()) {

         return;
     }

     this.pokemon = pokemon;

     // Impede evolução fora da animação

     pokemon.evolucaoAutomatica = false;

     // Salvar informações anteriores

     nomeAnterior = pokemon.nome;

     spriteAnterior = pokemon.spriteFrente;

     // Reiniciar animação

     fase = 0;

     contador = 0;

     evoluiu = false;

     ativo = true;

     System.out.println("====================");
     System.out.println("TELA DE EVOLUCAO");
     System.out.println("====================");

     System.out.println(
         "Pokemon: " + pokemon.nome
     );

     System.out.println(
         "Nivel: " + pokemon.nivel
     );

     System.out.println(
         "Proxima evolucao: "
         + pokemon.getProximaEvolucao()
     );
 }

    // ========================================
    // ATUALIZAR ANIMAÇÃO
    // ========================================

    public void update() {

        if (!ativo) {
            return;
        }

        if (fase == 1) {

            contador++;

            // EVOLUIR APÓS 3 SEGUNDOS

            if (contador >= 180 && proximaForma.isDone()) {
                evoluiu = Evolucao.aplicar(pokemon, proximaForma.join());
                proximaForma = null;

                fase = 2;

                contador = 0;
            }
        }
    }

    // ========================================
    // DESENHAR TELA
    // ========================================

    public void draw(Graphics2D g2,
                     int largura, int altura) {

        if (!ativo || pokemon == null) {
            return;
        }

        // FUNDO

        g2.setColor(new Color(28, 20, 44));

        g2.fillRect(0, 0, largura, altura);

        // TÍTULO

        g2.setColor(new Color(196, 160, 255));

        g2.setFont(new Font("Arial", Font.BOLD, 36));

        centralizarTexto(
            g2, "PokéIF", largura, 55
        );

        g2.setFont(new Font("Arial", Font.BOLD, 20));

        centralizarTexto(
            g2, "EVOLUÇÃO POKÉMON", largura, 90
        );

        // PLATAFORMA

        g2.setColor(new Color(75, 50, 115));

        g2.fillOval(
            largura / 2 - 155,
            altura / 2 + 65,
            310, 65
        );

        g2.setColor(new Color(145, 101, 216));

        g2.drawOval(
            largura / 2 - 155,
            altura / 2 + 65,
            310, 65
        );

        // DESENHAR FASE ATUAL

        if (fase == 0) {

            desenharSprite(
                g2, spriteAnterior, largura, altura
            );

            desenharMensagem(
                g2, largura, altura,
                nomeAnterior.toUpperCase()
                + " está pronto para evoluir!",
                "Pressione E para iniciar"
            );

        } else if (fase == 1) {

            desenharAnimacao(g2, largura, altura);

            desenharMensagem(
                g2, largura, altura,
                "Evoluindo...",
                contador < 180 ? "Aguarde a transformação" : "Carregando dados da PokéAPI..."
            );

        } else if (fase == 2) {

            desenharSprite(
                g2, pokemon.spriteFrente,
                largura, altura
            );

            if (evoluiu) {

                desenharMensagem(
                    g2, largura, altura,
                    nomeAnterior.toUpperCase()
                    + " evoluiu para "
                    + pokemon.nome.toUpperCase() + "!",
                    "Pressione E para continuar"
                );

            } else {

                desenharMensagem(
                    g2, largura, altura,
                    "Evolução pendente. Tente após outra vitória.",
                    "Pressione E para continuar"
                );
            }
        }
    }

    // ========================================
    // DESENHAR SPRITE
    // ========================================

    private void desenharSprite(Graphics2D g2,
                                BufferedImage sprite,
                                int largura,
                                int altura) {

        if (sprite == null) {
            return;
        }

        int tamanho = 240;

        int x = largura / 2 - tamanho / 2;

        int y = altura / 2 - tamanho / 2;

        g2.drawImage(
            sprite, x, y,
            tamanho, tamanho, null
        );
    }

    // ========================================
    // ANIMAÇÃO DE EVOLUÇÃO
    // ========================================

    private void desenharAnimacao(Graphics2D g2,
                                  int largura,
                                  int altura) {

        int centroX = largura / 2;

        int centroY = altura / 2;

        // EFEITO DE ENERGIA

        int raio = 100 + (int) (
            Math.sin(contador * 0.08) * 25
        );

        g2.setColor(new Color(145, 101, 216, 80));

        g2.fillOval(
            centroX - raio,
            centroY - raio,
            raio * 2,
            raio * 2
        );

        // CÍRCULOS DE ENERGIA

        for (int i = 0; i < 3; i++) {

            int tamanho = raio * 2 + i * 30;

            g2.setColor(
                new Color(196, 160, 255, 100)
            );

            g2.drawOval(
                centroX - tamanho / 2,
                centroY - tamanho / 2,
                tamanho,
                tamanho
            );
        }

        // SPRITE ORIGINAL

        desenharSprite(
            g2, spriteAnterior, largura, altura
        );

        // EFEITO SUAVE DE TRANSFORMAÇÃO

        int intensidade = (int) (
            65 + Math.sin(contador * 0.08) * 60
        );

        g2.setColor(
            new Color(255, 255, 255, intensidade)
        );

        g2.fillOval(
            centroX - 100,
            centroY - 100,
            200, 200
        );
    }

    // ========================================
    // CAIXA DE MENSAGENS
    // ========================================

    private void desenharMensagem(Graphics2D g2,
                                  int largura,
                                  int altura,
                                  String mensagem,
                                  String instrucao) {

        int x = 25;

        int y = altura - 145;

        int larguraCaixa = largura - 50;

        int alturaCaixa = 115;

        // FUNDO

        g2.setColor(new Color(45, 32, 65));

        g2.fillRoundRect(
            x, y, larguraCaixa,
            alturaCaixa, 20, 20
        );

        // BORDA

        g2.setColor(new Color(145, 101, 216));

        g2.drawRoundRect(
            x, y, larguraCaixa,
            alturaCaixa, 20, 20
        );

        // MENSAGEM

        g2.setColor(Color.WHITE);

        g2.setFont(new Font("Arial", Font.BOLD, 20));

        centralizarTexto(
            g2, mensagem, largura, y + 40
        );

        // INSTRUÇÃO

        g2.setColor(new Color(196, 160, 255));

        g2.setFont(new Font("Arial", Font.PLAIN, 16));

        centralizarTexto(
            g2, instrucao, largura, y + 85
        );
    }

    // ========================================
    // CENTRALIZAR TEXTO
    // ========================================

    private void centralizarTexto(Graphics2D g2,
                                  String texto,
                                  int largura,
                                  int y) {

        int larguraTexto =
            g2.getFontMetrics().stringWidth(texto);

        int x = (largura - larguraTexto) / 2;

        g2.drawString(texto, x, y);
    }


 // ========================================
 // CONTROLES DA EVOLUÇÃO
 // ========================================

 public void controlar(int tecla) {

     if (!ativo) {

         return;
     }

     if (tecla != KeyEvent.VK_E &&
         tecla != KeyEvent.VK_ENTER) {

         return;
     }

     // INICIAR TRANSFORMAÇÃO

     if (fase == 0) {

         String nome = pokemon.getProximaEvolucao();
         proximaForma = CompletableFuture.supplyAsync(() -> {
             try {
                 return PokemonAPI.buscarPokemon(nome);
             } catch (Exception e) {
                 if (e instanceof InterruptedException) Thread.currentThread().interrupt();
                 System.err.println("Falha na evolução: " + e.getMessage());
                 return null;
             }
         });
         fase = 1;

         contador = 0;

     // FINALIZAR TRANSFORMAÇÃO

     } else if (fase == 2) {

         // Verificar outra evolução disponível

         if (evoluiu &&
             pokemon.podeEvoluir()) {

             System.out.println(
                 pokemon.nome
                 + " possui outra evolucao pendente!"
             );

             // Iniciar próxima transformação

             iniciar(pokemon);

         } else {

             fechar();
         }
     }
 }


//========================================
//FECHAR TELA DE EVOLUÇÃO
//========================================

public void fechar() {

  if (pokemon != null) {

      pokemon.evolucaoPendente =
          pokemon.podeEvoluir();

      pokemon.evolucaoAutomatica = true;
  }

  ativo = false;

  fase = 0;

  contador = 0;

  evoluiu = false;

  pokemon = null;

  nomeAnterior = null;

  spriteAnterior = null;
}

}
