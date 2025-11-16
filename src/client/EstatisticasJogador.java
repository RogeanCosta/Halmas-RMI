package client;

import common.Jogador;

public class EstatisticasJogador {
    private Jogador jogador;
    private int qntdPecasTotais;
    private int qntdPecasAcampamentoInimmigo = 0;
    private int qntdPecasAcampamentoBase;
    private int qntdTurnosJogados = 0;

    public int getQntdPecasAcampamentoBase() {
        return qntdPecasAcampamentoBase;
    }

    public int getQntdPecasAcampamentoInimmigo() {
        return qntdPecasAcampamentoInimmigo;
    }

    public int getQntdTurnosJogados() {
        return qntdTurnosJogados;
    }

    public int getQntdPecasTotais() {
        return qntdPecasTotais;
    }

    public EstatisticasJogador(Jogador jogador, int qntdPecas) {
        this.jogador = jogador;
        this.qntdPecasAcampamentoBase = qntdPecas;
        this.qntdPecasTotais = qntdPecas;
    }

    public void incrementaTurnosJogados() {
        qntdTurnosJogados += 1;
    }

    public void incrementaNumeroPecasAcampamentoBase() {
        qntdPecasAcampamentoBase += 1;
    }

    public void incrementaNumeroPecasAcampamentoInimigo() {
        qntdPecasAcampamentoInimmigo += 1;
    }

    public void decrementaNumeroPecasAcampamentoBase() {
        qntdPecasAcampamentoBase -= 1;
    }
}