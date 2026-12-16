// Importações do Swing (componentes gráficos) e do AWT (layout, cores, imagens).
import javax.swing.JFrame;        // A janela principal.
import javax.swing.JPanel;        // Painéis que agrupam componentes.
import javax.swing.JButton;       // Botões (baralho, cartas da mão e cores).
import javax.swing.JLabel;        // Textos/imagens na tela (pilha, NPCs, estado, mensagens).
import javax.swing.JOptionPane;   // Caixa de aviso para o fim da partida.
import javax.swing.JScrollPane;   // Barra de rolagem caso a mão fique grande.
import javax.swing.ImageIcon;     // Imagem pronta para ser colocada em botões e labels.
import javax.swing.BorderFactory; // Cria bordas (molduras) em volta dos componentes.
import java.awt.BorderLayout;     // Organização em regiões (CENTER, SOUTH, NORTH, EAST, WEST).
import java.awt.FlowLayout;       // Organização dos componentes em linha.
import java.awt.Color;            // Cores.
import java.awt.Cursor;           // Cursor de "mãozinha" sobre os botões.
import java.awt.Dimension;        // Tamanho dos componentes.
import java.awt.Font;             // Fonte do texto.
import java.awt.Image;            // Permite redimensionar a imagem da carta.
import java.io.File;              // Permite conferir se uma pasta existe no computador.

// =====================================================================
// Tela.java
// Mostra a mesa: baralho, pilha de jogo, a mão do humano e os 3 NPCs.
// Também mostra de quem é a vez, o sentido, a cor atual e as mensagens.
// A Tela NÃO decide regras: os cliques só chamam métodos da classe Jogo
// e depois a tela é redesenhada com atualizarTela().
// =====================================================================
public class Tela {

    // Objeto que controla a partida (toda a lógica fica nele, não na Tela).
    private Jogo jogo;

    // A janela principal do programa.
    private JFrame janela;

    // Painel da região CENTER: baralho, pilha, estado, mensagens e escolha de cor.
    private JPanel painelCentro;

    // Painel da região SOUTH: reúne os botões das cartas da mão do humano.
    private JPanel painelMao;

    // Botão que representa o baralho; clicar nele compra uma carta.
    private JButton botaoBaralho;

    // Mostra a carta do topo da pilha de jogo (imagem em cima, texto embaixo).
    private JLabel textoPilhaJogo;

    // Painel da região NORTH: mostra o NPC 2.
    private JPanel painelNorte;

    // Painel da região EAST: mostra o NPC 1.
    private JPanel painelLeste;

    // Painel da região WEST: mostra o NPC 3.
    private JPanel painelOeste;

    // Três rótulos com o nome e a quantidade de cartas de cada NPC (sem mostrar as cartas).
    // textosNPC[0] = NPC 1, textosNPC[1] = NPC 2, textosNPC[2] = NPC 3.
    private JLabel[] textosNPC;

    // Mostra a vez, o sentido e a cor atual.
    private JLabel textoEstado;

    // Mostra as jogadas, os avisos e o resultado da partida.
    private JLabel textoMensagem;

    // Painel com os botões de escolha de cor (só aparece depois de um coringa do humano).
    private JPanel painelCores;

    // Os quatro botões de cor: Vermelho, Amarelo, Verde e Azul.
    private JButton[] botoesCores;

    // Caminho da pasta com as imagens das cartas (ex.: "cartas" ou "UNO/cartas").
    // É descoberto uma vez só, no construtor, pelo método encontrarPastaCartas().
    private String pastaCartas;

    // Construtor: cria os componentes, organiza a janela com BorderLayout
    // e configura os cliques usando lambda.
    public Tela() {
        // Cria o jogo: baralho embaralhado, 7 cartas para cada um e 1 carta na pilha.
        jogo = new Jogo();
        // Descobre onde está a pasta "cartas", seja qual for a pasta aberta no VS Code.
        pastaCartas = encontrarPastaCartas();

        // Cria a janela com o título que aparece na barra superior.
        janela = new JFrame("UNO");
        // Fecha o programa quando o usuário fecha a janela.
        janela.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        // Tamanho da janela em pixels (largura x altura).
        janela.setSize(1150, 820);
        // Centraliza a janela na tela do computador.
        janela.setLocationRelativeTo(null);
        // Organiza a janela em regiões, como pede o guia.
        janela.setLayout(new BorderLayout());

        // Cor verde escura usada como "feltro" da mesa (guardada numa variável para reaproveitar).
        Color verdeMesa = new Color(16, 92, 52);

        // ---------- Regiões NORTH, EAST e WEST: os três NPCs ----------
        // Cria o vetor com espaço para 3 rótulos.
        textosNPC = new JLabel[3];
        // Cria os 3 rótulos com o mesmo visual, usando um for.
        for (int i = 0; i < textosNPC.length; i++) {
            // Rótulo com o texto centralizado (o conteúdo é preenchido em atualizarTela()).
            textosNPC[i] = new JLabel("", JLabel.CENTER);
            // Fonte em negrito, tamanho 16.
            textosNPC[i].setFont(new Font("Arial", Font.BOLD, 16));
            // Texto branco.
            textosNPC[i].setForeground(Color.WHITE);
            // Fundo vermelho escuro, lembrando o verso de uma carta.
            textosNPC[i].setBackground(new Color(150, 20, 30));
            // Permite pintar o fundo do rótulo.
            textosNPC[i].setOpaque(true);
            // Tamanho do "cartão" do NPC.
            textosNPC[i].setPreferredSize(new Dimension(130, 90));
        } // fim do for

        // NORTH: painel do NPC 2. FlowLayout centralizado com 10 px de espaço em cima/embaixo.
        painelNorte = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 10));
        // Mesmo verde da mesa.
        painelNorte.setBackground(verdeMesa);
        // Coloca o rótulo do NPC 2 (posição 1 do vetor) no painel.
        painelNorte.add(textosNPC[1]);

        // EAST: painel do NPC 1. O espaço de 150 px em cima (vgap) empurra o rótulo
        // para perto da altura do meio da janela.
        painelLeste = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 150));
        // Mesmo verde da mesa.
        painelLeste.setBackground(verdeMesa);
        // Coloca o rótulo do NPC 1 (posição 0 do vetor) no painel.
        painelLeste.add(textosNPC[0]);

        // WEST: painel do NPC 3, com o mesmo formato do painel da direita.
        painelOeste = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 150));
        // Mesmo verde da mesa.
        painelOeste.setBackground(verdeMesa);
        // Coloca o rótulo do NPC 3 (posição 2 do vetor) no painel.
        painelOeste.add(textosNPC[2]);

        // ---------- Região CENTER: mesa + informações ----------
        // O centro é dividido em duas partes: a mesa (em cima) e as informações (embaixo).
        painelCentro = new JPanel(new BorderLayout());
        painelCentro.setBackground(verdeMesa);

        // Painel da mesa: baralho e pilha lado a lado, com 60 px entre eles.
        JPanel painelMesa = new JPanel(new FlowLayout(FlowLayout.CENTER, 60, 20));
        painelMesa.setBackground(verdeMesa);

        // Cria o botão do baralho (o texto é preenchido em atualizarTela()).
        botaoBaralho = new JButton();
        // Tamanho parecido com o de uma carta.
        botaoBaralho.setPreferredSize(new Dimension(130, 195));
        // Fonte do texto: Arial, negrito, tamanho 18.
        botaoBaralho.setFont(new Font("Arial", Font.BOLD, 18));
        // Fundo vermelho escuro, lembrando o verso de uma carta.
        botaoBaralho.setBackground(new Color(150, 20, 30));
        // Texto em branco para contrastar com o fundo.
        botaoBaralho.setForeground(Color.WHITE);
        // Garante que a cor de fundo seja pintada (necessário em alguns sistemas).
        botaoBaralho.setOpaque(true);
        // Moldura branca de 5 px, como a borda de uma carta.
        botaoBaralho.setBorder(BorderFactory.createLineBorder(Color.WHITE, 5));
        // Não desenha o retângulo de foco em volta do texto.
        botaoBaralho.setFocusPainted(false);
        // Cursor em forma de mão ao passar sobre o baralho.
        botaoBaralho.setCursor(new Cursor(Cursor.HAND_CURSOR));
        // Clique no baralho (lambda): compra, deixa os NPCs jogarem e redesenha a tela.
        botaoBaralho.addActionListener(e -> {
            // O humano compra uma carta (isso já passa a vez).
            jogo.comprar();
            // Os NPCs jogam até voltar a vez do humano (ou até alguém vencer).
            jogo.executarNPCs();
            // Redesenha tudo com a situação nova.
            atualizarTela();
        });

        // Cria o componente da pilha de jogo, com o conteúdo centralizado.
        textoPilhaJogo = new JLabel("", JLabel.CENTER);
        // Fonte do texto da pilha.
        textoPilhaJogo.setFont(new Font("Arial", Font.BOLD, 16));
        // Texto em branco, para ficar legível sobre o verde.
        textoPilhaJogo.setForeground(Color.WHITE);
        // Texto centralizado na horizontal em relação à imagem...
        textoPilhaJogo.setHorizontalTextPosition(JLabel.CENTER);
        // ...e abaixo da imagem.
        textoPilhaJogo.setVerticalTextPosition(JLabel.BOTTOM);

        // Coloca o baralho e a pilha dentro do painel da mesa.
        painelMesa.add(botaoBaralho);
        painelMesa.add(textoPilhaJogo);

        // Painel das informações: 3 partes empilhadas (estado, mensagem e botões de cor).
        // O BorderLayout deixa a mensagem no meio ocupar o espaço que sobrar.
        JPanel painelInfo = new JPanel(new BorderLayout());
        // Mesmo verde da mesa.
        painelInfo.setBackground(verdeMesa);
        // Margem interna: 5 px em cima e 10 px embaixo.
        painelInfo.setBorder(BorderFactory.createEmptyBorder(5, 0, 10, 0));
        // Altura fixa para as informações (a largura se ajusta sozinha).
        painelInfo.setPreferredSize(new Dimension(700, 210));

        // Rótulo do estado: vez, sentido e cor atual.
        textoEstado = new JLabel("", JLabel.CENTER);
        // Fonte em negrito, tamanho 17.
        textoEstado.setFont(new Font("Arial", Font.BOLD, 17));
        // Texto branco.
        textoEstado.setForeground(Color.WHITE);

        // Rótulo das mensagens (pode ter várias linhas, uma por jogada).
        textoMensagem = new JLabel("", JLabel.CENTER);
        // Fonte normal, tamanho 14.
        textoMensagem.setFont(new Font("Arial", Font.PLAIN, 14));
        // Amarelo bem claro, para diferenciar do estado.
        textoMensagem.setForeground(new Color(255, 240, 180));

        // ---------- Botões de escolha de cor ----------
        // Painel com os 4 botões em linha, 12 px entre eles.
        painelCores = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 5));
        // Mesmo verde da mesa.
        painelCores.setBackground(verdeMesa);
        // Nomes das cores, na mesma ordem dos botões.
        String[] cores = {"Vermelho", "Amarelo", "Verde", "Azul"};
        // Cria o vetor com espaço para 4 botões.
        botoesCores = new JButton[4];
        // Cria cada botão de cor com um for.
        for (int i = 0; i < cores.length; i++) {
            // Guarda a cor numa variável: a lambda abaixo precisa de um valor que não muda.
            String cor = cores[i];
            // Botão com o nome da cor escrito.
            botoesCores[i] = new JButton(cor);
            // Fundo pintado com a própria cor.
            botoesCores[i].setBackground(corDeFundo(cor));
            // Garante que o fundo colorido seja pintado.
            botoesCores[i].setOpaque(true);
            // Fonte em negrito, tamanho 14.
            botoesCores[i].setFont(new Font("Arial", Font.BOLD, 14));
            // Tamanho do botão (largura x altura).
            botoesCores[i].setPreferredSize(new Dimension(120, 34));
            // Não desenha o retângulo de foco.
            botoesCores[i].setFocusPainted(false);
            // Cursor de mãozinha.
            botoesCores[i].setCursor(new Cursor(Cursor.HAND_CURSOR));
            // Clique na cor (lambda): envia a escolha, deixa os NPCs jogarem e redesenha.
            botoesCores[i].addActionListener(e -> {
                // Avisa o jogo qual cor foi escolhida (isso termina a jogada do coringa).
                jogo.escolherCor(cor);
                // Agora os NPCs podem jogar.
                jogo.executarNPCs();
                // Redesenha a tela.
                atualizarTela();
            });
            // Coloca o botão no painel de cores.
            painelCores.add(botoesCores[i]);
        } // fim do for

        // Monta o painel de informações: estado em cima, mensagem no meio, cores embaixo.
        painelInfo.add(textoEstado, BorderLayout.NORTH);
        painelInfo.add(textoMensagem, BorderLayout.CENTER);
        painelInfo.add(painelCores, BorderLayout.SOUTH);

        // A mesa fica no meio do centro e as informações logo abaixo dela.
        painelCentro.add(painelMesa, BorderLayout.CENTER);
        painelCentro.add(painelInfo, BorderLayout.SOUTH);

        // ---------- Região SOUTH: mão do humano ----------
        // Painel da mão (os botões das cartas são criados em atualizarTela()).
        painelMao = new JPanel();
        // Botões em linha, centralizados, com 8 px entre eles e 15 px em cima/embaixo.
        painelMao.setLayout(new FlowLayout(FlowLayout.CENTER, 8, 15));
        // Verde um pouco mais escuro, para separar a mão da mesa.
        painelMao.setBackground(new Color(10, 66, 38));
        // Barra de rolagem: se o jogador tiver muitas cartas, nenhuma some da tela.
        JScrollPane rolagemMao = new JScrollPane(painelMao);
        // Sem borda em volta.
        rolagemMao.setBorder(null);
        // A mão é uma linha só, então nunca precisa de rolagem vertical.
        rolagemMao.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_NEVER);

        // ---------- Coloca cada parte na sua região da janela ----------
        janela.add(painelCentro, BorderLayout.CENTER);   // Mesa e informações.
        janela.add(rolagemMao, BorderLayout.SOUTH);      // Mão do humano (jogador 0).
        janela.add(painelNorte, BorderLayout.NORTH);     // NPC 2.
        janela.add(painelLeste, BorderLayout.EAST);      // NPC 1.
        janela.add(painelOeste, BorderLayout.WEST);      // NPC 3.

        // Preenche a tela pela primeira vez.
        atualizarTela();
        // Mostra a janela.
        janela.setVisible(true);
    }

    // Redesenha tudo: baralho, pilha, NPCs, estado, mensagens, cores e a mão.
    // Também liga/desliga os botões conforme o humano pode ou não agir.
    public void atualizarTela() {
        // O humano só pode agir se: a partida não acabou, não há cor pendente e é a vez dele (0).
        boolean humanoPodeAgir = !jogo.isEncerrado() && !jogo.isAguardandoCor()
                && jogo.getJogadorAtual() == 0;

        // ---------- Baralho ----------
        // Texto do baralho em linhas separadas (o Swing aceita HTML simples).
        botaoBaralho.setText("<html><center>BARALHO<br><br>" + jogo.getQuantidadeBaralho()
                + "<br>cartas</center></html>");
        // Só deixa comprar quando o humano pode agir.
        botaoBaralho.setEnabled(humanoPodeAgir);

        // ---------- Pilha de jogo ----------
        // Pega a carta do topo.
        Carta topo = jogo.getTopoJogo();
        // Só mostra se existir uma carta (evita erro com null).
        if (topo != null) {
            // Texto embaixo da imagem, ex.: "Vermelho 7".
            textoPilhaJogo.setText(topo.mostrar());
            // Coringa no topo: mostra o nome dele e a cor que foi escolhida, ex.: "Coringa > Azul".
            if (topo.getCor().equals("Sem cor")) {
                textoPilhaJogo.setText(topo.getValor() + " > " + jogo.getCorAtual());
            } // fim do if
            // Enquanto o humano ainda não escolheu, a cor nova não existe: avisa isso.
            if (jogo.isAguardandoCor()) {
                textoPilhaJogo.setText(topo.getValor() + " > escolha a cor");
            } // fim do if
            // Carrega a imagem da carta no tamanho de exibição.
            ImageIcon imagem = imagemCarta(topo, 125, 185);
            // Se a imagem existe, mostra; senão, pinta um retângulo da cor da carta.
            if (imagem != null) {
                textoPilhaJogo.setIcon(imagem);
            } else {
                textoPilhaJogo.setOpaque(true);
                textoPilhaJogo.setBackground(corDeFundo(topo.getCor()));
                textoPilhaJogo.setPreferredSize(new Dimension(125, 185));
            } // fim do if/else
        } // fim do if
        // Moldura em volta da pilha com a COR ATUAL. Assim, depois de um coringa,
        // dá para ver de longe qual cor foi escolhida.
        textoPilhaJogo.setBorder(BorderFactory.createLineBorder(corDeFundo(jogo.getCorAtual()), 6));

        // ---------- NPCs ----------
        // Atualiza os 3 rótulos. O rótulo i mostra o jogador i + 1 (NPC 1, 2 e 3).
        for (int i = 0; i < textosNPC.length; i++) {
            // Pega o NPC correspondente.
            Jogador npc = jogo.getJogador(i + 1);
            // Mostra só o nome e QUANTAS cartas ele tem (as cartas ficam escondidas).
            textosNPC[i].setText("<html><center>" + npc.getNome() + "<br>"
                    + npc.getQuantidadeMao() + " cartas</center></html>");
            // Moldura amarela grossa em quem está na vez; branca fina nos outros.
            if (jogo.getJogadorAtual() == i + 1) {
                textosNPC[i].setBorder(BorderFactory.createLineBorder(Color.YELLOW, 5));
            } else {
                textosNPC[i].setBorder(BorderFactory.createLineBorder(Color.WHITE, 2));
            } // fim do if/else
        } // fim do for

        // ---------- Estado: vez, sentido e cor atual ----------
        // Nome de quem está na vez.
        String vez = jogo.getJogador(jogo.getJogadorAtual()).getNome();
        // Texto do sentido: 1 = normal, -1 = invertido.
        String sentido;
        if (jogo.getSentido() == 1) {
            sentido = "normal (0 > 1 > 2 > 3)";
        } else {
            sentido = "invertido (0 > 3 > 2 > 1)";
        } // fim do if/else
        // Junta tudo numa linha só, separando com " | ".
        textoEstado.setText("Vez: " + vez + "   |   Sentido: " + sentido
                + "   |   Cor atual: " + jogo.getCorAtual());

        // ---------- Mensagens ----------
        // Troca cada "\n" por "<br>", que é a quebra de linha do HTML.
        textoMensagem.setText("<html><center>" + jogo.getMensagem().replace("\n", "<br>")
                + "</center></html>");

        // ---------- Escolha de cor ----------
        // Os botões de cor só aparecem enquanto o humano precisa escolher.
        painelCores.setVisible(jogo.isAguardandoCor());
        // Liga ou desliga cada botão de cor com a mesma regra.
        for (int i = 0; i < botoesCores.length; i++) {
            botoesCores[i].setEnabled(jogo.isAguardandoCor());
        } // fim do for

        // ---------- Mão do humano ----------
        // Remove todos os botões antigos da mão, para recriá-los do zero.
        painelMao.removeAll();
        // Cria um botão para cada carta da mão (posições 0 até quantidade - 1).
        for (int i = 0; i < jogo.getQuantidadeMao(); i++) {
            // Cria e adiciona o botão da carta da posição i.
            adicionarBotaoCarta(i);
        } // fim do for
        // Liga ou desliga todos os botões da mão de uma vez.
        for (int i = 0; i < painelMao.getComponentCount(); i++) {
            painelMao.getComponent(i).setEnabled(humanoPodeAgir);
        } // fim do for
        // Avisa o Swing que os componentes mudaram (recalcula o layout).
        painelMao.revalidate();
        // Redesenha o painel.
        painelMao.repaint();

        // ---------- Fim da partida ----------
        // Quando a partida acaba, mostra uma caixa com o resultado.
        // (Depois disso todos os botões ficam desligados, então ela aparece uma vez só.)
        if (jogo.isEncerrado()) {
            JOptionPane.showMessageDialog(janela, jogo.getMensagem(), "Fim de jogo",
                    JOptionPane.INFORMATION_MESSAGE);
        } // fim do if
    }

    // Cria o botão de uma carta da mão. O clique chama jogar(indice), deixa os NPCs
    // jogarem (se a ação do humano terminou) e atualiza a tela.
    public void adicionarBotaoCarta(int indice) {
        // Pega a carta daquela posição da mão.
        Carta carta = jogo.getCartaMao(indice);
        // Cria o botão vazio; o conteúdo é definido logo abaixo.
        JButton botao = new JButton();
        // Carrega a imagem da carta no tamanho de exibição (100 x 150).
        ImageIcon imagem = imagemCarta(carta, 100, 150);
        // Se a imagem foi encontrada, o botão vira a própria carta.
        if (imagem != null) {
            // Coloca a imagem no botão.
            botao.setIcon(imagem);
            // Não pinta o fundo cinza do botão: só a imagem aparece.
            botao.setContentAreaFilled(false);
        } else {
            // Sem a pasta "cartas": botão colorido com o valor escrito.
            botao.setText("<html><center>" + carta.getValor() + "</center></html>");
            botao.setBackground(corDeFundo(carta.getCor()));
            botao.setOpaque(true);
            botao.setFont(new Font("Arial", Font.BOLD, 14));
        } // fim do if/else
        // Tamanho do botão igual ao da imagem.
        botao.setPreferredSize(new Dimension(100, 150));
        // Remove a borda padrão, deixando só a carta.
        botao.setBorderPainted(false);
        // Não desenha o retângulo de foco sobre a carta.
        botao.setFocusPainted(false);
        // Cursor em forma de mão ao passar sobre a carta.
        botao.setCursor(new Cursor(Cursor.HAND_CURSOR));
        // Dica ao parar o mouse sobre a carta, ex.: "Vermelho 7".
        botao.setToolTipText(carta.mostrar());

        // Clique na carta (lambda).
        botao.addActionListener(e -> {
            // Pede ao jogo para jogar a carta. Se for inválida, o jogo só grava um aviso.
            jogo.jogar(indice);
            // Se o humano jogou um coringa, ainda falta escolher a cor:
            // nesse caso os NPCs esperam. Senão, eles jogam agora.
            if (!jogo.isAguardandoCor()) {
                jogo.executarNPCs();
            } // fim do if
            // Redesenha a tela (a carta sai da mão e aparece na pilha).
            atualizarTela();
        });

        // Coloca o botão pronto no painel da mão.
        painelMao.add(botao);
    }

    // Procura a pasta "cartas" a partir da pasta onde o programa foi aberto.
    // Assim as imagens aparecem mesmo que o VS Code tenha aberto a pasta de fora
    // (a que contém "UNO") ou a pasta "src", em vez da própria pasta "UNO".
    private String encontrarPastaCartas() {
        // 1) Caso normal: a pasta "cartas" está bem aqui.
        if (new File("cartas").isDirectory()) {
            return "cartas";
        } // fim do if
        // 2) Foi aberta a pasta de fora: procura "cartas" dentro de cada subpasta.
        // listFiles() devolve um vetor com tudo o que existe na pasta atual (".").
        File[] itens = new File(".").listFiles();
        // listFiles() pode devolver null se não conseguir ler a pasta.
        if (itens != null) {
            // Olha cada item da pasta atual.
            for (int i = 0; i < itens.length; i++) {
                // Monta o caminho "item/cartas".
                File candidata = new File(itens[i], "cartas");
                // Se essa pasta existe, achamos as imagens.
                if (candidata.isDirectory()) {
                    return candidata.getPath();
                } // fim do if
            } // fim do for
        } // fim do if
        // 3) Foi aberta a pasta "src": a pasta "cartas" está um nível acima ("..").
        if (new File("../cartas").isDirectory()) {
            return "../cartas";
        } // fim do if
        // Não achou: avisa no terminal. O jogo continua, com as cartas coloridas sem imagem.
        System.out.println("Aviso: pasta \"cartas\" não encontrada. Abra a pasta UNO no VS Code.");
        // Devolve o nome padrão.
        return "cartas";
    }

    // Monta o caminho do arquivo de imagem da carta, traduzindo os nomes em português
    // (usados na classe Carta) para os nomes em inglês dos arquivos da pasta "cartas".
    // Ex.: Carta("Vermelho", "Bloqueio") -> "cartas/Red_Skip.jpg"
    private String caminhoImagem(Carta carta) {
        // Os dois coringas têm arquivo próprio, sem cor no nome.
        if (carta.getValor().equals("Coringa")) {
            return pastaCartas + "/Wild.jpg";
        } // fim do if
        if (carta.getValor().equals("Coringa +4")) {
            return pastaCartas + "/Wild_Draw_4.jpg";
        } // fim do if

        // Traduz a cor para a primeira parte do nome do arquivo.
        String cor = "";
        if (carta.getCor().equals("Vermelho")) {
            cor = "Red";
        } else if (carta.getCor().equals("Amarelo")) {
            cor = "Yellow";
        } else if (carta.getCor().equals("Verde")) {
            cor = "Green";
        } else if (carta.getCor().equals("Azul")) {
            cor = "Blue";
        } // fim do if/else

        // Traduz o valor para a segunda parte do nome. Os números ("0" a "9") ficam iguais.
        String valor = carta.getValor();
        if (valor.equals("Bloqueio")) {
            valor = "Skip";
        } else if (valor.equals("Inverter")) {
            valor = "Reverse";
        } else if (valor.equals("+2")) {
            valor = "Draw_2";
        } // fim do if/else

        // Junta tudo: pasta das cartas + "/" + cor + "_" + valor + extensão.
        return pastaCartas + "/" + cor + "_" + valor + ".jpg";
    }

    // Carrega a imagem da carta e devolve ela redimensionada para largura x altura.
    // Devolve null se o arquivo não for encontrado (assim a tela usa o modo colorido).
    private ImageIcon imagemCarta(Carta carta, int largura, int altura) {
        // Carrega a imagem original do arquivo.
        ImageIcon original = new ImageIcon(caminhoImagem(carta));
        // Se a largura for 0 ou negativa, o arquivo não foi encontrado.
        if (original.getIconWidth() <= 0) {
            return null;
        } // fim do if
        // Gera uma cópia da imagem no tamanho pedido, com suavização (SCALE_SMOOTH).
        Image redimensionada = original.getImage().getScaledInstance(largura, altura, Image.SCALE_SMOOTH);
        // Embrulha a imagem redimensionada em um ImageIcon, que é o que botões e labels aceitam.
        return new ImageIcon(redimensionada);
    }

    // Converte o nome da cor (texto) em uma cor do Java.
    // Usado nos botões de cor, na moldura da cor atual e quando faltam as imagens.
    private Color corDeFundo(String cor) {
        // Cada if compara o texto da cor e devolve a cor correspondente.
        if (cor.equals("Vermelho")) {
            return new Color(240, 90, 90);
        } // fim do if
        if (cor.equals("Amarelo")) {
            return new Color(250, 220, 70);
        } // fim do if
        if (cor.equals("Verde")) {
            return new Color(110, 210, 110);
        } // fim do if
        if (cor.equals("Azul")) {
            return new Color(110, 160, 250);
        } // fim do if
        // Qualquer outra (ou seja, "Sem cor", dos coringas) fica cinza claro.
        return Color.LIGHT_GRAY;
    }
}
