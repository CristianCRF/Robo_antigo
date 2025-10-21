import java.util.Random;

/**
 * 3) Crie uma subclasse RoboInteligente que sobrescreve o método mover de forma que
 * se robô fez um movimento inválido, garanta que o próximo movimento não será o
 * mesmo. Neste caso, se o robô fez um movimento inválido, ele realiza outros
 * movimentos até que seja feito um movimento válido.
 */
public class RoboInteligente extends Robo {
    private int ultimoMovimentoInvalido = 0; // 1="up", 2="down", 3="right", 4="left"

    public RoboInteligente(String cor) {
        super(cor);
    }

    /**
     * Sobrescreve o método mover (inteiro) para implementar a lógica inteligente.
     * O robô tenta se mover. Se for inválido, ele tenta outros movimentos (randomicamente)
     * até que um válido seja encontrado, garantindo que o próximo movimento não seja
     * igual ao último inválido.
     * @param direcao O código do movimento (1 a 4).
     */
    @Override
    public void mover(int direcao) {
        if (explodiu) return;

        int tentativa = direcao;
        Random rand = new Random();

        // Loop para garantir um movimento válido, evitando o último movimento inválido
        do {
            if (tentativa == ultimoMovimentoInvalido) {
                // Se a direção inicial for o último inválido, escolhe uma nova aleatoriamente
                do {
                    tentativa = rand.nextInt(4) + 1; // Gera 1, 2, 3 ou 4
                } while (tentativa == ultimoMovimentoInvalido);
            }

            try {
                // Tenta o movimento usando o método da superclasse
                super.mover(tentativa);

                // Se não lançou exceção, o movimento foi válido.
                ultimoMovimentoInvalido = 0; // Reseta o último inválido
                break; // Sai do loop
            } catch (MovimentoInvalidoException e) {
                // O movimento foi inválido.
                // A contagem de movimentos inválidos já foi feita no super.mover()
                // System.out.println("Robô Inteligente (" + cor + ") tentou " + tentativa + ", mas foi inválido. Tentando novamente.");
                
                ultimoMovimentoInvalido = tentativa;
                
                // Escolhe um novo movimento randomicamente, garantindo que não seja o último inválido.
                do {
                    tentativa = rand.nextInt(4) + 1; // Gera 1, 2, 3 ou 4
                } while (tentativa == ultimoMovimentoInvalido);
            }
            
        // O loop continua até que um movimento válido seja feito (o break acima).
        } while (true); 
    }
}