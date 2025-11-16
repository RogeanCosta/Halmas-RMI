package client;

import common.Jogador;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.rmi.RemoteException;

public class App extends Application {
    private static Stage primaryStage;

    // Botões
    Button botaoDesistir;
    Button botaoPularTurno;
    Button botaoEnviar;

    // Campos de Texto
    TextArea areaMensagens;
    TextField campoMensagem;

    private Cliente cliente;

    //Informações sobre jogadores
    private Label labelJogador;
    private Label labelTurno;
    private VBox infoSuperior;

    // Telas disponíveis
    private Scene jogoScene;
    private Scene conexaoScene;
    private Scene waitingScene;
    private Tabuleiro tabuleiro;

    public void atualizarLabelTurno(String jogadorTurno){
        Platform.runLater(() -> {
            labelTurno.setText("Turno atual: " + jogadorTurno);
        });
    }

    public Button getBotaoDesistir() {
        return botaoDesistir;
    }

    public Button getBotaoPularTurno() {
        return botaoPularTurno;
    }

    public Button getBotaoEnviar() {
        return botaoEnviar;
    }

    public TextArea getAreaMensagens() {
        return areaMensagens;
    }

    public TextField getCampoMensagem() {
        return campoMensagem;
    }

    @Override
    public void start(Stage stage) {
        // Armazenando informações sobre o stage para exibição de alertas localizados.
        primaryStage = stage;
        mostrarTelaConexao();
    }

    // Tela inicial: Conexão com o servidor.
    private void mostrarTelaConexao() {
        Label label = new Label("Digite o endereço do Servidor");
        TextField campoIP = new TextField();
        campoIP.setPromptText("localhost");
        Button botaoConectar = new Button("Conectar");

        VBox conexaoLayout = new VBox(10, label, campoIP, botaoConectar);
        conexaoLayout.setAlignment(Pos.CENTER);
        conexaoLayout.setPadding(new Insets(20));
        conexaoScene = new Scene(conexaoLayout, 300, 150);

        primaryStage.setScene(conexaoScene);
        primaryStage.setTitle("Cliente Halma");
        primaryStage.centerOnScreen();
        primaryStage.show();

        // Adicionando ação para o botão de conexão
        botaoConectar.setOnAction(e-> {
            String host = campoIP.getText().trim();
            if (host.isEmpty()) host = "localhost";

            try {
                botaoConectar.setDisable(true);
                cliente = new Cliente("Cliente_" + System.currentTimeMillis(), host, this);

            } catch (Exception ex) {
                Platform.runLater(() -> {
                    Alert alerta = new Alert(Alert.AlertType.ERROR);
                    alerta.setTitle("Erro de conexão");
                    alerta.setHeaderText(null);
                    alerta.setContentText("Não foi possível conectar ao servidor. \n\n Verifique se o IP informado está correto.");
                    alerta.initOwner(primaryStage);
                    alerta.showAndWait();
                    botaoConectar.setDisable(false);
                });
            }
        });
    }

    // Tela de aguardo: Aguardando outro jogador se conectar ao Servidor.
    public void mostrarTelaAguardar() {
        Label aguardando = new Label("Aguardando conexão do cliente...");
        VBox waitingLayout = new VBox(aguardando);
        waitingLayout.setAlignment(Pos.CENTER);
        waitingLayout.setPadding(new Insets(20));
        waitingScene = new Scene(waitingLayout, 300, 150);

        Platform.runLater(() -> {
            primaryStage.setScene(waitingScene);
            primaryStage.setTitle("Aguardando...");
            primaryStage.centerOnScreen();
            primaryStage.show();
        });

        primaryStage.setOnCloseRequest(e -> {
            e.consume();
            Alert alerta = new Alert(Alert.AlertType.CONFIRMATION, "Deseja realmente sair do jogo?", ButtonType.YES, ButtonType.NO);
            alerta.setHeaderText(null);
            alerta.initOwner(primaryStage);

            alerta.showAndWait().ifPresent(res -> {
                if (res == ButtonType.YES) {
                  try {
                    if (cliente != null) {
                        cliente.getMetodosServidor().desregistrarCliente(cliente.getId());
                        cliente.desregistrarClienteDoRegistrador();
                    }
                  } catch (RemoteException ex) {
                    ex.printStackTrace();
                  }
                  Platform.exit();
                  System.exit(0);
                }
              });
        });

    }

    // Interface do jogo: Jogo + bate-papo
    public void mostrarInterfaceJogo() {
        System.out.println("SOU " + cliente.getJogadorLocal());
        System.out.println("MEU ID é " + cliente.getId());

        // Criando botões de ações do jogo
        botaoDesistir = new Button("Desistir");
        botaoDesistir.setStyle("-fx-background-color: red; -fx-text-fill: white;");
        botaoPularTurno = new Button("Pular turno");

        // Instanciando um tabuleiro
        tabuleiro = new Tabuleiro(cliente);
        cliente.setTabuleiro(tabuleiro);
        tabuleiro.inicializarTabuleiro();

        // Adicionando botões em um HBox (ficarem lado a lado)
        HBox botoesFlexbox = new HBox(10, botaoDesistir, botaoPularTurno);
        botoesFlexbox.setAlignment(Pos.CENTER);

        // Adicionando Hbox em um Vbox para adição de margens simples.
        VBox containerBotoesFlex = new VBox(botoesFlexbox);
        VBox.setMargin(botoesFlexbox, new Insets(10, 0, 10, 0));

        // Adicionando tabuleiro e botões em um BorderPane: tabuleiro em cima e botões em baixo.
        BorderPane jogoInterface = new BorderPane();
        jogoInterface.setCenter(tabuleiro);
        jogoInterface.setBottom(containerBotoesFlex);

        // Instanciando um chat
        areaMensagens = new TextArea();
        areaMensagens.setEditable(false);
        campoMensagem = new TextField();
        botaoEnviar = new Button("Enviar");
        BorderPane chatLayout = new BorderPane();

        // Adicionando info sobre jogador e turno
        labelJogador = new Label("Você é: " + cliente.getJogadorLocal());
        labelTurno = new Label("Turno atual: " + (cliente.getJogadorAtual()== Jogador.JOGADOR1 ? "Jogador 1" : "Jogador 2"));

        labelTurno.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");
        labelJogador.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: darkblue;");

        infoSuperior = new VBox(5, labelTurno, labelJogador);
        infoSuperior.setAlignment(Pos.CENTER);

        // Posicionamento de itens na região do chat
        chatLayout.setTop(infoSuperior);
        chatLayout.setCenter(areaMensagens);
        chatLayout.setBottom(new BorderPane(campoMensagem, null, botaoEnviar, null, null));

        // Divisão de tela para parte do jogo e para parte do chat
        SplitPane root = new SplitPane(jogoInterface, chatLayout);

        jogoScene = new Scene(root, 925, 700);

        Platform.runLater(() -> {
            primaryStage.setScene(jogoScene);
            primaryStage.setTitle("Halma - " + labelJogador.getText());
            primaryStage.centerOnScreen();
            primaryStage.show();

            root.setDividerPositions(0.7);

            primaryStage.setOnCloseRequest(e -> {
                e.consume();
                Alert alerta = new Alert(Alert.AlertType.CONFIRMATION, "Deseja realmente sair e desistir da partida?", ButtonType.YES, ButtonType.NO);
                alerta.setHeaderText(null);
                alerta.initOwner(primaryStage);

                alerta.showAndWait().ifPresent(res -> {
                    if (res == ButtonType.YES) {
                        try {
                            if (cliente != null) {
                                cliente.getMetodosServidor().enviarDesistencia(cliente.getId(), cliente.getJogadorLocal());
                                cliente.getMetodosServidor().desregistrarCliente(cliente.getId());
                                cliente.desregistrarClienteDoRegistrador();
                            }
                        } catch (Exception ex) {
                            ex.printStackTrace();
                        }

                        Platform.exit();
                        System.exit(0);
                    }
                });
            });
        });
    }

    public void mostrarJanelaFinal (String titulo, String mensagem) {
        Platform.runLater(() -> {
            Alert alerta = new Alert(Alert.AlertType.INFORMATION);
            alerta.getDialogPane().setMinHeight(130);

            alerta.setTitle(titulo);
            alerta.setHeaderText(null);
            alerta.setContentText(mensagem + "\nO jogo será encerrado.");
            alerta.initOwner(primaryStage);
            alerta.showAndWait();

            try {
                cliente.getMetodosServidor().desregistrarCliente(cliente.getId());
                cliente.desregistrarClienteDoRegistrador();
            } catch (RemoteException e) {
                throw new RuntimeException(e);
            }

            Platform.exit();
            System.exit(0);
        });
    }

    public static void main(String[] args) {
        launch(args);
    }
}
