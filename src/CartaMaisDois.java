// =====================================================================
// CartaMaisDois.java
// Representa a carta +2. Ela HERDA de Carta (extends Carta).
// Efeito: o próximo jogador compra duas cartas e perde a vez.
// =====================================================================
public class CartaMaisDois extends Carta {

    // Construtor: recebe só a cor, porque o valor é sempre "+2".
    public CartaMaisDois(String cor) {
        // Chama o construtor da classe mãe (Carta) para preencher cor e valor.
        super(cor, "+2");
    }

    // Sobrescreve o método da classe Carta com o efeito desta carta.
    @Override
    public void aplicarEfeito(Jogo jogo) {
        // Primeiro: o próximo jogador recebe 2 cartas do baralho.
        jogo.comprarParaProximo(2);
        // Depois: esse mesmo jogador perde a vez (passos passa a valer 2).
        jogo.pularProximo();
    }
}
