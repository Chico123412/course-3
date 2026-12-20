
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

public class Lab4Streams {

    public static void main(String[] args) {
        // Task 1
        List<String> strings = Arrays.asList("Apple", "Xphone", "Xtreme", "Box", "XenialOS");
        System.out.println("Task 1: " + findFirstMatchingString(strings).orElse("Default"));

        // Task 2
        List<Optional<Integer>> optionalNumbers = Arrays.asList(
                Optional.of(10),
                Optional.empty(),
                Optional.of(25),
                Optional.empty(),
                Optional.of(7)
        );
        System.out.println("Task 2: " + flattenOptionals(optionalNumbers));

        // Task 3
        List<String> names = Arrays.asList("Anna", "Oleksandr", "Ira", "Maksym");
        System.out.println("Task 3: " + findLongestName(names));

        // Task 4
        List<Employee> employees = Arrays.asList(
                new Employee("Іван", 2800),
                new Employee("Олена", 3200),
                new Employee("Петро", 4700),
                new Employee("Марія", 5100),
                new Employee("Андрій", 6200),
                new Employee("Світлана", 4500)
        );
        System.out.println("Task 4: " + groupEmployeesBySalaryRangeWithTopEmployee(employees));

        // Task 5
        List<Integer> numbers = Arrays.asList(2, 3, 5, 6, 7);
        System.out.println("Task 5: " + multiplyOddNumbers(numbers));

        // Task 6
        Person taras = new Person("Taras");
        Person olha = new Person("Olha");
        Person ihor = new Person("Ihor");
        Person larysa = new Person("Larysa");
        Person nazar = new Person("Nazar");

        taras.setFriends(Arrays.asList(olha, ihor));
        olha.setFriends(Arrays.asList(ihor, larysa));
        ihor.setFriends(Arrays.asList(olha, nazar));
        larysa.setFriends(Collections.singletonList(nazar));

        List<Person> people = Arrays.asList(taras, olha, ihor, larysa);
        System.out.println("Task 6: " + getUniqueFriendNamesUppercase(people));

        // Task 7
        List<Transaction> transactions = Arrays.asList(
                new Transaction(1200.50, "Food"),
                new Transaction(300.00, "Transport"),
                new Transaction(150.00, "Food"),
                new Transaction(2200.00, "Salary"),
                new Transaction(100.00, "Transport")
        );
        System.out.println("Task 7: " + summarizeTransactionsByCategory.apply(transactions));

        // Task 8
        List<Product> products = Arrays.asList(
                new Product("Laptop", 45000),
                new Product("Phone", 28000),
                new Product("Tablet", 22000),
                new Product("Monitor", 15000)
        );
        System.out.println("Task 8: " + findSecondMostExpensiveProductName(products));

        // Task 9
        Map<Integer, Optional<String>> productNames = new HashMap<>();
        productNames.put(1, Optional.of("keyboard"));
        productNames.put(2, Optional.empty());
        productNames.put(3, Optional.of("mouse"));
        productNames.put(4, Optional.of("display"));
        System.out.println("Task 9: " + getUppercaseProductNames(productNames));

        // Task 10
        Map<String, List<Integer>> cityTemperatures = new HashMap<>();
        cityTemperatures.put("Kyiv", Arrays.asList(20, 22, 18, 21));
        cityTemperatures.put("Lviv", Arrays.asList(17, 19, 18, 20));
        cityTemperatures.put("Odesa", Arrays.asList(24, 25, 23, 26));
        System.out.println("Task 10: " + cityWithHighestAverageTemperature(cityTemperatures));
    }

    // Task 1
    public static Optional<String> findFirstMatchingString(List<String> strings) {
        return strings.stream()
                .filter(s -> s.startsWith("X") && s.length() > 5)
                .findFirst()
                .or(() -> Optional.of("Default"));
    }

    // Task 2
    public static List<Integer> flattenOptionals(List<Optional<Integer>> optionalNumbers) {
        return optionalNumbers.stream()
                .flatMap(Optional::stream)
                .collect(Collectors.toList());
    }

    // Task 3
    public static Optional<String> findLongestName(List<String> names) {
        return names.stream()
                .max(Comparator.comparingInt(String::length));
    }

    // Task 4
    public static Map<String, Optional<Employee>> groupEmployeesBySalaryRangeWithTopEmployee(List<Employee> employees) {
        return employees.stream()
                .collect(Collectors.groupingBy(
                        employee -> getSalaryRange(employee.getSalary()),
                        Collectors.maxBy(Comparator.comparingDouble(Employee::getSalary))
                ));
    }

    private static String getSalaryRange(double salary) {
        if (salary < 3000) {
            return "< 3000";
        } else if (salary <= 5000) {
            return "3000-5000";
        }
        return "> 5000";
    }

    // Task 5
    public static Optional<Integer> multiplyOddNumbers(List<Integer> numbers) {
        return numbers.stream()
                .filter(number -> number % 2 != 0)
                .reduce((a, b) -> a * b);
    }

    // Task 6
    public static List<String> getUniqueFriendNamesUppercase(List<Person> people) {
        return people.stream()
                .flatMap(person -> person.getFriends().stream())
                .map(Person::getName)
                .map(String::toUpperCase)
                .distinct()
                .collect(Collectors.toList());
    }

    // Task 7
    public static Function<List<Transaction>, Map<String, Double>> summarizeTransactionsByCategory = transactionList ->
            transactionList.stream()
                    .collect(Collectors.groupingBy(
                            Transaction::getCategory,
                            Collectors.summingDouble(Transaction::getAmount)
                    ));

    // Task 8
    public static Optional<String> findSecondMostExpensiveProductName(List<Product> products) {
        return products.stream()
                .sorted(Comparator.comparingDouble(Product::getPrice).reversed())
                .skip(1)
                .map(Product::getName)
                .findFirst();
    }

    // Task 9
    public static List<String> getUppercaseProductNames(Map<Integer, Optional<String>> productNames) {
        return productNames.values().stream()
                .flatMap(Optional::stream)
                .map(String::toUpperCase)
                .collect(Collectors.toList());
    }

    // Task 10
    public static Optional<String> cityWithHighestAverageTemperature(Map<String, List<Integer>> cityTemperatures) {
        return cityTemperatures.entrySet().stream()
                .filter(entry -> !entry.getValue().isEmpty())
                .max(Comparator.comparingDouble(entry ->
                        entry.getValue().stream()
                                .mapToInt(Integer::intValue)
                                .average()
                                .orElse(Double.NEGATIVE_INFINITY)
                ))
                .map(Map.Entry::getKey);
    }

    static class Employee {
        private final String name;
        private final double salary;

        public Employee(String name, double salary) {
            this.name = name;
            this.salary = salary;
        }

        public String getName() {
            return name;
        }

        public double getSalary() {
            return salary;
        }

        @Override
        public String toString() {
            return "Employee{name='" + name + "', salary=" + salary + "}";
        }
    }

    static class Person {
        private final String name;
        private List<Person> friends = new ArrayList<>();

        public Person(String name) {
            this.name = name;
        }

        public String getName() {
            return name;
        }

        public List<Person> getFriends() {
            return friends;
        }

        public void setFriends(List<Person> friends) {
            this.friends = friends;
        }

        @Override
        public String toString() {
            return "Person{name='" + name + "'}";
        }
    }

    static class Transaction {
        private final double amount;
        private final String category;

        public Transaction(double amount, String category) {
            this.amount = amount;
            this.category = category;
        }

        public double getAmount() {
            return amount;
        }

        public String getCategory() {
            return category;
        }

        @Override
        public String toString() {
            return "Transaction{amount=" + amount + ", category='" + category + "'}";
        }
    }

    static class Product {
        private final String name;
        private final double price;

        public Product(String name, double price) {
            this.name = name;
            this.price = price;
        }

        public String getName() {
            return name;
        }

        public double getPrice() {
            return price;
        }

        @Override
        public String toString() {
            return "Product{name='" + name + "', price=" + price + "}";
        }
    }
}
