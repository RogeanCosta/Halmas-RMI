package client;

import common.Jogador;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;

public class Peca extends Circle {
    private int linha;
    private int coluna;

    // Atributos utilizados apenas após um salto ser executado para que não possa "despular", voltar a posição anterior ou inicial do turno.
    private int ultimaLinha = -1;
    private int ultimaColuna = -1;
    private int linhaInicioSaltos = -1;
    private int colunaInicioSaltos = -1;

    private Jogador jogador;

    // Atributo especial é utilizado para identificar quando peça adentrou a base inimiga.
    private boolean especial = false;

    // Definição de tamanho, cor, posição e dono da peça redonda.
    public Peca(int linha, int coluna, Jogador jogador) {
        super(12);
        this.linha = this.ultimaLinha = linha;
        this.coluna = this.ultimaColuna = coluna;
        this.jogador = jogador;

        setFill(jogador == Jogador.JOGADOR1 ? Color.RED : Color.BLUE);
        setStroke(Color.BLACK);
        setStrokeWidth(2);
        atualizarPosicao();
    }

    // auxiliar utilizado para definir posição central da casa.
    public void atualizarPosicao() {
        setCenterX(coluna * 40 + 20);
        setCenterY(linha * 40 + 20);
    }

    public int getLinha() {
        return linha;
    }

    public void setLinha(int linha) {
        this.linha = linha;
    }

    public int getUltimaLinha() {
        return ultimaLinha;
    }

    public int getColuna() {
        return coluna;
    }

    public void setColuna(int coluna) {
        this.coluna = coluna;
    }

    public int getUltimaColuna() {
        return ultimaColuna;
    }

    public void setUltimaPosicao(int ultimaLinha, int ultimaColuna) {
        this.ultimaColuna = ultimaColuna;
        this.ultimaLinha = ultimaLinha;
    }

    public int getLinhaInicioSaltos() {
        return linhaInicioSaltos;
    }

    public int getColunaInicioSaltos() {
        return colunaInicioSaltos;
    }

    public void setInicioPosicao(int linhaInicioSaltos, int colunaInicioSaltos) {
        this.linhaInicioSaltos = linhaInicioSaltos;
        this.colunaInicioSaltos = colunaInicioSaltos;
    }

    public Jogador getJogador() {
        return jogador;
    }

    public boolean isEspecial() {
        return especial;
    }

    public void setEspecial(boolean especial) {
        this.especial = especial;
    }
}


