// Importa le classi per la rete (socket UDP, indirizzi, eccezioni)
import java.net.*;
// Serve per trasformare byte in testo e viceversa
import java.nio.charset.StandardCharsets;
// Rappresenta un istante di tempo (data e ora UTC)
import java.time.Instant;
// Eccezione lanciata se il testo non è una data valida
import java.time.format.DateTimeParseException;

public class DaytimeClient {
    public static void main(String[] args) throws Exception {
        // Primo argomento = host (se manca, usa "localhost")
        String host = args.length > 0 ? args[0] : "localhost";
        // Secondo argomento = porta (se manca, usa 1313)
        int port = args.length > 1 ? Integer.parseInt(args[1]) : 1313;

        // Crea il socket UDP; si chiude da solo alla fine del try
        try (DatagramSocket socket = new DatagramSocket()) {
            // Aspetta la risposta al massimo 2000 ms (2 secondi)
            socket.setSoTimeout(2000);
            // Collega il socket al server: così Java può segnalare l'errore ICMP
            socket.connect(InetAddress.getByName(host), port);

            // Invia un datagramma vuoto (0 byte): è la nostra "richiesta"
            socket.send(new DatagramPacket(new byte[0], 0));

            // Prepara un contenitore di 512 byte per la risposta
            byte[] buf = new byte[512];
            DatagramPacket resp = new DatagramPacket(buf, buf.length);
            // Aspetta la risposta (se non arriva in 2 s lancia SocketTimeoutException)
            socket.receive(resp);

            // Trasforma i byte ricevuti in testo (solo la parte realmente ricevuta)
            String text = new String(resp.getData(), 0, resp.getLength(), StandardCharsets.US_ASCII);

            // Controlla che la risposta finisca con CRLF (\r\n) come da protocollo
            if (!text.endsWith("\r\n")) {
                System.out.println("Errore: manca il CRLF finale");
                return; // esce dal programma
            }

            // Toglie gli ultimi 2 caratteri (CRLF) e controlla che sia un Instant valido
            Instant t = Instant.parse(text.substring(0, text.length() - 2));
            // Stampa l'ora ricevuta dal server
            System.out.println("Ora UTC del server: " + t);

        // Nessuna risposta entro 2 secondi
        } catch (SocketTimeoutException e) {
            System.out.println("Timeout: nessuna risposta entro 2 s");
        // La porta non ha nessun servizio in ascolto (messaggio ICMP)
        } catch (PortUnreachableException e) {
            System.out.println("ICMP: porta non raggiungibile");
        // La risposta non è una data/ora in formato ISO-8601
        } catch (DateTimeParseException e) {
            System.out.println("Errore: la risposta non è un Instant valido");
        }
    }
}
