
package Pokemon;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.util.List;

public class MenuPokemon {

    public boolean ativo = false;
    public boolean mostrarGolpes = false;

    private EquipePokemon equipe;

    // CONSTRUTOR

    public MenuPokemon(EquipePokemon equipe) {

        this.equipe = equipe;
    }

    // ABRIR E FECHAR MENU

    public void alternar() {

        ativo = !ativo;

        mostrarGolpes = false;
    }
 // ALTERNAR VISUALIZAÇÃO DOS GOLPES

    public void alternarGolpes() {

        if (ativo) {

            mostrarGolpes = !mostrarGolpes;
        }
    }

    // DESENHAR MENU

    public void draw(Graphics2D g2,
                     int largura, int altura) {

        if (!ativo) {
            return;
        }
        
     // EXIBIR TELA DE GOLPES

        if (mostrarGolpes) {

            desenharGolpes(g2, largura, altura);

            return;
        }

        // FUNDO ROXO ESCURO

        g2.setColor(new Color(28, 20, 44));
        g2.fillRect(0, 0, largura, altura);

        // QUALIDADE DOS SPRITES

        g2.setRenderingHint(
            RenderingHints.KEY_INTERPOLATION,
            RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR
        );

        // TÍTULO

        g2.setColor(new Color(196, 160, 255));
        g2.setFont(new Font("Arial", Font.BOLD, 30));

        g2.drawString("Equipe Pokémon", 30, 45);

        // QUANTIDADE DE POKÉMON

        g2.setFont(new Font("Arial", Font.PLAIN, 18));

        g2.drawString(
            equipe.getQuantidade() + " / 6",
            largura - 90, 45
        );

        List<Pokemon> pokemons = equipe.getEquipe();

        // CONFIGURAÇÕES DOS CARTÕES

        int larguraCard = (largura - 75) / 2;
        int alturaCard = 145;

        // SEIS ESPAÇOS DA EQUIPE

        for (int i = 0; i < 6; i++) {

            int coluna = i % 2;
            int linha = i / 2;

            int x = 25 + coluna * (larguraCard + 25);
            int y = 75 + linha * (alturaCard + 10);

            // FUNDO DO CARTÃO

            g2.setColor(new Color(45, 32, 65));

            g2.fillRoundRect(
                x, y,
                larguraCard, alturaCard,
                18, 18
            );

            // BORDA

            g2.setColor(new Color(145, 101, 216));

            g2.drawRoundRect(
                x, y,
                larguraCard, alturaCard,
                18, 18
            );

            if (i < pokemons.size()) {

                desenharPokemon(
                    g2, pokemons.get(i), x, y
                );

            } else {

                // ESPAÇO VAZIO

                g2.setColor(new Color(150, 135, 170));
                g2.setFont(new Font("Arial", Font.PLAIN, 18));

                g2.drawString(
                    "Espaço " + (i + 1) + " - Vazio",
                    x + 20,
                    y + 80
                );
            }
        }

        // INSTRUÇÕES

        g2.setColor(new Color(196, 160, 255));
        g2.setFont(new Font("Arial", Font.PLAIN, 16));

        String texto = "Pressione P para fechar";

        int textoX = (largura -
            g2.getFontMetrics().stringWidth(texto)) / 2;

        g2.drawString(texto, textoX, altura - 20);
    }

    // DESENHAR INFORMAÇÕES DO POKÉMON

    private void desenharPokemon(
            Graphics2D g2, Pokemon p,
            int x, int y) {

        // SPRITE

        g2.drawImage(
            p.spriteFrente,
            x + 5,
            y + 15,
            110,
            110,
            null
        );

        int infoX = x + 115;

        // NOME

        g2.setColor(Color.WHITE);
        g2.setFont(new Font("Arial", Font.BOLD, 19));

        g2.drawString(
            p.nome.toUpperCase(),
            infoX, y + 25
        );

        // TIPO E NÍVEL

        g2.setColor(new Color(196, 160, 255));
        g2.setFont(new Font("Arial", Font.PLAIN, 14));

        g2.drawString(
            traduzirTipo(p.tipo) + " | Nv. " + p.nivel,
            infoX, y + 45
        );

        // FUNDO DA BARRA DE VIDA

        g2.setColor(new Color(25, 20, 35));

        g2.fillRoundRect(
            infoX, y + 55,
            190, 12,
            8, 8
        );

        // CALCULAR VIDA

        double porcentagem = p.hpMaximo > 0
            ? (double) p.hpAtual / p.hpMaximo
            : 0;

        porcentagem = Math.max(
            0, Math.min(1, porcentagem)
        );

        int larguraHP = (int) (190 * porcentagem);

        // COR DA VIDA

        if (porcentagem > 0.5) {

            g2.setColor(new Color(50, 190, 100));

        } else if (porcentagem > 0.2) {

            g2.setColor(new Color(240, 190, 50));

        } else {

            g2.setColor(new Color(220, 60, 60));
        }

        g2.fillRoundRect(
            infoX, y + 55,
            larguraHP, 12,
            8, 8
        );

        // ATRIBUTOS

        g2.setColor(Color.WHITE);
        g2.setFont(new Font("Arial", Font.PLAIN, 14));

        g2.drawString(
            "HP: " + p.hpAtual + "/" + p.hpMaximo,
            infoX, y + 85
        );

        g2.drawString(
            "Ataque: " + p.ataque,
            infoX, y + 103
        );

        g2.drawString(
            "Defesa: " + p.defesa,
            infoX, y + 120
        );

        g2.drawString(
            "Velocidade: " + p.velocidade,
            infoX, y + 137
        );
    }

    // TRADUZIR TIPOS

    private String traduzirTipo(String tipo) {

        return tipo
            .replace("grass", "Planta")
            .replace("poison", "Veneno")
            .replace("fire", "Fogo")
            .replace("water", "Água")
            .replace("normal", "Normal");
    }
    

 // DESENHAR TELA DE GOLPES

 private void desenharGolpes(Graphics2D g2,
                             int largura, int altura) {

     // FUNDO

     g2.setColor(new Color(28, 20, 44));
     g2.fillRect(0, 0, largura, altura);

     // POKÉMON PRINCIPAL

     Pokemon p = equipe.getPokemonPrincipal();

     if (p == null) {
         return;
     }

     // TÍTULO

     g2.setColor(new Color(196, 160, 255));
     g2.setFont(new Font("Arial", Font.BOLD, 30));

     g2.drawString("Golpes do Pokémon", 30, 45);

     // SPRITE

     g2.drawImage(
         p.spriteFrente,
         30, 60, 120, 120,
         null
     );

     // NOME E NÍVEL

     g2.setColor(Color.WHITE);
     g2.setFont(new Font("Arial", Font.BOLD, 24));

     g2.drawString(
         p.nome.toUpperCase(), 170, 105
     );

     g2.setFont(new Font("Arial", Font.PLAIN, 18));

     g2.drawString(
         traduzirTipo(p.tipo) + " | Nv. " + p.nivel,
         170, 135
     );

     // LISTA DE GOLPES

     List<Golpe> golpes = p.getGolpes();

     int larguraCard = (largura - 75) / 2;
     int alturaCard = 150;

     for (int i = 0; i < 4; i++) {

         int coluna = i % 2;
         int linha = i / 2;

         int x = 25 + coluna * (larguraCard + 25);
         int y = 185 + linha * 165;

         // FUNDO DO CARTÃO

         g2.setColor(new Color(45, 32, 65));

         g2.fillRoundRect(
             x, y,
             larguraCard, alturaCard,
             18, 18
         );

         // BORDA

         g2.setColor(new Color(145, 101, 216));

         g2.drawRoundRect(
             x, y,
             larguraCard, alturaCard,
             18, 18
         );

         if (i < golpes.size()) {

             Golpe golpe = golpes.get(i);

             // NOME DO GOLPE

             g2.setColor(Color.WHITE);
             g2.setFont(new Font("Arial", Font.BOLD, 20));

             g2.drawString(
                 golpe.nome.toUpperCase(),
                 x + 15, y + 30
             );

             // TIPO

             g2.setFont(new Font("Arial", Font.PLAIN, 16));

             g2.setColor(new Color(196, 160, 255));

             g2.drawString(
                 "Tipo: " + traduzirTipo(golpe.tipo),
                 x + 15, y + 55
             );

             // ATRIBUTOS DO GOLPE

             g2.setColor(Color.WHITE);

             g2.drawString(
                 "Categoria: " + traduzirCategoria(golpe.categoria),
                 x + 15, y + 78
             );

             g2.drawString(
                 "Poder: " + golpe.poder,
                 x + 15, y + 100
             );

             g2.drawString(
                 "Precisão: " + golpe.precisao + "%",
                 x + 15, y + 122
             );

             g2.drawString(
                 "PP: " + golpe.ppAtual + "/" + golpe.ppMaximo,
                 x + 15, y + 143
             );

         } else {

             g2.setColor(Color.GRAY);

             g2.setFont(new Font("Arial", Font.PLAIN, 18));

             g2.drawString(
                 "Golpe vazio", x + 20, y + 80
             );
         }
     }

     // INSTRUÇÕES

     g2.setColor(new Color(196, 160, 255));
     g2.setFont(new Font("Arial", Font.PLAIN, 16));

     g2.drawString(
         "G - Voltar para equipe | P - Fechar",
         30, altura - 20
     );
 }

 // TRADUZIR CATEGORIA

 private String traduzirCategoria(String categoria) {

     return switch (categoria) {

         case "physical" -> "Físico";
         case "special" -> "Especial";
         case "status" -> "Status";

         default -> categoria;
     };
 }

}
