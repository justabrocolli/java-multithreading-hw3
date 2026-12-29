package exe3KnockKnock;
public class Client {
    private volatile String username;
    private volatile String password;
    private volatile String status;      // student / teacher / other
    private volatile int years;
    private volatile boolean complete;   // true only after the registration finished
    public Client(String username) {
        this.username = username;
    }
    public Client(String username, String password, String status, int years) {
        this.username = username;
        this.password = password;
        this.status = status;
        this.years = years;
    }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public int getYears() { return years; }
    public void setYears(int years) { this.years = years; }
    public boolean isComplete() { return complete; }
    public void setComplete(boolean complete) { this.complete = complete; }
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Client)) return false;
        Client other = (Client) o;
        return username != null && username.equals(other.username);
    }
    @Override
    public int hashCode() {
        return username == null ? 0 : username.hashCode();
    }
    public String toCsvLine() {
        return username + "," + password + "," + status + "," + years;
    }
    @Override
    public String toString() {
        return "Client[" + username + ", " + status + ", " + years + "]";
    }
}
