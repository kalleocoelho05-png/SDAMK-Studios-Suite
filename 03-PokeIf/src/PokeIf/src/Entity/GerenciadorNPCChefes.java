
package Entity;

import java.awt.Graphics2D;
import java.util.ArrayList;
import java.util.List;

import Pokemon.Chefe;
import Principal.PainelDeJogo;

public class GerenciadorNPCChefes {

    // Referência ao painel principal do jogo
    private final PainelDeJogo pj;

    // Lista dos chefes presentes nos mapas
    private final List<NPCChefe> npcsChefes =
        new ArrayList<>();

    // ========================================
    // 1. CONSTRUTOR
    // ========================================

    public GerenciadorNPCChefes(PainelDeJogo pj) {

        this.pj = pj;
    }

    // ========================================
    // 2. ADICIONAR CHEFE AO MAPA
    // ========================================


 // ========================================
 // 2. ADICIONAR CHEFE AO MAPA
 // ========================================

 public void adicionarChefe(
         String nome, int mapa, int x, int y) {

     Chefe chefe = pj.campanha
         .getGerenciadorChefes()
         .buscarChefe(nome);

     if (chefe == null) {

         System.out.println(
             "Chefe nao encontrado: " + nome
         );

         return;
     }

     adicionarChefe(chefe, mapa, x, y);
 }

 // ========================================
 // 2.1 - ADICIONAR CHEFE ESPECIAL
 // V7.10.0
 // ========================================

 public void adicionarChefe(
         Chefe chefe, int mapa, int x, int y) {

     if (chefe == null) {

         return;
     }

     // Evitar cadastro duplicado

     if (buscarChefe(chefe.nome) != null) {

         return;
     }

     // Criar representação física

     NPCChefe npc = new NPCChefe(
         pj, chefe, mapa, x, y
     );

     npcsChefes.add(npc);

     System.out.println(
         chefe.nome + " adicionado ao mapa " + mapa
     );
 }

    // ========================================
    // 3. BUSCAR CHEFE PELO NOME
    // ========================================

    public NPCChefe buscarChefe(String nome) {

        for (NPCChefe npc : npcsChefes) {

            if (npc.chefe.nome.equalsIgnoreCase(nome)) {

                return npc;
            }
        }

        return null;
    }

    // ========================================
    // 4. BUSCAR CHEFE PRÓXIMO DO JOGADOR
    // ========================================

    public NPCChefe buscarChefeProximo() {

        for (NPCChefe npc : npcsChefes) {

            if (npc.estaProximo()) {

                return npc;
            }
        }

        return null;
    }

    // ========================================
    // 5. RETORNAR LISTA DOS CHEFES
    // ========================================

    public List<NPCChefe> getChefes() {

        return List.copyOf(npcsChefes);
    }

    // ========================================
    // 6. DESENHAR OS CHEFES
    // ========================================

    public void draw(Graphics2D g2,
                     int cameraX,
                     int cameraY) {

        for (NPCChefe npc : npcsChefes) {

            // Desenha somente os chefes do mapa atual
            if (npc.estaNoMapaAtual()) {

                npc.draw(g2, cameraX, cameraY);
            }
        }
    }
}
