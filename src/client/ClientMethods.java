package client;

import common.Jogador;

import java.rmi.Remote;
import java.rmi.RemoteException;

public interface ClientMethods extends Remote {
    // Servidor ainda não possui dois jogadores, é necessário aguardar outra conexão.
    void aguardarInicio() throws RemoteException;

    // Servidor possui dois jogadores, iniciará o jogo.
    void iniciarJogo() throws RemoteException;

    // Servidor envia mensagem ao chat do cliente.
    void receberMensagem(Jogador jogador, String msg) throws RemoteException;

    // Servidor informa o jogador Local (JOGADOR1 ou JOGADOR2)
    void definirJogadorLocal(Jogador jogadorLocal) throws RemoteException;

    // Servidor informa ao jogador local qual o seu id (posição de registro na lista)
    void definirIdLocal(int id) throws RemoteException;

    // Servidor informa ao jogador local que o jogador remoto pulou seu turno.
    void receberMudancaTurno(Jogador proximoJogador) throws RemoteException;

    void receberMovimentoLocal(int OrigemLinha, int origemColuna, int novaLinha, int novaColuna) throws RemoteException;

    // Servidor informa ao jogador local a respeito da derrota ou vitória do jogador remoto.
    void receberFimJogo(String titulo, String mensagem) throws RemoteException;
}
