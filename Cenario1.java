import java.util.Arrays;
import java.util.InputMismatchException;
import java.util.Scanner;

/**
 * 1) Crie uma classe Main que instancie um robô, peça ao usuário para determinar
 * a posição do alimento, e peça ao usuário para ficar movendo o robô até ele
 * encontrar o alimento – não esqueça de tratar a exceção.
 */
public class Cenario1 {

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        // 1. Instanciar Tabuleiro e Robô
        Tabuleiro tabuleiro = new Tabuleiro();
        Robo robo1 = new Robo("Vermelho");
        
        System.out.println("--- Cenário 1: Robô Único (Interativo) ---");
        
        // 2. Determinar a posição do alimento
        int alimentoX = Tabuleiro.obterCoordenadaValida(scanner, "Digite a coordenada X do alimento");
        int alimentoY = Tabuleiro.obterCoordenadaValida(scanner, "Digite a coordenada Y do alimento");
        tabuleiro.setAlimento(alimentoX, alimentoY);
        
        // Limpar o buffer após as entradas de int
        scanner.nextLine(); 

        // 3. Loop de Movimentação
        while (!robo1.encontrouAlimento(alimentoX, alimentoY)) {
            tabuleiro.imprimir(Arrays.asList(robo1));

            System.out.println("\nPosição Atual do Robô: (" + robo1.getX() + ", " + robo1.getY() + ")");
            System.out.println("Comandos: 'up', 'down', 'right', 'left', ou 1/2/3/4. Digite 'sair' para encerrar.");
            System.out.print("Digite o movimento: ");
            String entrada = scanner.nextLine().trim();

            if (entrada.equalsIgnoreCase("sair")) {
                break;
            }

            try {
                int oldX = robo1.getX();
                int oldY = robo1.getY();
                
                // Tenta mover pela String
                if (entrada.matches("[a-zA-Z]+")) {
                    robo1.mover(entrada);
                } 
                // Tenta mover pelo Inteiro
                else if (entrada.matches("\\d+")) {
                    int direcao = Integer.parseInt(entrada);
                    robo1.mover(direcao);
                } 
                // Comando inválido
                else {
                    System.out.println(Robo.ANSI_RED + "Comando não reconhecido. Use 'up', 'down', 'right', 'left' ou 1/2/3/4." + Robo.ANSI_RESET);
                    continue;
                }
                
                // Verifica a colisão (não aplicável ao cenário 1, mas mantém a estrutura de chamada)
                tabuleiro.verificarColisao(robo1, oldX, oldY);

                if (robo1.encontrouAlimento(alimentoX, alimentoY)) {
                    tabuleiro.imprimir(Arrays.asList(robo1));
                    System.out.println(Robo.ANSI_GREEN + "\n*** PARABÉNS! O Robô " + robo1.getCor() + " encontrou o alimento! ***" + Robo.ANSI_RESET);
                    break;
                }

                Tabuleiro.pausar(500); // Pausa para melhor visualização
                
            } catch (MovimentoInvalidoException e) {
                System.out.println(Robo.ANSI_RED + "ERRO: " + e.getMessage() + Robo.ANSI_RESET);
                // A posição do robô não é alterada e o loop continua
                Tabuleiro.pausar(500); 
            } catch (NumberFormatException e) {
                System.out.println(Robo.ANSI_RED + "Comando numérico inválido." + Robo.ANSI_RESET);
                Tabuleiro.pausar(500); 
            }
        }
        
        System.out.println("\n--- Fim do Cenário 1 ---");
        System.out.println("Total de Movimentos Válidos: " + robo1.getMovimentosValidos());
        System.out.println("Total de Movimentos Inválidos: " + robo1.getMovimentosInvalidos());

        scanner.close();
    }
}