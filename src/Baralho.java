// Importa a classe Random, usada para sortear números no embaralhamento.
import java.util.Random;

// =====================================================================
// Baralho.java
// Representa o baralho de onde os jogadores compram cartas.
// Cria as 108 cartas, embaralha e permite retirar uma carta por vez.
// Na Parte 2: as cartas especiais são criadas com as SUBCLASSES de Carta
// e o baralho pode RECEBER cartas de volta (quando acabar, ele é reposto).
// =====================================================================
public class Baralho {

    // Vetor (array) com espaço para as 108 cartas do Uno.
    // O tipo é Carta[], mas ele pode guardar objetos das subclasses (CartaBloqueio etc.),
    // porque toda CartaBloqueio também "é uma" Carta. Isso é polimorfismo.
    private Carta[] cartas;

    // Controla quantas cartas realmente estão no baralho neste momento.
    // Esse número também indica a próxima posição livre do vetor.
    private int quantidade;

    // Construtor: cria o vetor e preenche com as 108 cartas (ainda sem embaralhar).
    public Baralho() {
        // Cria o vetor com 108 posições (todas começam vazias, ou seja, null).
        cartas = new Carta[108];
        // Começa com zero cartas; cada chamada de "adicionar" aumenta esse número.
        quantidade = 0;

        // As quatro cores do Uno. A montagem das cartas se repete para cada uma delas.
        String[] cores = {"Vermelho", "Amarelo", "Verde", "Azul"};

        // Percorre as quatro cores, uma por vez (i vai de 0 até 3).
        for (int i = 0; i < cores.length; i++) {
            // Número 0: apenas UMA carta de cada cor.
            adicionar(cores[i], "0");

            // Números de 1 a 9: DUAS cartas de cada número por cor.
            for (int numero = 1; numero <= 9; numero++) {
                // String.valueOf converte o número inteiro (ex.: 7) em texto (ex.: "7").
                adicionar(cores[i], String.valueOf(numero));
                // Segunda cópia do mesmo número.
                adicionar(cores[i], String.valueOf(numero));
            } // fim do for dos números

            // Cartas especiais: DUAS de cada tipo por cor.
            adicionar(cores[i], "Bloqueio");
            adicionar(cores[i], "Bloqueio");
            adicionar(cores[i], "Inverter");
            adicionar(cores[i], "Inverter");
            adicionar(cores[i], "+2");
            adicionar(cores[i], "+2");
        } // fim do for das cores

        // Coringas: QUATRO de cada tipo, sem cor. O laço roda 4 vezes.
        for (int i = 0; i < 4; i++) {
            // Coringa comum.
            adicionar("Sem cor", "Coringa");
            // Coringa +4.
            adicionar("Sem cor", "Coringa +4");
        } // fim do for dos coringas
        // Conferindo: 4 cores x (1 + 18 + 6) = 100 cartas, mais 8 coringas = 108 cartas.
    }

    // Cria uma carta na próxima posição livre do vetor e aumenta a quantidade.
    // NOVO: conforme o valor, cria um objeto da subclasse certa.
    public void adicionar(String cor, String valor) {
        // Só adiciona se ainda houver espaço no vetor (evita passar das 108 posições).
        if (quantidade < cartas.length) {
            // Variável que vai receber a carta criada. O tipo é Carta (a classe mãe).
            Carta nova;
            // Escolhe qual classe usar olhando o valor recebido.
            if (valor.equals("Bloqueio")) {
                // Carta de Bloqueio da cor recebida.
                nova = new CartaBloqueio(cor);
            } else if (valor.equals("Inverter")) {
                // Carta de Inverter da cor recebida.
                nova = new CartaInverter(cor);
            } else if (valor.equals("+2")) {
                // Carta +2 da cor recebida.
                nova = new CartaMaisDois(cor);
            } else if (valor.equals("Coringa")) {
                // Coringa: não precisa de cor, o construtor já usa "Sem cor".
                nova = new CartaCoringa();
            } else if (valor.equals("Coringa +4")) {
                // Coringa +4: também é sempre "Sem cor".
                nova = new CartaMaisQuatro();
            } else {
                // Qualquer outro valor é um número (0 a 9): carta comum.
                nova = new Carta(cor, valor);
            } // fim do if/else
            // Guarda a carta criada na posição "quantidade" (a próxima posição livre).
            cartas[quantidade] = nova;
            // Agora o baralho tem uma carta a mais.
            quantidade++;
        } // fim do if
    }

    // Embaralha: troca cartas de posição usando números sorteados.
    public void embaralhar() {
        // Objeto que gera números aleatórios.
        Random sorteio = new Random();
        // Passa por todas as posições ocupadas do vetor.
        for (int i = 0; i < quantidade; i++) {
            // Sorteia uma posição qualquer entre 0 e quantidade - 1.
            int j = sorteio.nextInt(quantidade);
            // Guarda a carta da posição i em uma variável temporária.
            Carta temporaria = cartas[i];
            // Coloca na posição i a carta que estava na posição sorteada.
            cartas[i] = cartas[j];
            // Coloca na posição sorteada a carta que estava em i (troca concluída).
            cartas[j] = temporaria;
        } // fim do for
    }

    // Retira e devolve a última carta da parte ocupada do vetor; devolve null se vazio.
    public Carta comprar() {
        // Se não há cartas, não tem o que comprar: devolve null.
        if (quantidade == 0) {
            return null;
        } // fim do if
        // Diminui a quantidade: agora "quantidade" é o índice da última carta ocupada.
        quantidade--;
        // Pega essa última carta.
        Carta carta = cartas[quantidade];
        // Limpa a posição no vetor, pois a carta saiu do baralho.
        cartas[quantidade] = null;
        // Devolve a carta comprada para quem chamou (a classe Jogo).
        return carta;
    }

    // Devolve quantas cartas ainda estão disponíveis no baralho.
    public int getQuantidade() {
        // Retorna o contador de cartas.
        return quantidade;
    }

    // NOVO: recebe uma carta que JÁ EXISTE (não cria outra) e coloca no baralho.
    // É usado para devolver cartas: as especiais da preparação e as da pilha de jogo.
    public void receberCarta(Carta carta) {
        // Só guarda se a carta existir (não for null) e se ainda houver espaço.
        if (carta != null && quantidade < cartas.length) {
            // Coloca a carta na próxima posição livre.
            cartas[quantidade] = carta;
            // O baralho agora tem uma carta a mais.
            quantidade++;
        } // fim do if
    }
}
