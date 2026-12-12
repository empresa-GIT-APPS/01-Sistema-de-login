package br.edu.login;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.concurrent.Callable;
import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;
import javafx.application.Application;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.concurrent.Task;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.stage.Stage;

/** Tela independente de cadastro e autenticação do projeto 01. */
public final class Main extends Application {
    private final Banco banco;
    private final Contas contas;
    private Stage janela;
    private Scene cena;
    private final SimpleBooleanProperty pronto = new SimpleBooleanProperty(false);
    private final SimpleBooleanProperty checando = new SimpleBooleanProperty(true);
    private final SimpleBooleanProperty preparando = new SimpleBooleanProperty(false);

    public Main() { this(new Banco()); }

    Main(Banco banco) {
        this.banco = banco;
        this.contas = new Contas(banco);
    }

    public static void main(String[] args) { launch(args); }

    @Override public void start(Stage stage) {
        janela = stage;
        try (var fonte = getClass().getResourceAsStream("/fonts/PressStart2P-Regular.ttf")) {
            if (fonte != null) Font.loadFont(fonte, 12);
        } catch (IOException e) { System.err.println("Fonte pixelada indisponível."); }
        stage.setTitle("Prosa Code — Sistema de Login");
        stage.setMinWidth(340); stage.setMinHeight(350);
        cena = new Scene(new StackPane(), 850, 680);
        cena.getStylesheets().add(getClass().getResource("/styles/portal.css").toExternalForm());
        stage.setScene(cena); acesso(false); stage.show();
        tarefa(banco::pronto, disponivel -> { pronto.set(disponivel); checando.set(false); }, erro -> checando.set(false));
    }

    private void acesso(boolean criar) {
        var painel = new VBox(14); painel.getStyleClass().add("cartao"); painel.setMaxWidth(460);
        var titulo = titulo(criar ? "CRIAR CONTA" : "LOGIN");
        painel.getChildren().addAll(titulo, texto("PROSA CODE", "rotulo-area"));
        painel.getChildren().add(texto(criar ? "Preencha seus dados para criar uma conta." : "Entre com sua conta ou faça sua primeira inscrição.", "instrucao"));

        var nome = new TextField(); nome.setPromptText("Seu nome completo"); nome.setId("nome");
        var identificador = new TextField(); identificador.setPromptText(criar ? "Ex.: ana.silva" : "Seu usuário ou e-mail");
        identificador.setId("identificador");
        var email = new TextField(); email.setPromptText("Seu e-mail"); email.setId("email");
        var senha = new PasswordField(); senha.setPromptText(criar ? "No mínimo 8 caracteres" : "Sua senha"); senha.setId("senha");
        var confirmacao = new PasswordField(); confirmacao.setPromptText("Repita a senha"); confirmacao.setId("confirmacao");
        if (criar) painel.getChildren().add(campo("Nome completo", nome));
        painel.getChildren().add(campo(criar ? "Nome de usuário" : "Usuário ou e-mail", identificador));
        if (criar) painel.getChildren().add(campo("E-mail", email));
        painel.getChildren().add(campo("Senha", senha));
        if (criar) painel.getChildren().add(campo("Confirmar senha", confirmacao));

        var status = texto("", "mensagem"); status.setAccessibleRole(javafx.scene.AccessibleRole.TEXT);
        var aviso = texto("O banco local precisa ser preparado ou atualizado antes de continuar.", "instrucao");
        var preparar = botao("Verificar e preparar MySQL", "acao-secundaria");
        preparar.setOnAction(e -> configurar(aviso));
        preparar.disableProperty().bind(checando.or(preparando));
        var caixaBanco = new VBox(5, aviso, preparar);
        caixaBanco.visibleProperty().bind(pronto.not());
        caixaBanco.managedProperty().bind(caixaBanco.visibleProperty());
        var entrar = botao(criar ? "Criar conta" : "Acessar", "principal");
        entrar.disableProperty().bind(pronto.not());
        entrar.setDefaultButton(true);
        var alternar = botao(criar ? "Voltar para entrar" : "Ainda não tenho conta", "acao-secundaria");
        alternar.disableProperty().bind(preparando);
        alternar.setOnAction(e -> acesso(!criar));
        entrar.setOnAction(e -> {
            if (!pronto.get()) return;
            String n = nome.getText(), u = identificador.getText(), m = email.getText();
            if (criar && !senha.getText().equals(confirmacao.getText())) {
                status.setText("As senhas não são iguais."); confirmacao.requestFocus(); return;
            }
            char[] chave = senha.getText().toCharArray();
            senha.clear(); confirmacao.clear();
            painel.setDisable(true); status.setText("Verificando…");
            tarefa(() -> criar ? contas.cadastrar(n, u, m, chave) : contas.entrar(u, chave), conta -> {
                painel.setDisable(false);
                if (conta == null) { status.setText("Usuário, e-mail ou senha incorretos."); return; }
                sessao(conta);
            }, erro -> {
                painel.setDisable(false);
                status.setText(erro instanceof IllegalArgumentException ? erro.getMessage()
                        : "Banco indisponível. Confira o MySQL e tente novamente.");
            });
        });
        painel.getChildren().addAll(caixaBanco, status, entrar, alternar);
        var conteudo = new VBox(6, PixelArte.estante(), painel);
        conteudo.setAlignment(Pos.CENTER); exibir(conteudo);
    }

    private void sessao(Contas.Usuario conta) {
        var sair = botao("Sair da conta", "acao-secundaria");
        sair.setOnAction(e -> acesso(false));
        var painel = new VBox(14, titulo("ACESSO LIBERADO"),
                texto("Olá, " + conta.nome() + "!", "instrucao"), sair);
        painel.getStyleClass().add("cartao");
        exibir(painel);
    }

    private void configurar(Label aviso) {
        if (!confirmar("Preparar banco local?", "Autoriza criar a estrutura do sistema de login em dbLogin? As contas existentes serão preservadas.")) return;
        preparando.set(true);
        tarefa(Main::verificarMySql, resultado -> {
            if (!resultado.pronto()) { preparando.set(false); aviso.setText(resultado.mensagem()); return; }
            if (!confirmar("Verificação do MySQL", resultado.mensagem() + "\n\nDeseja continuar com a preparação?")) {
                preparando.set(false);
                return;
            }
            var script = Path.of("database/scripts/configurar-banco.sh").toAbsolutePath();
            var askpass = Path.of("support/tutorials/solicitar-sudo.sh").toAbsolutePath();
            if (!Files.isRegularFile(script) || !Files.isExecutable(askpass)) {
                preparando.set(false);
                aviso.setText("Não encontrei o preparador do banco ou a janela de autorização. Abra pelo lançador support/tutorials/rodar.sh."); return;
            }
            aviso.setText("Aguardando a autorização na janela do Prosa Code.");
            tarefa(() -> {
                var comando = new ProcessBuilder("bash", script.toString(), "--autorizado", "--grafico")
                        .redirectInput(ProcessBuilder.Redirect.PIPE)
                        .redirectOutput(ProcessBuilder.Redirect.INHERIT)
                        .redirectError(ProcessBuilder.Redirect.INHERIT);
                var ambiente = comando.environment();
                ambiente.put("SUDO_ASKPASS", askpass.toString());
                ambiente.put("PROSA_ASKPASS_JAVA", Path.of(System.getProperty("java.home"), "bin", "java").toString());
                ambiente.put("PROSA_ASKPASS_CLASSES",
                        Path.of(SolicitarSudo.class.getProtectionDomain().getCodeSource().getLocation().toURI()).toString());
                var p = comando.start();
                p.getOutputStream().close();
                int resultadoScript = p.waitFor();
                return resultadoScript != 0 ? resultadoScript : banco.pronto() ? 0 : 23;
            }, codigo -> {
                preparando.set(false);
                if (codigo == 0) pronto.set(true);
                else aviso.setText(switch (codigo) {
                    case 20 -> "O sudo não autorizou a preparação. Tente novamente e use a senha do seu usuário Linux.";
                    case 21 -> "O MySQL recusou o administrador, mesmo após a autorização do sistema. Se o MySQL exige uma conta própria, siga o guia de configuração.";
                    case 22 -> "O MySQL não conseguiu preparar o dbLogin. Veja o código do erro no terminal, se disponível.";
                    case 23 -> "A conta do Prosa Code não conseguiu acessar o dbLogin após a preparação. Confira se o servidor MySQL continua ativo e tente novamente.";
                    case 24 -> "MySQL 1524: o método de autenticação do administrador está desativado ou indisponível. Use outra conta administrativa do MySQL ou peça ao administrador para atualizar a autenticação. Trocar a senha do sudo não resolve.";
                    case 25 -> "Não foi possível acessar o MySQL pelo socket local. Confira o serviço e a configuração do servidor.";
                    default -> "Não foi possível iniciar o preparador. Confira se o cliente MySQL e os arquivos do aplicativo estão disponíveis.";
                });
            }, erro -> { preparando.set(false); aviso.setText("Não foi possível executar o preparador gráfico do banco."); });
        }, erro -> { preparando.set(false); aviso.setText("Não foi possível verificar o MySQL."); });
    }

    private record Verificacao(boolean pronto, String mensagem) {}
    private static Verificacao verificarMySql() throws InterruptedException {
        try {
            var p = new ProcessBuilder("mysql", "--version").redirectOutput(ProcessBuilder.Redirect.DISCARD)
                    .redirectError(ProcessBuilder.Redirect.DISCARD).start();
            try {
                if (!p.waitFor(2, TimeUnit.SECONDS) || p.exitValue() != 0) return new Verificacao(false, "O cliente mysql não está disponível.");
            } finally { if (p.isAlive()) p.destroyForcibly(); }
        } catch (IOException e) { return new Verificacao(false, "Cliente mysql não encontrado no PATH. Instale-o e tente novamente."); }
        try (var socket = new Socket()) {
            socket.connect(new InetSocketAddress("localhost", 3306), 1600);
            return new Verificacao(true, "Cliente mysql encontrado e porta local 3306 acessível. As credenciais serão verificadas na configuração.");
        } catch (IOException e) { return new Verificacao(false, "Cliente encontrado, mas localhost:3306 não responde. Inicie o servidor MySQL."); }
    }

    private boolean confirmar(String titulo, String conteudo) {
        var ok = new ButtonType("Continuar", ButtonBar.ButtonData.OK_DONE);
        var aviso = new Alert(Alert.AlertType.CONFIRMATION, conteudo, ok, ButtonType.CANCEL);
        aviso.initOwner(janela); aviso.setTitle("Prosa Code"); aviso.setHeaderText(titulo);
        ((Button) aviso.getDialogPane().lookupButton(ok)).setDefaultButton(false);
        ((Button) aviso.getDialogPane().lookupButton(ButtonType.CANCEL)).setDefaultButton(true);
        return aviso.showAndWait().orElse(ButtonType.CANCEL) == ok;
    }

    private void exibir(Region conteudo) {
        var coluna = new VBox(conteudo); coluna.setAlignment(Pos.CENTER); coluna.setFillWidth(false);
        coluna.setPadding(new Insets(25, 18, 32, 18));
        var scroll = new ScrollPane(coluna); scroll.setFitToWidth(true); scroll.setFitToHeight(true);
        scroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        var fundo = new StackPane(PixelArte.moldura(), scroll);
        fundo.getStyleClass().add("fundo-login");
        cena.setRoot(fundo);
        var vw = coluna.widthProperty().subtract(36);
        conteudo.prefWidthProperty().bind(javafx.beans.binding.Bindings.min(vw, 460));
        conteudo.setMinWidth(0);
    }

    private static VBox campo(String nome, TextField entrada) {
        var rotulo = texto(nome, "campo-rotulo"); rotulo.setLabelFor(entrada);
        entrada.setMaxWidth(Double.MAX_VALUE); return new VBox(5, rotulo, entrada);
    }
    private static Label titulo(String valor) { return texto(valor, "titulo-pixel"); }
    private static Label texto(String valor, String estilo) {
        var texto = new Label(valor); texto.setWrapText(true); texto.getStyleClass().add(estilo); return texto;
    }
    private static Button botao(String valor, String estilo) {
        var botao = new Button(valor); botao.setWrapText(true); botao.setMaxWidth(Double.MAX_VALUE);
        botao.getStyleClass().add(estilo); return botao;
    }
    private static <T> void tarefa(Callable<T> chamada, Consumer<T> ok, Consumer<Throwable> falha) {
        var tarefa = new Task<T>() { @Override protected T call() throws Exception { return chamada.call(); } };
        tarefa.setOnSucceeded(e -> ok.accept(tarefa.getValue()));
        tarefa.setOnFailed(e -> falha.accept(tarefa.getException()));
        var t = new Thread(tarefa, "prosa-login"); t.setDaemon(true); t.start();
    }
}
