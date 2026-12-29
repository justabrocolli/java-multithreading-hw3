package exe3KnockKnock;
import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
public class KnockKnockServer {
    public static final int KNOCK_PORT = 4444;
    public static final int REGISTRATION_PORT = 4445;
    public static void main(String[] args) throws IOException {
        startListener(KNOCK_PORT);
        startListener(REGISTRATION_PORT);
        System.out.println("Server running. Ports: " + KNOCK_PORT + " (Knock Knock), " + REGISTRATION_PORT + " (Registration)");
    }
    private static void startListener(final int port) {
        final ServerSocket serverSocket;
        try {
            serverSocket = new ServerSocket(port);
        } catch (IOException e) {
            System.err.println("Could not listen on port: " + port);
            System.exit(1);
            return;
        }
        Thread listener = new Thread(new Runnable() {
            public void run() {
                while (true) {
                    try {
                        Socket clientSocket = serverSocket.accept();
                        Protocol protocol = createProtocol(port);
                        new Thread(new ClientHandler(clientSocket, protocol)).start();
                    } catch (IOException e) {
                        System.err.println("Accept failed on port " + port);
                    }
                }
            }
        });
        listener.start();
    }
    // the port decides which protocol is used
    private static Protocol createProtocol(int port) {
        if (port == REGISTRATION_PORT)
            return new RuppinRegistrationProtocol();
        return new KnockKnockProtocol();
    }
}
