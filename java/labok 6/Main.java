import java.util.*;

class Message {
    private final String from;
    private final String to;
    private final String text;

    public Message(String from, String to, String text) {
        this.from = from;
        this.to = to;
        this.text = text;
    }

    public String getFrom() {
        return from;
    }

    public String getTo() {
        return to;
    }

    public String getText() {
        return text;
    }
}

class ChatServer {
    private final List<Message> messages = new ArrayList<>();

    public synchronized void sendMessage(Message message) {
        messages.add(message);

        System.out.println("[SERVER] " + message.getFrom()
                + " надіслав повідомлення для " + message.getTo()
                + ": " + message.getText());

        notifyAll();
    }

    public synchronized Message receiveMessage(String userName) {
        while (true) {
            for (int i = 0; i < messages.size(); i++) {
                Message message = messages.get(i);

                if (message.getTo().equals(userName)) {
                    messages.remove(i);
                    return message;
                }
            }

            try {
                wait();
            } catch (InterruptedException e) {
                System.out.println(userName + " завершив очікування повідомлень.");
                return null;
            }
        }
    }
}

class User implements Runnable {
    private final String name;
    private final ChatServer server;
    private final Map<String, List<String>> outgoingMessages;

    public User(String name, ChatServer server, Map<String, List<String>> outgoingMessages) {
        this.name = name;
        this.server = server;
        this.outgoingMessages = outgoingMessages;
    }

    @Override
    public void run() {
        System.out.println(name + " підключився до чату. Потік: "
                + Thread.currentThread().getName());

        sendOwnMessages();

        receiveSeveralMessages();

        System.out.println(name + " вийшов із чату.");
    }

    private void sendOwnMessages() {
        for (Map.Entry<String, List<String>> entry : outgoingMessages.entrySet()) {
            String receiver = entry.getKey();
            List<String> texts = entry.getValue();

            for (String text : texts) {
                server.sendMessage(new Message(name, receiver, text));

                try {
                    Thread.sleep(500);
                } catch (InterruptedException e) {
                    System.out.println(name + " був примусово зупинений під час надсилання.");
                    return;
                }
            }
        }
    }

    private void receiveSeveralMessages() {
        for (int i = 0; i < 2; i++) {
            Message message = server.receiveMessage(name);

            if (message != null) {
                System.out.println("[" + name + " отримав] від "
                        + message.getFrom() + ": " + message.getText());
            }
        }
    }
}

public class Main {
    public static void main(String[] args) {
        ChatServer server = new ChatServer();

        Map<String, List<String>> messagesFromAnna = new HashMap<>();
        messagesFromAnna.put("Bogdan", Arrays.asList(
                "Привіт, Богдан!",
                "Як справи?"
        ));
        messagesFromAnna.put("Oleg", Arrays.asList(
                "Олеже, ти вже зробив лабораторну?"
        ));

        Map<String, List<String>> messagesFromBogdan = new HashMap<>();
        messagesFromBogdan.put("Anna", Arrays.asList(
                "Привіт, Анно!",
                "Так, усе добре."
        ));
        messagesFromBogdan.put("Oleg", Arrays.asList(
                "Олеже, підключайся до обговорення."
        ));

        Map<String, List<String>> messagesFromOleg = new HashMap<>();
        messagesFromOleg.put("Anna", Arrays.asList(
                "Ще доробляю лабораторну.",
                "Можеш пояснити потоки?"
        ));
        messagesFromOleg.put("Bogdan", Arrays.asList(
                "Так, я тут."
        ));

        Thread annaThread = new Thread(new User("Anna", server, messagesFromAnna));
        Thread bogdanThread = new Thread(new User("Bogdan", server, messagesFromBogdan));
        Thread olegThread = new Thread(new User("Oleg", server, messagesFromOleg));

        annaThread.setName("User-Thread-Anna");
        bogdanThread.setName("User-Thread-Bogdan");
        olegThread.setName("User-Thread-Oleg");

        annaThread.setPriority(Thread.MAX_PRIORITY);
        bogdanThread.setPriority(Thread.NORM_PRIORITY);
        olegThread.setPriority(Thread.MIN_PRIORITY);

        annaThread.start();
        bogdanThread.start();
        olegThread.start();

        try {
            annaThread.join();
            bogdanThread.join();
            olegThread.join();
        } catch (InterruptedException e) {
            System.out.println("Головний потік був перерваний.");
        }

        System.out.println("Роботу чату завершено.");
    }
}