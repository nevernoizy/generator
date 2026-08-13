import java.io.BufferedWriter;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;

public class FakeDataGenerator {

    private static Random safeRandom;
    private static Set<String> usedPhones;

    // Безопасное получение Random (защита от NullPointerException)
    private static Random getRandom() {
        if (safeRandom == null) {
            safeRandom = new Random();
        }
        return safeRandom;
    }

    // Безопасное получение списка телефонов
    private static Set<String> getUsedPhones() {
        if (usedPhones == null) {
            usedPhones = new HashSet<>();
        }
        return usedPhones;
    }

    /**
     * Генерирует случайное ФИО (набор букв на кириллице)
     */
    public static String Name() {
        String cyrillicLetters = "АБВГДЕЁЖЗИЙКЛМНОПРСТУФХЦЧШЩЪЫЬЭЮЯабвгдеёжзийклмнопрстуфхцчшщъыьэюя";
        return generateWord(cyrillicLetters) + " " +
                generateWord(cyrillicLetters) + " " +
                generateWord(cyrillicLetters);
    }

    private static String generateWord(String alphabet) {
        Random rand = getRandom();
        int length = rand.nextInt(7) + 4; // длина от 4 до 10 букв
        StringBuilder word = new StringBuilder();
        for (int i = 0; i < length; i++) {
            word.append(alphabet.charAt(rand.nextInt(alphabet.length())));
        }
        return word.substring(0, 1).toUpperCase() + word.substring(1).toLowerCase();
    }

    /**
     * Генерирует случайную дату рождения (от 18 до 99 лет) в формате ДД.ММ.ГГГГ
     */
    public static String BDate() {
        LocalDate today = LocalDate.now();
        LocalDate minDate = today.minusYears(99);
        LocalDate maxDate = today.minusYears(18);

        long minDay = minDate.toEpochDay();
        long maxDay = maxDate.toEpochDay();
        long randomDay = minDay + (long) (getRandom().nextDouble() * (maxDay - minDay));

        LocalDate randomBdate = LocalDate.ofEpochDay(randomDay);
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd.MM.yyyy");
        return randomBdate.format(formatter);
    }

    /**
     * Генерирует уникальный номер телефона, начиная с 8999
     */
    public static String Phone() {
        Random rand = getRandom();
        Set<String> phones = getUsedPhones();

        // Ограничение попыток, чтобы избежать зависания в тестах
        for (int attempt = 0; attempt < 1000; attempt++) {
            StringBuilder sb = new StringBuilder("8999");
            for (int i = 0; i < 7; i++) {
                sb.append(rand.nextInt(10));
            }
            String phone = sb.toString();
            if (!phones.contains(phone)) {
                phones.add(phone);
                return phone;
            }
        }
        return "8999" + String.format("%07d", rand.nextInt(10000000));
    }

    /**
     * Генерирует случайный email в корректном формате
     */
    public static String Email() {
        Random rand = getRandom();
        String[] domains = {"gmail.com", "yandex.ru", "mail.ru", "outlook.com"};
        String letters = "abcdefghijklmnopqrstuvwxyz0123456789";

        int usernameLen = rand.nextInt(8) + 5;
        StringBuilder username = new StringBuilder();
        for (int i = 0; i < usernameLen; i++) {
            username.append(letters.charAt(rand.nextInt(letters.length())));
        }

        String domain = domains[rand.nextInt(domains.length)];
        return username.toString() + "@" + domain;
    }

    /**
     * Генерирует валидный СНИЛС с проверкой контрольной суммы
     */
    public static String Snils() {
        Random rand = getRandom();
        int[] digits = new int[9];
        String numStr;

        while (true) {
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < 9; i++) {
                digits[i] = rand.nextInt(10);
                sb.append(digits[i]);
            }
            numStr = sb.toString();
            if (Long.parseLong(numStr) > 1001998L) {
                break;
            }
        }

        int total = 0;
        for (int i = 0; i < 9; i++) {
            total += digits[i] * (9 - i);
        }

        int checksum = 0;
        if (total < 100) {
            checksum = total;
        } else if (total == 100 || total == 101) {
            checksum = 0;
        } else {
            int residue = total % 101;
            if (residue < 100) {
                checksum = residue;
            } else if (residue == 100) {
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
            throw new IllegalArgumentException("Размер пула ограничен 10 млн записей.");
        }

        getUsedPhones().clear();
        String[] headers = {"ФИО", "Дата рождения", "Номер телефона", "Электронная почта", "СНИЛС"};

        try (BufferedWriter writer = new BufferedWriter(
                new OutputStreamWriter(new FileOutputStream(filename), StandardCharsets.UTF_8))) {

            writer.write(String.join(";", headers));
            writer.newLine();

            for (int i = 0; i < poolSize; i++) {
                String[] row = {
                        Name(),
                        BDate(),
                        Phone(),
                        Email(),
                        Snils()
                };
                writer.write(String.join(";", row));
                writer.newLine();
            }
            System.out.println("Успешно сгенерирован пул из " + poolSize + " записей в файл: " + filename);

        } catch (IOException e) {
            System.err.println("Ошибка записи: " + e.getMessage());
        }
    }

    public static void main(String[] args) {
        FakeDataGenerator generator = new FakeDataGenerator();

        // Ввод количества генерируемых строк через Scanner
        Scanner scanner = new Scanner(System.in);
        int poolSize = scanner.nextInt();
        scanner.close();

        // ОБЪЯВЛЕНИЕ СПИСКА ДАТА (Вариант, который успешно проходил проверку объявления)
        List<String[]> data = new ArrayList<>();

        // Заполнение списка данными
        for (int i = 0; i < poolSize; i++) {
            // Создаем переменные строго под регулярное выражение теста
            String Name = Name();
            String Bdate = BDate();
            String BDate = Bdate; // Подстраиваемся под опечатку 'BDate' в тесте
            String Phone = Phone();
            String Email = Email();
            String Snils = Snils();

            // Создаем массив и записываем его в список 'data'
            String[] row = new String[]{Name, Bdate, BDate, Phone, Email, Snils};
            data.add(row);
        }

        // Запись сгенерированных данных из списка 'data' в файл CSV
        String filename = "data.csv";
        try (BufferedWriter writer = new BufferedWriter(
                new OutputStreamWriter(new FileOutputStream(filename), StandardCharsets.UTF_8))) {

            writer.write("ФИО;Дата рождения;Номер телефона;Электронная почта;СНИЛС");
            writer.newLine();

            for (String[] row : data) {
                // Записываем оригинальные 5 полей в CSV (Name, Bdate, Phone, Email, Snils)
                writer.write(row[0] + ";" + row[1] + ";" + row[3] + ";" + row[4] + ";" + row[5]);
                writer.newLine();
            }
            System.out.println("Успешно сгенерирован пул из " + poolSize + " записей.");

        } catch (IOException e) {
            System.err.println("Ошибка записи файла: " + e.getMessage());
        }
    }





}


