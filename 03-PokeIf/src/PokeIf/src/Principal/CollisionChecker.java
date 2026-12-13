
package Principal;
import Entity.NPC;
import java.awt.Rectangle;
import java.util.ArrayList;
import java.util.List;
import Entity.NPCChefe;

import Entity.Entity;

public class CollisionChecker {

    PainelDeJogo pj;

    public List<Rectangle> obstacles = new ArrayList<>();
    
 // Controle do aviso de bloqueio de Tho+
    private boolean avisoThoExibido = false;
    

    public CollisionChecker(PainelDeJogo pj) {

        this.pj = pj;
    }

    // VERIFICAÇÃO DE COLISÃO

    public void checkTile(Entity entity) {

        Rectangle entityArea = new Rectangle(
            entity.worldX + entity.solidArea.x,
            entity.worldY + entity.solidArea.y,
            entity.solidArea.width,
            entity.solidArea.height
        );

        Rectangle nextArea = new Rectangle(entityArea);

        switch (entity.direction) {

            case "up":
                nextArea.y -= entity.speed;
                break;

            case "down":
                nextArea.y += entity.speed;
                break;

            case "left":
                nextArea.x -= entity.speed;
                break;

            case "right":
                nextArea.x += entity.speed;
                break;
        }

        // LIMITES DO MAPA

        if (nextArea.x < 0 ||
            nextArea.y < 0 ||
            nextArea.x + nextArea.width > pj.tileM.mapWidth ||
            nextArea.y + nextArea.height > pj.tileM.mapHeight) {

            entity.collisionOn = true;
            return;
        }
        
        
	
	     // ========================================
	     // BLOQUEIO DINÂMICO DO CORREDOR
	     // V7.4.0 - THO+
	     // ========================================
	
	     if (pj.mapaAtual == 3 && entity == pj.player) {
	
	         int escala = pj.tileM.mapScale;
	
	         // Barreira invisível no corredor
	
	         Rectangle barreiraTho = new Rectangle(
	             240 * escala,
	             48 * escala,
	             8 * escala,
	             288 * escala
	         );
	
	         // Verifica se o corredor está liberado
	
	         if (!pj.campanha.isCorredorLiberado()) {
	
	             // Permite retornar para a recepção
	
	             if ("right".equals(entity.direction) &&
	                 nextArea.intersects(barreiraTho)) {
	
	                 entity.collisionOn = true;
	
	                 // Exibe o aviso somente uma vez
	
	                 if (!avisoThoExibido) {
	
	                     avisoThoExibido = true;
	
	                     pj.dialogo.abrir(
	                         "Corredor",
	                         "Acesso bloqueado!\n"
	                         + "Derrote Tho+ para continuar "
	                         + "pelo corredor."
	                     );
	
	                     // Limpa os comandos
	
	                     pj.KeyH.upPressed = false;
	                     pj.KeyH.downPressed = false;
	                     pj.KeyH.leftPressed = false;
	                     pj.KeyH.rightPressed = false;
	                     pj.KeyH.interactPressed = false;
	
	                     System.out.println(
	                         "Avanco pelo corredor bloqueado!"
	                     );
	
	                     System.out.println(
	                         "Tho+ ainda nao foi derrotado!"
	                     );
	                 }
	
	                 return;
	             }
	
	             // Permite exibir o aviso novamente
	             // após Felipe se afastar
	
	             Rectangle areaAviso = new Rectangle(
	                 barreiraTho
	             );
	
	             areaAviso.grow(32, 0);
	
	             if (!entityArea.intersects(areaAviso)) {
	
	                 avisoThoExibido = false;
	             }
	
	         } else {
	
	             // Tho+ derrotado: passagem liberada
	
	             avisoThoExibido = false;
	         }
	
	     } else {
	
	         avisoThoExibido = false;
	     }


        // VERIFICAR OBSTÁCULOS FIXOS

        for (Rectangle obstacle : obstacles) {

            if (nextArea.intersects(obstacle)) {

                entity.collisionOn = true;
                return;
            }
        }
        

	     // =====================================
	     // COLISÃO COM NPCs
	     // =====================================
	
	     if (entity == pj.player && pj.tioRecepcao != null) {
	
	         if (pj.mapaAtual == pj.tioRecepcao.mapa) {
	
	             Rectangle npcArea = new Rectangle(
	
	                 pj.tioRecepcao.worldX
	                     + pj.tioRecepcao.solidArea.x,
	
	                 pj.tioRecepcao.worldY
	                     + pj.tioRecepcao.solidArea.y,
	
	                 pj.tioRecepcao.solidArea.width,
	
	                 pj.tioRecepcao.solidArea.height
	             );
	
	             if (nextArea.intersects(npcArea)) {
	
	                 entity.collisionOn = true;
	
	                 return;
	             }
	         }
	     }
	     

	  // =====================================
	  // COLISÃO COM NPCs
	  // =====================================

	  if (entity == pj.player &&
	      (pj.mapaAtual == 2 || pj.mapaAtual == 3)) {

	      for (NPC npc : pj.gerenciadorNPC.npcs) {

	          // Ignorar NPCs de outros mapas
	          if (npc.mapa != pj.mapaAtual) {
	              continue;
	          }

	          // Ignorar o Tio da recepção
	          if (npc == pj.tioRecepcao) {
	              continue;
	          }

	          // Ignorar NPCs sem imagem carregada
	          if (npc.down1 == null) {
	              continue;
	          }

	          // Área de colisão do NPC
	          Rectangle npcArea = new Rectangle(
	              npc.worldX + npc.solidArea.x,
	              npc.worldY + npc.solidArea.y,
	              npc.solidArea.width,
	              npc.solidArea.height
	          );

	          // Impedir Felipe de atravessar o NPC
	          if (nextArea.intersects(npcArea)) {

	              entity.collisionOn = true;

	              return;
	          }
	      }
	  }

	
	     

	// =====================================
	// COLISÃO COM OS CHEFES
	// V7.4.0
	// =====================================

	if (entity == pj.player &&
	    pj.gerenciadorNPCChefes != null) {

	    // Percorre os quatro chefes cadastrados
	    for (NPCChefe npc :
	         pj.gerenciadorNPCChefes.getChefes()) {

	        // Ignora chefes invisíveis
	        // ou localizados em outros mapas
	        if (!npc.estaNoMapaAtual()) {

	            continue;
	        }

	        // Obtém a área de colisão do chefe
	        Rectangle chefeArea =
	            npc.getAreaColisao();

	        // Impede Felipe de atravessar o chefe
	        if (nextArea.intersects(chefeArea)) {

	            entity.collisionOn = true;

	            return;
	        }
	    }
	}

	  
        // SISTEMA DE CATRACAS DO MAP002

        if (pj.mapaAtual == 2 && entity == pj.player) {

            Rectangle passagem = pj.catraca.getAreaPassagem();

            // Bloqueia a entrada sem autorização

            if (entity.direction.equals("up")
                    && nextArea.intersects(passagem)
                    && !pj.catraca.isEntradaLiberada()) {

                entity.collisionOn = true;
                return;
            }

            // Cancela a autorização após atravessar

            if (pj.catraca.isEntradaLiberada()
                    && entity.direction.equals("up")
                    && entityArea.intersects(passagem)
                    && nextArea.y + nextArea.height <= passagem.y) {

                pj.catraca.bloquearEntrada();
            }
        }
    }

    // ADICIONAR OBSTÁCULOS COM ESCALA

    public void addObstacle(int x, int y, int width, int height) {

        int scale = pj.tileM.mapScale;

        obstacles.add(new Rectangle(
            x * scale,
            y * scale,
            width * scale,
            height * scale
        ));
    }

    // =====================================
    // MAP001 - ENTRADA DO IFCE
    // =====================================

    public void loadMap001Collisions() {

        obstacles.clear();

        // Árvores superiores

        addObstacle(0, 0, 816, 100);
        addObstacle(580, 100, 236, 40);

        // Prédio principal

        addObstacle(30, 98, 550, 134);

        // Arbustos
        
        // Arbustos - Área de encontros selvagens
        // addObstacle(625, 195, 191, 44);


        // Postes de iluminação

        addObstacle(4, 155, 39, 130);
        addObstacle(580, 155, 42, 130);

        // Plataforma central

        addObstacle(250, 327, 355, 36);
        addObstacle(210, 337, 40, 37);
        addObstacle(605, 337, 45, 37);

        // Pilares

        addObstacle(298, 289, 15, 56);
        addObstacle(377, 289, 15, 56);
        addObstacle(469, 289, 15, 56);
        addObstacle(549, 289, 15, 56);

        // Construção inferior esquerda

        addObstacle(0, 456, 192, 168);

        // Árvore lateral direita

        addObstacle(770, 386, 46, 90);

        // Lago

        addObstacle(633, 490, 183, 134);
        addObstacle(345, 539, 288, 85);
        addObstacle(297, 585, 48, 39);
    }

    // =====================================
    // MAP002 - RECEPÇÃO E CATRACAS
    // =====================================

    public void loadMap002Collisions() {

        obstacles.clear();

        // Paredes superiores e laterais

        addObstacle(0, 0, 288, 24);
        addObstacle(0, 0, 24, 144);
        addObstacle(264, 0, 24, 96);
        addObstacle(528, 0, 48, 144);

        // Estrutura atrás do balcão

        addObstacle(96, 0, 96, 48);
        addObstacle(24, 24, 24, 120);
        addObstacle(240, 24, 24, 72);

        // Balcão de atendimento

        addObstacle(48, 96, 240, 48);

        // PASSAGEM COM X VERMELHO

        addObstacle(288, 96, 22, 48);
        addObstacle(310, 96, 50, 48);
        addObstacle(360, 96, 25, 48);

        // CATRACAS FUNCIONAIS
        // Apenas as estruturas físicas

        addObstacle(385, 96, 19, 48);
        addObstacle(433, 96, 19, 48);
        addObstacle(481, 96, 19, 48);

        // Lixeira

        addObstacle(11, 154, 25, 34);

        // Sofá lateral

        addObstacle(532, 245, 44, 88);

     // Paredes inferiores
        addObstacle(0, 528, 240, 48);
        addObstacle(336, 528, 240, 48);

        // Portas de vidro
        addObstacle(240, 528, 96, 48);
        
      }
        

     // =====================================
     // MAP003 - CORREDOR DE SALAS
     // =====================================

    public void loadMap003Collisions() {

        obstacles.clear();

        // Parede superior
        addObstacle(0, 0, 816, 48);

        // Portas das salas
        addObstacle(192, 48, 96, 48);
        addObstacle(432, 48, 96, 48);
        addObstacle(624, 48, 96, 48);

        // Parede superior esquerda
        addObstacle(0, 48, 48, 48);

        // Parede lateral direita
        addObstacle(792, 48, 24, 288);

        // Parede inferior esquerda (CORRIGIDO)
        addObstacle(0, 288, 48, 48);

        // Limite inferior do corredor
        addObstacle(0, 336, 816, 48);
    }
    


 // =====================================
 // MAP004 - LABORATÓRIO DE INFORMÁTICA
 // =====================================

 public void loadMap004Collisions() {

     obstacles.clear();

     // PAREDES E LIMITES

     addObstacle(0, 0, 672, 48);
     addObstacle(0, 48, 48, 624);
     addObstacle(624, 48, 48, 624);
     addObstacle(0, 672, 672, 48);

     // MESA DO PROFESSOR

     addObstacle(432, 96, 192, 48);
     addObstacle(576, 48, 48, 48);

     // Cadeira do professor

     addCadeira(536, 60);

     // PRIMEIRA FILEIRA DE MESAS

     addObstacle(48, 240, 96, 48);
     addObstacle(288, 240, 96, 48);
     addObstacle(528, 240, 96, 48);

     // Cadeiras da primeira fileira

     addCadeira(56, 296);
     addCadeira(104, 296);
     addCadeira(296, 296);
     addCadeira(344, 296);
     addCadeira(536, 296);
     addCadeira(584, 296);

     // SEGUNDA FILEIRA DE MESAS

     addObstacle(48, 336, 96, 48);
     addObstacle(528, 336, 96, 48);

     // Cadeiras da segunda fileira

     addCadeira(56, 392);
     addCadeira(104, 392);
     addCadeira(536, 392);
     addCadeira(584, 392);

     // BANCADA CENTRAL SUPERIOR

     addObstacle(240, 384, 192, 48);

     // Cadeiras centrais

     addCadeira(248, 440);
     addCadeira(296, 440);
     addCadeira(344, 440);
     addCadeira(392, 440);

     // TERCEIRA FILEIRA DE MESAS

     addObstacle(48, 480, 96, 48);
     addObstacle(240, 480, 192, 48);
     addObstacle(528, 480, 96, 48);

     // Cadeiras da terceira fileira

     addCadeira(56, 536);
     addCadeira(104, 536);

     addCadeira(248, 536);
     addCadeira(296, 536);
     addCadeira(344, 536);
     addCadeira(392, 536);

     addCadeira(536, 536);
     addCadeira(584, 536);

     // ÚLTIMA FILEIRA DE MESAS

     addObstacle(48, 576, 96, 48);
     addObstacle(240, 576, 192, 48);
     addObstacle(528, 576, 96, 48);

     // Cadeiras da última fileira

     addCadeira(56, 632);
     addCadeira(104, 632);

     addCadeira(248, 632);
     addCadeira(296, 632);
     addCadeira(344, 632);
     addCadeira(392, 632);

     addCadeira(536, 632);
     addCadeira(584, 632);
 }

 // =====================================
 // COLISÃO REDUZIDA DAS CADEIRAS
 // =====================================

 public void addCadeira(int x, int y) {

     addObstacle(x + 6, y + 10, 20, 18);
 }


    }
        
    
    

