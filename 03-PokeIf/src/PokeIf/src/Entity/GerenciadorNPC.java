
package Entity;
import java.awt.Rectangle;
import java.awt.Graphics2D;
import java.util.ArrayList;
import java.util.List;

import Principal.PainelDeJogo;

public class GerenciadorNPC {

    PainelDeJogo pj;

    public List<NPC> npcs = new ArrayList<>();

    // CONSTRUTOR

    public GerenciadorNPC(PainelDeJogo pj) {

        this.pj = pj;

        carregarNPCs();
    }

    // CARREGAR NPCs

    public void carregarNPCs() {

        npcs.clear();

	     // =====================================
	     // MAP002 - RECEPÇÃO
	     // =====================================
     // Adiciona o Tio da Recepção ao mapa.
     // Seu diálogo é controlado dinamicamente
     // pelo método getDialogo() da classe NPC.

     npcs.add(pj.tioRecepcao);

	     adicionarNPC("Aluno com óculos", 2,
	         120, 380, "sprite-1-5.png");
	
	     adicionarNPC("Aluna 01", 2,
	         240, 640, "sprite-2-1.png");
	
	     adicionarNPC("Aluno com boné", 2,
	         960, 780, "sprite-3-7.png");
	
	     adicionarNPC("Servidor do IFCE", 2,
	         960, 540, "sprite-7-5.png");

        // =====================================
        // MAP003 - CORREDOR DE SALAS
        // =====================================

	  // Aluno 01 transferido para a posição da Aluna 02

	     adicionarNPC("Aluno 01", 3,
	         400, 180, "sprite-1-1.png");

        adicionarNPC("Aluno 03", 3,
            880, 180, "sprite-3-1.png");

        adicionarNPC("Aluna 04", 3,
            1260, 180, "sprite-4-1.png");

        // Parte inferior do corredor

        adicionarNPC("Aluno 05", 3,
            240, 620, "sprite-4-5.png");

        adicionarNPC("Aluno 06", 3,
            560, 620, "sprite-5-1.png");

        adicionarNPC("Aluna 07", 3,
            960, 620, "sprite-5-5.png");

        adicionarNPC("Aluno 08", 3,
            1380, 620, "sprite-7-1.png");


        // =====================================
        // MAP004 - LABORATÓRIO DE INFORMÁTICA
        // =====================================

        // Primeira fileira

        adicionarAluno("Aluno 01", 120, 626, "sprite-1-1.png");
        adicionarAluno("Aluno 02", 216, 626, "sprite-1-2.png");

        adicionarAluno("Aluno 03", 600, 626, "sprite-1-3.png");
        adicionarAluno("Aluno 04", 696, 626, "sprite-1-4.png");

        adicionarAluno("Aluno 05", 1080, 626, "sprite-2-1.png");
        adicionarAluno("Aluno 06", 1176, 626, "sprite-2-2.png");

        // Segunda fileira

        adicionarAluno("Aluno 07", 120, 818, "sprite-2-3.png");
        adicionarAluno("Aluno 08", 216, 818, "sprite-2-4.png");

        adicionarAluno("Aluno 09", 1080, 818, "sprite-3-1.png");
        adicionarAluno("Aluno 10", 1176, 818, "sprite-3-2.png");

        // Bancada central

        adicionarAluno("Aluno 11", 504, 914, "sprite-3-3.png");
        adicionarAluno("Aluno 12", 600, 914, "sprite-3-4.png");
        adicionarAluno("Aluno 13", 696, 914, "sprite-4-1.png");
        adicionarAluno("Aluno 14", 792, 914, "sprite-4-2.png");

        // Terceira fileira

        adicionarAluno("Aluno 15", 120, 1106, "sprite-4-3.png");
        adicionarAluno("Aluno 16", 216, 1106, "sprite-4-4.png");
    }

    // =====================================
    // ADICIONAR NPC EM PÉ
    // =====================================

    public void adicionarNPC(String nome, int mapa,
                             int x, int y, String sprite) {

        NPC npc = new NPC(
            pj,
            nome,
            mapa,
            x,
            y,
            "/NPC/mais-npcs/" + sprite
        );

        npc.npcSize = 72;

     // Aumentar área de colisão
        npc.solidArea.setBounds(-8, -16, 64, 64);
     
        
        switch (nome) {

        case "Aluno com óculos":
            npc.definirDialogo(
                "Olá, Felipe! Já explorou o campus?"
            );
            break;

        case "Aluna 01":
            npc.definirDialogo(
                "Bem-vindo ao IFCE!\n" +
                "Boa sorte na sua jornada!"
            );
            break;

        case "Aluno com boné":
            npc.definirDialogo(
                "Ouvi dizer que o primeiro chefe possui\n" +
                "a senha da catraca."
            );
            break;

        case "Servidor do IFCE":
            npc.definirDialogo(
                "Você precisa de autorização para entrar.\n" +
                "Converse com o Tio da recepção."
            );
            break;

        default:
            npc.definirDialogo(
                "Olá, Felipe!\n" +
                "Já visitou o laboratório de informática?"
            );
            break;
    }   
        
     npcs.add(npc);
    }

    // =====================================
    // ADICIONAR ALUNO SENTADO
    // =====================================

    public void adicionarAluno(String nome, int x, int y,
                               String sprite) {

        NPC aluno = new NPC(
            pj,
            nome,
            4,
            x,
            y,
            "/NPC/npc-alunos-sentados/" + sprite
        );

        aluno.npcSize = 84;

        npcs.add(aluno);
    }
    

 // =====================================
 // BUSCAR NPC PRÓXIMO
 // =====================================

 public NPC buscarNPCProximo() {

     Rectangle areaJogador = new Rectangle(
         pj.player.worldX + pj.player.solidArea.x,
         pj.player.worldY + pj.player.solidArea.y,
         pj.player.solidArea.width,
         pj.player.solidArea.height
     );

     NPC maisProximo = null;

     double menorDistancia = Double.MAX_VALUE;

     for (NPC npc : npcs) {

         // Ignorar NPCs de outros mapas
         if (npc.mapa != pj.mapaAtual) {
             continue;
         }

         // Ignorar NPCs sem imagem
         if (npc.down1 == null) {
             continue;
         }

         Rectangle areaInteracao;

         // TIO DA RECEPÇÃO
         if (npc == pj.tioRecepcao) {

             areaInteracao = new Rectangle(
                 96, 288, 240, 64
             );

         } else {

             // DEMAIS NPCs

             areaInteracao = new Rectangle(
                 npc.worldX + npc.solidArea.x,
                 npc.worldY + npc.solidArea.y,
                 npc.solidArea.width,
                 npc.solidArea.height
             );

             areaInteracao.grow(24, 24);
         }

         // Verificar proximidade

         if (areaJogador.intersects(areaInteracao)) {

             double distancia = Math.hypot(
                 pj.player.worldX - npc.worldX,
                 pj.player.worldY - npc.worldY
             );

             if (distancia < menorDistancia) {

                 menorDistancia = distancia;

                 maisProximo = npc;
             }
         }
     }

     return maisProximo;
 }


    // =====================================
    // DESENHAR NPCs
    // =====================================

    public void draw(Graphics2D g2) {

        for (NPC npc : npcs) {

            npc.draw(g2);
        }
    }
}
