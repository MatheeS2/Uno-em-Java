// =====================================================================
// CartaCoringa.java
// Representa o Coringa. Ela HERDA de Carta (extends Carta).
// Efeito: quem jogou escolhe a cor que passa a valer.
// A carta continua "Sem cor"; a cor escolhida fica guardada no Jogo
// (atributo corAtual), e não dentro da carta.
// =====================================================================
public class CartaCoringa extends Carta {

    // Construtor: não recebe nada, pois todo Coringa é "Sem cor" e tem valor "Coringa".
    public CartaCoringa() {
        // Chama o construtor da classe mãe (Carta) com a cor e o valor fixos.
        super("Sem cor", "Coringa");
    }

    // Sobrescreve o método da classe Carta com o efeito desta carta.
    @Override
    public void aplicarEfeito(Jogo jogo) {
        // Pede ao jogo para escolher a nova cor (NPC escolhe na hora; humano usa os botões).
        jogo.solicitarCor();
    }
}
