
package Pokemon;

public class Golpe {

    public int id;

    public String nome;
    public String tipo;
    public String categoria;

    public int poder;
    public int precisao;

    public int ppMaximo;
    public int ppAtual;

    // CONSTRUTOR

    public Golpe(int id, String nome, String tipo,
                 String categoria, int poder,
                 int precisao, int pp) {

        this.id = id;
        this.nome = nome;
        this.tipo = tipo;
        this.categoria = categoria;

        this.poder = poder;
        this.precisao = precisao;

        this.ppMaximo = pp;
        this.ppAtual = pp;
    }

    // VERIFICAR SE O GOLPE PODE SER USADO

    public boolean podeUsar() {

        return ppAtual > 0;
    }

    // UTILIZAR GOLPE

    public boolean usar() {

        if (!podeUsar()) {
            return false;
        }

        ppAtual--;

        return true;
    }

    // RECUPERAR PP

    public void recuperarPP() {

        ppAtual = ppMaximo;
    }
}
