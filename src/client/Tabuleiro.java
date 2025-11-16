package client;

import common.Jogador;
import javafx.scene.control.Button;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;

import java.awt.*;
import java.util.HashSet;
import java.util.Set;

public class Tabuleiro extends Pane {
    private final int SIZE = 16;
    private final int TILE_SIZE = 40;
    private Rectangle[][] casas = new Rectangle[SIZE][SIZE];

    private Peca[][] pecas = new Peca[SIZE][SIZE];
    private Peca pecaEmCaptura = null;

    // Acampamentos
    private final Set<Point> acampamentoJogador1 = new HashSet<>();
    private final Set<Point> acampamentoJogador2 = new HashSet<>();


    private EstatisticasJogador statsJogador;
    private Cliente cliente;

    public EstatisticasJogador getStatsJogador() {
        return statsJogador;
    }

    public void setStatsJogador(EstatisticasJogador statsJogador) {
        this.statsJogador = statsJogador;
    }

    public Peca getPeca(int linha, int coluna) {
        return pecas[linha][coluna];
    }

    public void setPeca(int linha, int coluna, Peca peca) {
        pecas[linha][coluna] = peca;
    }

    public Peca getPecaEmCaptura() {
        return pecaEmCaptura;
    }

    // Inicialização de objeto Tabuleiro.
    public Tabuleiro(Cliente cliente) {
        this.cliente = cliente;
    }

    // Desenhando o Tabuleiro.
    // Desenhar tabuleiro de SIZE x SIZE, colorindo quadradinhos com cor BEGE ou CINZA, tal qual como em um tabuleiro de xadrez.
    private void desenharTabuleiro() {
        for (int i = 0; i< SIZE; i++) {
            for (int j = 0; j < SIZE; j++) {
                Rectangle r = new Rectangle(TILE_SIZE, TILE_SIZE);
                r.setX(j * TILE_SIZE);
                r.setY(i * TILE_SIZE);
                r.setFill((i + j) % 2 == 0 ? Color.BEIGE : Color.GRAY);

                casas[i][j] = r;
                getChildren().add(r);
            }
        }
    }

    // Construção de peças coloridas para cada jogador, bem como pintura do acampamento de cada um.
    private void inicializarPecas() {
        int qntdPecas = 0;

        // Inicializando as peças do jogador 1
        for (int i = 0; i < 5; i++) {
            for (int j = 0; j < 5; j++) {
                if((i + j) <= 5) {
                    Peca p = new Peca(i, j, Jogador.JOGADOR1);
                    pecas[i][j] = p;
                    getChildren().add(p);
                    configurarMovimento(p);

                    // modificando cor da casa da peca
                    casas[i][j].setFill((i + j) % 2 == 0 ? Color.LIGHTPINK : Color.MISTYROSE);

                    // Adicionando casas como pontos no conjunto referente ao acampamento do jogador 1
                    acampamentoJogador1.add(new Point(i, j));

                    if (Jogador.JOGADOR1 == cliente.getJogadorLocal()) {
                        qntdPecas++;
                    }
                }
            }
        }

        // Inicializando as peças do jogador 2
        for (int i = 11; i < 16; i++) {
            for (int j = 11; j < 16; j++) {
                if ((i + j) >= 25) {
                    Peca p = new Peca(i, j, Jogador.JOGADOR2);
                    pecas[i][j] = p;
                    getChildren().add(p);
                    configurarMovimento(p);

                    // modificando cor da casa da peca
                    casas[i][j].setFill((i + j) % 2 == 0 ? Color.LIGHTGRAY : Color.LIGHTSTEELBLUE);

                    // Adicionando casas como pontos no conjunto referente ao acampamento do jogador 1
                    acampamentoJogador2.add(new Point(i, j));

                    if (Jogador.JOGADOR2 == cliente.getJogadorLocal()) {
                        qntdPecas++;
                    }
                }
            }
        }

        statsJogador = new EstatisticasJogador(cliente.getJogadorLocal(), qntdPecas);
    }

    // Basicamente invoca métodos responsáveis pelo desenho da parte do tabuleiro e suas peças.
    public void inicializarTabuleiro() {
        desenharTabuleiro();
        inicializarPecas();
    }

    // Configuração de validação de movimentos para cada uma das peças.
    private void configurarMovimento(Peca peca) {
        peca.setOnMouseDragged(e -> {
            //if (cliente.isJogoFinalizado()) return;
            if (peca.getJogador() != cliente.getJogadorLocal()) return;
            if (cliente.getJogadorLocal() != cliente.getJogadorAtual()) return;
            if (pecaEmCaptura != null && peca != pecaEmCaptura) return;
            peca.setCenterX(e.getX());
            peca.setCenterY(e.getY());
        });

        peca.setOnMouseReleased(e -> {
            //if (cliente.isJogoFinalizado()) return;

            // Se a peça está em processo de captura, somente ela pode ser movida.
            if (pecaEmCaptura != null && peca != pecaEmCaptura) {
                peca.atualizarPosicao();
                return;
            }

            // Se a peça não pertence ao jogador atual, não pode ser movida.
            if (peca.getJogador() != cliente.getJogadorAtual()) return;

            // Identificação de posição anterior da peça.
            int origemLinha = peca.getLinha();
            int origemColuna = peca.getColuna();

            // Identificação de possível nova posição da peça.
            int novaLinha = (int) (peca.getCenterY() / TILE_SIZE);
            int novaColuna = (int) (peca.getCenterX() / TILE_SIZE);

            // Condição especial para quando a peça está no acampamento inimigo
            if (peca.isEspecial()) {

                // Para peças do jogador 1 não saírem do acampamento inimigo.
                if (peca.getJogador() == Jogador.JOGADOR1 && ((novaLinha + novaColuna < 25) || (novaLinha + novaColuna == 25 && novaColuna < 11 || novaLinha < 11))) {
                    peca.atualizarPosicao();
                    return;
                }

                // Para peças do jogador 2 não saírem do acampamento inimigo.
                if(peca.getJogador() == Jogador.JOGADOR2 && ((novaLinha + novaColuna > 5) || (novaLinha + novaColuna == 5 && novaColuna > 4 || novaLinha > 4))){
                    peca.atualizarPosicao();
                    return;
                }
            }

            if ((novaLinha >= 0 && novaLinha <= 15) && (novaColuna >= 0 && novaColuna <= 15)) {
                // Validação simples de movimentação em 1 casa!
                if (pecaEmCaptura == null && ((Math.abs(novaLinha - peca.getLinha()) == 1 && Math.abs(novaColuna - peca.getColuna()) == 1)  || (Math.abs(novaLinha - peca.getLinha()) == 0 && Math.abs(novaColuna - peca.getColuna()) == 1) || (Math.abs(novaLinha - peca.getLinha()) == 1 && Math.abs(novaColuna - peca.getColuna()) == 0)) && pecas[novaLinha][novaColuna] == null) {
                    moverPeca(origemLinha, origemColuna, novaLinha, novaColuna);
                    cliente.mudarTurno();

                } else if ((((Math.abs(novaLinha - peca.getLinha()) == 2 && Math.abs(novaColuna - peca.getColuna()) == 2)
                        || (Math.abs(novaLinha - peca.getLinha()) == 2 && Math.abs(novaColuna - peca.getColuna()) == 0)
                        || (Math.abs(novaLinha - peca.getLinha()) == 0 && Math.abs(novaColuna - peca.getColuna()) == 2))
                        && (pecas[novaLinha][novaColuna] == null))) { // Movimentação de salto de peça

                    // Identificação da peça a ser pulada
                    int meioLinha = peca.getLinha() + (novaLinha - peca.getLinha()) / 2;
                    int meioColuna = peca.getColuna() + (novaColuna - peca.getColuna()) / 2;
                    Peca pecaCapturada = pecas[meioLinha][meioColuna];

                    // Validação da peça EXISTENTE a ser pulada.
                    if (pecaCapturada != null && pecas[novaLinha][novaColuna] == null) {
                        // definição de posição inicial antes de pulos
                        if (peca.getLinhaInicioSaltos() == -1 && peca.getColunaInicioSaltos() == -1) {
                            peca.setInicioPosicao(origemLinha, origemColuna);
                        }

                        // Movimentação da peça local e remoto.
                        if ((peca.getUltimaLinha()!= novaLinha || peca.getUltimaColuna() != novaColuna)
                                && (peca.getLinhaInicioSaltos() != novaLinha || peca.getColunaInicioSaltos() != novaColuna)) {
                            moverPeca(origemLinha, origemColuna, novaLinha, novaColuna);
                            pecaEmCaptura = peca;

                            // Verificação se ainda existem peças a serem puladas.
                            if (podeSaltar(peca, origemLinha, origemColuna)) {
                                cliente.atualizarBotoes();
                            } else {
                                cliente.mudarTurno();
                            }
                        } else {
                            peca.atualizarPosicao();
                        }
                    } else {
                        peca.atualizarPosicao();
                    }
                } else { // else para caso tenhamos uma movimentação inválida.
                    // Apenas voltamos ao estado inicial
                    peca.atualizarPosicao();
                }
            } else {
                peca.atualizarPosicao();
            }

        });
    }

    // Metodo utilizado para mover uma peça somente no tabuleiro local.
    public void moverPecaLocal (int origemLinha, int origemColuna, int novaLinha, int novaColuna) {
        // Atualizando posicionamento da peça no tabuleiro.
        Peca peca = getPeca(origemLinha, origemColuna);

        pecas[origemLinha][origemColuna] = null;
        pecas[novaLinha][novaColuna] = peca;

        // Atualizando informações da peça.
        peca.setLinha(novaLinha);
        peca.setColuna(novaColuna);
        peca.setUltimaPosicao(origemLinha, origemColuna);
        peca.atualizarPosicao();

        // Atualizar estatísticas do jogador
        if (peca.getJogador() == cliente.getJogadorLocal()) {
            atualizarEstatisticas(origemLinha, origemColuna, novaLinha, novaColuna);
        }
    }

    // Metodo utilizado para mover uma peça pelo tabuleiro de forma sincronizada.
    public void moverPeca (int origemLinha, int origemColuna, int novaLinha, int novaColuna) {
        moverPecaLocal(origemLinha, origemColuna, novaLinha, novaColuna);

        // Enviando movimentação remotamente sem mudar turno.
        cliente.enviarMovimentoRemoto(origemLinha, origemColuna, novaLinha, novaColuna);
    }

    // Identifica se ainda existem saltos a serem dados em uma sequência de pulos possíveis.
    private boolean podeSaltar(Peca peca, int origemLinha, int origemColuna) {

        // Todas as direções possíveis
        int[][] direcoes = {{-2, -2}, {-2, 0}, {-2, 2}, {0, -2}, {0, 2}, {2, -2}, {2, 0}, {2, 2}};

        // Baseada nas direções possíveis, verifica possibilidade de salto
        for (int[] d: direcoes) {
            int novaLinha = peca.getLinha() + d[0];
            int novaColuna = peca.getColuna() + d[1];

            // Verificação senão sai do tabuleiro
            if (novaLinha < 0 || novaLinha >= SIZE || novaColuna < 0 || novaColuna >= SIZE) continue;

            // Verificação de senão se trata da mesma posição de onde veio.
            if (novaLinha == origemLinha && novaColuna == origemColuna) {
                continue;
            };

            // Verificação de senão se trata da posição inicial.
            if (novaLinha == peca.getLinhaInicioSaltos() && novaColuna == peca.getColunaInicioSaltos()) continue;

            // Condição especial para quando a peça está no acampamento inimigo
            if (peca.isEspecial()) {
                // Para peças do jogador 1 não saírem do acampamento inimigo.
                if (peca.getJogador() == Jogador.JOGADOR1 && ((novaLinha + novaColuna < 25) || (novaLinha + novaColuna == 25 && novaColuna < 11 || novaLinha < 11))) {
                    continue;
                }

                // Para peças do jogador 2 não saírem do acampamento inimigo.
                if(peca.getJogador() == Jogador.JOGADOR2 && ((novaLinha + novaColuna > 5) || (novaLinha + novaColuna == 5 && novaColuna > 4 || novaLinha > 4))){
                    continue;
                }
            }

            // Identificação de possível peça a ser saltada.
            int meioLinha = peca.getLinha() + d[0]/2;
            int meioColuna = peca.getColuna() + d[1]/2;
            Peca inimiga = pecas[meioLinha][meioColuna];

            // Verificação se existe peça a ser saltada e se o local para onde vai está vazio.
            if(inimiga != null && pecas[novaLinha][novaColuna] == null) {
                return true;
            }
        }

        return false;
    }

    // Ao iniciar um turno, as informações sobre peça utilizada para saltar outras serão limpas.
    public void limpaInfo() {
        if (pecaEmCaptura != null) {
            pecaEmCaptura.setInicioPosicao(-1, -1);
            pecaEmCaptura.setUltimaPosicao(-1, -1);
            pecaEmCaptura = null;
        }
    }

    // Atualiza as informações de quantas peças estão no acampamento base, quantas estão no acampamento inimigo e define que a peça chegou ao alvo(especial).
    private void atualizarEstatisticas(int origemLinha, int origemColuna, int novaLinha, int novaColuna) {
        if (cliente.getJogadorLocal() == Jogador.JOGADOR1) {
            // saiu da base
            if (estaNoAcampamentoJogador1(origemLinha, origemColuna) && !estaNoAcampamentoJogador1(novaLinha, novaColuna)) {
                statsJogador.decrementaNumeroPecasAcampamentoBase();
            }

            // retornou a base
            if (!estaNoAcampamentoJogador1(origemLinha, origemColuna) && estaNoAcampamentoJogador1(novaLinha, novaColuna)) {
                statsJogador.incrementaNumeroPecasAcampamentoBase();
            }

            // adentrou ao acampamento inimigo
            if (!estaNoAcampamentoJogador2(origemLinha, origemColuna) && estaNoAcampamentoJogador2(novaLinha, novaColuna)) {
                pecas[novaLinha][novaColuna].setEspecial(true);
                statsJogador.incrementaNumeroPecasAcampamentoInimigo();
            }
        }

        if (cliente.getJogadorLocal() == Jogador.JOGADOR2) {
            // saiu da base
            if (estaNoAcampamentoJogador2(origemLinha, origemColuna) && !estaNoAcampamentoJogador2(novaLinha, novaColuna)) {
                statsJogador.decrementaNumeroPecasAcampamentoBase();
            }

            // retornou a base
            if (!estaNoAcampamentoJogador2(origemLinha, origemColuna) && estaNoAcampamentoJogador2(novaLinha, novaColuna)) {
                statsJogador.incrementaNumeroPecasAcampamentoBase();
            }

            // retornou/adentrou ao acampamento inimigo
            if (!estaNoAcampamentoJogador1(origemLinha, origemColuna) && estaNoAcampamentoJogador1(novaLinha, novaColuna)) {
                pecas[novaLinha][novaColuna].setEspecial(true);
                statsJogador.incrementaNumeroPecasAcampamentoInimigo();
            }
        }

        cliente.analisarEstatisticas();
    }

    // Metodo auxiliar apenas para verificar se a posição faz parte ou não do acampamento do jogador 1.
    private boolean estaNoAcampamentoJogador1 (int linha, int coluna){
        return acampamentoJogador1.contains(new Point(linha, coluna));
    }

    // Metodo auxiliar apenas para verificar se a posição faz parte ou não do acampamento do jogador 1.
    private boolean estaNoAcampamentoJogador2 (int linha, int coluna){
        return acampamentoJogador2.contains(new Point(linha, coluna));
    }

}
