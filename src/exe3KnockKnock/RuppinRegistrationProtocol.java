package exe3KnockKnock;
public class RuppinRegistrationProtocol implements Protocol {
    private static final int ASK_REGISTER = 0;
    private static final int REG_USERNAME = 1;
    private static final int REG_PASSWORD = 2;
    private static final int REG_STATUS = 3;
    private static final int REG_YEARS = 4;
    private static final int LOGIN_USERNAME = 5;
    private static final int LOGIN_PASSWORD = 6;
    private static final int ASK_UPDATE = 7;
    private static final int ASK_CHANGE_USER = 8;
    private static final int NEW_USERNAME = 9;
    private static final int ASK_CHANGE_PASS = 10;
    private static final int NEW_PASSWORD = 11;
    private static final int ASK_CHANGE_YEARS = 12;
    private static final int NEW_YEARS = 13;
    public static final String Q_REGISTER = "Do you want to register? (yes/no)";
    private static final String BAD_YES_NO = "Please answer yes or no.";
    private final ClientRegistry registry = ClientRegistry.getInstance();
    private int state = ASK_REGISTER;
    private boolean finished = false;
    private boolean started = false;
    private Client current;
    private String loginName;
    public boolean isFinished() {
        return finished;
    }
    public void connectionClosed() {
        if (current != null && !current.isComplete())
            registry.remove(current);
    }
    public String processInput(String in) {
        if (!started) {
            started = true;
            return Q_REGISTER;
        }
        in = in == null ? "" : in.trim();
        switch (state) {
        case ASK_REGISTER:
            if (in.equals("yes")) {
                state = REG_USERNAME;
                return "Enter a username:";
            } else if (in.equals("no")) {
                state = LOGIN_USERNAME;
                return "Username:";
            }
            return BAD_YES_NO + " " + Q_REGISTER;
        // ---------------- registration ----------------
        case REG_USERNAME:
            if (!validToken(in))
                return "Name not OK. A username can't be empty or contain commas, quotes or spaces. Choose a different name:";
            Client c = new Client(in);
            if (!registry.addIfAbsent(c))
                return "Name not OK. Username exists. Choose a different name:";
            current = c;
            state = REG_PASSWORD;
            return "Checking name... OK. Enter a strong password:";
        case REG_PASSWORD:
            if (!strongPassword(in))
                return "Password not strong enough. It needs at least 9 characters, an uppercase letter, a lowercase letter and a digit (no commas, quotes or spaces). Enter a strong password:";
            current.setPassword(in);
            state = REG_STATUS;
            return "Password accepted. What is your academic status? (student/teacher/other)";
        case REG_STATUS:
            if (!(in.equals("student") || in.equals("teacher") || in.equals("other")))
                return "Invalid status. What is your academic status? (student/teacher/other)";
            current.setStatus(in);
            state = REG_YEARS;
            return "How many years have you been at Ruppin?";
        case REG_YEARS:
            Integer y = parseYears(in);
            if (y == null)
                return "Invalid number. How many years have you been at Ruppin?";
            current.setYears(y);
            registry.completeRegistration(current);
            finished = true;
            return "Registration complete.";
        // ---------------- login ----------------
        case LOGIN_USERNAME:
            loginName = in;
            state = LOGIN_PASSWORD;
            return "Password:";
        case LOGIN_PASSWORD:
            Client found = registry.login(loginName, in);
            if (found == null) {
                finished = true;
                return "Login failed. Wrong username or password. Goodbye.";
            }
            current = found;
            state = ASK_UPDATE;
            return "Welcome back, " + found.getUsername() + ". Last time you defined yourself as "
                    + found.getStatus() + " for " + found.getYears() + " years. "
                    + "Do you want to update your information? (yes/no)";
        // ---------------- update ----------------
        case ASK_UPDATE:
            if (in.equals("yes")) {
                state = ASK_CHANGE_USER;
                return "Do you want to change your username? (yes/no)";
            } else if (in.equals("no")) {
                finished = true;
                return "Thanks. Goodbye.";
            }
            return BAD_YES_NO + " Do you want to update your information? (yes/no)";
        case ASK_CHANGE_USER:
            if (in.equals("yes")) {
                state = NEW_USERNAME;
                return "Enter new username:";
            } else if (in.equals("no")) {
                state = ASK_CHANGE_PASS;
                return "Do you want to change your password? (yes/no)";
            }
            return BAD_YES_NO + " Do you want to change your username? (yes/no)";
        case NEW_USERNAME:
            if (!validToken(in))
                return "Name not OK. A username can't be empty or contain commas, quotes or spaces. Choose a different name:";
            if (!registry.rename(current, in))
                return "Name not OK. Username exists. Choose a different name:";
            state = ASK_CHANGE_PASS;
            return "Username updated successfully. Do you want to change your password? (yes/no)";
        case ASK_CHANGE_PASS:
            if (in.equals("yes")) {
                state = NEW_PASSWORD;
                return "Enter new password:";
            } else if (in.equals("no")) {
                state = ASK_CHANGE_YEARS;
                return "Do you want to update your years of study? (yes/no)";
            }
            return BAD_YES_NO + " Do you want to change your password? (yes/no)";
        case NEW_PASSWORD:
            if (!strongPassword(in))
                return "Password not strong enough. It needs at least 9 characters, an uppercase letter, a lowercase letter and a digit (no commas, quotes or spaces). Enter new password:";
            registry.updatePassword(current, in);
            state = ASK_CHANGE_YEARS;
            return "Password updated successfully. Do you want to update your years of study? (yes/no)";
        case ASK_CHANGE_YEARS:
            if (in.equals("yes")) {
                state = NEW_YEARS;
                return "Enter number of years:";
            } else if (in.equals("no")) {
                finished = true;
                return "Thanks. Your information has been updated.";
            }
            return BAD_YES_NO + " Do you want to update your years of study? (yes/no)";
        case NEW_YEARS:
            Integer ny = parseYears(in);
            if (ny == null)
                return "Invalid number. Enter number of years:";
            registry.updateYears(current, ny);
            finished = true;
            return "Years of study updated successfully. Thanks. Your information has been updated.";
        }
        return null;
    }
    // ---------------- helpers ----------------
    private static boolean validToken(String s) {
        if (s.isEmpty())
            return false;
        for (char ch : s.toCharArray()) {
            if (ch == ',' || ch == '"' || ch == '\'' || Character.isWhitespace(ch))
                return false;
        }
        return true;
    }
    private static boolean strongPassword(String s) {
        if (!validToken(s) || s.length() < 9)
            return false;
        boolean up = false, low = false, digit = false;
        for (char ch : s.toCharArray()) {
            if (Character.isUpperCase(ch)) up = true;
            else if (Character.isLowerCase(ch)) low = true;
            else if (Character.isDigit(ch)) digit = true;
        }
        return up && low && digit;
    }
    private static Integer parseYears(String s) {
        try {
            int v = Integer.parseInt(s);
            return v >= 0 ? v : null;
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
