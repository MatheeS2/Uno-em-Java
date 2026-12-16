// =====================================================================
// Carta.java
// Representa UMA carta do Uno, guardando a cor dela e o seu número ou
// símbolo. Na Parte 2 ela também é a CLASSE MÃE das cartas especiais:
// CartaBloqueio, CartaInverter, CartaMaisDois, CartaCoringa e
// CartaMaisQuatro herdam dela (usam "extends Carta").
// As cartas numéricas (0 a 9) continuam sendo objetos de Carta mesmo.
// =====================================================================
public class Carta {

    // Guarda a cor da carta: "Vermelho", "Amarelo", "Verde", "Azul" ou "Sem cor".
    // É private: só a própria classe Carta pode mexer diretamente nesse atributo.
    // As classes filhas também NÃO acessam direto: elas usam getCor().
    private String cor;

    // Guarda o número ou o símbolo da carta, como "7", "Bloqueio", "+2" ou "Coringa".
    private String valor;

    // Construtor: executa quando alguém faz "new Carta(...)". Recebe a cor e o valor.
    // As classes filhas chamam este mesmo construtor usando "super(cor, valor)".
    public Carta(String cor, String valor) {
        // "this.cor" é o atributo da carta; "cor" (sem this) é o parâmetro recebido.
        this.cor = cor;
        // Mesma ideia: guarda o valor recebido dentro do atributo da carta.
        this.valor = valor;
    }

    // Devolve a cor da carta para quem precisar (ex.: a Tela, para escolher a imagem).
    public String getCor() {
        // Retorna o conteúdo do atributo cor.
        return cor;
    }

    // Devolve o número ou símbolo da carta (ex.: o Jogo usa para validar a jogada).
    public String getValor() {
        // Retorna o conteúdo do atributo valor.
        return valor;
    }

    // Monta um texto com a cor e o valor juntos, ex.: "Vermelho 7".
    // É usado para mostrar a carta do topo e as mensagens da partida.
    public String mostrar() {
        // Concatena (junta) a cor, um espaço e o valor em uma única String.
        return cor + " " + valor;
    }

    // NOVO NA PARTE 2: aplica o efeito da carta no jogo.
    // Nas cartas numéricas NÃO acontece nada, por isso o corpo fica vazio.
    // As classes filhas SOBRESCREVEM (@Override) este método com o seu próprio efeito.
    // O parâmetro "jogo" é o objeto Jogo da partida, para a carta poder chamar os métodos dele.
    public void aplicarEfeito(Jogo jogo) {
        // Carta numérica: nenhum efeito especial. (Corpo vazio de propósito.)
    }
}
