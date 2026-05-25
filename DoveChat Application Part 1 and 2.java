import java.util.Scanner;
import java.util.ArrayList;
import java.io.FileWriter;
import java.io.IOException;

// chatApp name: DoveChat
// Obakeng Sello ST10515811

public class ProjectLogin {

    // ── FIELDS ────────────────────────────────────────────────
    private String username;
    private String password;
    private String cellPhoneNumber;
    private String firstName;
    private String lastName;


    // ── CONSTRUCTOR ───────────────────────────────────────────
    public ProjectLogin() {}


    // ============================================================
    // SECTION 1 — VALIDATION METHODS
    // ============================================================

    public boolean checkUserName(String username) {
        boolean containsUnderscore = username.contains("_");
        boolean correctLength = username.length() <= 5;

        if (username.isEmpty()) {
            System.out.println("Username cannot be empty. Please try again.");
            return false;
        }
        if (!containsUnderscore) {
            System.out.println("Username must contain an underscore. Please try again.");
            return false;
        }
        if (!correctLength) {
            System.out.println("Username must be no more than 5 characters long. Please try again.");
            return false;
        }
        return true;
    }

    public boolean checkPasswordComplexity(String password) {
        boolean isAtLeast8Chars     = password.length() >= 8;
        boolean containsUppercase   = password.matches(".*[A-Z].*");
        boolean containsLowercase   = password.matches(".*[a-z].*");
        boolean containsDigit       = password.matches(".*\\d.*");
        boolean containsSpecialChar = password.matches(".*[!@#$%^&*()].*");

        if (!isAtLeast8Chars)     { System.out.println("Password must be at least 8 characters long."); return false; }
        if (!containsUppercase)   { System.out.println("Password must contain at least one uppercase letter."); return false; }
        if (!containsLowercase)   { System.out.println("Password must contain at least one lowercase letter."); return false; }
        if (!containsDigit)       { System.out.println("Password must contain at least one digit."); return false; }
        if (!containsSpecialChar) { System.out.println("Password must contain at least one special character."); return false; }
        return true;
    }

    public boolean checkCellPhoneNumber(String cellPhoneNumber) {
        boolean startsWithCountryCode = cellPhoneNumber.startsWith("+27");
        boolean isCorrectLength       = cellPhoneNumber.length() == 12;

        if (!startsWithCountryCode) {
            System.out.println("Cell phone number must start with +27. Please try again.");
            return false;
        }
        if (!isCorrectLength) {
            System.out.println("Cell phone number must be exactly 12 characters long (e.g. +27831234567). Please try again.");
            return false;
        }
        return true;
    }


    // ============================================================
    // SECTION 2 — REGISTRATION
    // ============================================================

    public String registerUser(String firstName, String lastName,
                               String cellPhoneNumber, String username, String password) {

        if (firstName.isEmpty() || lastName.isEmpty()) {
            return "First name and last name cannot be empty. Please try again.";
        }
        if (!checkCellPhoneNumber(cellPhoneNumber)) return "Invalid cell phone number. Please try again.";
        if (!checkUserName(username))               return "Invalid username. Please try again.";
        if (!checkPasswordComplexity(password))     return "Invalid password. Please try again.";

        this.firstName       = firstName;
        this.lastName        = lastName;
        this.cellPhoneNumber = cellPhoneNumber;
        this.username        = username;
        this.password        = password;

        return "Registration successful! Welcome to DoveChat, " + firstName + " " + lastName + "!";
    }


    // ============================================================
    // SECTION 3 — LOGIN
    // ============================================================

    public boolean loginUser(String username, String password) {
        if (this.username == null || this.password == null) return false;
        return this.username.equals(username) && this.password.equals(password);
    }

    public String returnLoginStatus(String username, String password) {
        if (loginUser(username, password)) {
            return "Login successful! Welcome back, " + username + "!";
        } else {
            return "Login failed. Please check your username and password and try again.";
        }
    }


    // ============================================================
    // SECTION 4 — GETTERS
    // ============================================================

    public String getUsername()        { return username; }
    public String getPassword()        { return password; }
    public String getCellPhoneNumber() { return cellPhoneNumber; }
    public String getFirstName()       { return firstName; }
    public String getLastName()        { return lastName; }


    // ============================================================
    // SECTION 5 — MESSAGE CLASS
    // ============================================================

    static class Message {

        private String messageID;
        private String recipient;
        private String messageContent;
        private int    messageNumber;

        private static int               counter      = 1;
        private static ArrayList<String> sentMessages = new ArrayList<>();

        Message(String recipient, String messageContent) {
            // 10-digit random numeric ID
            long randomNum  = (long)(Math.random() * 9000000000L) + 1000000000L;
            this.messageID  = "" + randomNum;

            this.recipient      = recipient;
            this.messageContent = (messageContent.length() > 250)
                                  ? messageContent.substring(0, 250)
                                  : messageContent;
            this.messageNumber  = counter;
            counter++;
        }

        // Returns true if message ID is 10 chars or fewer
        public boolean checkMessageID() {
            return messageID.length() <= 10;
        }

        // Returns String — accepted or error
        public String checkRecipientCell() {
            if (recipient.startsWith("+27") && recipient.length() == 12) {
                return "Cell number accepted.";
            }
            return "Invalid cell number.";
        }

        // Hash format: first2ofID : messageNumber : FIRSTWORDLASTWORD
        public String createMessageHash() {
            String idPart    = messageID.length() >= 2 ? messageID.substring(0, 2) : messageID;
            String[] words   = messageContent.trim().split(" ");
            String firstWord = words[0].toUpperCase();
            String lastWord  = words[words.length - 1].toUpperCase();

            return idPart + ":" + messageNumber + ":" + firstWord + lastWord;
        }

        // Lets user send, discard, or store — returns result String
        public String sentMessage(Scanner scanner) {
            System.out.println("\n1) Send  2) Discard  3) Store for later");
            System.out.print("Your choice: ");
            int choice = Integer.parseInt(scanner.nextLine().trim());

            if (choice == 1) {
                sentMessages.add(messageID + " | " + createMessageHash()
                        + " | " + recipient + " | " + messageContent);
                return "Message successfully sent.";
            } else if (choice == 2) {
                return "Press 0 to delete the message.";
            } else if (choice == 3) {
                storeMessage();
                return "Message successfully stored.";
            } else {
                return "Invalid option.";
            }
        }

        // Saves message to JSON file
        public void storeMessage() {
            String json = "{\n"
                    + "  \"messageID\": \""  + messageID           + "\",\n"
                    + "  \"recipient\": \""  + recipient           + "\",\n"
                    + "  \"message\": \""    + messageContent      + "\",\n"
                    + "  \"hash\": \""       + createMessageHash() + "\"\n"
                    + "}\n";

            try (FileWriter writer = new FileWriter("messages.json", true)) {
                writer.write(json);
            } catch (IOException e) {
                System.out.println("Error saving message: " + e.getMessage());
            }
        }

        // Returns all sent messages as a String
        public static String printMessages() {
            if (sentMessages.isEmpty()) return "No messages sent this session.";
            StringBuilder sb = new StringBuilder();
            for (String m : sentMessages) sb.append(m).append("\n");
            return sb.toString();
        }

        // Returns total sent count
        public static int returnTotalMessages() {
            return sentMessages.size();
        }
    }


    // ============================================================
    // SECTION 6 — MESSAGING MENU
    // ============================================================

    public void runMessagingMenu(Scanner scanner) {

        System.out.println("\n==========================================");
        System.out.println("         Welcome to DoveChat              ");
        System.out.println("==========================================\n");

        boolean running = true;
        while (running) {

            System.out.println("------------------------------------------");
            System.out.println("Please select an option:");
            System.out.println("  1) Send Messages");
            System.out.println("  2) Show recently sent messages");
            System.out.println("  3) Quit / Logout");
            System.out.println("------------------------------------------");
            System.out.print("Your choice: ");

            String choiceInput = scanner.nextLine().trim();

            switch (choiceInput) {

                // ── OPTION 1: Ask how many, then send ──────────
                case "1":

                    // Ask how many messages AFTER user picks this option
                    System.out.print("\nHow many messages would you like to send? ");
                    int messageLimit = 0;

                    while (true) {
                        String limitInput = scanner.nextLine().trim();
                        try {
                            messageLimit = Integer.parseInt(limitInput);
                            if (messageLimit > 0) break;
                            else System.out.print("Please enter a number greater than 0: ");
                        } catch (NumberFormatException e) {
                            System.out.print("Invalid input. Please enter a whole number: ");
                        }
                    }

                    System.out.println("You have chosen to send " + messageLimit + " message(s).\n");

                    // Loop through sending that many messages
                    int messagesSentCount = 0;
                    while (messagesSentCount < messageLimit) {

                        System.out.print("Recipient (+27...): ");
                        String recipient = scanner.nextLine().trim();

                        // Validate recipient
                        Message tempMsg = new Message(recipient, "placeholder");
                        if (!tempMsg.checkRecipientCell().equals("Cell number accepted.")) {
                            System.out.println(tempMsg.checkRecipientCell());
                            continue;
                        }

                        System.out.print("Message (max 250 chars): ");
                        String content = scanner.nextLine();

                        Message msg = new Message(recipient, content);

                        if (!msg.checkMessageID()) {
                            System.out.println("Message ID error.");
                            continue;
                        }

                        System.out.println(msg.sentMessage(scanner));
                        messagesSentCount++;
                        System.out.println("(" + messagesSentCount + "/" + messageLimit + " messages used)\n");
                    }
                    break;

                // ── OPTION 2: Show sent messages ───────────────
                case "2":
                    System.out.println("\n" + Message.printMessages());
                    System.out.println("Total sent: " + Message.returnTotalMessages() + "\n");
                    break;

                // ── OPTION 3: Quit ──────────────────────────────
                case "3":
                    System.out.println("\n── Session Summary ──");
                    System.out.println(Message.printMessages());
                    System.out.println("Total messages sent: " + Message.returnTotalMessages());
                    System.out.println("\nYou have logged out of DoveChat. Goodbye!\n");
                    running = false;
                    break;

                default:
                    System.out.println("\nInvalid option. Please enter 1, 2, or 3.\n");
                    break;
            }
        }
    }


    // ============================================================
    // SECTION 7 — MAIN METHOD
    // ============================================================

    public static void main(String[] args) {

        Scanner scanner = new Scanner(System.in);
        ProjectLogin login = new ProjectLogin();

        System.out.println("Welcome to DoveChat!");

        System.out.print("Enter your first name: ");
        String firstName = scanner.nextLine();

        System.out.print("Enter your last name: ");
        String lastName = scanner.nextLine();

        System.out.print("Enter your cell phone number (+27...): ");
        String cellPhoneNumber = scanner.nextLine();

        System.out.print("Enter your desired username: ");
        String username = scanner.nextLine();

        System.out.print("Enter your desired password: ");
        String password = scanner.nextLine();

        String registrationStatus = login.registerUser(firstName, lastName, cellPhoneNumber, username, password);
        System.out.println(registrationStatus);

        if (registrationStatus.startsWith("Registration successful")) {

            System.out.print("Please enter your username to login: ");
            String loginUsername = scanner.nextLine();

            System.out.print("Please enter your password to login: ");
            String loginPassword = scanner.nextLine();

            String loginStatus = login.returnLoginStatus(loginUsername, loginPassword);
            System.out.println(loginStatus);

            // Go straight into menu after successful login — no message limit asked here
            if (loginStatus.startsWith("Login successful")) {
                login.runMessagingMenu(scanner);
            }
        }

        scanner.close();
    }
}