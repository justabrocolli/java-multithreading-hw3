package exe3KnockKnock;
import java.io.*;
import java.net.*;
// Usage: KnockKnockClient [port]  (4444 = Knock Knock, 4445 = registration)
public class KnockKnockClient {
    public static void main(String[] args) throws IOException {
        int port = 4444;
        if (args.length > 0)
            port = Integer.parseInt(args[0]);
        Socket kkSocket = null;
        PrintWriter out = null;
        BufferedReader in = null;
        try {
            kkSocket = new Socket("127.0.0.1", port);
            out = new PrintWriter(kkSocket.getOutputStream(), true);
            in = new BufferedReader(new InputStreamReader(kkSocket.getInputStream()));
        } catch (UnknownHostException e) {
            System.err.println("Don't know about host: your host.");
            System.exit(1);
        } catch (IOException e) {
            System.err.println("Couldn't get I/O for the connection to: your host.");
            System.exit(1);
        }
        BufferedReader stdIn = new BufferedReader(new InputStreamReader(System.in));
        String fromServer;
        String fromUser;
        while ((fromServer = in.readLine()) != null) {
            System.out.println("Server: " + fromServer);
            if (isLastMessage(fromServer))
                break;
            fromUser = stdIn.readLine();
            if (fromUser != null) {
                System.out.println("Client: " + fromUser);
                out.println(fromUser);
            }
        }
        out.close();
        in.close();
        stdIn.close();
        kkSocket.close();
    }
    // messages after which the server closes the connection
    private static boolean isLastMessage(String s) {
        return s.equals("Bye.") || s.equals("Registration complete.") || s.endsWith("Goodbye.")
                || s.endsWith("Your information has been updated.");
    }
}
