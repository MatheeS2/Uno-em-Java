// =====================================================================
// Jogo.java
// É o "juiz" da partida. Controla a movimentação das cartas (baralho ->
// mãos -> pilha de jogo) e também, na Parte 2: os 4 jogadores, de quem é
// a vez, o sentido, a cor que está valendo, os efeitos das cartas
// especiais, a vez dos NPCs e o fim da partida.
// =====================================================================
public class Jogo {

    // O baralho, que guarda as cartas disponíveis para compra.
    private Baralho baralho;

    // A pilha de jogo, que guarda as cartas já jogadas.
    private Pilha pilhaJogo;

    // Vetor com os 4 jogadores: índice 0 = humano; 1, 2 e 3 = NPCs.
    // (Os atributos mao e quantidadeMao da Parte 1 saíram daqui e foram para Jogador.)
    private Jogador[] jogadores;

    // Índice (0 a 3) de quem está na vez.
    private int jogadorAtual;

    // Sentido da partida: 1 = avança (0, 1, 2, 3...) e -1 = volta (0, 3, 2, 1...).
    private int sentido;

    // Cor que vale para a próxima jogada. Depois de um coringa, guarda a cor escolhida.
    private String corAtual;

    // Quantos jogadores a vez anda: 1 normalmente, 2 quando o próximo perde a vez.
    private int passos;

    // true enquanto o humano precisa clicar em uma cor depois de jogar um coringa.
    private boolean aguardandoCor;

    // true quando a partida terminou (alguém ficou sem cartas).
    private boolean encerrado;

    // Texto que a Tela mostra: jogadas feitas, avisos e o vencedor.
    // Cada jogada fica em uma linha separada por "\n".
    private String mensagem;

    // Construtor: prepara tudo para começar a partida.
    public Jogo() {
        // Cria o baralho (o construtor de Baralho já monta as 108 cartas).
        baralho = new Baralho();
        // Embaralha as cartas.
        baralho.embaralhar();
        // Cria a pilha de jogo, ainda vazia.
        pilhaJogo = new Pilha();

        // Cria o vetor com espaço para 4 jogadores.
        jogadores = new Jogador[4];
        // Jogador 0: o humano (false = não é NPC).
        jogadores[0] = new Jogador("Você", false);
        // Jogadores 1, 2 e 3: controlados pelo computador (true = é NPC).
        jogadores[1] = new Jogador("NPC 1", true);
        jogadores[2] = new Jogador("NPC 2", true);
        jogadores[3] = new Jogador("NPC 3", true);

        // Distribui 7 cartas para cada jogador, uma de cada vez, como numa mesa de verdade.
        // O for de fora conta as 7 rodadas de distribuição.
        for (int rodada = 0; rodada < 7; rodada++) {
            // O for de dentro passa pelos 4 jogadores.
            for (int j = 0; j < jogadores.length; j++) {
                // Tira uma carta do baralho e coloca na mão do jogador j.
                jogadores[j].adicionarCarta(baralho.comprar());
            } // fim do for dos jogadores
        } // fim do for das rodadas

        // ---------- Carta inicial: precisa ser um NÚMERO ----------
        // Vetor temporário para guardar as especiais que saírem antes de achar um número.
        Carta[] separadas = new Carta[108];
        // Quantas cartas foram separadas até agora.
        int quantidadeSeparadas = 0;
        // Tira a primeira carta do baralho.
        Carta inicial = baralho.comprar();
        // Enquanto a carta tirada NÃO for numérica, separa ela e tira outra.
        while (!ehCartaNumerica(inicial)) {
            // Guarda a especial no vetor temporário (ela não pode se perder).
            separadas[quantidadeSeparadas] = inicial;
            // Agora há uma separada a mais.
            quantidadeSeparadas++;
            // Tenta a próxima carta do baralho.
            inicial = baralho.comprar();
        } // fim do while
        // Achou um número: ele começa a pilha de jogo.
        pilhaJogo.empilhar(inicial);
        // Devolve ao baralho todas as especiais separadas (sem criar cartas novas).
        for (int i = 0; i < quantidadeSeparadas; i++) {
            // receberCarta coloca a MESMA carta de volta no baralho.
            baralho.receberCarta(separadas[i]);
        } // fim do for
        // Embaralha de novo, para as especiais devolvidas não ficarem todas no fim.
        baralho.embaralhar();
        // Resultado: 79 no baralho + 28 nas mãos (4 x 7) + 1 na pilha = 108 cartas.

        // Estado inicial da partida, como pede o guia.
        jogadorAtual = 0;               // O humano começa.
        sentido = 1;                    // Sentido normal (0 -> 1 -> 2 -> 3).
        passos = 1;                     // Ninguém está sendo pulado.
        corAtual = inicial.getCor();    // A cor que vale é a da carta inicial.
        aguardandoCor = false;          // Ninguém precisa escolher cor agora.
        encerrado = false;              // A partida acabou de começar.
        mensagem = "Partida iniciada! Você começa.";
    }

    // Confere se a carta é numérica olhando o primeiro caractere do valor.
    // "7" começa com um dígito; "Bloqueio", "+2" e "Coringa" não começam.
    private boolean ehCartaNumerica(Carta carta) {
        // charAt(0) pega o primeiro caractere; Character.isDigit diz se ele é de 0 a 9.
        return Character.isDigit(carta.getValor().charAt(0));
    }

    // ============================ AÇÕES ============================

    // Compra UMA carta para o jogador da vez e passa a vez (regra deste trabalho:
    // quem compra não joga na mesma vez).
    public void comprar() {
        // Partida encerrada: nenhuma ação é permitida.
        if (encerrado) {
            mensagem = "A partida já terminou.";
            return;
        } // fim do if
        // Coringa pendente: primeiro o humano precisa escolher a cor.
        if (aguardandoCor) {
            mensagem = "Escolha uma cor antes de continuar.";
            return;
        } // fim do if

        // Pega o jogador que está na vez.
        Jogador jogador = jogadores[jogadorAtual];
        // Quando é o humano que age, começa uma rodada nova de mensagens.
        if (!jogador.isNpc()) {
            mensagem = "";
        } // fim do if
        // Toda ação começa com passos = 1 (ninguém pulado).
        passos = 1;

        // Se o baralho acabou, tenta repor com as cartas jogadas.
        if (baralho.getQuantidade() == 0) {
            reporBaralho();
        } // fim do if
        // Tira uma carta do baralho (vem null se não houver nenhuma).
        Carta carta = baralho.comprar();

        // Não tinha carta nem depois de repor: avisa e só passa a vez.
        if (carta == null) {
            novaLinha("Não há cartas para comprar. " + jogador.getNome() + " passou a vez.");
        } else {
            // Coloca a carta comprada na mão do jogador da vez.
            jogador.adicionarCarta(carta);
            // O humano vê qual carta comprou; a carta do NPC fica em segredo.
            if (jogador.isNpc()) {
                novaLinha(jogador.getNome() + " comprou uma carta e passou a vez.");
            } else {
                novaLinha("Você comprou " + carta.mostrar() + " e passou a vez.");
            } // fim do if/else
        } // fim do if/else

        // Comprar sempre encerra a vez.
        passarVez();
    }

    // Joga a carta da posição "indice" da mão do jogador da vez.
    public void jogar(int indice) {
        // Partida encerrada: nenhuma ação é permitida.
        if (encerrado) {
            mensagem = "A partida já terminou.";
            return;
        } // fim do if
        // Coringa pendente: primeiro o humano precisa escolher a cor.
        if (aguardandoCor) {
            mensagem = "Escolha uma cor antes de continuar.";
            return;
        } // fim do if

        // Pega o jogador da vez e a carta que ele quer jogar (ainda sem tirar da mão).
        Jogador jogador = jogadores[jogadorAtual];
        Carta carta = jogador.getCarta(indice);
        // Índice inválido: não existe carta ali, então não faz nada.
        if (carta == null) {
            return;
        } // fim do if
        // Quando é o humano que age, começa uma rodada nova de mensagens.
        if (!jogador.isNpc()) {
            mensagem = "";
        } // fim do if

        // VALIDA ANTES DE REMOVER: se não pode jogar, só avisa.
        // A mão não muda e a vez não passa.
        if (!podeJogar(jogador, carta)) {
            mensagem = "Jogada inválida! Use a cor " + corAtual
                    + " ou o mesmo número/símbolo do topo.";
            return;
        } // fim do if

        // Jogada válida: começa com passos = 1.
        passos = 1;
        // Tira a carta da mão (o Jogador já fecha o espaço no vetor).
        jogador.removerCarta(indice);
        // Coloca a carta no topo da pilha de jogo.
        pilhaJogo.empilhar(carta);
        // Se a carta tem cor, ela passa a ser a cor atual. Coringas ("Sem cor") não mudam aqui:
        // a cor deles é escolhida depois, em solicitarCor().
        if (!carta.getCor().equals("Sem cor")) {
            corAtual = carta.getCor();
        } // fim do if
        // Nome da carta para a mensagem, ex.: "Azul +2". Nos coringas mostramos só o valor,
        // porque "Sem cor Coringa" fica estranho de ler.
        String nomeCarta = carta.mostrar();
        if (carta.getCor().equals("Sem cor")) {
            nomeCarta = carta.getValor();
        } // fim do if
        // Registra a jogada na mensagem, ex.: "NPC 2 jogou Azul +2."
        novaLinha(jogador.getNome() + " jogou " + nomeCarta + ".");

        // POLIMORFISMO: o Jogo não sabe (nem precisa saber) qual é o tipo da carta.
        // Cada classe executa o SEU aplicarEfeito: a Carta numérica não faz nada,
        // a CartaBloqueio pula, a CartaInverter inverte, e assim por diante.
        // "this" é este próprio objeto Jogo, que a carta usa para chamar os métodos.
        carta.aplicarEfeito(this);

        // Termina a jogada: verifica vitória e passa a vez (se não faltar escolher cor).
        finalizarJogada();
    }

    // Recebe a cor clicada pelo humano depois de jogar um coringa.
    public void escolherCor(String cor) {
        // Só aceita se realmente houver uma escolha pendente.
        if (!aguardandoCor) {
            return;
        } // fim do if
        // Só aceita uma das quatro cores do jogo.
        if (!cor.equals("Vermelho") && !cor.equals("Amarelo")
                && !cor.equals("Verde") && !cor.equals("Azul")) {
            return;
        } // fim do if
        // A cor escolhida passa a valer (a carta coringa continua "Sem cor").
        corAtual = cor;
        // A escolha foi feita: libera o jogo.
        aguardandoCor = false;
        // Registra a escolha na mensagem.
        complementar("Você escolheu " + cor + ".");
        // Agora sim a jogada termina (vitória ou passar a vez).
        finalizarJogada();
    }

    // ======================== REGRAS (VALIDAÇÃO) ========================

    // Diz se o jogador pode jogar esta carta agora. NÃO altera nada.
    // É usado tanto para o humano quanto para os NPCs.
    public boolean podeJogar(Jogador jogador, Carta carta) {
        // Sem carta, não tem jogada.
        if (carta == null) {
            return false;
        } // fim do if
        // Coringa comum: pode ser jogado sobre qualquer carta.
        if (carta.getValor().equals("Coringa")) {
            return true;
        } // fim do if
        // Coringa +4: só vale se o jogador NÃO tiver nenhuma carta da cor atual.
        if (carta.getValor().equals("Coringa +4")) {
            // Percorre a mão inteira (a carta ainda não foi removida).
            for (int i = 0; i < jogador.getQuantidadeMao(); i++) {
                // Achou uma carta da cor atual: o +4 não pode ser jogado.
                if (jogador.getCarta(i).getCor().equals(corAtual)) {
                    return false;
                } // fim do if
            } // fim do for
            // Não achou nenhuma da cor atual: o +4 é válido.
            return true;
        } // fim do if
        // Carta colorida com a mesma cor que está valendo: válida.
        // (Usamos corAtual, e não a cor do topo, por causa dos coringas.)
        if (carta.getCor().equals(corAtual)) {
            return true;
        } // fim do if
        // Carta colorida com o mesmo número ou símbolo do topo: válida.
        Carta topo = getTopoJogo();
        if (topo != null && carta.getValor().equals(topo.getValor())) {
            return true;
        } // fim do if
        // Não combinou em nada: jogada inválida.
        return false;
    }

    // =================== MÉTODOS USADOS PELOS EFEITOS ===================

    // Entrega "quantidade" cartas ao jogador indicado, SEM mudar a vez.
    // Se o baralho acabar no meio, tenta repor; se mesmo assim faltar, entrega só o que tiver.
    public void comprarCartas(int indiceJogador, int quantidade) {
        // Repete uma vez para cada carta a entregar.
        for (int i = 0; i < quantidade; i++) {
            // Baralho vazio: tenta repor com as cartas jogadas.
            if (baralho.getQuantidade() == 0) {
                reporBaralho();
            } // fim do if
            // Tira uma carta do baralho.
            Carta carta = baralho.comprar();
            // Se não veio carta, não há mais o que entregar: sai do for.
            if (carta == null) {
                break;
            } // fim do if
            // Coloca a carta na mão do jogador indicado.
            jogadores[indiceJogador].adicionarCarta(carta);
        } // fim do for
    }

    // Faz o PRÓXIMO jogador comprar cartas (usado pelo +2 e pelo +4).
    // A vez continua com quem jogou; ela só passa no finalizarJogada().
    public void comprarParaProximo(int quantidade) {
        // Descobre quem é o próximo, sem mudar jogadorAtual.
        int proximo = proximoJogador();
        // Entrega as cartas para ele.
        comprarCartas(proximo, quantidade);
        // Registra na mensagem, ex.: "NPC 1 compra 2 cartas."
        complementar(jogadores[proximo].getNome() + " compra " + quantidade + " cartas.");
    }

    // Faz o próximo jogador perder a vez (usado por Bloqueio, +2 e +4).
    public void pularProximo() {
        // A vez vai andar 2 posições em vez de 1. Ela NÃO muda agora:
        // isso só acontece no passarVez().
        passos = 2;
        // Registra na mensagem quem foi pulado.
        complementar(jogadores[proximoJogador()].getNome() + " perde a vez.");
    }

    // Troca o sentido da partida (usado pela carta Inverter).
    public void inverterSentido() {
        // Multiplicar por -1 troca o sinal: 1 vira -1 e -1 vira 1.
        sentido = sentido * -1;
        // Registra na mensagem.
        complementar("O sentido foi invertido.");
    }

    // Pede a escolha de uma cor (usado pelo Coringa e pelo Coringa +4).
    public void solicitarCor() {
        // Pega o jogador que acabou de jogar o coringa.
        Jogador jogador = jogadores[jogadorAtual];
        // NPC: escolhe na hora, sem esperar ninguém.
        if (jogador.isNpc()) {
            // O próprio NPC decide a cor (veja Jogador.escolherCor()).
            corAtual = jogador.escolherCor();
            // Registra a cor escolhida.
            complementar(jogador.getNome() + " escolheu " + corAtual + ".");
        } else {
            // Humano: só marca que a escolha está pendente. NÃO fica num laço esperando:
            // o controle volta para a Tela, que mostra os botões de cor.
            aguardandoCor = true;
            // Avisa o jogador.
            complementar("Escolha uma cor!");
        } // fim do if/else
    }

    // ===================== TURNOS E FIM DA PARTIDA =====================

    // Termina uma jogada: verifica se alguém venceu e, se não, passa a vez.
    public void finalizarJogada() {
        // Ainda falta o humano escolher a cor: a jogada não terminou.
        if (aguardandoCor) {
            return;
        } // fim do if
        // Os efeitos já foram aplicados: agora verifica a vitória.
        verificarVitoria();
        // Se a partida continua, a vez passa para o próximo.
        if (!encerrado) {
            passarVez();
        } // fim do if
    }

    // Devolve o índice do próximo jogador no sentido atual, SEM mudar jogadorAtual.
    public int proximoJogador() {
        // Anda uma posição no sentido atual (+1 ou -1).
        int proximo = jogadorAtual + sentido;
        // Depois do 3 vem o 0 (a mesa é uma roda).
        if (proximo > 3) {
            proximo = 0;
        } // fim do if
        // Antes do 0 vem o 3.
        if (proximo < 0) {
            proximo = 3;
        } // fim do if
        // Devolve o índice calculado.
        return proximo;
    }

    // Passa a vez: anda "passos" posições (1 normal, 2 se alguém foi pulado).
    public void passarVez() {
        // Repete o avanço uma vez para cada passo.
        for (int i = 0; i < passos; i++) {
            // proximoJogador() já cuida do sentido e da volta 3 -> 0 / 0 -> 3.
            jogadorAtual = proximoJogador();
        } // fim do for
        // Volta ao normal para a próxima jogada.
        passos = 1;
    }

    // Faz o NPC da vez jogar: a primeira carta válida; se não houver, compra.
    public void executarTurnoNPC() {
        // Segurança: não age se a partida acabou ou se há cor pendente.
        if (encerrado || aguardandoCor) {
            return;
        } // fim do if
        // Pega o jogador da vez.
        Jogador npc = jogadores[jogadorAtual];
        // Segurança: este método é só para NPCs.
        if (!npc.isNpc()) {
            return;
        } // fim do if
        // Procura a primeira carta válida da mão do NPC.
        int indice = npc.primeiraCartaValida(this);
        // Achou (índice 0 ou maior): joga essa carta.
        if (indice >= 0) {
            jogar(indice);
        } else {
            // Não achou (-1): compra uma carta, o que já encerra a vez.
            comprar();
        } // fim do if/else
    }

    // Executa os turnos dos NPCs, um depois do outro, até chegar a vez do
    // humano ou até a partida terminar. A Tela chama este método.
    public void executarNPCs() {
        // Enquanto a partida continua E quem está na vez é um NPC...
        while (!encerrado && jogadores[jogadorAtual].isNpc()) {
            // ...ele faz a sua jogada.
            executarTurnoNPC();
        } // fim do while
    }

    // Verifica se o jogador da vez ficou sem cartas. Se sim, a partida acaba.
    public void verificarVitoria() {
        // Pega quem acabou de jogar.
        Jogador jogador = jogadores[jogadorAtual];
        // Mão vazia = vitória.
        if (jogador.getQuantidadeMao() == 0) {
            // Marca que a partida terminou: nenhuma ação será mais aceita.
            encerrado = true;
            // Mensagem diferente para o humano e para um NPC.
            if (jogador.isNpc()) {
                novaLinha("FIM DE JOGO! O vencedor é " + jogador.getNome() + ".");
            } else {
                novaLinha("FIM DE JOGO! Você venceu a partida!");
            } // fim do if/else
        } // fim do if
    }

    // Repõe o baralho com as cartas da pilha de jogo, mantendo a carta do topo.
    public void reporBaralho() {
        // Tira e guarda a carta do topo (ela precisa continuar na mesa).
        Carta topo = pilhaJogo.desempilhar();
        // Pilha vazia: não há o que repor.
        if (topo == null) {
            return;
        } // fim do if
        // Passa todas as outras cartas da pilha para o baralho, uma por uma.
        while (pilhaJogo.getQuantidade() > 0) {
            // desempilhar() tira a carta da pilha; receberCarta() coloca no baralho.
            baralho.receberCarta(pilhaJogo.desempilhar());
        } // fim do while
        // Devolve o topo para a pilha (a mesa continua mostrando a mesma carta).
        pilhaJogo.empilhar(topo);
        // Embaralha as cartas reaproveitadas.
        baralho.embaralhar();
        // corAtual não muda: a cor que estava valendo continua valendo.
        novaLinha("O baralho acabou e foi reposto com as cartas jogadas.");
    }

    // ===================== MENSAGENS (uso interno) =====================

    // Começa uma linha nova na mensagem (cada jogada fica numa linha).
    private void novaLinha(String texto) {
        // Se a mensagem estiver vazia, o texto entra sozinho.
        if (mensagem.equals("")) {
            mensagem = texto;
        } else {
            // Senão, pula uma linha ("\n") e acrescenta o texto.
            mensagem = mensagem + "\n" + texto;
        } // fim do if/else
    }

    // Acrescenta um texto na MESMA linha (ex.: o efeito logo depois da jogada).
    private void complementar(String texto) {
        // Junta com um espaço no final da mensagem atual.
        mensagem = mensagem + " " + texto;
    }

    // ============================= GETTERS =============================

    // Devolve a carta da posição informada da mão do HUMANO (jogador 0).
    public Carta getCartaMao(int indice) {
        // Pede ao jogador 0 a carta daquela posição.
        return jogadores[0].getCarta(indice);
    }

    // Devolve a carta do topo da pilha de jogo (sem retirá-la).
    public Carta getTopoJogo() {
        // Pede à pilha a carta do topo.
        return pilhaJogo.verTopo();
    }

    // Devolve a quantidade de cartas na mão do HUMANO (jogador 0).
    public int getQuantidadeMao() {
        // Pede ao jogador 0 o seu contador.
        return jogadores[0].getQuantidadeMao();
    }

    // Devolve a quantidade de cartas disponíveis no baralho.
    public int getQuantidadeBaralho() {
        // Pede ao baralho o seu contador.
        return baralho.getQuantidade();
    }

    // Devolve o jogador da posição informada (0 a 3).
    public Jogador getJogador(int indice) {
        // Retorna o objeto do vetor.
        return jogadores[indice];
    }

    // Devolve o índice de quem está na vez.
    public int getJogadorAtual() {
        // Retorna o atributo jogadorAtual.
        return jogadorAtual;
    }

    // Devolve o sentido atual (1 ou -1).
    public int getSentido() {
        // Retorna o atributo sentido.
        return sentido;
    }

    // Devolve a cor que está valendo.
    public String getCorAtual() {
        // Retorna o atributo corAtual.
        return corAtual;
    }

    // Devolve a mensagem que a Tela deve mostrar.
    public String getMensagem() {
        // Retorna o atributo mensagem.
        return mensagem;
    }

    // Informa se a partida terminou.
    public boolean isEncerrado() {
        // Retorna o atributo encerrado (true = acabou).
        return encerrado;
    }

    // Informa se o humano precisa escolher uma cor.
    public boolean isAguardandoCor() {
        // Retorna o atributo aguardandoCor (true = falta escolher).
        return aguardandoCor;
    }
}
