// =====================================================================
// CartaBloqueio.java
// Representa a carta Bloqueio. Ela HERDA de Carta (extends Carta),
// então já tem cor, valor, getCor(), getValor() e mostrar().
// Efeito: o próximo jogador perde a vez.
// =====================================================================
public class CartaBloqueio extends Carta {

    // Construtor: recebe só a cor, porque o valor é sempre "Bloqueio".
    public CartaBloqueio(String cor) {
        // "super(...)" chama o construtor da classe mãe (Carta) para preencher cor e valor.
        super(cor, "Bloqueio");
    }

    // @Override avisa que este método SUBSTITUI o aplicarEfeito() que veio da classe Carta.
    @Override
    public void aplicarEfeito(Jogo jogo) {
        // Pede ao jogo para pular o próximo jogador (passos passa a valer 2).
        jogo.pularProximo();
    }
}
