/**
 * a) Crie uma exceção chamada MovimentoInvalidoException que informe na mensagem
 * qual movimento foi inválido.
 */
public class MovimentoInvalidoException extends Exception {

    /**
     * Construtor que recebe e informa qual foi o movimento inválido.
     * @param movimento A string ou descrição do movimento que causou a exceção.
     */
    public MovimentoInvalidoException(String movimento) {
        super("Movimento inválido: '" + movimento + "'. O robô não pode entrar em coordenadas negativas.");
    }

    /**
     * Construtor para sobrecarga do método mover (inteiro).
     * @param movimento O inteiro (1-4) que representa o movimento que causou a exceção.
     */
    public MovimentoInvalidoException(int movimento) {
        super("Movimento inválido: " + movimento + ". O robô não pode entrar em coordenadas negativas.");
    }
}