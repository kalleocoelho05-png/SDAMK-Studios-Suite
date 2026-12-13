
package Principal;

import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;

public class KeyHandler implements KeyListener {

    PainelDeJogo pj;

    // ========================================
    // 1. CONSTRUTOR
    // ========================================

    public KeyHandler(PainelDeJogo pj) {

        this.pj = pj;
    }

    // ========================================
    // 2. MOVIMENTAÇÃO
    // ========================================

    public boolean upPressed, downPressed,
                   leftPressed, rightPressed;

    // ========================================
    // 3. INTERAÇÃO
    // ========================================

    public boolean interactPressed = false;

    private boolean eHeld = false;

	 // ========================================
	 // 4. MENU POKÉMON E MOCHILA
	 // ========================================
	
	 private boolean pHeld = false;
	 private boolean gHeld = false;
	 private boolean mHeld = false;

    // ========================================
    // 5. CONTROLES DE BATALHA
    // ========================================

    private boolean enterHeld = false;
    private boolean f11Held = false;

    void liberarTeclas() {
        eHeld = pHeld = gHeld = mHeld = enterHeld = false;
    }

    @Override
    public void keyTyped(KeyEvent e) {

    }

    // ========================================
    // 7. TECLA PRESSIONADA
    // ========================================

    @Override
    public void keyPressed(KeyEvent e) {

        int code = e.getKeyCode();

        if (code == KeyEvent.VK_F11) {
            if (!f11Held) {
                f11Held = true;
                pj.alternarTelaCheia();
            }
            return;
        }

        // Não aceitar a repetição de ENTER do reinício como seleção de inicial.
        if (code == KeyEvent.VK_ENTER && enterHeld) {
            return;
        }
        if (pj.telaFinal.isAtiva()) {
            if (code == KeyEvent.VK_ENTER) {
                enterHeld = true;
                pj.solicitarReinicioCampanha();
            }
            return;
        }
        if (pj.campanha.jogoEncerrado()) {
            if (code == KeyEvent.VK_E && !eHeld && pj.dialogo.ativo) {
                eHeld = true;
                interactPressed = true;
            }
            return;
        }

        // Aguardar os dados antes de aceitar comandos.

        if (pj.estaCarregando()) {

            return;
        }

        // ====================================
        // 7.1 - CONTROLES DO GAME OVER
        // ====================================

        if (pj.telaGameOver.ativo) {

            if (code == KeyEvent.VK_E) {

                if (!eHeld) {

                    eHeld = true;

                    pj.telaGameOver.controlar(code);
                }

            } else if (code == KeyEvent.VK_ENTER) {

                if (!enterHeld) {

                    enterHeld = true;

                    pj.telaGameOver.controlar(code);
                }

            } else {

                pj.telaGameOver.controlar(code);
            }

            return;
        }

        // ====================================
        // 7.2 - SELEÇÃO DO POKÉMON INICIAL
        // ====================================

        if (pj.selecaoPokemon == null) {
            if (code == KeyEvent.VK_ENTER) {
                enterHeld = true;
                pj.carregarIniciais();
            }

            return;
        }

        if (pj.selecaoPokemon.ativo) {

            pj.selecaoPokemon.controlar(code);

            return;
        }

        // ====================================
        // 7.3 - TELA DE EVOLUÇÃO
        // ====================================

        if (pj.telaEvolucao.ativo) {

            if (code == KeyEvent.VK_E && !eHeld) {

                eHeld = true;

                pj.telaEvolucao.controlar(code);

            } else if (code == KeyEvent.VK_ENTER &&
                       !enterHeld) {

                enterHeld = true;

                pj.telaEvolucao.controlar(code);
            }

            return;
        }

        // ====================================
        // 7.4 - CONTROLES DE BATALHA
        // ====================================

        if (pj.telaBatalha.ativo) {

            if (code == KeyEvent.VK_E) {

                if (!eHeld) {

                    eHeld = true;

                    pj.telaBatalha.controlar(code);
                }

            } else if (code == KeyEvent.VK_ENTER) {

                if (!enterHeld) {

                    enterHeld = true;

                    pj.telaBatalha.controlar(code);
                }

            } else {

                pj.telaBatalha.controlar(code);
            }

            return;
        }
        
        

     // ====================================
     // 7.4.1 - CONTROLES DE ESCOLHAS
     // V7.10.0 - WILSON
     // ====================================

     // O resultado da batalha ainda precisa ser processado pelo painel.
     if (pj.telaBatalha.batalha != null) return;

     if (pj.dialogo.isModoEscolha()) {

         // Bloquear movimentação de Felipe

         upPressed = false;
         downPressed = false;
         leftPressed = false;
         rightPressed = false;


         // Selecionar opção superior

         if (code == KeyEvent.VK_W ||
             code == KeyEvent.VK_UP) {

             pj.dialogo.alterarOpcao(-1);
         }

         // Selecionar opção inferior

         else if (code == KeyEvent.VK_S ||
                  code == KeyEvent.VK_DOWN) {

             pj.dialogo.alterarOpcao(1);
         }

         // Confirmar escolha

         else if (code == KeyEvent.VK_E && !eHeld) {

             eHeld = true;

             interactPressed = true;
         }

         // Bloquear os demais comandos

         return;
     }


     // ====================================
     // 7.5 - CONTROLES DA MOCHILA
     // V7.9.0
     // ====================================

     // Abrir ou fechar utilizando M

     if (code == KeyEvent.VK_M) {

         if (!mHeld) {

             mHeld = true;

             pj.alternarMochila();
         }

         return;
     }

     // Controles enquanto a mochila estiver aberta

     if (pj.menuMochila.ativo) {

         // Fechar utilizando ESC

         if (code == KeyEvent.VK_ESCAPE) {

             pj.fecharMochila();
         }

         // Bloquear os demais comandos

         return;
     }


        

        // ====================================
        // 7.6 - MENU DA EQUIPE POKÉMON
        // ====================================

        if (code == KeyEvent.VK_P) {

            if (!pHeld) {

                pHeld = true;

                if (!pj.dialogo.ativo) {

                    pj.menuPokemon.alternar();

                    // Limpa comandos anteriores

                    upPressed = false;
                    downPressed = false;
                    leftPressed = false;
                    rightPressed = false;

                    interactPressed = false;

                }
            }

            return;
        }

        // ====================================
        // 7.7 - CONTROLES DO MENU POKÉMON
        // ====================================

        if (pj.menuPokemon.ativo) {

            if (code == KeyEvent.VK_G && !gHeld) {

                gHeld = true;

                pj.menuPokemon.alternarGolpes();
            }

            return;
        }

        // ====================================
        // 7.8 - CONTROLES DOS DIÁLOGOS
        // ====================================

        if (pj.dialogo.ativo) {
            if (code == KeyEvent.VK_ESCAPE) {
                pj.cancelarTreino();
                return;
            }

            if (code == KeyEvent.VK_E && !eHeld) {

                interactPressed = true;

                eHeld = true;
            }

            return;
        }

        // ====================================
        // 7.9 - MOVIMENTAÇÃO DO JOGADOR
        // ====================================

        if (code == KeyEvent.VK_W) {

            upPressed = true;
        }

        if (code == KeyEvent.VK_S) {

            downPressed = true;
        }

        if (code == KeyEvent.VK_A) {

            leftPressed = true;
        }

        if (code == KeyEvent.VK_D) {

            rightPressed = true;
        }

        // ====================================
        // 7.10 - INTERAÇÃO COM NPCs E CATRACAS
        // ====================================

        if (code == KeyEvent.VK_E && !eHeld) {

            interactPressed = true;

            eHeld = true;
        }

    }

    // ========================================
    // 8. TECLA LIBERADA
    // ========================================

    @Override
    public void keyReleased(KeyEvent e) {

        int code = e.getKeyCode();

        if (code == KeyEvent.VK_F11) {
            f11Held = false;
        }

        // IMPORTANTE:
        // As teclas devem ser liberadas em
        // qualquer tela, inclusive no Game Over.

        // ====================================
        // 8.1 - MOVIMENTAÇÃO
        // ====================================

        if (code == KeyEvent.VK_W) {

            upPressed = false;
        }

        if (code == KeyEvent.VK_S) {

            downPressed = false;
        }

        if (code == KeyEvent.VK_A) {

            leftPressed = false;
        }

        if (code == KeyEvent.VK_D) {

            rightPressed = false;
        }

        // ====================================
        // 8.2 - INTERAÇÃO
        // ====================================

        if (code == KeyEvent.VK_E) {

            eHeld = false;
        }


     // ====================================
     // 8.3 - MENU POKÉMON E MOCHILA
     // ====================================

     if (code == KeyEvent.VK_P) {

         pHeld = false;
     }

     if (code == KeyEvent.VK_G) {

         gHeld = false;
     }

     if (code == KeyEvent.VK_M) {

         mHeld = false;
     }


        // ====================================
        // 8.4 - CONTROLES DE BATALHA
        // ====================================

        if (code == KeyEvent.VK_ENTER) {

            enterHeld = false;
        }
    }
}
