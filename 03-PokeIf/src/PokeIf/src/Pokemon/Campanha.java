
package Pokemon;

public class Campanha {

    public static final String SENHA_CATRACA = "22512067";
    public static final String LEMBRETE_CATRACA = "Senha da catraca: " + SENHA_CATRACA;

    private final GerenciadorChefes gerenciadorChefes;

    private boolean catracaLiberada = false;

    private boolean recuperacaoLiberada = false;

    private boolean corredorLiberado = false;

    private boolean laboratorioLiberado = false;
    

 // ========================================
 // SISTEMA DE ENCERRAMENTO
 // V7.10.0
 // ========================================

 private FinalJogo finalJogo = FinalJogo.NENHUM;

 private boolean wilsonDerrotado = false;

 private Pokemon recompensaFinal = null;


    // CONSTRUTOR

    public Campanha() {

        gerenciadorChefes = new GerenciadorChefes();
    }

    // GERENCIADOR DOS CHEFES

    public GerenciadorChefes getGerenciadorChefes() {

        return gerenciadorChefes;
    }

    // REGISTRAR VITÓRIA CONTRA UM CHEFE

    public void registrarVitoria(Chefe chefe) {

        if (!gerenciadorChefes.podeEnfrentar(chefe)) {

            return;
        }

        gerenciadorChefes.registrarVitoria(chefe);

        switch (chefe.ordem) {

            case 1:

                catracaLiberada = true;

                System.out.println(
                    "Acesso à catraca desbloqueado!"
                );

                break;

            case 2:

                recuperacaoLiberada = true;

                System.out.println(
                    "Recuperação gratuita desbloqueada!"
                );

                break;

            case 3:

                corredorLiberado = true;

                System.out.println(
                    "Acesso ao corredor desbloqueado!"
                );

                break;


			case 4:
			
			    laboratorioLiberado = true;
			
			    System.out.println(
			        "Acesso ao laboratorio desbloqueado!"
			    );
			
			    System.out.println(
			        "Todos os chefes principais foram derrotados!"
			    );
			
			    System.out.println(
			        "Objetivo final: encontre Wilson na sala!"
			    );
			
			    break;

        }
    }

    // VERIFICAR CATRACA

    public boolean isCatracaLiberada() {

        return catracaLiberada;
    }

    // VERIFICAR RECUPERAÇÃO

    public boolean isRecuperacaoLiberada() {

        return recuperacaoLiberada;
    }

    // VERIFICAR CORREDOR

    public boolean isCorredorLiberado() {

        return corredorLiberado;
    }

    // VERIFICAR LABORATÓRIO

    public boolean isLaboratorioLiberado() {

        return laboratorioLiberado;
    }

    // VERIFICAR CAMPANHA

    public boolean campanhaConcluida() {

        return gerenciadorChefes.todosDerrotados();
    }

    // RETORNAR OBJETIVO ATUAL


	public String getObjetivoAtual() {
	
	    if (jogoEncerrado()) {
	
	        if (wilsonDerrotado) {
	
	            return "CONGRATULATIONS!";
	        }
	
	        return "Jogo terminado!";
	    }
	
	    Chefe chefe =
	        gerenciadorChefes.getProximoChefe();
	
	    if (chefe == null) {
	
	        return "Encontre Wilson no laboratorio!";
	    }
	
	    return "Encontre e derrote "
	         + chefe.nome + "!";
	}

    

 // ========================================
 // DESBLOQUEAR WILSON
 // ========================================

 public boolean isWilsonLiberado() {

     return campanhaConcluida()
         && laboratorioLiberado
         && !jogoEncerrado();
 }

 // ========================================
 // VERIFICAR ENCERRAMENTO
 // ========================================

 public boolean jogoEncerrado() {

     return finalJogo != FinalJogo.NENHUM;
 }

 // ========================================
 // CONSULTAR FINAL
 // ========================================

 public FinalJogo getFinalJogo() {

     return finalJogo;
 }

 // ========================================
 // VERIFICAR VITÓRIA CONTRA WILSON
 // ========================================

 public boolean isWilsonDerrotado() {

     return wilsonDerrotado;
 }

 // ========================================
 // CONSULTAR RECOMPENSA FINAL
 // ========================================

 public Pokemon getRecompensaFinal() {

     return recompensaFinal;
 }

 // ========================================
 // FINAL 1 - RECUSAR DESAFIO
 // ========================================

 public void recusarDesafioWilson() {

     if (!isWilsonLiberado()) {

         return;
     }

     finalJogo = FinalJogo.DESAFIO_RECUSADO;

     System.out.println(
         "Felipe recusou o desafio de Wilson."
     );

     System.out.println("JOGO TERMINADO!");
 }

 // ========================================
 // FINAL 2 - DERROTA CONTRA WILSON
 // ========================================

 public void registrarDerrotaWilson() {

     if (!isWilsonLiberado()) {

         return;
     }

     finalJogo = FinalJogo.DERROTA_WILSON;

     System.out.println(
         "Nao foi dessa vez, Felipe!"
     );

     System.out.println("JOGO TERMINADO!");
 }

 // ========================================
 // FINAL 3 - VITÓRIA CONTRA WILSON
 // ========================================

 public void registrarVitoriaWilson(
         Pokemon mewtwo) {

     if (!isWilsonLiberado()
         || mewtwo == null
         || !"mewtwo".equalsIgnoreCase(mewtwo.nome)) {

         return;
     }

     wilsonDerrotado = true;

     // Preparar Pokémon da recompensa

     mewtwo.recuperarVida();
     mewtwo.recuperarGolpes();
     mewtwo.resetarStatusBatalha();

     mewtwo.definirRaridade(
         RaridadePokemon.LENDARIO
     );

     mewtwo.evolucaoAutomatica = true;

     recompensaFinal = mewtwo;

     finalJogo = FinalJogo.VITORIA_WILSON;

     System.out.println("====================");
     System.out.println("CONGRATULATIONS!");
     System.out.println("====================");

     System.out.println(
         "Wilson foi derrotado!"
     );

     System.out.println(
         "Recompensa: Mewtwo Nv. "
         + mewtwo.nivel
     );

     System.out.println("====================");
 }

}
