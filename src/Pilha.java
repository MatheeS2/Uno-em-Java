// =====================================================================
// Pilha.java
// Guarda as cartas jogadas pelo jogador. Funciona como uma pilha de
// verdade: a última carta colocada é a que aparece no topo.
// =====================================================================
public class Pilha {

    // Vetor com espaço para 108 cartas (o máximo possível no jogo).
    private Carta[] cartas;

    // Controla quantas cartas estão na pilha. Também é a próxima posição livre.
    private int quantidade;

    // Construtor: cria o vetor e inicia a quantidade em zero.
    public Pilha() {
        // Cria o vetor com 108 posições vazias (null).
        cartas = new Carta[108];
        // A pilha começa vazia.
        quantidade = 0;
    }

    // Coloca uma carta no topo e aumenta a quantidade, se houver espaço.
    public void empilhar(Carta carta) {
        // Verifica se ainda cabe mais uma carta no vetor.
        if (quantidade < cartas.length) {
            // Guarda a carta na próxima posição livre (que passa a ser o topo).
            cartas[quantidade] = carta;
            // A pilha agora tem uma carta a mais.
            quantidade++;
        } // fim do if
    }

    // Retira e devolve a carta do topo, diminuindo a quantidade; devolve null se vazia.
    public Carta desempilhar() {
        // Se a pilha está vazia, não há carta para retirar.
        if (quantidade == 0) {
            return null;
        } // fim do if
        // Diminui a quantidade: agora "quantidade" é o índice da carta do topo.
        quantidade--;
        // Pega a carta do topo.
        Carta carta = cartas[quantidade];
        // Limpa a posição, pois a carta saiu da pilha.
        cartas[quantidade] = null;
        // Devolve a carta retirada.
        return carta;
    }

    // Devolve a carta do topo SEM retirá-la; devolve null se a pilha estiver vazia.
    public Carta verTopo() {
        // Se não há cartas, não existe topo.
        if (quantidade == 0) {
            return null;
        } // fim do if
        // A carta do topo está na última posição ocupada (quantidade - 1).
        return cartas[quantidade - 1];
    }

    // Devolve a quantidade de cartas na pilha.
    public int getQuantidade() {
        // Retorna o contador de cartas.
        return quantidade;
    }
}
