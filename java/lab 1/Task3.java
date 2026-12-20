import java.util.Scanner;

public class Task3 {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        System.out.print("Введіть напій (чай, кава, сік): ");
        String drink = scanner.nextLine().toLowerCase();

        switch (drink) {
            case "чай":
                System.out.println("Ви обрали чай");
                break;
            case "кава":
                System.out.println("Ви обрали каву");
                break;
            case "сік":
                System.out.println("Ви обрали сік");
                break;
            default:
                System.out.println("Такого напою немає");
        }

        scanner.close();
    }
}