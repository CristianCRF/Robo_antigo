import java.util.Arrays;
import java.util.List;
import java.util.Random;
import java.util.Scanner;

/**
 * 2) Crie outra classe Main que instancie dois robôs, peça ao usuário para entrar
 * com a posição do alimento, e faça os dois robôs se moverem randomicamente,
 * um de cada vez, até que um deles encontre o alimento. Ao final, mostre quem
 * achou o alimento e o número de movimentos válidos e inválidos de cada robô.
 */
public class Cenario2 {

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        Random rand = new Random();

        // 1. Instanciar Tabuleiro e Robôs
        Tabuleiro tabuleiro = new Tabuleiro();
        Robo roboA = new Robo("Vermelho");
        Robo roboB = new Robo("Azul");
        List<Robo> robos = Arrays.asList(roboA, roboB);
        
        System.out.println("--- Cenário 2: Dois Robôs (Random) ---");
        
        // 2. Determinar a posição do alimento
        int alimentoX = Tabuleiro.obterCoordenadaValida(scanner, "Digite a coordenada X do alimento");
        int alimentoY = Tabuleiro.obterCoordenadaValida(scanner, "Digite a coordenada Y do alimento");
        tabuleiro.setAlimento(alimentoX, alimentoY);
        
        System.out.println("\nIniciando simulação. Pressione Enter para continuar...");
        scanner.nextLine();

        // 3. Loop de Movimentação Aleatória
        Robo vencedor = null;
        int turno = 0;
        
        while (vencedor == null) {
            turno++;
            
            // Alterna entre os robôs
            Robo roboAtual = robos.get(turno % 2); 
            
            int oldX = roboAtual.getX();
            int oldY = roboAtual.getY();

            // Gera um movimento aleatório (1 a 4)
            int direcao = rand.nextInt(4) + 1; 

            try {
                // Tenta o movimento
                roboAtual.mover(direcao);
                
                // Verifica colisão (não aplicável neste cenário, mas segue o fluxo)
                tabuleiro.verificarColisao(roboAtual, oldX, oldY);

                // Imprime a cada movimento válido
                tabuleiro.imprimir(robos);
                
                // Verifica se encontrou o alimento APÓS o movimento/colisão
                if (roboAtual.encontrouAlimento(alimentoX, alimentoY)) {
                    vencedor = roboAtual;
                }
                
            } catch (MovimentoInvalidoException e) {
                // Movimento inválido: Apenas mostra o erro e continua o loop
                // System.out.println(Robo.ANSI_RED + "Robô " + roboAtual.getCor() + ": " + e.getMessage() + Robo.ANSI_RESET);
                // A contagem já é feita dentro do método mover.
            }

            if (vencedor != null) break;
            
            Tabuleiro.pausar(250); // Pausa para melhor visualização
        }

        // 4. Resultado
        System.out.println("\n--- Fim do Cenário 2 ---");
        System.out.println(vencedor.getCorANSI() + "O Robô VENCEDOR é o " + vencedor.getCor() + "!" + Robo.ANSI_RESET);
        System.out.println("Ele encontrou o alimento em (" + vencedor.getX() + ", " + vencedor.getY() + ").");
        System.out.println("------------------------------------");
        
        for (Robo r : robos) {
            System.out.println(r.getCorANSI() + "Robô " + r.getCor() + Robo.ANSI_RESET + ":");
            System.out.println("   -> Movimentos Válidos: " + r.getMovimentosValidos());
            System.out.println("   -> Movimentos Inválidos: " + r.getMovimentosInvalidos());
        }

        scanner.close();
    }
}