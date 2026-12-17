import java.io.*;
import java.net.*;

public class CalcolatriceServer {

    private static final int PORTA = 8804;

    public static void main(String[] args) {

        try (ServerSocket serverSocket = new ServerSocket(PORTA)) {

            System.out.println("Server avviato sulla porta " + PORTA);

            while (true) {

                Socket client = serverSocket.accept();

                System.out.println("Client connesso!");

                try (
                    BufferedReader in = new BufferedReader(
                        new InputStreamReader(client.getInputStream())
                    );
                    PrintWriter out = new PrintWriter(
                        client.getOutputStream(), true
                    )
                ) {

                    String richiesta = in.readLine();

                    if (richiesta != null) {

                        try {
                            double risultato = calcolaRichiesta(richiesta);

                            out.println("Risultato: " + risultato);

                        } catch (Exception e) {
                            out.println("ERRORE: " + e.getMessage());
                        }
                    }

                } finally {
                    client.close();
                    System.out.println("Client disconnesso.");
                }
            }

        } catch (IOException e) {
            System.out.println("Errore server: " + e.getMessage());
        }
    }

    private static double calcolaRichiesta(String richiesta) {

        String[] parti = richiesta.trim().split("\\s+");

        if (parti.length != 3) {
            throw new IllegalArgumentException("Formato non valido");
        }

        double num1 = Double.parseDouble(parti[0]);

        String operazione = parti[1];

        double num2 = Double.parseDouble(parti[2]);

        if (!Double.isFinite(num1) || !Double.isFinite(num2)) {
            throw new IllegalArgumentException(
                "Sono ammessi soltanto numeri finiti"
            );
        }

        return calcola(num1, operazione, num2);
    }

    private static double calcola(
        double num1, String operazione, double num2
    ) {

        switch (operazione) {

            case "+":
                return num1 + num2;

            case "-":
                return num1 - num2;

            case "*":
                return num1 * num2;

            case "/":
                if (num2 == 0) {
                    throw new ArithmeticException("Divisione per zero");
                }
                return num1 / num2;

            default:
                throw new IllegalArgumentException(
                    "Operazione non supportata"
                );
        }
    }
}

