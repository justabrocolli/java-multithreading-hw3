package exe3KnockKnock;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
public class ClientRegistry {
    private static final ClientRegistry INSTANCE = new ClientRegistry();
    private final List<Client> clientState = new ArrayList<Client>();
    private int completedCount = 0;
    private ClientRegistry() {
    }
    public static ClientRegistry getInstance() {
        return INSTANCE;
    }
    // check + add in one atomic step: two clients can't get the same name
    public synchronized boolean addIfAbsent(Client c) {
        if (clientState.contains(c))
            return false;
        clientState.add(c);
        return true;
    }
    // release an abandoned (unfinished) registration
    public synchronized void remove(Client c) {
        if (!c.isComplete())
            clientState.remove(c);
    }
    public synchronized Client login(String username, String password) {
        for (Client c : clientState) {
            if (c.isComplete() && c.getUsername().equals(username) && c.getPassword().equals(password))
                return c;
        }
        return null;
    }
    // atomic rename: fails if the new name is taken
    public synchronized boolean rename(Client c, String newName) {
        for (Client other : clientState) {
            if (other != c && other.getUsername().equals(newName))
                return false;
        }
        c.setUsername(newName);
        return true;
    }
    public synchronized void updatePassword(Client c, String password) {
        c.setPassword(password);
    }

    public synchronized void updateYears(Client c, int years) {
        c.setYears(years);
    }

    // every 3rd completed registration -> backup
    public synchronized void completeRegistration(Client c) {
        c.setComplete(true);
        completedCount++;
        if (completedCount % 3 == 0)
            backupToCsv();
    }
    public synchronized int size() {
        return clientState.size();
    }
    private void backupToCsv() {
        String date = new SimpleDateFormat("yyyy-MM-dd_HH-mm-ss").format(new Date());
        File f = new File("backup_" + date + ".csv");
        int suffix = 1;
        while (f.exists()) {
            f = new File("backup_" + date + "-" + suffix + ".csv");
            suffix++;
        }
        try (PrintWriter pw = new PrintWriter(new FileWriter(f))) {
            pw.println("username,password,status,years");
            for (Client c : clientState) {
                if (c.isComplete())
                    pw.println(c.toCsvLine());
            }
            System.out.println("Backup created: " + f.getName());
        } catch (IOException e) {
            System.err.println("Backup failed: " + e.getMessage());
        }
    }
}
