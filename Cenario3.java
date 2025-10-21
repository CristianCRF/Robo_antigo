import java.util.Arrays;
import java.util.List;
import java.util.Random;
import java.util.Scanner;

/**
 * 3) Crie uma classe Main que instancie um robô normal e outro inteligente,
 * peça ao usuário para entrar com a posição do alimento, e faça os dois robôs
 * se moverem randomicamente, um de cada vez, até que ambos encontrem o alimento.
 * Ao final, mostre o número de movimentos que cada robô fez para encontrar o alimento.
 */
public class Cenario3 {

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        Random rand = new Random();

        // 1. Instanciar Tabuleiro e Robôs
        Tabuleiro tabuleiro = new Tabuleiro();
        Robo roboNormal = new Robo("Vermelho");
        RoboInteligente roboInteligente = new RoboInteligente("Azul");
        List<Robo> robos = Arrays.asList(roboNormal, roboInteligente);
        
        System.out.println("--- Cenário 3: Normal vs. Inteligente ---");
        
        // 2. Determinar a posição do alimento
        int alimentoX = Tabuleiro.obterCoordenadaValida(scanner, "Digite a coordenada X do alimento");
        int alimentoY = Tabuleiro.obterCoordenadaValida(scanner, "Digite a coordenada Y do alimento");
        tabuleiro.setAlimento(alimentoX, alimentoY);
        
        System.out.println("\nIniciando simulação. Pressione Enter para continuar...");
        scanner.nextLine();

        // 3. Loop de Movimentação Aleatória
        boolean rNaoAchou = true;
        boolean iNaoAchou = true;
        int turno = 0;
        
        while (rNaoAchou || iNaoAchou) {
            turno++;
            Robo roboAtual = robos.get(turno % 2); // Alterna entre os robôs
            
            // Só move se ainda não encontrou o alimento
            if ((roboAtual == roboNormal && rNaoAchou) || (roboAtual == roboInteligente && iNaoAchou)) {
                
                int oldX = roboAtual.getX();
                int oldY = roboAtual.getY();
                int direcao = rand.nextInt(4) + 1; // 1 a 4
                
                // O RoboInteligente tem seu próprio método mover que garante o sucesso.
                if (roboAtual instanceof RoboInteligente) {
                    ((RoboInteligente) roboAtual).mover(direcao); // O RoboInteligente trata a exceção internamente
                } 
                // O RoboNormal deve tratar a exceção
                else {
                    try {
                        roboAtual.mover(direcao);
                    } catch (MovimentoInvalidoException e) {
                        // System.out.println(Robo.ANSI_RED + "Robô Normal: " + e.getMessage() + Robo.ANSI_RESET);
                        // A contagem de inválidos já é feita dentro do método mover
                    }
                }
                
                // Verifica colisão (não aplicável neste cenário, mas segue o fluxo)
                tabuleiro.verificarColisao(roboAtual, oldX, oldY);

                // Imprime a cada movimento
                tabuleiro.imprimir(robos);

                // Verifica se encontrou o alimento APÓS o movimento/colisão
                if (roboAtual.encontrouAlimento(alimentoX, alimentoY)) {
                    if (roboAtual == roboNormal) {
                        rNaoAchou = false;
                        System.out.println(Robo.ANSI_GREEN + "Robô NORMAL encontrou o alimento!" + Robo.ANSI_RESET);
                    } else if (roboAtual == roboInteligente) {
                        iNaoAchou = false;
                        System.out.println(Robo.ANSI_GREEN + "Robô INTELIGENTE encontrou o alimento!" + Robo.ANSI_RESET);
                    }
                }
            }

            Tabuleiro.pausar(250); // Pausa
        }

        // 4. Resultado
        System.out.println("\n--- Fim do Cenário 3 ---");
        
        int totalMovR = roboNormal.getMovimentosValidos() + roboNormal.getMovimentosInvalidos();
        int totalMovI = roboInteligente.getMovimentosValidos() + roboInteligente.getMovimentosInvalidos();
        
        System.out.println(roboNormal.getCorANSI() + "Robô Normal (" + roboNormal.getCor() + ") Total de Tentativas (V+I): " + totalMovR + Robo.ANSI_RESET);
        System.out.println(roboInteligente.getCorANSI() + "Robô Inteligente (" + roboInteligente.getCor() + ") Total de Tentativas (V+I): " + totalMovI + Robo.ANSI_RESET);
        
        if (totalMovR < totalMovI) {
            System.out.println(Robo.ANSI_YELLOW + "O Robô Normal foi o mais eficiente (menor número de tentativas)." + Robo.ANSI_RESET);
        } else if (totalMovI < totalMovR) {
            System.out.println(Robo.ANSI_YELLOW + "O Robô Inteligente foi o mais eficiente (menor número de tentativas)." + Robo.ANSI_RESET);
        } else {
            System.out.println(Robo.ANSI_YELLOW + "Ambos empataram em número de tentativas." + Robo.ANSI_RESET);
        }
        
        scanner.close();
    }
}