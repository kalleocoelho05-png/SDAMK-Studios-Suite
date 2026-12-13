
package Pokemon;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.awt.event.KeyEvent;
import java.util.List;

public class TelaBatalha {

    public Batalha batalha;

    public boolean ativo = false;

    private int golpeSelecionado = 0;
    
	 // ========================================
	 // MENU PRINCIPAL DE BATALHA
	 // V7.5.0
	 // ========================================
	
	 private int opcaoSelecionada = 0;
	
	 private boolean selecionandoGolpes = false;
	 
	// ========================================
	// SISTEMA DE MOCHILA
	// ========================================

	private boolean mochilaAberta = false;
	
	// ========================================
	// ANIMAÇÃO DE CAPTURA
	// ========================================

	private volatile int tempoCaptura = 0;

	private static final int DURACAO_LANCAMENTO = 30;

	private static final int DURACAO_CAPTURA = 150;
	
	 private final String[] opcoesBatalha = {
	     "LUTAR",
	     "MOCHILA",
	     "POKÉMON",
	     "FUGIR"
	 };
	    
    
 // Sistema de seleção da equipe

    private boolean selecionandoPokemon = false;

    private int pokemonSelecionado = 0;
    

    private boolean exibindoMensagens = false;
    
    private int contadorAnimacao = 0;
    
    
    private double hpVisualJogador;
    private double hpVisualAdversario;
    
    
    private double xpVisual;

    private int nivelVisual;
    
    
    
    private int quedaJogador = 0;
    private int quedaAdversario = 0;

    private final int LIMITE_QUEDA = 180;
    
    
    
    private int ultimoAtaqueAnimado = 0;

    private int tempoAnimacaoAtaque = 0;

    private Pokemon pokemonAtacando;


 // ========================================
 // INICIAR BATALHA INDIVIDUAL
 // ========================================

 public void iniciar(Pokemon jogador,
                     Pokemon adversario) {

     batalha = new Batalha(jogador, adversario);

     inicializarTela();
 }

 // ========================================
 // INICIAR BATALHA COM EQUIPE
 // ========================================

 public void iniciar(EquipePokemon equipe,
                     Pokemon adversario) {
	 
	 
	 
	 

     batalha = new Batalha(equipe, adversario);

     inicializarTela();
 }
 

//========================================
//INICIAR BATALHA SELVAGEM
//========================================

public void iniciarSelvagem(
      EquipePokemon equipe,
      Pokemon adversario) {

  batalha = new Batalha(
      equipe, adversario
  );

  // Habilitar sistema de fuga

  batalha.definirSelvagem(true);

  inicializarTela();
}


 // ========================================
 // INICIALIZAR INTERFACE DA BATALHA
 // ========================================

 private void inicializarTela() {

     Pokemon jogador = batalha.jogador;
     Pokemon adversario = batalha.adversario;

     quedaJogador = 0;
     quedaAdversario = 0;

     xpVisual = jogador.experiencia;
     nivelVisual = jogador.nivel;

     hpVisualJogador = jogador.hpAtual;
     hpVisualAdversario = adversario.hpAtual;

     golpeSelecionado = 0;
     
  // Reiniciar menu principal

     opcaoSelecionada = 0;

     selecionandoGolpes = false;
     
     mochilaAberta = false;
     
     tempoCaptura = 0;

     selecionandoPokemon = false;
     pokemonSelecionado = 0;

     exibindoMensagens = false;

     contadorAnimacao = 0;

     ultimoAtaqueAnimado = 0;
     tempoAnimacaoAtaque = 0;

     pokemonAtacando = null;

     ativo = true;
 }

    // ========================================
    // FECHAR TELA DE BATALHA
    // ========================================

 public void fechar() {

	    mochilaAberta = false;
	    
	    tempoCaptura = 0;

	    exibindoMensagens = false;

	    ativo = false;
	}
 

//========================================
//INICIAR BATALHA SELVAGEM COM INVENTÁRIO
//========================================

public void iniciarSelvagem(
      EquipePokemon equipe,
      Pokemon adversario,
      Inventario inventario) {

  batalha = new Batalha(equipe, adversario);

  batalha.definirSelvagem(true);

  batalha.definirInventario(inventario);

  inicializarTela();
}


    // ========================================
    // DESENHAR TELA
    // ========================================

    public void draw(Graphics2D g2,
                     int largura, int altura) {

        if (!ativo || batalha == null) {
            return;
        }

        // FUNDO

        g2.setColor(new Color(28, 20, 44));

        g2.fillRect(0, 0, largura, altura);

        // TÍTULO

        g2.setColor(new Color(196, 160, 255));

        g2.setFont(new Font("Arial", Font.BOLD, 28));

        g2.drawString("PokéIF - Batalha", 25, 40);

        // TURNO

        g2.setColor(Color.WHITE);

        g2.setFont(new Font("Arial", Font.PLAIN, 18));

        g2.drawString(
            "Turno: " + batalha.turno,
            largura - 115, 40
        );
        
        g2.setColor(new Color(196, 160, 255));

        g2.setFont(new Font("Arial", Font.BOLD, 16));

        g2.drawString(
            "Adversario: "
            + (batalha.getIndiceAdversario() + 1)
            + "/" + batalha.getQuantidadeAdversarios(),
            30, 65
        );
        
        

        // POKÉMON ADVERSÁRIO

        desenharPokemon(
            g2,
            batalha.adversario,
            largura - 240, 55,
            false
        );

        desenharInformacoes(
            g2,
            batalha.adversario,
            30, 85
        );

        // POKÉMON DO JOGADOR

        desenharPokemon(
            g2,
            batalha.jogador,
            60, 205,
            true
        );

        desenharInformacoes(
            g2,
            batalha.jogador,
            largura - 320, 245
        );


     // ========================================
     // EXIBIR INTERFACE ATUAL DA BATALHA
     // ========================================


     // EXIBIR ANIMAÇÃO DE CAPTURA

        if (tempoCaptura > 0) {

            desenharAnimacaoCaptura(g2, largura, altura);

            return;
        }
        
if (selecionandoPokemon ||
    (batalha.trocaObrigatoria &&
     !exibindoMensagens &&
     quedaJogador >= LIMITE_QUEDA)) {

    desenharEquipe(g2, largura, altura);

} else if (exibindoMensagens) {

    desenharMensagem(g2, largura, altura);

} else if (!batalha.ativa) {

    desenharResultado(g2, largura, altura);

} else if (mochilaAberta) {

    desenharMochila(g2, largura, altura);

} else if (selecionandoGolpes) {

    desenharGolpes(g2, largura, altura);

} else {

    desenharMenuPrincipal(g2, largura, altura);
}
    }
    

    // ========================================
    // DESENHAR POKÉMON
    // ========================================



private void desenharPokemon(Graphics2D g2,
                             Pokemon pokemon,
                             int x, int y,
                             boolean costas) {
	// OCULTAR POKÉMON DURANTE A CAPTURA

	if (pokemon == batalha.adversario) {

	    if (batalha.capturado && tempoCaptura == 0) {

	        return;
	    }

	    if (tempoCaptura > 0) {

	        int progresso =
	            DURACAO_CAPTURA - tempoCaptura;

	        if (progresso >= DURACAO_LANCAMENTO) {

	            return;
	        }
	    }
	}  
	
    // MOVIMENTO DO ATAQUE

    if (pokemon == pokemonAtacando &&
        tempoAnimacaoAtaque > 0) {

        double progresso =
            (20.0 - tempoAnimacaoAtaque) / 20.0;

        int deslocamento = (int) (
            Math.sin(progresso * Math.PI) * 35
        );

        if (pokemon == batalha.jogador) {

            x += deslocamento;
            y -= deslocamento;

        } else {

            x -= deslocamento;
            y += deslocamento;
        }
    }

    // IDENTIFICAR HP VISUAL

    double hpVisual;

    if (pokemon == batalha.jogador) {

        hpVisual = hpVisualJogador;

    } else {

        hpVisual = hpVisualAdversario;
    }

    // PISCAR DEPOIS DA ANIMAÇÃO DE ATAQUE

    boolean recebendoDano =
        hpVisual > pokemon.hpAtual;

    if (recebendoDano &&
        tempoAnimacaoAtaque == 0 &&
        contadorAnimacao % 12 < 6) {

        return;
    }

    // SELECIONAR SPRITE

    BufferedImage sprite;

    if (costas) {

        sprite = pokemon.spriteCostas;

    } else {

        sprite = pokemon.spriteFrente;
    }

    // DESENHAR POKÉMON

    if (sprite != null) { // ANIMAÇÃO DE QUEDA

int queda;

if (pokemon == batalha.jogador) {

    queda = quedaJogador;

} else {

    queda = quedaAdversario;
}

if (queda >= LIMITE_QUEDA) {
    return;
}

y += queda;

        g2.drawImage(
            sprite,
            x, y, 180, 180,
            null
        );
    }
}



    // ========================================
    // DESENHAR INFORMAÇÕES E HP
    // ========================================

    private void desenharInformacoes(Graphics2D g2,
                                     Pokemon pokemon,
                                     int x, int y) {

        // FUNDO DO PAINEL

        g2.setColor(new Color(45, 32, 65));

        g2.fillRoundRect(
            x, y, 290, 110, 20, 20
        );

        // BORDA

        g2.setColor(new Color(145, 101, 216));

        g2.drawRoundRect(
            x, y, 290, 110, 20, 20
        );

        // NOME DO POKÉMON

        g2.setColor(Color.WHITE);

        g2.setFont(new Font("Arial", Font.BOLD, 20));

        g2.drawString(
            pokemon.nome.toUpperCase(),
            x + 15, y + 25
        );

        // NÍVEL

        g2.setFont(new Font("Arial", Font.PLAIN, 16));

        int nivelExibido = pokemon == batalha.jogador
        	    ? nivelVisual
        	    : pokemon.nivel;

        	g2.drawString(
        	    "Nv. " + nivelExibido,
        	    x + 220, y + 25
        	);

     // IDENTIFICAR HP VISUAL DO POKÉMON

        double hpVisual;

        if (pokemon == batalha.jogador) {

            hpVisual = hpVisualJogador;

        } else {

            hpVisual = hpVisualAdversario;
        }

        // CALCULAR PORCENTAGEM DA BARRA

        double porcentagem =
            hpVisual / Math.max(1, pokemon.hpMaximo);
        porcentagem = Math.max(
            0, Math.min(1, porcentagem)
        );

        // FUNDO DA BARRA

        g2.setColor(new Color(75, 60, 95));

        g2.fillRoundRect(
            x + 15, y + 45,
            260, 16, 10, 10
        );

        // COR DA BARRA

        if (porcentagem > 0.5) {

            g2.setColor(new Color(50, 190, 100));

        } else if (porcentagem > 0.2) {

            g2.setColor(new Color(240, 190, 50));

        } else {

            g2.setColor(new Color(220, 65, 65));
        }

        // HP ATUAL

        g2.fillRoundRect(
            x + 15, y + 45,
            (int) (260 * porcentagem),
            16, 10, 10
        );

        // TEXTO DO HP

        g2.setColor(Color.WHITE);

        g2.drawString(
        	    "HP: " + (int) Math.ceil(hpVisual)
        	    + "/" + pokemon.hpMaximo,
        	    x + 15, y + 88
        	);
        


     // BARRA DE EXPERIÊNCIA DO JOGADOR

     if (pokemon == batalha.jogador) {

         double porcentagemXP =
             xpVisual / Math.max(1, nivelVisual * 100);

         porcentagemXP = Math.max(
             0, Math.min(1, porcentagemXP)
         );

         // FUNDO DA BARRA

         g2.setColor(new Color(75, 60, 95));

         g2.fillRoundRect(
             x + 15, y + 95,
             260, 6, 5, 5
         );

         // EXPERIÊNCIA VISUAL

         g2.setColor(new Color(100, 170, 255));

         g2.fillRoundRect(
             x + 15, y + 95,
             (int) (260 * porcentagemXP),
             6, 5, 5
         );
     }


    }


 // ========================================
 // DESENHAR MENU PRINCIPAL DE BATALHA
 // V7.5.0
 // ========================================

 private void desenharMenuPrincipal(
         Graphics2D g2,
         int largura,
         int altura) {

     // TÍTULO DO MENU

     g2.setColor(new Color(196, 160, 255));

     g2.setFont(
         new Font("Arial", Font.BOLD, 18)
     );

     g2.drawString(
         "O que seu Pokemon vai fazer?",
         25, altura - 190
     );

     // DIMENSÕES DOS CARTÕES

     int larguraCard = (largura - 75) / 2;

     int alturaCard = 65;


String[] descricoes = {

    "Utilizar um golpe",

    "Acessar seus itens",

    "Trocar Pokemon",

    batalha.isSelvagem()
        ? "Tentar fugir do Pokemon"
        : "Fuga indisponivel"
};


     // DESENHAR AS QUATRO OPÇÕES

     for (int i = 0; i < 4; i++) {

         int coluna = i % 2;

         int linha = i / 2;

         int x = 25 + coluna
             * (larguraCard + 25);

         int y = altura - 175
             + linha * 75;

         boolean selecionado =
             i == opcaoSelecionada;

         // FUNDO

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
             larguraCard, alturaCard,
             15, 15
         );

         // BORDA

         if (selecionado) {

             g2.setColor(
                 new Color(210, 180, 255)
             );

         } else {

             g2.setColor(
                 new Color(100, 75, 140)
             );
         }

         g2.drawRoundRect(
             x, y,
             larguraCard, alturaCard,
             15, 15
         );

         // NOME DA OPÇÃO

         g2.setColor(Color.WHITE);

         g2.setFont(
             new Font("Arial", Font.BOLD, 20)
         );

         String nome = opcoesBatalha[i];

         if (selecionado) {

             nome = "> " + nome;
         }

         g2.drawString(
             nome, x + 15, y + 27
         );

         // DESCRIÇÃO DA OPÇÃO

         g2.setColor(
             new Color(196, 160, 255)
         );

         g2.setFont(
             new Font("Arial", Font.PLAIN, 14)
         );

         g2.drawString(
             descricoes[i],
             x + 15, y + 48
         );
     }

     // INSTRUÇÕES

     g2.setColor(
         new Color(196, 160, 255)
     );

     g2.setFont(
         new Font("Arial", Font.PLAIN, 14)
     );

     g2.drawString(
         "W A S D - Selecionar | E - Confirmar",
         25, altura - 8
     );
 }

    
      
    // ========================================
    // DESENHAR MENU DE GOLPES
    // ========================================

    private void desenharGolpes(Graphics2D g2,
                                int largura, int altura) {

        List<Golpe> golpes = batalha.jogador.getGolpes();

        int larguraCard = (largura - 75) / 2;
        int alturaCard = 65;

        for (int i = 0; i < 4; i++) {

            int coluna = i % 2;
            int linha = i / 2;

            int x = 25 + coluna * (larguraCard + 25);
            int y = altura - 175 + linha * 75;

            boolean selecionado = i == golpeSelecionado;

            // FUNDO DO CARTÃO

            if (selecionado) {

                g2.setColor(new Color(100, 65, 155));

            } else {

                g2.setColor(new Color(45, 32, 65));
            }

            g2.fillRoundRect(
                x, y,
                larguraCard, alturaCard,
                15, 15
            );

            // BORDA DO CARTÃO

            if (selecionado) {

                g2.setColor(new Color(210, 180, 255));

            } else {

                g2.setColor(new Color(100, 75, 140));
            }

            g2.drawRoundRect(
                x, y,
                larguraCard, alturaCard,
                15, 15
            );

            if (i < golpes.size()) {

                Golpe golpe = golpes.get(i);

                // NOME DO GOLPE

                g2.setColor(
                    golpe.podeUsar()
                    ? Color.WHITE : Color.GRAY
                );

                g2.setFont(
                    new Font("Arial", Font.BOLD, 18)
                );

                String nome = golpe.nome.toUpperCase();

                if (selecionado) {

                    nome = "> " + nome;
                }

                g2.drawString(
                    nome, x + 15, y + 25
                );

                // TIPO E PP

                g2.setFont(
                    new Font("Arial", Font.PLAIN, 14)
                );

                g2.drawString(
                    "Tipo: " + golpe.tipo.toUpperCase(),
                    x + 15, y + 48
                );

                g2.drawString(
                    "PP: " + golpe.ppAtual
                    + "/" + golpe.ppMaximo,
                    x + larguraCard - 100,
                    y + 48
                );

            } else {

                g2.setColor(Color.GRAY);

                g2.setFont(
                    new Font("Arial", Font.PLAIN, 16)
                );

                g2.drawString(
                    "Golpe vazio", x + 15, y + 35
                );
            }
        }

        // INSTRUÇÕES
        g2.drawString(
        	    "W A S D - Selecionar | E - Confirmar | ESC - Voltar",
        	    25, altura - 8
        	);
    }


 // ========================================
 // CONTROLES DA BATALHA
 // ========================================

 public void controlar(int tecla) {

     if (!ativo || batalha == null) {

         return;
     }
     
  // AGUARDAR ANIMAÇÃO DE CAPTURA

     if (tempoCaptura > 0) {

         return;
     }

     // AGUARDAR ANIMAÇÃO DE ATAQUE

     if (tempoAnimacaoAtaque > 0 ||
         ultimoAtaqueAnimado != batalha.contadorAtaques) {

         return;
     }

     // AGUARDAR ANIMAÇÃO DO HP

     if (hpVisualJogador != batalha.jogador.hpAtual ||
         hpVisualAdversario != batalha.adversario.hpAtual) {

         return;
     }

     // AGUARDAR ANIMAÇÃO DE DERROTA DO JOGADOR

     if (batalha.jogador.estaDerrotado() &&
         quedaJogador < LIMITE_QUEDA) {

         return;
     }

     // AGUARDAR ANIMAÇÃO DE DERROTA DO ADVERSÁRIO

     if (batalha.adversario.estaDerrotado() &&
         quedaAdversario < LIMITE_QUEDA) {

         return;
     }
     
     
  // AGUARDAR ANIMAÇÃO DA EXPERIÊNCIA

     if (!batalha.ativa && batalha.vitoria) {

         if (nivelVisual != batalha.jogador.nivel ||
             xpVisual != batalha.jogador.experiencia) {

             return;
         }
     }

     // AVANÇAR MENSAGENS E AÇÕES

     if (exibindoMensagens) {

         if (tecla == KeyEvent.VK_E ||
             tecla == KeyEvent.VK_ENTER) {

             // AVANÇAR MENSAGENS PENDENTES

             if (batalha.possuiMensagens()) {

                 batalha.avancarMensagem();

             } else {

                 // EXECUTAR PRÓXIMA AÇÃO

                 while (batalha.turnoEmAndamento &&
                        !batalha.possuiMensagens()) {

                     batalha.executarProximaAcao();
                 }

                 // EXIBIR NOVAS MENSAGENS

                 if (batalha.possuiMensagens()) {

                     batalha.avancarMensagem();

                 } else {

                	// VERIFICAR TROCA DO ADVERSÁRIO

                	 if (batalha.trocaAdversarioPendente &&
                	     batalha.enviarProximoAdversario()) {

                	     sincronizarAdversario();

                	     batalha.avancarMensagem();

                	     exibindoMensagens = true;

                	 } else {

                		    exibindoMensagens = false;

                		    selecionandoGolpes = false;

                		    opcaoSelecionada = 0;

                		    batalha.mensagem =
                		        "O que seu Pokemon vai fazer?";
                		}
                 }
             }
         }

         return;
     }

     // VERIFICAR SE A BATALHA TERMINOU

     if (!batalha.ativa) {

         if (tecla == KeyEvent.VK_E ||
             tecla == KeyEvent.VK_ENTER) {

             fechar();
         }

         return;
     }


  // IMPEDIR UM NOVO TURNO DURANTE O ATUAL

  if (batalha.turnoEmAndamento) {
      return;
  }

  // TROCA OBRIGATÓRIA

  if (batalha.trocaObrigatoria &&
      !selecionandoPokemon) {

      selecionandoPokemon = true;

      pokemonSelecionado = batalha
          .getEquipeJogador()
          .buscarProximoDisponivel();
  }

  // CONTROLAR MENU DA EQUIPE

  if (selecionandoPokemon) {

      controlarEquipe(tecla);

      return;
  }

//========================================
//CONTROLAR MOCHILA
//========================================

if (mochilaAberta) {

   controlarMochila(tecla);

   return;
}
    
  
  // ABRIR MENU DA EQUIPE

  if (tecla == KeyEvent.VK_T) {

      if (batalha.podeTrocarPokemon()) {

          selecionandoPokemon = true;

          pokemonSelecionado = batalha
              .getEquipeJogador()
              .buscarProximoDisponivel();
      }

      return;
  }

  
  

//========================================
//CONTROLAR MENU PRINCIPAL
//========================================

if (!selecionandoGolpes) {

   controlarMenuPrincipal(tecla);

   return;
}

//========================================
//VOLTAR DO MENU DE GOLPES
//========================================

if (tecla == KeyEvent.VK_ESCAPE) {

   selecionandoGolpes = false;

   return;
}

     
  // MOVIMENTAR PARA CIMA


     if (tecla == KeyEvent.VK_W ||
         tecla == KeyEvent.VK_UP) {

         if (golpeSelecionado >= 2) {

             golpeSelecionado -= 2;
         }
     }

     // MOVIMENTAR PARA BAIXO

     if (tecla == KeyEvent.VK_S ||
         tecla == KeyEvent.VK_DOWN) {

         if (golpeSelecionado < 2) {

             golpeSelecionado += 2;
         }
     }

     // MOVIMENTAR PARA ESQUERDA

     if (tecla == KeyEvent.VK_A ||
         tecla == KeyEvent.VK_LEFT) {

         if (golpeSelecionado % 2 == 1) {

             golpeSelecionado--;
         }
     }

     // MOVIMENTAR PARA DIREITA

     if (tecla == KeyEvent.VK_D ||
         tecla == KeyEvent.VK_RIGHT) {

         if (golpeSelecionado % 2 == 0) {

             golpeSelecionado++;
         }
     }

     // CONFIRMAR GOLPE

     if (tecla == KeyEvent.VK_E ||
         tecla == KeyEvent.VK_ENTER) {

         confirmarGolpe();
     }
 }  
 
 

//========================================
//CONTROLAR MENU PRINCIPAL
//========================================

private void controlarMenuPrincipal(int tecla) {

  // CIMA

  if (tecla == KeyEvent.VK_W ||
      tecla == KeyEvent.VK_UP) {

      if (opcaoSelecionada >= 2) {

          opcaoSelecionada -= 2;
      }
  }

  // BAIXO

  if (tecla == KeyEvent.VK_S ||
      tecla == KeyEvent.VK_DOWN) {

      if (opcaoSelecionada < 2) {

          opcaoSelecionada += 2;
      }
  }

  // ESQUERDA

  if (tecla == KeyEvent.VK_A ||
      tecla == KeyEvent.VK_LEFT) {

      if (opcaoSelecionada % 2 == 1) {

          opcaoSelecionada--;
      }
  }

  // DIREITA

  if (tecla == KeyEvent.VK_D ||
      tecla == KeyEvent.VK_RIGHT) {

      if (opcaoSelecionada % 2 == 0) {

          opcaoSelecionada++;
      }
  }

  // CONFIRMAR OPÇÃO

  if (tecla == KeyEvent.VK_E ||
      tecla == KeyEvent.VK_ENTER) {

      confirmarOpcaoPrincipal();
  }
}


//========================================
//CONFIRMAR OPÇÃO DO MENU PRINCIPAL
//========================================

private void confirmarOpcaoPrincipal() {

 switch (opcaoSelecionada) {

     // =================================
     // 0 - LUTAR
     // =================================

     case 0:

         selecionandoGolpes = true;

         golpeSelecionado = 0;

         break;

      // =================================
      // 1 - MOCHILA
      // =================================

      case 1:

          selecionandoGolpes = false;

          mochilaAberta = true;

          break;


     // =================================
     // 2 - POKÉMON
     // =================================

     case 2:

         if (batalha.podeTrocarPokemon()) {

             selecionandoGolpes = false;

             selecionandoPokemon = true;

             pokemonSelecionado = batalha
                 .getEquipeJogador()
                 .buscarProximoDisponivel();

         } else {

             batalha.mensagem =
                 "Nenhum Pokemon disponivel para troca!";

             exibindoMensagens = true;
         }

         break;


      // =================================
      // 3 - FUGIR
      // =================================

      case 3:

          if (!batalha.podeFugir()) {

              batalha.mensagem =
                  "Nao e possivel fugir desta batalha!";

              exibindoMensagens = true;

              break;
          }

          // Executar tentativa de fuga

          batalha.tentarFugir();

          // Exibir resultado da tentativa

          if (batalha.possuiMensagens()) {

              batalha.avancarMensagem();

              exibindoMensagens = true;
          }

          break;

 }
}



    // ========================================
    // CONFIRMAR GOLPE SELECIONADO
    // ========================================

 private void confirmarGolpe() {

     // UTILIZAR STRUGGLE AUTOMATICAMENTE

     if (!batalha.jogador.possuiGolpesDisponiveis()) {

         Golpe struggle = batalha.jogador.criarStruggle();

         batalha.executarTurno(struggle);

         if (batalha.possuiMensagens()) {

             batalha.avancarMensagem();

             exibindoMensagens = true;
         }

         return;
     }

     // BUSCAR GOLPES

     List<Golpe> golpes = batalha.jogador.getGolpes();

     if (golpeSelecionado >= golpes.size()) {

         batalha.mensagem = "Nenhum golpe disponível!";

         exibindoMensagens = true;

         return;
     }

     Golpe golpe = golpes.get(golpeSelecionado);

     // VERIFICAR PP

     if (!golpe.podeUsar()) {

         batalha.mensagem = "Este golpe está sem PP!";

         exibindoMensagens = true;

         return;
     }

     // EXECUTAR TURNO COM A IA

     batalha.executarTurno(golpe);

     // INICIAR EXIBIÇÃO DAS MENSAGENS

     if (batalha.possuiMensagens()) {

         batalha.avancarMensagem();

         exibindoMensagens = true;
     }
 }


    // ========================================
    // DESENHAR CAIXA DE MENSAGENS
    // ========================================

    private void desenharMensagem(Graphics2D g2,
                                  int largura, int altura) {

        int x = 25;
        int y = altura - 175;

        int larguraCaixa = largura - 50;
        int alturaCaixa = 140;

        // FUNDO

        g2.setColor(new Color(45, 32, 65));

        g2.fillRoundRect(
            x, y,
            larguraCaixa, alturaCaixa,
            20, 20
        );

        // BORDA

        g2.setColor(new Color(145, 101, 216));

        g2.drawRoundRect(
            x, y,
            larguraCaixa, alturaCaixa,
            20, 20
        );

        // MENSAGEM

        g2.setColor(Color.WHITE);

        g2.setFont(new Font("Arial", Font.BOLD, 20));

        g2.drawString(
            batalha.mensagem,
            x + 20, y + 45
        );

        // INSTRUÇÕES

        g2.setColor(new Color(196, 160, 255));

        g2.setFont(new Font("Arial", Font.PLAIN, 16));

        g2.drawString(
            "Pressione E para continuar",
            x + 20, y + 110
        );
    }

    // ========================================
    // DESENHAR RESULTADO DA BATALHA
    // ========================================

    private void desenharResultado(Graphics2D g2,
                                   int largura, int altura) {

        // ESCURECER FUNDO

        g2.setColor(new Color(0, 0, 0, 180));

        g2.fillRect(0, 0, largura, altura);

        // DIMENSÕES DA JANELA

        int larguraJanela = 500;
        int alturaJanela = 220;

        int x = (largura - larguraJanela) / 2;
        int y = (altura - alturaJanela) / 2;

        // FUNDO ROXO

        g2.setColor(new Color(45, 32, 65));

        g2.fillRoundRect(
            x, y,
            larguraJanela, alturaJanela,
            25, 25
        );

        // BORDA

        g2.setColor(new Color(145, 101, 216));

        g2.drawRoundRect(
            x, y,
            larguraJanela, alturaJanela,
            25, 25
        );

        // RESULTADO

        String titulo;
        String mensagem;

        if (batalha.capturado) {

            titulo = "POKEMON CAPTURADO!";

            mensagem = batalha.adversario.nome.toUpperCase()
                + " entrou para sua equipe!";

            g2.setColor(new Color(50, 190, 100));

        } else if (batalha.fugiu) {

            titulo = "FUGA BEM-SUCEDIDA!";

            mensagem = "Voce conseguiu escapar!";

            g2.setColor(new Color(196, 160, 255));

        } else if (batalha.vitoria) {

            titulo = "VITÓRIA!";

            mensagem = "Você venceu a batalha Pokémon!";

            g2.setColor(new Color(233, 192, 92));

        } else {

            titulo = "DERROTA!";

            mensagem = "Seu Pokémon foi derrotado!";

            g2.setColor(new Color(228, 98, 98));
        }

        // TÍTULO CENTRALIZADO

        g2.setFont(new Font("Arial", Font.BOLD, 36));

        int larguraTitulo =
            g2.getFontMetrics().stringWidth(titulo);

        g2.drawString(
            titulo,
            (largura - larguraTitulo) / 2,
            y + 65
        );

        // MENSAGEM

        g2.setColor(Color.WHITE);

        g2.setFont(new Font("Arial", Font.PLAIN, 20));

        int larguraMensagem =
            g2.getFontMetrics().stringWidth(mensagem);

        g2.drawString(
            mensagem,
            (largura - larguraMensagem) / 2,
            y + 120
        );

        // INSTRUÇÕES

        g2.setColor(new Color(196, 160, 255));

        g2.setFont(new Font("Arial", Font.PLAIN, 16));

        String instrucao = "Pressione E para continuar";

        int larguraInstrucao =
            g2.getFontMetrics().stringWidth(instrucao);

        g2.drawString(
            instrucao,
            (largura - larguraInstrucao) / 2,
            y + 185
        );
    }
    

 // ATUALIZAR ANIMAÇÃO DO HP



public void update() {

    if (!ativo || batalha == null) {
        return;
    }
      
 // ATUALIZAR ANIMAÇÃO DE CAPTURA

    if (tempoCaptura > 0) {

        tempoCaptura--;

        return;
    }

    // CONTADOR DA ANIMAÇÃO

    contadorAnimacao++;

    if (contadorAnimacao >= 60) {
        contadorAnimacao = 0;
    }

    // IDENTIFICAR NOVO ATAQUE

    if (ultimoAtaqueAnimado != batalha.contadorAtaques) {

        ultimoAtaqueAnimado = batalha.contadorAtaques;

        pokemonAtacando = batalha.ultimoAtacante;

        tempoAnimacaoAtaque = 20;
    }

    // EXECUTAR ANIMAÇÃO DO ATAQUE

    if (tempoAnimacaoAtaque > 0) {

        tempoAnimacaoAtaque--;

        return;
    }

    // ANIMAÇÃO DO HP

    hpVisualJogador = animarHP(
        hpVisualJogador,
        batalha.jogador.hpAtual
    );

    hpVisualAdversario = animarHP(
        hpVisualAdversario,
        batalha.adversario.hpAtual
    );
    
 // ANIMAÇÃO DE DERROTA DO JOGADOR

    if (batalha.jogador.estaDerrotado() &&
        hpVisualJogador <= 0) {

        quedaJogador = Math.min(
            LIMITE_QUEDA, quedaJogador + 6
        );
    }

    // ANIMAÇÃO DE DERROTA DO ADVERSÁRIO

    if (batalha.adversario.estaDerrotado() &&
        hpVisualAdversario <= 0) {

        quedaAdversario = Math.min(
            LIMITE_QUEDA, quedaAdversario + 6
        );
    }
    
 // ANIMAR EXPERIÊNCIA APÓS A VITÓRIA

    if (!batalha.ativa && batalha.vitoria &&
        quedaAdversario >= LIMITE_QUEDA) {

        animarExperiencia();
    }
}


 private double animarHP(double atual, double destino) {

     double velocidade = 0.25;

     if (atual > destino) {

         return Math.max(destino, atual - velocidade);

     } else if (atual < destino) {

         return Math.min(destino, atual + velocidade);
     }

     return atual;
 }
 


//========================================
//ANIMAR BARRA DE EXPERIÊNCIA
//========================================

private void animarExperiencia() {

  Pokemon jogador = batalha.jogador;

  // ====================================
  // ANIMAR SUBIDAS DE NÍVEL
  // ====================================

  if (nivelVisual < jogador.nivel) {

      int xpNecessario = nivelVisual * 100;

      // A barra enche em aproximadamente
      // 15 atualizações por nível
      double velocidadeXP = Math.max(
          5.0, xpNecessario / 15.0
      );

      xpVisual = Math.min(
          xpNecessario,
          xpVisual + velocidadeXP
      );

      // Passa para o próximo nível
      if (xpVisual >= xpNecessario) {

          nivelVisual++;

          xpVisual = 0;
      }

      return;
  }

  // ====================================
  // VERIFICAR NÍVEL MÁXIMO
  // ====================================

  if (nivelVisual >= Pokemon.NIVEL_MAXIMO) {

      xpVisual = jogador.experiencia;

      return;
  }

  // ====================================
  // ANIMAR EXPERIÊNCIA RESTANTE
  // ====================================

  double velocidadeXP = Math.max(
      5.0, nivelVisual * 100 / 30.0
  );

  if (xpVisual < jogador.experiencia) {

      xpVisual = Math.min(
          jogador.experiencia,
          xpVisual + velocidadeXP
      );

  } else if (xpVisual > jogador.experiencia) {

      xpVisual = jogador.experiencia;
  }
}




//========================================
//DESENHAR MENU DA EQUIPE
//========================================

private void desenharEquipe(Graphics2D g2,
                         int largura, int altura) {

 EquipePokemon equipe = batalha.getEquipeJogador();

 if (equipe == null) {
     return;
 }

 // Fundo escurecido

 g2.setColor(new Color(0, 0, 0, 210));

 g2.fillRect(0, 0, largura, altura);

 // Título

 g2.setColor(new Color(196, 160, 255));

 g2.setFont(new Font("Arial", Font.BOLD, 28));

 g2.drawString("Selecione um Pokemon", 30, 45);

 // Desenhar os três espaços

 for (int i = 0; i < EquipePokemon.LIMITE_EQUIPE; i++) {

     int x = 30;
     int y = 75 + i * 140;

     Pokemon pokemon = equipe.getPokemon(i);

     boolean selecionado = i == pokemonSelecionado;

     // Fundo do cartão

     g2.setColor(selecionado
         ? new Color(100, 65, 155)
         : new Color(45, 32, 65));

     g2.fillRoundRect(
         x, y, largura - 60, 120, 20, 20
     );

     // Borda

     g2.setColor(new Color(145, 101, 216));

     g2.drawRoundRect(
         x, y, largura - 60, 120, 20, 20
     );

     if (pokemon == null) {

         g2.setColor(Color.GRAY);

         g2.setFont(
             new Font("Arial", Font.PLAIN, 20)
         );

         g2.drawString(
             "Espaco vazio", x + 30, y + 65
         );

         continue;
     }

     // Sprite

     if (pokemon.spriteFrente != null) {

         g2.drawImage(
             pokemon.spriteFrente,
             x + 10, y + 5,
             110, 110, null
         );
     }

     // Nome e nível

     g2.setColor(Color.WHITE);

     g2.setFont(new Font("Arial", Font.BOLD, 20));

     g2.drawString(
         pokemon.nome.toUpperCase()
         + " - Nv. " + pokemon.nivel,
         x + 140, y + 30
     );

     // Informações do HP

     g2.setFont(new Font("Arial", Font.PLAIN, 16));

     g2.drawString(
         "HP: " + pokemon.hpAtual
         + "/" + pokemon.hpMaximo,
         x + 140, y + 60
     );

     // Barra de HP

     double porcentagem =
         (double) pokemon.hpAtual
         / Math.max(1, pokemon.hpMaximo);

     g2.setColor(new Color(75, 60, 95));

     g2.fillRoundRect(
         x + 140, y + 75, 250, 12, 8, 8
     );

     g2.setColor(new Color(50, 190, 100));

     g2.fillRoundRect(
         x + 140, y + 75,
         (int) (250 * porcentagem),
         12, 8, 8
     );

     // Estado do Pokémon

     if (pokemon.estaDerrotado()) {

         g2.setColor(Color.RED);

         g2.drawString(
             "DERROTADO", x + 430, y + 60
         );

     } else if (i == equipe.getIndiceAtivo()) {

         g2.setColor(Color.YELLOW);

         g2.drawString(
             "ATIVO", x + 430, y + 60
         );
     }
 }

 // Instruções

 g2.setColor(Color.WHITE);

 g2.setFont(new Font("Arial", Font.PLAIN, 16));

 String instrucoes = batalha.trocaObrigatoria
     ? "W/S - Selecionar | E - Confirmar"
     : "W/S - Selecionar | E - Confirmar | ESC - Voltar";

 g2.drawString(instrucoes, 30, altura - 35);
}



//========================================
//CONTROLAR SELEÇÃO DE POKÉMON
//========================================

private void controlarEquipe(int tecla) {

 EquipePokemon equipe = batalha.getEquipeJogador();

 if (equipe == null) {
     selecionandoPokemon = false;
     return;
 }

 // SELECIONAR PARA CIMA

 if (tecla == KeyEvent.VK_W ||
     tecla == KeyEvent.VK_UP) {

     pokemonSelecionado = Math.max(
         0, pokemonSelecionado - 1
     );
 }

 // SELECIONAR PARA BAIXO

 if (tecla == KeyEvent.VK_S ||
     tecla == KeyEvent.VK_DOWN) {

     pokemonSelecionado = Math.min(
         EquipePokemon.LIMITE_EQUIPE - 1,
         pokemonSelecionado + 1
     );
 }

 // CANCELAR TROCA VOLUNTÁRIA

 if (tecla == KeyEvent.VK_ESCAPE &&
		    !batalha.trocaObrigatoria) {

		    selecionandoPokemon = false;

		    selecionandoGolpes = false;

		    opcaoSelecionada = 2;

		    return;
		}

 // CONFIRMAR TROCA

 if (tecla == KeyEvent.VK_E ||
     tecla == KeyEvent.VK_ENTER) {

     if (batalha.trocarPokemon(pokemonSelecionado)) {

         selecionandoPokemon = false;

         sincronizarPokemonAtivo();

         if (batalha.possuiMensagens()) {

             batalha.avancarMensagem();

             exibindoMensagens = true;
         }
     }
 }
}



//========================================
//SINCRONIZAR NOVO POKÉMON ATIVO
//========================================

private void sincronizarPokemonAtivo() {

 Pokemon jogador = batalha.jogador;

 // Atualizar HP

 hpVisualJogador = jogador.hpAtual;

 // Atualizar experiência e nível

 xpVisual = jogador.experiencia;

 nivelVisual = jogador.nivel;

 // Reiniciar animações

 quedaJogador = 0;

 tempoAnimacaoAtaque = 0;

 pokemonAtacando = null;

 ultimoAtaqueAnimado = batalha.contadorAtaques;

 // Reiniciar seleção de golpes

 golpeSelecionado = 0;
 
 
 selecionandoGolpes = false;

 opcaoSelecionada = 0;
}



//========================================
//INICIAR BATALHA ENTRE EQUIPES
//========================================

public void iniciar(EquipePokemon equipe,
                 List<Pokemon> adversarios) {

 batalha = new Batalha(equipe, adversarios);

 inicializarTela();
}

//========================================
//SINCRONIZAR NOVO ADVERSÁRIO
//========================================

private void sincronizarAdversario() {

 hpVisualAdversario =
     batalha.adversario.hpAtual;

 quedaAdversario = 0;

 tempoAnimacaoAtaque = 0;

 pokemonAtacando = null;

 ultimoAtaqueAnimado =
     batalha.contadorAtaques;
}


//========================================
//DESENHAR MOCHILA
//========================================

private void desenharMochila(
     Graphics2D g2,
     int largura,
     int altura) {

 Inventario inventario =
     batalha.getInventario();

 int quantidade = inventario != null
     ? inventario.getPokebolas()
     : 0;

 // ESCURECER FUNDO

 g2.setColor(new Color(0, 0, 0, 210));

 g2.fillRect(0, 0, largura, altura);

 // TÍTULO

 g2.setColor(new Color(196, 160, 255));

 g2.setFont(
     new Font("Arial", Font.BOLD, 30)
 );

 g2.drawString("MOCHILA", 30, 45);

 // CARTÃO DA POKÉBOLA

 g2.setColor(new Color(100, 65, 155));

 g2.fillRoundRect(
     30, 80,
     largura - 60, 125,
     20, 20
 );

 g2.setColor(new Color(196, 160, 255));

 g2.drawRoundRect(
     30, 80,
     largura - 60, 125,
     20, 20
 );

 // DESENHAR ÍCONE DA POKÉBOLA

 desenharPokebola(g2, 50, 102, 80);

 // NOME DO ITEM

 g2.setColor(Color.WHITE);

 g2.setFont(
     new Font("Arial", Font.BOLD, 24)
 );

 g2.drawString(
     "> POKEBOLA", 150, 125
 );

 // QUANTIDADE

 g2.drawString(
     "x" + quantidade,
     largura - 130, 125
 );

 // DESCRIÇÃO

 g2.setFont(
     new Font("Arial", Font.PLAIN, 16)
 );

 g2.drawString(
     "Utilizada para capturar Pokemon selvagens.",
     150, 165
 );

 // INFORMAÇÕES DA CAPTURA

 g2.setColor(new Color(45, 32, 65));

 g2.fillRoundRect(
     30, 230,
     largura - 60, 190,
     20, 20
 );

 g2.setColor(new Color(145, 101, 216));

 g2.drawRoundRect(
     30, 230,
     largura - 60, 190,
     20, 20
 );

 g2.setColor(Color.WHITE);

 g2.setFont(
     new Font("Arial", Font.BOLD, 20)
 );

 g2.drawString(
     "INFORMACOES DA CAPTURA",
     50, 265
 );

 g2.setFont(
     new Font("Arial", Font.PLAIN, 18)
 );

 if (batalha.isSelvagem()) {

     g2.drawString(
         "Pokemon: "
         + batalha.adversario.nome.toUpperCase(),
         50, 300
     );

     g2.drawString(
         "Raridade: "
         + batalha.adversario.getRaridade(),
         50, 330
     );

     g2.drawString(
         "HP: " + batalha.adversario.hpAtual
         + "/" + batalha.adversario.hpMaximo,
         50, 360
     );

     double chance =
         CalculadoraCaptura.calcularChance(
             batalha.adversario
         );

     g2.setColor(new Color(196, 160, 255));

     g2.drawString(
         String.format(
             "Chance de captura: %.2f%%",
             chance * 100
         ),
         50, 395
     );

 } else {

     g2.drawString(
         "Captura indisponivel nesta batalha.",
         50, 310
     );
 }

 // EXIBIR MOTIVO DO BLOQUEIO

 if (!batalha.podeCapturar()) {

     g2.setColor(new Color(228, 98, 98));

     g2.setFont(
         new Font("Arial", Font.PLAIN, 16)
     );

     g2.drawString(
         batalha.getMotivoBloqueioCaptura(),
         30, altura - 85
     );
 }

 // INSTRUÇÕES

 g2.setColor(new Color(196, 160, 255));

 g2.setFont(
     new Font("Arial", Font.PLAIN, 16)
 );

 g2.drawString(
     "E - Utilizar Pokebola | ESC - Voltar",
     30, altura - 35
 );
}


//========================================
//DESENHAR ÍCONE DA POKÉBOLA
//========================================

private void desenharPokebola(
     Graphics2D g2,
     int x,
     int y,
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
     centroX,
     centroY,
     centro,
     centro
 );

 g2.setColor(Color.WHITE);

 g2.fillOval(
     centroX + 4,
     centroY + 4,
     centro - 8,
     centro - 8
 );
}


//========================================
//CONTROLAR MOCHILA DE BATALHA
//========================================

private void controlarMochila(int tecla) {

 // VOLTAR AO MENU PRINCIPAL

 if (tecla == KeyEvent.VK_ESCAPE) {

     mochilaAberta = false;

     opcaoSelecionada = 1;

     return;
 }

 // CONFIRMAR UTILIZAÇÃO DA POKÉBOLA

 if (tecla == KeyEvent.VK_E ||
     tecla == KeyEvent.VK_ENTER) {

     // VERIFICAR SE PODE CAPTURAR

     if (!batalha.podeCapturar()) {

         batalha.mensagem =
             batalha.getMotivoBloqueioCaptura();

         mochilaAberta = false;

         exibindoMensagens = true;

         return;
     }

     // FECHAR MOCHILA

     mochilaAberta = false;

     // EXECUTAR CAPTURA

  // Executar a tentativa de captura

     int tentativasAntes = batalha.tentativasCaptura;

     batalha.tentarCapturar();

     // Iniciar animação somente se houve tentativa

     if (batalha.tentativasCaptura > tentativasAntes) {

         tempoCaptura = DURACAO_CAPTURA;
     }

     // EXIBIR MENSAGENS DA CAPTURA

     if (batalha.possuiMensagens()) {

         batalha.avancarMensagem();

         exibindoMensagens = true;
     }
 }
}


//========================================
//DESENHAR ANIMAÇÃO DE CAPTURA
//========================================

private void desenharAnimacaoCaptura(
     Graphics2D g2,
     int largura,
     int altura) {

 int progresso =
     DURACAO_CAPTURA - tempoCaptura;

 int tamanho = 32;

 int inicioX = 150;
 int inicioY = 295;

 int destinoX = largura - 150;
 int destinoY = 210;

 int x;
 int y;

 // ====================================
 // FASE 1 - LANÇAMENTO
 // ====================================

 if (progresso < DURACAO_LANCAMENTO) {

     double t = (double) progresso
         / DURACAO_LANCAMENTO;

     x = (int) (
         inicioX + (destinoX - inicioX) * t
     );

     y = (int) (
         inicioY + (destinoY - inicioY) * t
         - Math.sin(t * Math.PI) * 150
     );

 } else {

     // ================================
     // FASE 2 - TRÊS MOVIMENTOS
     // ================================

     x = destinoX;
     y = destinoY;

     int tempoMovimento =
         progresso - DURACAO_LANCAMENTO;

     if (tempoMovimento < 90) {

         int fase = tempoMovimento % 30;

         if (fase < 20) {

             x += (int) (
                 Math.sin(
                     fase / 20.0
                     * Math.PI * 2
                 ) * 12
             );
         }
     }
 }

 // DESENHAR POKÉBOLA

 desenharPokebola(
     g2,
     x - tamanho / 2,
     y - tamanho / 2,
     tamanho
 );

 // CAIXA DE MENSAGEM

 g2.setColor(new Color(45, 32, 65));

 g2.fillRoundRect(
     25, altura - 175,
     largura - 50, 140,
     20, 20
 );

 g2.setColor(new Color(145, 101, 216));

 g2.drawRoundRect(
     25, altura - 175,
     largura - 50, 140,
     20, 20
 );

 g2.setFont(
     new Font("Arial", Font.BOLD, 20)
 );

 g2.setColor(Color.WHITE);

 // ====================================
 // MENSAGENS DA ANIMAÇÃO
 // ====================================

 if (progresso < DURACAO_LANCAMENTO) {

     g2.drawString(
         "Felipe lancou uma Pokebola!",
         45, altura - 125
     );

 } else if (progresso < 120) {

     g2.drawString(
         "Capturando Pokemon...",
         45, altura - 125
     );

 } else {

     if (batalha.capturado) {

         g2.setColor(
             new Color(50, 190, 100)
         );

         g2.drawString(
             "Captura bem-sucedida!",
             45, altura - 125
         );

     } else {

         g2.setColor(
             new Color(228, 98, 98)
         );

         g2.drawString(
             "O Pokemon escapou!",
             45, altura - 125
         );
     }
 }
}

}
