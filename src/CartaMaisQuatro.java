// =====================================================================
// CartaMaisQuatro.java
// Representa o Coringa +4. Ela HERDA de Carta (extends Carta).
// Efeito: o próximo jogador compra quatro cartas e perde a vez,
// e quem jogou escolhe a cor que passa a valer.
// =====================================================================
public class CartaMaisQuatro extends Carta {

    // Construtor: não recebe nada, pois todo +4 é "Sem cor" e tem valor "Coringa +4".
    public CartaMaisQuatro() {
        // Chama o construtor da classe mãe (Carta) com a cor e o valor fixos.
        super("Sem cor", "Coringa +4");
    }

    // Sobrescreve o método da classe Carta com o efeito desta carta.
    @Override
    public void aplicarEfeito(Jogo jogo) {
        // 1) O próximo jogador recebe 4 cartas do baralho.
        jogo.comprarParaProximo(4);
        // 2) Esse mesmo jogador perde a vez (passos passa a valer 2).
        jogo.pularProximo();
        // 3) Quem jogou escolhe a nova cor.
        jogo.solicitarCor();
    }
}
