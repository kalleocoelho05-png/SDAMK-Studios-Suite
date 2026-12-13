
package Pokemon;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;

public class MenuMochila {

    // ========================================
    // 1. ESTADO DA MOCHILA
    // ========================================

    public boolean ativo = false;

    // ========================================
    // 2. INVENTÁRIO DO JOGADOR
    // ========================================

    private final Inventario inventario;

    // ========================================
    // 3. CONSTRUTOR
    // ========================================

    public MenuMochila(Inventario inventario) {

        this.inventario = inventario;
    }

    // ========================================
    // 4. ABRIR MOCHILA
    // ========================================

    public void abrir() {

        ativo = true;

        System.out.println("====================");
        System.out.println("MOCHILA ABERTA");
        System.out.println("====================");

        System.out.println(
            "Pokebolas: "
            + inventario.getPokebolas()
        );
    }

    // ========================================
    // 5. FECHAR MOCHILA
    // ========================================

    public void fechar() {

        ativo = false;

        System.out.println("Mochila fechada!");
    }

    // ========================================
    // 6. ALTERNAR MOCHILA
    // ========================================

    public void alternar() {

        if (ativo) {

            fechar();

        } else {

            abrir();
        }
    }

    // ========================================
    // 7. CONSULTAR POKÉBOLAS
    // ========================================

    public int getQuantidadePokebolas() {

        return inventario.getPokebolas();
    }

    // ========================================
    // 8. RETORNAR INVENTÁRIO
    // ========================================

    public Inventario getInventario() {

        return inventario;
    }
    


//========================================
//9. DESENHAR INTERFACE DA MOCHILA
//========================================

public void draw(Graphics2D g2,
              int largura, int altura) {

 if (!ativo) {

     return;
 }

 // FUNDO PRINCIPAL

 g2.setColor(new Color(28, 20, 44));

 g2.fillRect(0, 0, largura, altura);

 // TÍTULO

 g2.setColor(new Color(196, 160, 255));

 g2.setFont(
     new Font("Arial", Font.BOLD, 30)
 );

 g2.drawString(
     "MOCHILA DE FELIPE", 30, 50
 );

 // SUBTÍTULO

 g2.setFont(
     new Font("Arial", Font.PLAIN, 16)
 );

 g2.drawString(
     "Inventario de itens", 30, 75
 );

 // ====================================
 // CARTÃO DA POKÉBOLA
 // ====================================

 g2.setColor(new Color(100, 65, 155));

 g2.fillRoundRect(
     30, 110,
     largura - 60, 130,
     20, 20
 );

 // BORDA

 g2.setColor(new Color(196, 160, 255));

 g2.drawRoundRect(
     30, 110,
     largura - 60, 130,
     20, 20
 );

 // ÍCONE

 desenharPokebola(g2, 50, 135, 80);

 // NOME DO ITEM

 g2.setColor(Color.WHITE);

 g2.setFont(
     new Font("Arial", Font.BOLD, 24)
 );

 g2.drawString(
     "POKEBOLA", 155, 155
 );

 // QUANTIDADE

 g2.drawString(
     "x" + getQuantidadePokebolas(),
     largura - 130, 155
 );

 // DESCRIÇÃO

 g2.setFont(
     new Font("Arial", Font.PLAIN, 16)
 );

 g2.drawString(
     "Utilizada para capturar Pokemon selvagens.",
     155, 195
 );

 // ====================================
 // PAINEL DE INFORMAÇÕES
 // ====================================

 g2.setColor(new Color(45, 32, 65));

 g2.fillRoundRect(
     30, 265,
     largura - 60, 200,
     20, 20
 );

 g2.setColor(new Color(145, 101, 216));

 g2.drawRoundRect(
     30, 265,
     largura - 60, 200,
     20, 20
 );

 // TÍTULO DAS INFORMAÇÕES

 g2.setColor(new Color(196, 160, 255));

 g2.setFont(
     new Font("Arial", Font.BOLD, 20)
 );

 g2.drawString(
     "INFORMACOES DO ITEM", 50, 305
 );

 // INFORMAÇÕES

 g2.setColor(Color.WHITE);

 g2.setFont(
     new Font("Arial", Font.PLAIN, 17)
 );

 g2.drawString(
     "Categoria: Item de captura",
     50, 345
 );

 g2.drawString(
     "Utilizacao: Batalhas selvagens",
     50, 375
 );

 // VERIFICAR DISPONIBILIDADE

 if (inventario.possuiPokebolas()) {

     g2.setColor(new Color(50, 190, 100));

     g2.drawString(
         "Status: Disponivel",
         50, 410
     );

 } else {

     g2.setColor(new Color(228, 98, 98));

     g2.drawString(
         "Status: Sem Pokebolas",
         50, 410
     );
 }

 // ====================================
 // INSTRUÇÕES
 // ====================================

 g2.setColor(new Color(196, 160, 255));

 g2.setFont(
     new Font("Arial", Font.PLAIN, 16)
 );

 g2.drawString(
     "M / ESC - Fechar mochila",
     30, altura - 30
 );
}


//========================================
//10. DESENHAR POKÉBOLA
//========================================

private void desenharPokebola(
     Graphics2D g2,
     int x, int y,
     int tamanho) {

 // PARTE BRANCA

 g2.setColor(Color.WHITE);

 g2.fillOval(
     x, y, tamanho, tamanho
 );

 // PARTE VERMELHA

 g2.setColor(new Color(220, 65, 65));

 g2.fillArc(
     x, y, tamanho, tamanho,
     0, 180
 );

 // LINHA CENTRAL

 g2.setColor(new Color(30, 25, 40));

 g2.fillRect(
     x,
     y + tamanho / 2 - 3,
     tamanho,
     6
 );

 // CONTORNO

 g2.drawOval(
     x, y, tamanho, tamanho
 );

 // BOTÃO CENTRAL

 int centro = tamanho / 4;

 int centroX =
     x + (tamanho - centro) / 2;

 int centroY =
     y + (tamanho - centro) / 2;

 g2.fillOval(
     centroX, centroY,
     centro, centro
 );

 g2.setColor(Color.WHITE);

 g2.fillOval(
     centroX + 4,
     centroY + 4,
     centro - 8,
     centro - 8
 );
}


}
