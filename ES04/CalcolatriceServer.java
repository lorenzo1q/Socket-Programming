import java.io.*;
import java.net.*;

public class CalcolatriceServer {
    private static final int PORTA = 8804;
    private static int operazioniEseguite = 0;  // conta i calcoli riusciti
    private static boolean attivo = true;       // diventa false quando arriva "quit": il server si ferma

    public static void main(String[] args) throws IOException {
        // il try chiude da solo il ServerSocket alla fine
        try (ServerSocket serverSocket = new ServerSocket(PORTA)) {
            System.out.println("Server avviato sulla porta " + PORTA);

            while (attivo) { // continua finché nessuno scrive "quit"
                try {
                    Socket client = serverSocket.accept(); // aspetta finché un client si collega
                    client.setSoTimeout(60000);            // se il client sta zitto 60 secondi, la lettura va in errore
                    new Thread(() -> {                     // un thread per ogni client: più client insieme
                        try (client) {                     // chiude da solo il socket quando ha finito
                            handleRequest(client);
                        } catch (IOException e) {
                            System.err.println("Errore richiesta: " + e.getMessage());
                        }
                    }).start();                            // fa partire il thread
                } catch (IOException e) {
                    System.err.println("Errore accept: " + e.getMessage());
                }
            }
        }
        System.out.println("Server fermato correttamente. Operazioni eseguite: " + operazioniEseguite);
    }

    private static void handleRequest(Socket client) throws IOException {
        BufferedReader br = new BufferedReader(new InputStreamReader(client.getInputStream())); // per leggere una riga alla volta
        PrintWriter out = new PrintWriter(client.getOutputStream(), true); // true = invia subito ogni riga

        String riga;
        while ((riga = br.readLine()) != null) { // legge finché il client si scollega (null)
            riga = riga.trim();

            if (riga.equalsIgnoreCase("quit")) { // accetta quit, QUIT, Quit...
                attivo = false;                  // dice al server principale di fermarsi
                out.println("Server in chiusura");
                return;
            }

            String[] parti = riga.split("\\s+"); // divide la riga negli spazi
            if (parti.length != 3) {             // servono 3 pezzi: numero, operatore, numero
                out.println("ERRORE: Formato non valido");
                continue;                        // torna a leggere la riga successiva
            }

            try {
                double num1 = Double.parseDouble(parti[0]); // se non è un numero lancia NumberFormatException
                double num2 = Double.parseDouble(parti[2]);

                // parseDouble accetta anche "NaN" e "Infinity": li blocchiamo noi
                if (!Double.isFinite(num1) || !Double.isFinite(num2)) {
                    out.println("ERRORE: Sono ammessi soltanto numeri finiti");
                    continue;
                }

                out.println("RISULTATO: " + calcola(num1, parti[1], num2));

            } catch (NumberFormatException e) {
                out.println("ERRORE: Numero non valido");
            } catch (ArithmeticException | IllegalArgumentException e) {
                out.println("ERRORE: " + e.getMessage()); // scrive il messaggio scelto in calcola()
            }
        }
    }

    private static double calcola(double num1, String operazione, double num2) {
        double risultato;
        switch (operazione) {
            case "+": risultato = num1 + num2; break;
            case "-": risultato = num1 - num2; break;
            case "*": risultato = num1 * num2; break;
            case "/":
                // con i double dividere per 0 non dà errore (dà Infinity), quindi controlliamo noi
                if (num2 == 0) throw new ArithmeticException("Divisione per zero");
                risultato = num1 / num2;
                break;
            default:
                throw new IllegalArgumentException("Operazione non supportata"); // operatore sconosciuto
        }
        operazioniEseguite++; // arriviamo qui solo se il calcolo è riuscito
        return risultato;
    }
}
