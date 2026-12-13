
package Pokemon;

import java.util.ArrayList;
import java.util.List;
import java.awt.image.BufferedImage;

public class Pokemon {

    // INFORMAÇÕES PRINCIPAIS

    public int id;
    public String nome;
    public String tipo;
    
	 // ========================================
	 // SISTEMA DE RARIDADE
	 // ========================================
	
	 private RaridadePokemon raridade =
	     RaridadePokemon.COMUM;

    // SISTEMA DE NÍVEL E EXPERIÊNCIA

    public int nivel = 5;
    public int experiencia = 0;

    public static final int NIVEL_MAXIMO = 100;
    
    public boolean evolucaoPendente = false;

    public boolean evolucaoAutomatica = true;
    
    
	    
	 // ========================================
	 // SISTEMA DE EVOLUÇÃO UNIVERSAL
	 // V7.5.0
	 // ========================================
	
	 public static final int NIVEL_PRIMEIRA_EVOLUCAO = 16;
	
	 public static final int NIVEL_SEGUNDA_EVOLUCAO = 36;
	
	 // Nome da próxima evolução
	
	 private String proximaEvolucao = null;
	
	 // Nível necessário para evoluir
	
	 private int nivelEvolucao = 0;
	
	 // Indica se os dados foram carregados pela API
	
	 private boolean dadosEvolucaoCarregados = false;
	    

    // ATRIBUTOS ATUAIS

    public int hpMaximo;
    public int hpAtual;
    public int ataque;
    public int defesa;
    public int velocidade;

    // ATRIBUTOS BASE DA POKEAPI

    public int hpBase;
    public int ataqueBase;
    public int defesaBase;
    public int velocidadeBase;

    // SPRITES

    public BufferedImage spriteFrente;
    public BufferedImage spriteCostas;

    // SISTEMA DE GOLPES

    public static final int LIMITE_GOLPES = 4;

    private List<Golpe> golpes = new ArrayList<>();

    // CONSTRUTOR

    public Pokemon(int id, String nome, String tipo,
                   int hp, int ataque, int defesa,
                   int velocidade) {

        this.id = id;
        this.nome = nome;
        this.tipo = tipo;

        // ATRIBUTOS BASE

        this.hpBase = hp;
        this.ataqueBase = ataque;
        this.defesaBase = defesa;
        this.velocidadeBase = velocidade;

        // CALCULAR ATRIBUTOS INICIAIS

        calcularAtributos();

        this.hpAtual = hpMaximo;
    }

    // APRENDER GOLPE

    public boolean aprenderGolpe(Golpe golpe) {

        if (golpe == null) {
            return false;
        }

        if (golpes.size() >= LIMITE_GOLPES) {
            return false;
        }

        // IMPEDIR GOLPES REPETIDOS

        for (Golpe g : golpes) {

            if (g.id == golpe.id) {
                return false;
            }
        }

        golpes.add(golpe);

        return true;
    }

    // RETORNAR GOLPES

    public List<Golpe> getGolpes() {

        return List.copyOf(golpes);
    }

    // RECUPERAR PP DE TODOS OS GOLPES

    public void recuperarGolpes() {

        for (Golpe golpe : golpes) {

            golpe.recuperarPP();
        }
    }

    // CALCULAR ATRIBUTOS POR NÍVEL

    public void calcularAtributos() {

        int hpAnterior = hpMaximo;

        hpMaximo = (2 * hpBase * nivel) / 100
            + nivel + 10;

        ataque = (2 * ataqueBase * nivel) / 100 + 5;

        defesa = (2 * defesaBase * nivel) / 100 + 5;

        velocidade = (2 * velocidadeBase * nivel) / 100 + 5;

        // AJUSTAR HP ATUAL

        hpAtual += hpMaximo - hpAnterior;

        hpAtual = Math.max(
            0, Math.min(hpAtual, hpMaximo)
        );
    }
    
    

	 // ========================================
	 // DEFINIR NÍVEL DO POKÉMON
	 // V7.4.0 - SISTEMA DE CHEFES
	 // ========================================
	
	 public void definirNivel(int novoNivel) {
	
	     // Limita o nível entre 1 e 100
	     this.nivel = Math.max(
	         1, Math.min(NIVEL_MAXIMO, novoNivel)
	     );
	
	     // Reinicia a experiência
	     this.experiencia = 0;
	
	     // Remove evoluções pendentes
	     this.evolucaoPendente = false;
	
	     // Recalcula os atributos conforme o nível
	     calcularAtributos();
	
	     // Recupera completamente o Pokémon
	     recuperarTudo();
	
	     // Limpa efeitos de batalhas anteriores
	     resetarStatusBatalha();
		 }
		
	
	    // EXPERIÊNCIA NECESSÁRIA
	
	    public int experienciaNecessaria() {
	
	        return nivel * 100;
	    }

    // GANHAR EXPERIÊNCIA

    public void ganharExperiencia(int quantidade) {

        if (quantidade <= 0 || nivel >= NIVEL_MAXIMO) {
            return;
        }

        experiencia += quantidade;

        while (nivel < NIVEL_MAXIMO &&
               experiencia >= experienciaNecessaria()) {

            experiencia -= experienciaNecessaria();

            subirNivel();
        }

        if (nivel == NIVEL_MAXIMO) {

            experiencia = 0;
        }
    }


 // SUBIR DE NÍVEL


 // SUBIR DE NÍVEL

 public void subirNivel() {

     if (nivel >= NIVEL_MAXIMO) {
         return;
     }

     nivel++;

     calcularAtributos();


     // VERIFICAR SE PODE EVOLUIR

     if (podeEvoluir()) {

         evolucaoPendente = true;

         if (evolucaoAutomatica) {

             realizarEvolucao();
         }
     }
 }



    // VERIFICAR SE FOI DERROTADO

    public boolean estaDerrotado() {

        return hpAtual <= 0;
    }

    // RECUPERAR VIDA

    public void recuperarVida() {

        hpAtual = hpMaximo;
    }

    // RECUPERAR COMPLETAMENTE O POKÉMON

    public void recuperarTudo() {

        recuperarVida();
        recuperarGolpes();
    }
    
 // MODIFICADORES TEMPORÁRIOS DE BATALHA

    public int estagioAtaque = 0;
    public int estagioDefesa = 0;
    public int estagioPrecisao = 0;

    public boolean comSemente = false;


 // SUBSTITUIR GOLPE

 public boolean substituirGolpe(int indice, Golpe novoGolpe) {

     if (novoGolpe == null) {
         return false;
     }

     if (indice < 0 || indice >= golpes.size()) {
         return false;
     }

     // IMPEDIR GOLPES REPETIDOS

     for (Golpe golpe : golpes) {

         if (golpe.id == novoGolpe.id) {
             return false;
         }
     }

     Golpe antigo = golpes.get(indice);

     golpes.set(indice, novoGolpe);

     System.out.println(
         nome + " esqueceu " + antigo.nome
         + " e aprendeu " + novoGolpe.nome + "!"
     );

     return true;
 }
 

//CALCULAR MULTIPLICADOR DE ATRIBUTO

private double multiplicadorEstagio(int estagio) {

  if (estagio >= 0) {

      return (2.0 + estagio) / 2.0;
  }

  return 2.0 / (2.0 - estagio);
}

//ATAQUE DURANTE A BATALHA

public int getAtaqueBatalha() {

  return Math.max(1, (int) (
      ataque * multiplicadorEstagio(estagioAtaque)
  ));
}

//DEFESA DURANTE A BATALHA

public int getDefesaBatalha() {

  return Math.max(1, (int) (
      defesa * multiplicadorEstagio(estagioDefesa)
  ));
}

//PRECISÃO DURANTE A BATALHA

public double getMultiplicadorPrecisao() {

  if (estagioPrecisao >= 0) {

      return (3.0 + estagioPrecisao) / 3.0;
  }

  return 3.0 / (3.0 - estagioPrecisao);
}

//LIMPAR EFEITOS DA BATALHA

public void resetarStatusBatalha() {

  estagioAtaque = 0;
  estagioDefesa = 0;
  estagioPrecisao = 0;

  comSemente = false;
}



//VERIFICAR SE EXISTEM GOLPES COM PP

public boolean possuiGolpesDisponiveis() {

 for (Golpe golpe : golpes) {

     if (golpe.podeUsar()) {

         return true;
     }
 }

 return false;
}

//CRIAR GOLPE DE EMERGÊNCIA

public Golpe criarStruggle() {

 return new Golpe(
     165,
     "struggle",
     "normal",
     "physical",
     50,
     100,
     1
 );
}



//========================================
//CONFIGURAR PRÓXIMA EVOLUÇÃO
//========================================

public void configurarEvolucao(
     String proximaEvolucao,
     int nivelEvolucao) {

 this.dadosEvolucaoCarregados = true;

 if (proximaEvolucao == null ||
     proximaEvolucao.isBlank() ||
     proximaEvolucao.equalsIgnoreCase(nome)) {

     this.proximaEvolucao = null;

     this.nivelEvolucao = 0;

     this.evolucaoPendente = false;

     return;
 }

 this.proximaEvolucao = proximaEvolucao;

 this.nivelEvolucao = Math.max(
     1, Math.min(NIVEL_MAXIMO, nivelEvolucao)
 );

 this.evolucaoPendente = podeEvoluir();
}

//========================================
//RETORNAR PRÓXIMA EVOLUÇÃO
//========================================

public String getProximaEvolucao() {

 return proximaEvolucao;
}

//========================================
//RETORNAR NÍVEL NECESSÁRIO
//========================================

public int getNivelEvolucao() {

 return nivelEvolucao;
}

//========================================
//VERIFICAR SE POSSUI EVOLUÇÃO
//========================================

public boolean possuiEvolucao() {

 return proximaEvolucao != null;
}




//========================================
//VERIFICAR REQUISITOS DE EVOLUÇÃO
//========================================

public boolean podeEvoluir() {

 // Novo sistema universal

 if (dadosEvolucaoCarregados) {

     return possuiEvolucao()
         && nivel >= nivelEvolucao;
 }

 // Compatibilidade temporária
 // com o sistema anterior

 return switch (nome) {

     case "bulbasaur",
          "charmander",
          "squirtle" ->
              nivel >= NIVEL_PRIMEIRA_EVOLUCAO;

     case "ivysaur",
          "charmeleon",
          "wartortle" ->
              nivel >= NIVEL_SEGUNDA_EVOLUCAO;

     default -> false;
 };
}



//REALIZAR EVOLUÇÃO PENDENTE

public boolean realizarEvolucao() {

 if (!podeEvoluir()) {

     evolucaoPendente = false;

     return false;
 }

 String nomeAnterior = nome;

 try {

     Evolucao.evoluir(this);

     boolean evoluiu = !nomeAnterior.equals(nome);

     evolucaoPendente = podeEvoluir();

     return evoluiu;

 } catch (Exception e) {

     evolucaoPendente = true;

     System.out.println(
         "Erro ao evoluir Pokémon: " + e.getMessage()
     );

     return false;
 }
}



//========================================
//DEFINIR RARIDADE DO POKÉMON
//========================================

public void definirRaridade(
     RaridadePokemon raridade) {

 if (raridade == null) {

     return;
 }

 this.raridade = raridade;
}

//========================================
//RETORNAR RARIDADE DO POKÉMON
//========================================

public RaridadePokemon getRaridade() {

 return raridade;
}


}
