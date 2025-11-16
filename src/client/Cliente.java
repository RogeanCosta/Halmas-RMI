package client;

import common.Jogador;
import javafx.application.Platform;
import server.ServerMethods;

import java.net.InetAddress;
import java.rmi.Naming;
import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;

public class Cliente extends UnicastRemoteObject implements ClientMethods {

    private final String nome;
    private Tabuleiro tabuleiro;
    private final App app;
    private ServerMethods MetodosServidor;

    // Formas de identificação
    private int id;
    private Jogador jogadorLocal;
    private Jogador jogadorAtual = Jogador.JOGADOR1;

    // Definições de rede
    private String urlServidor;
    private String urlCliente;

    public void setTabuleiro(Tabuleiro tabuleiro) {
        this.tabuleiro = tabuleiro;
    }

    public Jogador getJogadorLocal() {
        return jogadorLocal;
    }

    public Jogador getJogadorAtual() {
        return jogadorAtual;
    }

    public int getId() {
        return id;
    }

    public ServerMethods getMetodosServidor() {
        return MetodosServidor;
    }

    public void atualizarBotoes() {
        Platform.runLater(() -> {
            app.getBotaoDesistir().setDisable(jogadorAtual != jogadorLocal);
            app.getBotaoPularTurno().setDisable(jogadorAtual != jogadorLocal || tabuleiro.getPecaEmCaptura() == null);
        });
    }

    public Cliente(String nome, String host, App app) throws Exception {
        super();
        this.nome = nome;
        this.app = app;

        urlServidor = "rmi://" + host + "/" + "ServidorGeral";
        MetodosServidor = (ServerMethods) Naming.lookup(urlServidor);

        if (MetodosServidor != null) {
            // Obtendo o ip local
            String ipLocal = InetAddress.getLocalHost().getHostAddress();
            System.setProperty("java.rmi.server.hostname", ipLocal);

            // Registrando cliente no servidor de nomes
            urlCliente = "rmi://" + host + "/" + nome;
            Naming.rebind(urlCliente, this);
            System.out.println("Cliente registrado com sucesso no servidor de nomes: " + urlCliente);

            // Registrando Cliente no servidor.
            MetodosServidor.registrarCliente(nome);
            System.out.println("Cliente registrado com sucesso!");
        }
    }

    @Override
    public void aguardarInicio() throws RemoteException {
        Platform.runLater(() -> {
            app.mostrarTelaAguardar();
        });
    }

    @Override
    public void iniciarJogo() throws RemoteException {
        Platform.runLater(() -> {
            app.mostrarInterfaceJogo();
        });

        configuraBotoesInterfaceJogo();
        atualizarBotoes();
    }

    @Override
    public void receberMensagem(Jogador jogador, String msg) throws RemoteException {
        Platform.runLater(() -> {
            app.getAreaMensagens().appendText(jogador + ":" + msg + "\n");
        });
    }

    @Override
    public void receberFimJogo(String titulo, String mensagem) throws RemoteException {
        app.mostrarJanelaFinal(titulo, mensagem);
    }

    @Override
    public void receberMudancaTurno(Jogador proximoJogador) throws RemoteException {
        this.jogadorAtual = proximoJogador;
        atualizarBotoes();

        String jogadorTurno = (jogadorAtual == Jogador.JOGADOR1 ? "Jogador 1" : "Jogador 2");
        app.atualizarLabelTurno(jogadorTurno);
    }

    @Override
    public void receberMovimentoLocal(int origemLinha, int origemColuna, int novaLinha, int novaColuna) throws RemoteException {
        tabuleiro.moverPecaLocal(origemLinha, origemColuna, novaLinha, novaColuna);
    }

    public void enviarMovimentoRemoto(int origemLinha, int origemColuna, int novaLinha, int novaColuna) {
        try {
            MetodosServidor.enviarMovimento(id, origemLinha, origemColuna, novaLinha, novaColuna);
        } catch (RemoteException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public void definirJogadorLocal(Jogador jogador) throws RemoteException {
        this.jogadorLocal = jogador;
    }

    @Override
    public void definirIdLocal(int id) throws RemoteException {
        this.id = id;
    }

    // Métodos locais auxiliares
    public void mudarTurno() {
        tabuleiro.getStatsJogador().incrementaTurnosJogados();
        tabuleiro.limpaInfo();
        atualizarBotoes();

        try {
            jogadorAtual = jogadorAtual == Jogador.JOGADOR1 ? Jogador.JOGADOR2 : Jogador.JOGADOR1;
            String jogadorTurno = (jogadorAtual == Jogador.JOGADOR1 ? "Jogador 1" : "Jogador 2");
            app.atualizarLabelTurno(jogadorTurno);

            MetodosServidor.enviarMudancaTurno(id, jogadorAtual);

        } catch (Exception ex) {
            throw new RuntimeException(ex);
        }

        if (analisarEstatisticas()) return;
    }

    private void configuraBotoesInterfaceJogo() {
        configuraBotaoEnviar();
        configuraBotaoPularTurno();
        configuraBotaoDesistir();
    }

    private void configuraBotaoEnviar() {
        Platform.runLater(() -> app.getBotaoEnviar().setOnAction(e -> {
            try {
                String message = app.getCampoMensagem().getText();

                if (!message.isEmpty()) {
                    app.getAreaMensagens().appendText(jogadorLocal + ":" + message + "\n");
                    app.getCampoMensagem().clear();
                    MetodosServidor.enviarMensagemRemoto(id, jogadorLocal, message);
                }

            } catch (Exception ex) {
                throw new RuntimeException(ex);
            }
        }));
    }

    private void configuraBotaoPularTurno() {
        Platform.runLater(() -> app.getBotaoPularTurno().setOnAction(e -> {
            mudarTurno();
        }));
    }

    private void configuraBotaoDesistir() {
        Platform.runLater(() -> app.getBotaoDesistir().setOnAction(e -> {
                    try {
                        MetodosServidor.enviarDesistencia(id, jogadorLocal);
                    } catch (RemoteException ex) {
                        throw new RuntimeException(ex);
                    }

                    app.mostrarJanelaFinal("Você perdeu!", "Você desistiu da partida.");
                })
        );
    }

    // Analisa se todas as peças do jogador atingiu objetivo ou se ele atingiu o número máximo de turnos.
    public boolean analisarEstatisticas() {
        // Verificar vitória.
        if (tabuleiro.getStatsJogador().getQntdPecasAcampamentoInimmigo() == tabuleiro.getStatsJogador().getQntdPecasTotais()) {
            // Mensagem final remota
            try {
                MetodosServidor.enviarVitoria(id, jogadorLocal);
            } catch (RemoteException e) {
                throw new RuntimeException(e);
            }

            // Mensagem final local
            app.mostrarJanelaFinal("Você venceu!", "Todas as suas peças estão no acampamento inimigo.");

            return true;
        }

        // Verificar derrota por turno.
        if (tabuleiro.getStatsJogador().getQntdTurnosJogados() >= 80 && tabuleiro.getStatsJogador().getQntdPecasAcampamentoBase() >= 1) {

            // Mensagem final remota
            try {
                MetodosServidor.enviarDerrotaPorTurno(id, jogadorLocal);
            } catch (RemoteException e) {
                throw new RuntimeException(e);
            }

            // Mensagem final local
            app.mostrarJanelaFinal("Você Perdeu!", "Você atingiu o limite de turnos e ainda possui peças em seu acampamento.");

            return true;
        }

        return false;
    }

    public void desregistrarClienteDoRegistrador() {
        try {
            Naming.unbind(urlCliente);
            System.out.println("Cliente " + nome + " desregistrado do servidor de nomes.");
        } catch (Exception e) {
            System.out.println("Não foi possível desregistra-se!");
        }
    }
}
