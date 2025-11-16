package server;

import client.ClientMethods;
import common.Jogador;

import java.net.InetAddress;
import java.rmi.*;
import java.rmi.server.UnicastRemoteObject;
import java.util.*;

public class Servidor extends UnicastRemoteObject implements ServerMethods {

    private final Map<Integer, String> clientes;
    private final String ipLocal;
    private int idUnique = 0;

    public Servidor() throws RemoteException {
        super();
        clientes = new HashMap<>();

        try {
            ipLocal = InetAddress.getLocalHost().getHostAddress();
        } catch (Exception e) {
            System.out.println("Erro ao obter IP Local do Servidor.");
            throw new RemoteException();
        }

        System.out.println("Servidor criado com sucesso!");
    }


//    ================ MÉTODOS DISPONIVEÍS REMOTAMENTE AO CLIENTE =================

    @Override
    public void registrarCliente(String nome) throws RemoteException {
        try {
            ClientMethods cliente = (ClientMethods) Naming.lookup("rmi://" + ipLocal + "/" + nome);

            // Somente se for encontrado o cliente no registrador de nomes é que seu nome vai ser incluso no map.
            if (cliente != null) {
                clientes.put(idUnique++, nome);
                cliente.aguardarInicio();

                System.out.println("Novo cliente registrado com ID " + (idUnique - 1) + ". Total: " + clientes.size());
            }

        } catch (Exception e) {
            System.out.println("Erro ao registrar o cliente!");
        }

        if (clientes.size() % 2 == 0) {
            // Definindo quem é jogador 1 e quem é o 2.
            Jogador cliente1 = sorteiaJogador();
            Jogador cliente2 = cliente1 == Jogador.JOGADOR1? Jogador.JOGADOR2 : Jogador.JOGADOR1;

            // Obtendo referencias aos clientes dos jogadores.
            try {
                System.out.println(idUnique);
                int idCliente1 = idUnique - 2;
                int idCliente2 = idUnique - 1;

                ClientMethods stubCliente1 = (ClientMethods) Naming.lookup("rmi://" + ipLocal + "/" + clientes.get(idCliente1));
                ClientMethods stubCliente2 = (ClientMethods) Naming.lookup("rmi://" + ipLocal + "/" + clientes.get(idCliente2));

                stubCliente1.definirJogadorLocal(cliente1);
                stubCliente2.definirJogadorLocal(cliente2);

                stubCliente1.definirIdLocal(idCliente1);
                stubCliente2.definirIdLocal(idCliente2);

                // Iniciando interface de jogo em ambos os lados
                stubCliente1.iniciarJogo();
                stubCliente2.iniciarJogo();

            } catch (Exception e) {
                System.out.println("Não foi possível encontrar clientes.");
            }
        }
    }

    @Override
    public void desregistrarCliente(int id) throws RemoteException {
        try {
            ClientMethods cliente = (ClientMethods) Naming.lookup("rmi://" + ipLocal + "/" + clientes.get(id));

            // Somente se o cliente for encontrado no registrador de nomes é que o cliente no id x do Map será removido.
            clientes.remove(id);
            System.out.println("Jogador de id " + id + " foi desregistrado do servidor.");
            zeraId();

        } catch (Exception e) {
            System.out.println("Tentativa de desregistro falhou: cliente de id " + id + " não encontrado.");
            System.out.println(clientes.size());
        }
    }

    @Override
    public void enviarMensagemRemoto(int idRemetente, Jogador jogador, String mensagem) throws RemoteException {
        try {
            int idClienteDestino = defineIdDestino(idRemetente);

            ClientMethods cliente = (ClientMethods) Naming.lookup("rmi://" + ipLocal + "/" + clientes.get(idClienteDestino));
            cliente.receberMensagem(jogador, mensagem);

        } catch (Exception e) {
            System.out.println("NÃO FOI POSSÍVEL ENVIAR MENSAGEM REMOTA!");
        }
    }

    @Override
    public void enviarMudancaTurno(int idRemetente, Jogador proximoJogador) throws RemoteException {
        try {
            int idClienteDestino = defineIdDestino(idRemetente);

            ClientMethods cliente = (ClientMethods) Naming.lookup("rmi://" + ipLocal + "/" + clientes.get(idClienteDestino));
            cliente.receberMudancaTurno(proximoJogador);

        } catch (Exception e) {
            System.out.println("NÃO FOI POSSÍVEL ENVIAR MUDANÇA DE TURNO!");
        }
    }

    @Override
    public void enviarMovimento(int idRemetente, int origemLinha, int origemColuna, int novaLinha, int novaColuna) throws RemoteException {
        try {
            int idClienteDestino = defineIdDestino(idRemetente);

            ClientMethods cliente = (ClientMethods) Naming.lookup("rmi://" + ipLocal + "/" + clientes.get(idClienteDestino));
            cliente.receberMovimentoLocal(origemLinha, origemColuna, novaLinha, novaColuna);

        } catch (Exception e) {
            System.out.println("NÃO FOI POSSÍVEL ENVIAR MOVIMENTO!");
        }
    }

    @Override
    public void enviarDesistencia(int idRemetente, Jogador jogador) throws RemoteException {
        try {
            int idClienteDestino = defineIdDestino(idRemetente);

            ClientMethods cliente = (ClientMethods) Naming.lookup("rmi://" + ipLocal + "/" + clientes.get(idClienteDestino));
            cliente.receberFimJogo("Você venceu!", "O " + jogador + " desistiu da partida.");

        } catch (Exception e) {
            System.out.println("NÃO FOI POSSÍVEL ENVIAR DESISTÊNCIA!");
        }
    }

    @Override
    public void enviarVitoria(int idRemetente, Jogador jogador) throws RemoteException {
        try {
            int idClienteDestino = defineIdDestino(idRemetente);

            ClientMethods cliente = (ClientMethods) Naming.lookup("rmi://" + ipLocal + "/" + clientes.get(idClienteDestino));
            cliente.receberFimJogo("Você perdeu!", "O " + jogador + " invadiu totalmente o seu acampamento.");

        } catch (Exception e) {
            System.out.println("NÃO FOI POSSÍVEL ENVIAR VITORIA!");
        }
    }

    @Override
    public void enviarDerrotaPorTurno(int idRemetente, Jogador jogador) throws RemoteException {
        try {
            int idClienteDestino = defineIdDestino(idRemetente);

            ClientMethods cliente = (ClientMethods) Naming.lookup("rmi://" + ipLocal + "/" + clientes.get(idClienteDestino));
            cliente.receberFimJogo("Você venceu!", "O " + jogador + " atingiu o limite de turnos e ainda possui peças em sua base.");

        } catch (Exception e) {
            System.out.println("NÃO FOI POSSÍVEL ENVIAR DERROTA POR TURNO!");
        }
    }

    // ======================= MÉTODOS LOCAIS AUXILIARES ============================

    private Jogador sorteiaJogador() {
        Random random = new Random();
        boolean isJogador1 = random.nextBoolean();

        return isJogador1 ? Jogador.JOGADOR1 : Jogador.JOGADOR2;
    }

    // Baseado no id do remetente, define o id do destino.
    private int defineIdDestino(int idRemetente) {
        return idRemetente % 2 == 0 ? idRemetente + 1 : idRemetente - 1;
    }

    private void zeraId () {
        if (clientes.isEmpty()) {
            idUnique = 0;
            System.out.println("ID de atribuição zerado!");
        }
    }
}
