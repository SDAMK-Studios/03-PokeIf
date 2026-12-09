
package Pokemon;

import java.awt.image.BufferedImage;

public class Pokemon {

    public int id;
    public String nome;
    public String tipo;

    public int nivel = 5;
    public int experiencia = 0;

    public int hpMaximo;
    public int hpAtual;

    public int ataque;
    public int defesa;
    public int velocidade;

    public BufferedImage spriteFrente;
    public BufferedImage spriteCostas;

    public Pokemon(int id, String nome, String tipo,
                   int hp, int ataque, int defesa,
                   int velocidade) {

        this.id = id;
        this.nome = nome;
        this.tipo = tipo;

        this.hpMaximo = hp;
        this.hpAtual = hp;

        this.ataque = ataque;
        this.defesa = defesa;
        this.velocidade = velocidade;
    }

    public boolean estaDerrotado() {

        return hpAtual <= 0;
    }

    public void recuperarVida() {

        hpAtual = hpMaximo;
    }
}
