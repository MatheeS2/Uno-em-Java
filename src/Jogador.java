// Importa a classe Random, usada pelo NPC para sortear uma cor quando não tiver carta colorida.
import java.util.Random;

// =====================================================================
// Jogador.java
// NOVO NA PARTE 2: representa um participante, humano ou NPC
// (NPC = jogador controlado pelo computador).
// Cada jogador tem a SUA PRÓPRIA mão. Na Parte 1 a mão ficava no Jogo;
// agora ela mora aqui, e o Jogo guarda um vetor com 4 jogadores.
// =====================================================================
public class Jogador {

    // Nome que aparece na tela, ex.: "Você", "NPC 1".
    private String nome;

    // true se o jogador é controlado pelo computador; false se é o humano.
    private boolean npc;

    // Vetor com as cartas da mão deste jogador (espaço para até 108 cartas).
    private Carta[] mao;

    // Quantas cartas estão na mão. Também é a próxima posição livre do vetor.
    private int quantidadeMao;

    // Construtor: recebe o nome e se é NPC, e cria uma mão vazia.
    public Jogador(String nome, boolean npc) {
        // Guarda o nome recebido no atributo.
        this.nome = nome;
        // Guarda se é NPC ou não.
        this.npc = npc;
        // Cria o vetor da mão com 108 posições vazias (null).
        mao = new Carta[108];
        // A mão começa sem cartas.
        quantidadeMao = 0;
    }

    // Coloca uma carta na mão, se houver espaço, e aumenta a quantidade.
    public void adicionarCarta(Carta carta) {
        // Só adiciona se a carta existir e se ainda couber no vetor.
        if (carta != null && quantidadeMao < mao.length) {
            // Guarda a carta na próxima posição livre.
            mao[quantidadeMao] = carta;
            // A mão tem uma carta a mais.
            quantidadeMao++;
        } // fim do if
    }

    // Remove e devolve a carta da posição indicada, fechando o espaço no vetor.
    // Devolve null se o índice for inválido.
    public Carta removerCarta(int indice) {
        // Se o índice não corresponde a uma carta da mão, não há o que remover.
        if (indice < 0 || indice >= quantidadeMao) {
            return null;
        } // fim do if
        // Guarda a carta que vai sair, para devolvê-la no final.
        Carta carta = mao[indice];
        // Desloca as cartas seguintes uma posição para a esquerda, fechando o "buraco".
        for (int i = indice; i < quantidadeMao - 1; i++) {
            // A carta da posição i+1 passa a ocupar a posição i.
            mao[i] = mao[i + 1];
        } // fim do for
        // A mão agora tem uma carta a menos.
        quantidadeMao--;
        // Limpa a última posição, que ficou repetida depois do deslocamento.
        mao[quantidadeMao] = null;
        // Devolve a carta removida para quem chamou (o Jogo).
        return carta;
    }

    // Devolve a carta da posição informada, SEM tirá-la da mão.
    public Carta getCarta(int indice) {
        // Índice inválido: devolve null para evitar erro.
        if (indice < 0 || indice >= quantidadeMao) {
            return null;
        } // fim do if
        // Retorna a carta daquela posição.
        return mao[indice];
    }

    // Devolve quantas cartas este jogador tem.
    public int getQuantidadeMao() {
        // Retorna o contador da mão.
        return quantidadeMao;
    }

    // Devolve o nome do jogador.
    public String getNome() {
        // Retorna o atributo nome.
        return nome;
    }

    // Informa se este jogador é um NPC.
    public boolean isNpc() {
        // Retorna o atributo npc.
        return npc;
    }

    // Estratégia do NPC: percorre a mão desde o índice 0 e devolve o índice
    // da PRIMEIRA carta que pode ser jogada. Devolve -1 se nenhuma servir.
    public int primeiraCartaValida(Jogo jogo) {
        // Olha as cartas uma por uma, começando da posição 0.
        for (int i = 0; i < quantidadeMao; i++) {
            // Pergunta ao jogo se esta carta pode ser jogada ("this" é este jogador).
            if (jogo.podeJogar(this, mao[i])) {
                // Achou uma válida: devolve a posição dela e o método termina aqui.
                return i;
            } // fim do if
        } // fim do for
        // Passou por todas e nenhuma serviu: -1 significa "não encontrei".
        return -1;
    }

    // Escolha de cor do NPC depois de jogar um coringa:
    // usa a cor da primeira carta colorida que ainda tiver na mão;
    // se não tiver nenhuma, sorteia uma das quatro cores.
    public String escolherCor() {
        // Percorre a mão desde a posição 0.
        for (int i = 0; i < quantidadeMao; i++) {
            // Se a carta tem cor (ou seja, não é "Sem cor"), essa é a escolhida.
            if (!mao[i].getCor().equals("Sem cor")) {
                // Devolve a cor dessa carta.
                return mao[i].getCor();
            } // fim do if
        } // fim do for
        // Não achou carta colorida: sorteia uma das quatro cores.
        String[] cores = {"Vermelho", "Amarelo", "Verde", "Azul"};
        // Objeto que gera números aleatórios.
        Random sorteio = new Random();
        // nextInt(4) sorteia 0, 1, 2 ou 3, que é usado como posição do vetor de cores.
        return cores[sorteio.nextInt(4)];
    }
}
