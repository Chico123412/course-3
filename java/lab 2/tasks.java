import java.util.ArrayList;


class InsufficientFundsException extends Exception {
    public InsufficientFundsException(String message) {
        super(message);
    }
}




class BankAccount {
    private double balance;

    public BankAccount(double balance) {
        this.balance = balance;

    }

    public void makeTransaction(double amount) throws InsufficientFundsException {
        if (amount > balance) {
            throw new InsufficientFundsException("Недостатньо коштів!");
        }
        balance -= amount;
        System.out.println("Транзакція успішна. Залишок: " + balance);
    }
}



class TransactionManager {
    private ArrayList<Double> transactions = new ArrayList<>();

    public void addTransaction(double amount) {
        transactions.add(amount);
    }

    public double calculateTotal(double limit) {
        double sum = 0;

        for (double t : transactions) {
            sum += t;
        }

        if (sum > limit) {
            throw new IllegalStateException("Перевищено ліміт транзакцій!");
        }

        return sum;
    }
}





public class tasks {
    public static void main(String[] args) {

        BankAccount account = new BankAccount(1000);

        try {
            account.makeTransaction(1200);
        } catch (InsufficientFundsException e) {
            System.out.println("Помилка: " + e.getMessage());
        } finally {
            System.out.println("Операція завершена");
        }

        System.out.println("-------------------");

        // 2
        TransactionManager manager = new TransactionManager();

        manager.addTransaction(200);
        manager.addTransaction(300);
        manager.addTransaction(600);

        try {
            double total = manager.calculateTotal(900);
            System.out.println("Загальна сума: " + total);
        } catch (IllegalStateException e) {
            System.out.println("Помилка: " + e.getMessage());
        }
    }
}