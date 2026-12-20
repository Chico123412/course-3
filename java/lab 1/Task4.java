import java.util.Scanner;

public class Task4 {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        System.out.print("Введіть число: ");
        int number = scanner.nextInt();

        int sum = 0;


        number = Math.abs(number);

        while (number > 0) {
            sum += number % 10;
            number /= 10;
        }

        System.out.println("Сума цифр: " + sum);

        scanner.close();
    }
}