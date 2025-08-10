import java.util.Scanner;

public class ATM {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        UserService userService = new UserService();
        AccService accountService = new AccService();
        TransactionService transactionService = new TransactionService();

        System.out.print("Enter User ID: ");
        int userId = sc.nextInt();
        System.out.print("Enter PIN: ");
        String pin = sc.next();

        if (!userService.authenticateUser(userId, pin)) {
            System.out.println("❌ Invalid credentials.");
            sc.close();
            return;
        }

        System.out.println("✅ Welcome, " + userService.getUserName(userId));

        while (true) {
            System.out.println("\n--- ATM Menu ---");
            System.out.println("1. Check Balance");
            System.out.println("2. Withdraw");
            System.out.println("3. Deposit");
            System.out.println("4. Transfer");
            System.out.println("5. Transaction History");
            System.out.println("6. Quit");
            System.out.print("Choose: ");
            int c = sc.nextInt();

            switch (c) {
                case 1 -> System.out.printf("Balance: %.2f%n", accountService.getBalance(userId));
                case 2 -> {
                    System.out.print("Amount to withdraw: ");
                    double amt = sc.nextDouble();
                    if (accountService.withdraw(userId, amt)) System.out.println("✅ Withdrawal successful.");
                    else System.out.println("❌ Withdrawal failed.");
                }
                case 3 -> {
                    System.out.print("Amount to deposit: ");
                    double amt = sc.nextDouble();
                    if (accountService.deposit(userId, amt)) System.out.println("✅ Deposit successful.");
                    else System.out.println("❌ Deposit failed.");
                }
                case 4 -> {
                    System.out.print("Transfer to User ID: ");
                    int toUser = sc.nextInt();
                    System.out.print("Amount: ");
                    double amt = sc.nextDouble();
                    if (accountService.transfer(userId, toUser, amt)) System.out.println("✅ Transfer successful.");
                    else System.out.println("❌ Transfer failed.");
                }
                case 5 -> transactionService.showTransactionsByUser(userId);
                case 6 -> { 
                    System.out.println("Bye!"); 
                    sc.close();
                    return; 
                }
                default -> System.out.println("Invalid option.");
            }
        }
    }
}
