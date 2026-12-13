
package Pokemon;

import java.util.Queue;
import java.util.ArrayDeque;
import java.util.List;

public class Batalha {

    // POKÉMON DA BATALHA

    public Pokemon jogador;
    public Pokemon adversario;
    
 // Equipe de Pokémon do adversário

    private List<Pokemon> equipeAdversaria;

    // Índice do adversário atual

    private int indiceAdversario = 0;

    // Indica que o próximo adversário deve entrar

    public boolean trocaAdversarioPendente = false;
    
    
 // Equipe do jogador

    private EquipePokemon equipeJogador;

    // Indica que o jogador precisa trocar de Pokémon

    public boolean trocaObrigatoria = false;
    

    // ESTADO DA BATALHA

    public boolean ativa = true;
    public boolean vitoria = false;
    
	 // ========================================
	 // SISTEMA DE FUGA
	 // ========================================
	
	 private boolean selvagem = false;
	
	 public boolean fugiu = false;
	
	 private int tentativasFuga = 0;
	 
	//========================================
	//SISTEMA DE CAPTURA
	//========================================
	
	private Inventario inventario;
	
	public boolean capturado = false;
	
	public int tentativasCaptura = 0;

    public int turno = 1;

    // SISTEMA DE ANIMAÇÕES

    public Pokemon ultimoAtacante;

    public int contadorAtaques = 0;

    // SISTEMA DE RECOMPENSAS

    public int experienciaRecebida = 0;

    private boolean recompensaEntregue = false;
    
 // Nível especial concedido pela vitória contra um chefe
    private int nivelRecompensa = 0;
    
 // Multiplicador padrão de experiência
    private int multiplicadorExperiencia = 20;

    // SISTEMA DE MENSAGENS

    public String mensagem = "Escolha um golpe!";

    private Queue<String> filaMensagens = new ArrayDeque<>();

    // SISTEMA DE TURNOS GRADUAL

    private Queue<Runnable> filaAcoes = new ArrayDeque<>();

    public boolean turnoEmAndamento = false;

    // ========================================
    // CONSTRUTOR
    // ========================================

    public Batalha(Pokemon jogador, Pokemon adversario) {

        this.jogador = jogador;
        this.adversario = adversario;

        // DESATIVAR EVOLUÇÃO DURANTE A BATALHA

        jogador.evolucaoAutomatica = false;

        // LIMPAR EFEITOS DE BATALHAS ANTERIORES

        jogador.resetarStatusBatalha();
        adversario.resetarStatusBatalha();

        System.out.println("====================");
        System.out.println("BATALHA INICIADA");

        System.out.println(
            jogador.nome + " Nv. " + jogador.nivel
        );

        System.out.println("VS");

        System.out.println(
            adversario.nome + " Nv. " + adversario.nivel
        );

        System.out.println("====================");
    }
    
    
    public Batalha(EquipePokemon equipe, Pokemon adversario) {

        this(equipe.getPokemonAtivo(), adversario);

        this.equipeJogador = equipe;

        equipe.resetarStatusEquipe();
    }
    
    
 // ========================================
 // BATALHA ENTRE DUAS EQUIPES
 // ========================================

 public Batalha(EquipePokemon equipe,
                List<Pokemon> adversarios) {

     this(equipe, adversarios.get(0));

     this.equipeAdversaria = List.copyOf(adversarios);

     this.indiceAdversario = 0;

     for (Pokemon pokemon : equipeAdversaria) {

         pokemon.resetarStatusBatalha();

         pokemon.evolucaoAutomatica = false;
     }

     System.out.println(
         "Equipe adversaria: "
         + equipeAdversaria.size() + " Pokemons"
     );
 }

    // ========================================
    // SISTEMA DE MENSAGENS
    // ========================================

    private void registrarMensagem(String texto) {

        filaMensagens.offer(texto);

        System.out.println(texto);
    }

    public boolean possuiMensagens() {

        return !filaMensagens.isEmpty();
    }

    public void avancarMensagem() {

        if (possuiMensagens()) {

            mensagem = filaMensagens.poll();

        } else {

            mensagem = "Escolha um golpe!";
        }
    }

    // ========================================
    // SISTEMA DE AÇÕES
    // ========================================

    public boolean possuiAcoes() {

        return !filaAcoes.isEmpty();
    }

    public void executarProximaAcao() {

        if (!turnoEmAndamento) {

            return;
        }

        if (possuiMensagens()) {

            return;
        }

        if (!ativa) {

            filaAcoes.clear();

            finalizarTurno();

            return;
        }

        if (possuiAcoes()) {

            Runnable acao = filaAcoes.poll();

            acao.run();
        }

        if (!ativa) {

            filaAcoes.clear();
        }

        if (!possuiAcoes()) {

            finalizarTurno();
        }
    }

    // FINALIZAR TURNO

    private void finalizarTurno() {

        if (!turnoEmAndamento) {

            return;
        }

        turnoEmAndamento = false;

        filaAcoes.clear();

        turno++;
    }



 // ========================================
 // VERIFICAR FIM DA BATALHA ENTRE EQUIPES
 // ========================================

 public void verificarFim() {

     if (!ativa ||
         trocaObrigatoria ||
         trocaAdversarioPendente) {

         return;
     }

     boolean jogadorDerrotado =
         jogador.estaDerrotado();

     boolean adversarioDerrotado =
         adversario.estaDerrotado();

     // ====================================
     // VERIFICAR DERROTA COMPLETA DE FELIPE
     // ====================================

     if (jogadorDerrotado) {

         if (equipeJogador == null ||
             equipeJogador.buscarProximoDisponivel() == -1) {

             ativa = false;

             vitoria = false;

             filaAcoes.clear();

             registrarMensagem(
                 "Sua equipe foi derrotada!"
             );

             return;
         }
     }

     // ====================================
     // VERIFICAR ADVERSÁRIO DERROTADO
     // ====================================

     if (adversarioDerrotado) {

         filaAcoes.clear();

         registrarMensagem(
             adversario.nome + " foi derrotado!"
         );

         if (possuiProximoAdversario()) {

             trocaAdversarioPendente = true;

             registrarMensagem(
                 "O adversario possui outro Pokemon!"
             );

         } else {

             // Todos os adversários derrotados

             ativa = false;

             vitoria = true;

             registrarMensagem(
                 "Voce venceu a batalha!"
             );

             entregarRecompensa();

             return;
         }
     }

     // ====================================
     // TROCA OBRIGATÓRIA DO JOGADOR
     // ====================================

     if (jogadorDerrotado) {

         trocaObrigatoria = true;

         filaAcoes.clear();

         registrarMensagem(
             jogador.nome + " foi derrotado!"
         );

         registrarMensagem(
             "Escolha outro Pokemon da equipe!"
         );
     }
 }

    // ========================================
    // EXECUTAR GOLPE
    // ========================================

    public void executarGolpe(Pokemon atacante,
                              Pokemon defensor,
                              Golpe golpe) {

        if (!ativa || golpe == null ||
            atacante.estaDerrotado() ||
            defensor.estaDerrotado()) {

            return;
        }

        // VERIFICAR PP

        if (!golpe.podeUsar()) {

            registrarMensagem(
                "O golpe está sem PP!"
            );

            return;
        }

        // CONSUMIR PP

        golpe.usar();

        registrarMensagem(
            atacante.nome + " usou " + golpe.nome + "!"
        );

        // REGISTRAR POKÉMON QUE ESTÁ ATACANDO

        ultimoAtacante = atacante;

        contadorAtaques++;

        // VERIFICAR PRECISÃO

        double precisaoFinal = Math.min(
            100,
            golpe.precisao *
            atacante.getMultiplicadorPrecisao()
        );

        // STRUGGLE NÃO ERRA

        if (!"struggle".equals(golpe.nome) &&
            Math.random() * 100 >= precisaoFinal) {

            registrarMensagem(
                atacante.nome + " errou o golpe!"
            );

            return;
        }

        // GOLPES DE STATUS

        if ("status".equals(golpe.categoria)) {

            aplicarStatus(atacante, defensor, golpe);

            return;
        }

        // CALCULAR DANO

        int dano = CalculadoraDano.calcularDano(
            atacante, defensor, golpe
        );

        // DESCONTAR HP

        int hpAnterior = defensor.hpAtual;

        defensor.hpAtual = Math.max(
            0, defensor.hpAtual - dano
        );

        int danoReal = hpAnterior - defensor.hpAtual;

        registrarMensagem(
            defensor.nome + " perdeu " + danoReal + " HP!"
        );

        // VERIFICAR EFETIVIDADE

        double efetividade = Efetividade.calcular(
            golpe.tipo, defensor.tipo
        );

        // STRUGGLE IGNORA EFETIVIDADE

        if ("struggle".equals(golpe.nome)) {

            efetividade = 1.0;
        }

        if (efetividade == 0) {

            registrarMensagem(
                "Não teve efeito!"
            );

        } else if (efetividade > 1) {

            registrarMensagem(
                "É super efetivo!"
            );

        } else if (efetividade < 1) {

            registrarMensagem(
                "Não é muito efetivo..."
            );
        }

        // EXIBIR HP RESTANTE

        System.out.println(
            defensor.nome + " HP: "
            + defensor.hpAtual + "/" + defensor.hpMaximo
        );

        // RECUO DO STRUGGLE
        // APLICADO APENAS UMA VEZ

        if ("struggle".equals(golpe.nome)) {

            int recuo = Math.max(
                1, atacante.hpMaximo / 4
            );

            int hpAntesRecuo = atacante.hpAtual;

            atacante.hpAtual = Math.max(
                0, atacante.hpAtual - recuo
            );

            int recuoReal =
                hpAntesRecuo - atacante.hpAtual;

            registrarMensagem(
                atacante.nome + " sofreu "
                + recuoReal + " HP de recuo!"
            );
        }

        // VERIFICAR FIM DA BATALHA

        verificarFim();
    }

    // ========================================
    // SISTEMA DE TURNOS COM IA
    // ========================================

    public void executarTurno(Golpe golpeJogador) {

    	if (!ativa ||
    		    turnoEmAndamento ||
    		    trocaObrigatoria ||
    		    trocaAdversarioPendente) {

    		    return;
    		}

        // STRUGGLE DO JOGADOR

        if (!jogador.possuiGolpesDisponiveis()) {

            golpeJogador = jogador.criarStruggle();
        }

        // ESCOLHER GOLPE DO ADVERSÁRIO

        Golpe golpeAdversario =
            InteligenciaArtificial.escolherGolpe(
                adversario, jogador
            );

        // STRUGGLE DO ADVERSÁRIO

        if (golpeAdversario == null) {

            golpeAdversario = adversario.criarStruggle();
        }

        executarTurno(golpeJogador, golpeAdversario);
    }

    // ========================================
    // PREPARAR TURNO GRADUAL
    // ========================================

    public void executarTurno(Golpe golpeJogador,
                              Golpe golpeAdversario) {

    	if (!ativa ||
    		    turnoEmAndamento ||
    		    trocaObrigatoria ||
    		    trocaAdversarioPendente) {

    		    return;
    		}

        // VERIFICAR GOLPES

        if (golpeJogador == null ||
            golpeAdversario == null ||
            !golpeJogador.podeUsar() ||
            !golpeAdversario.podeUsar()) {

            registrarMensagem(
                "Golpe indisponível!"
            );

            return;
        }

        // INICIAR TURNO

        turnoEmAndamento = true;

        filaAcoes.clear();

        System.out.println("====================");
        System.out.println("TURNO " + turno);
        System.out.println("====================");

        // VERIFICAR VELOCIDADE

        boolean jogadorPrimeiro =
            jogador.velocidade > adversario.velocidade;

        // DESEMPATE DE VELOCIDADE

        if (jogador.velocidade == adversario.velocidade) {

            jogadorPrimeiro = Math.random() < 0.5;
        }

        // ORGANIZAR A ORDEM DOS ATAQUES

        if (jogadorPrimeiro) {

            filaAcoes.offer(() -> {

                executarGolpe(
                    jogador,
                    adversario,
                    golpeJogador
                );
            });

            filaAcoes.offer(() -> {

                executarGolpe(
                    adversario,
                    jogador,
                    golpeAdversario
                );
            });

        } else {

            filaAcoes.offer(() -> {

                executarGolpe(
                    adversario,
                    jogador,
                    golpeAdversario
                );
            });

            filaAcoes.offer(() -> {

                executarGolpe(
                    jogador,
                    adversario,
                    golpeJogador
                );
            });
        }

        // EFEITOS DE FIM DE TURNO

        filaAcoes.offer(() -> {

            aplicarEfeitosFimTurno();
        });

        // EXECUTAR SOMENTE A PRIMEIRA AÇÃO

        executarProximaAcao();
    }

    // ========================================
    // GOLPES DE STATUS
    // ========================================

    private void aplicarStatus(Pokemon atacante,
                               Pokemon defensor,
                               Golpe golpe) {

        switch (golpe.nome) {

            // REDUZIR ATAQUE

            case "growl":

                if (defensor.estagioAtaque > -6) {

                    defensor.estagioAtaque--;

                    registrarMensagem(
                        "O ataque de " + defensor.nome
                        + " diminuiu!"
                    );

                } else {

                    registrarMensagem(
                        "O ataque não pode diminuir mais!"
                    );
                }

                break;

            // REDUZIR DEFESA

            case "tail-whip":

                if (defensor.estagioDefesa > -6) {

                    defensor.estagioDefesa--;

                    registrarMensagem(
                        "A defesa de " + defensor.nome
                        + " diminuiu!"
                    );

                } else {

                    registrarMensagem(
                        "A defesa não pode diminuir mais!"
                    );
                }

                break;

            // REDUZIR PRECISÃO

            case "smokescreen":

                if (defensor.estagioPrecisao > -6) {

                    defensor.estagioPrecisao--;

                    registrarMensagem(
                        "A precisão de " + defensor.nome
                        + " diminuiu!"
                    );

                } else {

                    registrarMensagem(
                        "A precisão não pode diminuir mais!"
                    );
                }

                break;

            // AUMENTAR DEFESA

            case "withdraw":

                if (atacante.estagioDefesa < 6) {

                    atacante.estagioDefesa++;

                    registrarMensagem(
                        "A defesa de " + atacante.nome
                        + " aumentou!"
                    );

                } else {

                    registrarMensagem(
                        "A defesa não pode aumentar mais!"
                    );
                }

                break;

            // APLICAR LEECH SEED

            case "leech-seed":

                boolean tipoPlanta = false;

                for (String tipo : defensor.tipo.split("/")) {

                    if (tipo.trim().equalsIgnoreCase("grass")) {

                        tipoPlanta = true;

                        break;
                    }
                }

                if (tipoPlanta || defensor.comSemente) {

                    registrarMensagem(
                        "O golpe falhou!"
                    );

                } else {

                    defensor.comSemente = true;

                    registrarMensagem(
                        defensor.nome
                        + " foi atingido pela semente!"
                    );
                }

                break;

            default:

                registrarMensagem(
                    "Efeito ainda não implementado!"
                );
        }
    }

    // ========================================
    // DRENAGEM DE HP - LEECH SEED
    // ========================================

    private void aplicarSemente(Pokemon alvo,
                                Pokemon beneficiado) {

        if (!alvo.comSemente ||
            alvo.estaDerrotado() ||
            beneficiado.estaDerrotado()) {

            return;
        }

        // CALCULAR DANO

        int dano = Math.max(
            1, alvo.hpMaximo / 8
        );

        dano = Math.min(
            dano, alvo.hpAtual
        );

        alvo.hpAtual -= dano;

        // RECUPERAR HP

        int hpAnterior = beneficiado.hpAtual;

        beneficiado.hpAtual = Math.min(
            beneficiado.hpMaximo,
            beneficiado.hpAtual + dano
        );

        int recuperado =
            beneficiado.hpAtual - hpAnterior;

        registrarMensagem(
            alvo.nome + " perdeu " + dano
            + " HP por causa do Leech Seed!"
        );

        if (recuperado > 0) {

            registrarMensagem(
                beneficiado.nome + " recuperou "
                + recuperado + " HP!"
            );
        }

        verificarFim();
    }

    // ========================================
    // EFEITOS DE FIM DE TURNO
    // ========================================

    private void aplicarEfeitosFimTurno() {

        if (!ativa ||
            trocaObrigatoria ||
            trocaAdversarioPendente) {

            return;
        }

        aplicarSemente(jogador, adversario);

        if (ativa &&
            !trocaObrigatoria &&
            !trocaAdversarioPendente) {

            aplicarSemente(adversario, jogador);
        }
    }
       

 // ========================================
 // CONFIGURAR RECOMPENSA ESPECIAL
 // ========================================

 public void definirNivelRecompensa(int nivel) {

     this.nivelRecompensa = Math.max(
         0, Math.min(Pokemon.NIVEL_MAXIMO, nivel)
     );
 }


//========================================
//CALCULAR EXPERIÊNCIA DA RECOMPENSA
//========================================

private int calcularExperienciaRecompensa() {

  // Pokémon atingiu o nível máximo
  if (jogador.nivel >= 100) {

      return 0;
  }

  // ====================================
  // EXPERIÊNCIA NORMAL OU TREINAMENTO
  // ====================================

  if (nivelRecompensa <= jogador.nivel) {

	    if (equipeAdversaria == null) {

	        return adversario.nivel
	            * multiplicadorExperiencia;
	    }

	    int experienciaTotal = 0;

	    for (Pokemon pokemon : equipeAdversaria) {

	        experienciaTotal += pokemon.nivel
	            * multiplicadorExperiencia;
	    }

	    return experienciaTotal;
	}

  return experienciaAteRecompensa(jogador);
}

private int experienciaAteRecompensa(Pokemon pokemon) {
    int faltam = -pokemon.experiencia;
    for (int nivel = pokemon.nivel; nivel < nivelRecompensa; nivel++) {
        faltam += nivel * 100;
    }
    return Math.max(0, faltam);
}

// Nos quatro desafios principais, os capturados também acompanham a campanha.
// Treinos, encontros e o desafio opcional não têm nível-alvo.
private void atualizarReservas() {
    if (nivelRecompensa == 0 || equipeJogador == null) return;
    for (Pokemon reserva : equipeJogador.getEquipe()) {
        if (reserva == jogador || reserva.nivel >= nivelRecompensa) continue;
        reserva.evolucaoAutomatica = false;
        reserva.ganharExperiencia(experienciaAteRecompensa(reserva));
        registrarMensagem(reserva.nome + " alcançou o nível " + reserva.nivel + "!");
    }
}

//========================================
//RECOMPENSAS DE BATALHA
//========================================

private void entregarRecompensa() {

  if (!vitoria || recompensaEntregue) {

      return;
  }

  // Impede recompensas duplicadas
  recompensaEntregue = true;

  // Calcula a experiência normal ou especial
  experienciaRecebida =
      calcularExperienciaRecompensa();

  int nivelAnterior = jogador.nivel;

  // Registra a experiência recebida
  registrarMensagem(
      jogador.nome + " recebeu "
      + experienciaRecebida + " XP!"
  );

  // Impede evolução durante a batalha
  jogador.evolucaoAutomatica = false;

  // Entrega a experiência
  jogador.ganharExperiencia(
      experienciaRecebida
  );

  // Verifica subida de nível
  if (jogador.nivel > nivelAnterior) {

      registrarMensagem(
          jogador.nome + " subiu para o nível "
          + jogador.nivel + "!"
      );
  }

  atualizarReservas();

  // Verifica evolução pendente
  if (jogador.evolucaoPendente) {

      registrarMensagem(
          jogador.nome + " está pronto para evoluir!"
      );
  }
}



 // ========================================
 // CONFIGURAR MULTIPLICADOR DE EXPERIÊNCIA
 // ========================================

 public void definirMultiplicadorExperiencia(int multiplicador) {

     this.multiplicadorExperiencia =
         Math.max(1, multiplicador);
 }
 

//========================================
//SISTEMA DE TROCA DE POKÉMON
//V7.5.0
//========================================

public EquipePokemon getEquipeJogador() {

  return equipeJogador;
}

public boolean podeTrocarPokemon() {

    return ativa
        && equipeJogador != null
        && !turnoEmAndamento
        && !possuiMensagens()
        && !trocaAdversarioPendente
        && equipeJogador.buscarProximoDisponivel() != -1;
}


public boolean trocarPokemon(int indice) {

  if (!podeTrocarPokemon()) {

      return false;
  }

  Pokemon anterior = jogador;

  boolean obrigatoria = trocaObrigatoria;

  // Verificar se a troca é válida

  if (!equipeJogador.trocarPokemon(indice)) {

      return false;
  }

  // Limpar efeitos do Pokémon anterior

  anterior.resetarStatusBatalha();

  anterior.evolucaoAutomatica = true;

  // Atualizar Pokémon ativo

  jogador = equipeJogador.getPokemonAtivo();

  jogador.evolucaoAutomatica = false;

  jogador.resetarStatusBatalha();

  trocaObrigatoria = false;

  registrarMensagem(
      "Felipe enviou " + jogador.nome + "!"
  );

  // ====================================
  // TROCA VOLUNTÁRIA
  // ====================================

  if (!obrigatoria) {

      Golpe golpeAdversario =
          InteligenciaArtificial.escolherGolpe(
              adversario, jogador
          );

      if (golpeAdversario == null) {

          golpeAdversario =
              adversario.criarStruggle();
      }

      final Golpe golpeFinal = golpeAdversario;

      turnoEmAndamento = true;

      filaAcoes.clear();

      // O adversário poderá atacar
      // após a troca voluntária

      filaAcoes.offer(() -> {

          executarGolpe(
              adversario,
              jogador,
              golpeFinal
          );
      });

      filaAcoes.offer(() -> {

          aplicarEfeitosFimTurno();
      });
  }

  return true;
}


//========================================
//SISTEMA DE EQUIPE ADVERSÁRIA
//========================================

public int getQuantidadeAdversarios() {

 return equipeAdversaria == null
     ? 1 : equipeAdversaria.size();
}

public int getIndiceAdversario() {

 return indiceAdversario;
}

//VERIFICAR PRÓXIMO ADVERSÁRIO

public boolean possuiProximoAdversario() {

 return equipeAdversaria != null
     && indiceAdversario + 1
        < equipeAdversaria.size();
}

//ENVIAR PRÓXIMO ADVERSÁRIO

public boolean enviarProximoAdversario() {

 if (!ativa ||
     !trocaAdversarioPendente ||
     turnoEmAndamento ||
     possuiMensagens() ||
     !possuiProximoAdversario()) {

     return false;
 }

 // Limpar efeitos do adversário anterior

 adversario.resetarStatusBatalha();

 // Avançar para o próximo Pokémon

 indiceAdversario++;

 adversario = equipeAdversaria.get(
     indiceAdversario
 );

 adversario.resetarStatusBatalha();

 trocaAdversarioPendente = false;

 registrarMensagem(
     "O adversario enviou "
     + adversario.nome + "!"
 );

 System.out.println(
     "Adversario "
     + (indiceAdversario + 1)
     + "/" + getQuantidadeAdversarios()
 );

 return true;
}


//========================================
//SISTEMA DE FUGA - BATALHAS SELVAGENS
//========================================

public void definirSelvagem(boolean selvagem) {

 this.selvagem = selvagem;
}

public boolean isSelvagem() {

 return selvagem;
}

public boolean podeFugir() {

 return ativa
     && selvagem
     && !turnoEmAndamento
     && !trocaObrigatoria
     && !trocaAdversarioPendente
     && !possuiMensagens()
     && !jogador.estaDerrotado()
     && !adversario.estaDerrotado();
}



//========================================
//CALCULAR CHANCE DE FUGA
//BALANCEAMENTO SELVAGEM
//========================================

public double calcularChanceFuga() {

 double velocidadeJogador =
     Math.max(1, jogador.velocidade);

 double velocidadeAdversario =
     Math.max(1, adversario.velocidade);

 // Chance base reduzida para 25%

 double chance =
     0.25 * (velocidadeJogador
     / velocidadeAdversario);

 // Bonus de 5% por tentativa anterior

 chance += tentativasFuga * 0.05;

 // Chance minima de 10%
 // Chance maxima de 70%

 return Math.max(
     0.10,
     Math.min(0.70, chance)
 );
}


//========================================
//TENTAR FUGIR DA BATALHA
//========================================

public boolean tentarFugir() {

 if (!podeFugir()) {

     return false;
 }

 double chance = calcularChanceFuga();

 tentativasFuga++;

 System.out.println("====================");
 System.out.println("TENTATIVA DE FUGA");
 System.out.println("====================");

 System.out.println(
     "Tentativa: " + tentativasFuga
 );

 System.out.printf(
     "Chance de fuga: %.2f%%%n",
     chance * 100
 );

 // ====================================
 // FUGA BEM-SUCEDIDA
 // ====================================

 if (Math.random() < chance) {

     fugiu = true;

     ativa = false;

     vitoria = false;

     experienciaRecebida = 0;

     turnoEmAndamento = false;

     filaAcoes.clear();

     registrarMensagem(
         "Voce conseguiu fugir!"
     );

     System.out.println(
         "FUGA BEM-SUCEDIDA!"
     );

     return true;
 }

 // ====================================
 // FUGA MALSUCECIDA
 // ====================================

 registrarMensagem(
     "Nao foi possivel fugir!"
 );

 System.out.println("FUGA FALHOU!");

 // Escolher golpe do adversário

 Golpe golpeAdversario =
     InteligenciaArtificial.escolherGolpe(
         adversario, jogador
     );

 // Utilizar Struggle se estiver sem PP

 if (golpeAdversario == null) {

     golpeAdversario =
         adversario.criarStruggle();
 }

 final Golpe golpeFinal = golpeAdversario;

 turnoEmAndamento = true;

 filaAcoes.clear();

 // Adversário ataca após a tentativa

 filaAcoes.offer(() -> {

     executarGolpe(
         adversario,
         jogador,
         golpeFinal
     );
 });

 // Aplicar efeitos de fim de turno

 filaAcoes.offer(() -> {

     aplicarEfeitosFimTurno();
 });

 return false;
}



//========================================
//CONFIGURAR INVENTÁRIO DA BATALHA
//========================================

public void definirInventario(
     Inventario inventario) {

 this.inventario = inventario;
}

//========================================
//RETORNAR INVENTÁRIO
//========================================

public Inventario getInventario() {

 return inventario;
}


//========================================
//VERIFICAR DISPONIBILIDADE DA CAPTURA
//========================================

public boolean podeCapturar() {

 return ativa
     && selvagem
     && !turnoEmAndamento
     && !trocaObrigatoria
     && !trocaAdversarioPendente
     && !possuiMensagens()
     && !jogador.estaDerrotado()
     && !adversario.estaDerrotado()
     && equipeJogador != null
     && !equipeJogador.equipeCheia()
     && inventario != null
     && inventario.possuiPokebolas();
}


//========================================
//MOTIVO DO BLOQUEIO DA CAPTURA
//========================================

public String getMotivoBloqueioCaptura() {

 if (!selvagem) {

     return "Nao pode capturar Pokemon de treinadores!";
 }

 if (equipeJogador == null) {

     return "Equipe indisponivel!";
 }

 if (equipeJogador.equipeCheia()) {

     return "Sua equipe esta cheia!";
 }

 if (inventario == null ||
     !inventario.possuiPokebolas()) {

     return "Voce nao possui Pokebolas!";
 }

 if (adversario.estaDerrotado()) {

     return "Este Pokemon foi derrotado!";
 }

 if (!podeCapturar()) {

     return "Nao pode capturar neste momento!";
 }

 return "";
}



//========================================
//TENTAR CAPTURAR POKÉMON SELVAGEM
//========================================

public boolean tentarCapturar() {

 // Verificar se a captura é permitida

 if (!podeCapturar()) {

     return false;
 }

 // Consumir uma Pokébola

 if (!inventario.usarPokebola()) {

     return false;
 }

 tentativasCaptura++;

 registrarMensagem(
     "Felipe lancou uma Pokebola!"
 );

 // Sortear resultado da captura

 boolean sucesso =
     CalculadoraCaptura.tentarCaptura(
         adversario
     );

 // ====================================
 // CAPTURA BEM-SUCEDIDA
 // ====================================

 if (sucesso &&
     equipeJogador.adicionarPokemon(adversario)) {

     // Limpar efeitos temporários

     adversario.resetarStatusBatalha();

     adversario.evolucaoAutomatica = true;

     // Registrar resultado

     capturado = true;

     ativa = false;

     vitoria = false;

     fugiu = false;

     experienciaRecebida = 0;

     turnoEmAndamento = false;

     filaAcoes.clear();

     registrarMensagem(
         adversario.nome + " foi capturado!"
     );

     registrarMensagem(
         "Pokemon adicionado a equipe!"
     );

     System.out.println("====================");
     System.out.println("CAPTURA CONCLUIDA");
     System.out.println("====================");

     System.out.println(
         "Pokemon: " + adversario.nome
     );

     System.out.println(
         "Equipe: "
         + equipeJogador.getQuantidade()
         + "/" + EquipePokemon.LIMITE_EQUIPE
     );

     return true;
 }

 // ====================================
 // CAPTURA MALSUCECIDA
 // ====================================

 registrarMensagem(
     "O Pokemon escapou da Pokebola!"
 );

 // Escolher golpe do adversário

 Golpe golpeAdversario =
     InteligenciaArtificial.escolherGolpe(
         adversario, jogador
     );

 if (golpeAdversario == null) {

     golpeAdversario =
         adversario.criarStruggle();
 }

 final Golpe golpeFinal = golpeAdversario;

 turnoEmAndamento = true;

 filaAcoes.clear();

 // Contra-ataque após falha na captura

 filaAcoes.offer(() -> {

     executarGolpe(
         adversario,
         jogador,
         golpeFinal
     );
 });

 // Aplicar efeitos de fim de turno

 filaAcoes.offer(() -> {

     aplicarEfeitosFimTurno();
 });

 return false;
}



}
