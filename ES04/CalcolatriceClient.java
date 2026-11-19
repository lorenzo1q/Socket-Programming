import java.io.*;
import java.net.*;
import java.util.Scanner;

public class CalcolatriceClient {
    private static final String HOST = "localhost"; // il server è sullo stesso computer
    private static final int PORTA = 8804;          // deve essere uguale alla porta del server

    public static void main(String[] args) {
        // le risorse nel try() si chiudono da sole alla fine
        try (Socket socket = new Socket(HOST, PORTA); // qui avviene la connessione al server
        PrintWriter out = new PrintWriter(socket.getOutputStream(), true, java.nio.charset.StandardCharsets.UTF_8); // true = invia subito ogni riga
        BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream(), java.nio.charset.StandardCharsets.UTF_8)); // per leggere le risposte del server
        Scanner scanner = new Scanner(System.in)) { // per leggere cosa scrive l'utente
            System.out.println("=== CALCOLATRICE REMOTA ===");
            System.out.println("Formato: NUMERO OPERAZIONE NUMERO");
            System.out.println("Operazioni: + - * /");
            System.out.println("Scrivi 'quit' per uscire");

                while (true) {

                    System.out.print("Calcolo > ");
                    if (!scanner.hasNextLine()) { // false quando l'input finisce (Ctrl+D)
                        break; // EOF da tastiera
                    }
                    String input = scanner.nextLine().trim();
                    
                    if (input.equalsIgnoreCase("quit")) { // accetta quit, QUIT, Quit...
                        out.println("quit");              // avvisa il server che stiamo uscendo
                        String chiusura = in.readLine();  // legge il saluto del server prima di chiudere
                        System.out.println(chiusura == null ? "Server disconnesso" : chiusura); // se è null il server era già chiuso
                        break;
                    }
                    
                    out.println(input);                  // manda il calcolo al server
                    String risposta = in.readLine();     // aspetta la risposta del server
                    if (risposta == null) {              // null = il server ha chiuso la connessione
                        System.out.println("Server disconnesso");
                        break;
                    }
                    System.out.println(risposta);
            }
        } catch (IOException e) { // prende gli errori di rete, per esempio se il server non è acceso
            System.err.println("Errore di connessione: " + e.getMessage());
        }
    }
}
