// =====================================================================
// CartaInverter.java
// Representa a carta Inverter. Ela HERDA de Carta (extends Carta).
// Efeito: troca o sentido da partida (horário <-> anti-horário).
// =====================================================================
public class CartaInverter extends Carta {

    // Construtor: recebe só a cor, porque o valor é sempre "Inverter".
    public CartaInverter(String cor) {
        // Chama o construtor da classe mãe (Carta) para preencher cor e valor.
        super(cor, "Inverter");
    }

    // Sobrescreve o método da classe Carta com o efeito desta carta.
    @Override
    public void aplicarEfeito(Jogo jogo) {
        // Pede ao jogo para trocar o sentido (1 vira -1, e -1 vira 1).
        jogo.inverterSentido();
    }
}
