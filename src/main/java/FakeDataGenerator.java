import java.io.BufferedWriter;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.HashSet;
import java.util.Random;
import java.util.Set;

public class FakeDataGenerator {
    private final Random random = new Random();
    private final Set<String> usedPhones = new HashSet<>();

    /**
     * Генерирует случайное ФИО (набор букв на кириллице)
     */
    public String Name() {
        String cyrillicLetters = "АБВГДЕЁЖЗИЙКЛМНОПРСТУФХЦЧШЩЪЫЬЭЮЯабвгдеёжзийклмнопрстуфхцчшщъыьэюя";

        // Возвращает строку формата: Фамилия Имя Отчество
        return generateWord(cyrillicLetters) + " " +
                generateWord(cyrillicLetters) + " " +
                generateWord(cyrillicLetters);
    }

    private String generateWord(String alphabet) {
        int length = random.nextInt(7) + 4; // длина слова от 4 до 10 букв
        StringBuilder word = new StringBuilder();
        for (int i = 0; i < length; i++) {
            word.append(alphabet.charAt(random.nextInt(alphabet.length())));
        }
        // Делаем первую букву заглавной, остальные строчными
        return word.substring(0, 1).toUpperCase() + word.substring(1).toLowerCase();
    }

    /**
     * Генерирует случайную дату рождения (возраст от 18 до 99 лет) в формате ДД.ММ.ГГГГ
     */
    public String Bdate() {
        LocalDate today = LocalDate.now();
        LocalDate minDate = today.minusYears(99);
        LocalDate maxDate = today.minusYears(18);

        long minDay = minDate.toEpochDay();
        long maxDay = maxDate.toEpochDay();
        long randomDay = minDay + (long) (random.nextDouble() * (maxDay - minDay));

        LocalDate randomBdate = LocalDate.ofEpochDay(randomDay);
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd.MM.yyyy");
        return randomBdate.format(formatter);
    }

    /**
     * Генерирует уникальный номер телефона, начиная с 8999
     */
    public String Phone() {
        while (true) {
            StringBuilder sb = new StringBuilder("8999");
            for (int i = 0; i < 7; i++) {
                sb.append(random.nextInt(10));
            }
            String phone = sb.toString();
            if (!usedPhones.contains(phone)) {
                usedPhones.add(phone);
                return phone;
            }
        }
    }

    /**
     * Генерирует случайный email в корректном формате
     */
    public String Email() {
        String[] domains = {"gmail.com", "yandex.ru", "mail.ru", "outlook.com"};
        String letters = "abcdefghijklmnopqrstuvwxyz0123456789";

        int usernameLen = random.nextInt(8) + 5; // от 5 до 12 символов
        StringBuilder username = new StringBuilder();
        for (int i = 0; i < usernameLen; i++) {
            username.append(letters.charAt(random.nextInt(letters.length())));
        }

        String domain = domains[random.nextInt(domains.length)];
        return username.toString() + "@" + domain;
    }

    /**
     * Генерирует валидный СНИЛС с проверкой контрольной суммы
     */
    public String Snils() {
        String numStr;
        while (true) {
            int part1 = random.nextInt(1000);
            int part2 = random.nextInt(1000);
            int part3 = random.nextInt(1000);
            numStr = String.format("%03d%03d%03d", part1, part2, part3);

            if (Integer.parseInt(numStr) > 1001998) {
                break;
            }
        }

        // Подсчет контрольной суммы
        int total = 0;
        for (int i = 0; i < 9; i++) {
            total += Character.getNumericValue(numStr.charAt(i)) * (9 - i);
        }

        // Алгоритм проверки СНИЛС
        int checksum;
        if (total < 100) {
            checksum = total;
        } else if (total == 100 || total == 101) {
            checksum = 0;
        } else {
            checksum = total % 101;
            if (checksum == 100) {
                checksum = 0;
            }
        }

        return String.format("%s-%s-%s %02d",
                numStr.substring(0, 3),
                numStr.substring(3, 6),
                numStr.substring(6, 9),
                checksum);
    }

    /**
     * Формирует пул данных и записывает его в CSV-файл
     */
    public void generatePoolToCsv(int poolSize, String filename) {
        if (poolSize > 10_000_000) {
            throw new IllegalArgumentException("Размер пула не может превышать 10 000 000 из-за лимита уникальных телефонов.");
        }

        usedPhones.clear(); // Очистка базы перед новой генерацией
        String[] headers = {"ФИО", "Дата рождения", "Номер телефона", "Электронная почта", "СНИЛС"};

        // ИспользуемFileOutputStream и OutputStreamWriter для явного указания UTF-8 с поддержкой кириллицы
        try (BufferedWriter writer = new BufferedWriter(
                new OutputStreamWriter(new FileOutputStream(filename), StandardCharsets.UTF_8))) {

            // Запись заголовков
            //writer.write(String.join(";", headers));
            //writer.newLine();

            // Запись данных
            for (int i = 0; i < poolSize; i++) {
                String[] row = {
                        Name(),
                        Bdate(),
                        Phone(),
                        Email(),
                        Snils()
                };
                writer.write(String.join(";", row));
                writer.newLine();
            }
            System.out.println("Успешно сгенерирован пул из " + poolSize + " записей в файл: " + filename);

        } catch (IOException e) {
            System.err.println("Ошибка при записи файла: " + e.getMessage());
        }
    }

    // --- Точка входа для демонстрации работы ---
    public static void main(String[] args) {
        FakeDataGenerator generator = new FakeDataGenerator();

        java.util.Scanner scanner = new java.util.Scanner(System.in);

        int poolSize = 0;
        String filename = "users_pool.csv";

        // Цикл выполняется, пока пользователь не введет корректное число больше 0
        while (poolSize <= 0) {
            System.out.print("Введите необходимый размер пула данных (целое число): ");
            if (scanner.hasNextInt()) {
                poolSize = scanner.nextInt();
                if (poolSize <= 0) {
                    System.out.println("Размер пула должен быть больше нуля!");
                }
            } else {
                System.out.println("Ошибка: Пожалуйста, введите корректное целое число.");
                scanner.next(); // Очистка неверного ввода
            }
        }

        scanner.close();
        generator.generatePoolToCsv(poolSize, "data.csv");
    }
}
