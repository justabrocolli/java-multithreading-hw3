package exe3KnockKnock;
import java.io.*;
import java.net.*;
public class ClientHandler implements Runnable {
    private final Socket clientSocket;
    private final Protocol protocol; // a new protocol object per client
    private static int clientCounter = 0;
    private final int id = nextId(); // used to tell the clients apart in the server log

    private static synchronized int nextId() {
        return ++clientCounter;
    }

    private void log(String message) {
        System.out.println("[client " + id + ", port " + clientSocket.getLocalPort() + "] " + message);
    }

    public ClientHandler(Socket clientSocket, Protocol protocol) {
        this.clientSocket = clientSocket;
        this.protocol = protocol;
    }
    @Override
    public void run() {
        try (PrintWriter out = new PrintWriter(clientSocket.getOutputStream(), true);
             BufferedReader in = new BufferedReader(new InputStreamReader(clientSocket.getInputStream()))) {
            String inputLine, outputLine;
            outputLine = protocol.processInput(null);
            out.println(outputLine);
            log("connected");
            log("Server: " + outputLine);
            while (!protocol.isFinished() && (inputLine = in.readLine()) != null) {
                log("Client: " + inputLine);
                // "q" quits Knock Knock only; in registration it is a legal username
                if (protocol instanceof KnockKnockProtocol && inputLine.equals("q"))
                    break;
                outputLine = protocol.processInput(inputLine);
                out.println(outputLine);
                log("Server: " + outputLine);
            }
        } catch (IOException e) {
            System.err.println("Client connection problem: " + e.getMessage());
        } finally {
            if (protocol instanceof RuppinRegistrationProtocol)
                ((RuppinRegistrationProtocol) protocol).connectionClosed();
            try {
                clientSocket.close();
            } catch (IOException ignored) {
            }
            log("disconnected");
        }
    }
}
