package server;

import client.ClientMethods;
import common.Jogador;

import java.rmi.Remote;
import java.rmi.RemoteException;

public interface ServerMethods extends Remote {

    void registrarCliente(String urlCliente) throws RemoteException;
    void desregistrarCliente(int id) throws RemoteException;
    void enviarMensagemRemoto(int id, Jogador jogador, String mensagem) throws RemoteException;

//    Ações do Jogo
    void enviarMudancaTurno(int id, Jogador proximoJogador) throws RemoteException;
    void enviarMovimento(int id, int origemLinha, int origemColuna, int novaLinha, int novaColuna) throws RemoteException;

//  Condições de Derrota
    void enviarDesistencia(int id, Jogador jogador) throws RemoteException;
    void enviarVitoria(int id, Jogador jogador) throws RemoteException;
    void enviarDerrotaPorTurno (int id, Jogador jogador) throws RemoteException;
}
