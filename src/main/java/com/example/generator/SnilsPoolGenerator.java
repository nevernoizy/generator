package com.example.generator;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Random;




public class SnilsPoolGenerator {

    private static final Random RANDOM = new Random();
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("dd.MM.yyyy");

        // Начало диапазона уникальных номеров: 8 999 000 00 00
        private static long currentPhoneSuffix = 0L;

        public static void main(String[] args) {
            int poolSize = 10000; // Размер пула можно менять
            String outputFile = "test_data_pool.csv";

            try (BufferedWriter writer = new BufferedWriter(new FileWriter(outputFile))) {
                // Записываем заголовки CSV
                writer.write("ФИО,Дата рождения,Номер телефона,Электронная почта,СНИЛС");
                writer.newLine();

                for (int i = 0; i < poolSize; i++) {
                    String fio = generateRandomFio();
                    String birthDate = generateRandomBirthDate();
                    String phone = generateUniquePhone();
                    String email = generateRandomEmail();
                    String snils = generateValidSnils();

                    // Сборка строки CSV с экранированием (на случай запятых в ФИО)
                    writer.write(String.format("\"%s\",%s,%s,%s,%s", fio, birthDate, phone, email, snils));
                    writer.newLine();
                }

                System.out.println("Успешно сгенерирован пул из " + poolSize + " записей в файл: " + outputFile);

            } catch (IOException e) {
                System.err.println("Ошибка при записи в файл: " + e.getMessage());
            }
        }

        // 1. Генерация ФИО (случайный набор кириллицы)
        private static String generateRandomFio() {
            return generateWord(5, 10) + " " + generateWord(5, 12) + " " + generateWord(6, 12);
        }

        private static String generateWord(int minLen, int maxLen) {
            int length = minLen + RANDOM.nextInt(maxLen - minLen + 1);
            StringBuilder sb = new StringBuilder();
            // Первая буква заглавная
            sb.append((char) ('А' + RANDOM.nextInt(32)));
            for (int i = 1; i < length; i++) {
                sb.append((char) ('а' + RANDOM.nextInt(32)));
            }
            return sb.toString();
        }

        // 2. Генерация даты рождения (возраст от 18 до 99 лет от текущей даты)
        private static String generateRandomBirthDate() {
            LocalDate today = LocalDate.now();
            int minAge = 18;
            int maxAge = 99;

            LocalDate maxDate = today.minusYears(minAge);
            LocalDate minDate = today.minusYears(maxAge + 1).plusDays(1);

            long minDay = minDate.toEpochDay();
            long maxDay = maxDate.toEpochDay();
            long randomDay = minDay + (long) (RANDOM.nextDouble() * (maxDay - minDay));

            return LocalDate.ofEpochDay(randomDay).format(DATE_FORMATTER);
        }

        // 3. Генерация уникального телефона (начиная с 8999)
        private static String generateUniquePhone() {
            // Гарантирует уникальность за счет инкремента числового хвоста (макс 9 999 999 вариантов)
            if (currentPhoneSuffix > 9999999L) {
                throw new IllegalStateException("Исчерпан лимит уникальных номеров для маски 8999");
            }
            String phone = String.format("8999%07d", currentPhoneSuffix);
            currentPhoneSuffix++;
            return phone;
        }

        // 4. Генерация случайной почты
        private static String generateRandomEmail() {
            String[] domains = {"gmail.com", "yandex.ru", "mail.ru", "outlook.com"};
            StringBuilder leftPart = new StringBuilder();
            String chars = "abcdefghijklmnopqrstuvwxyz0123456789";
            for (int i = 0; i < 8; i++) {
                leftPart.append(chars.charAt(RANDOM.nextInt(chars.length())));
            }
            return leftPart.toString() + "@" + domains[RANDOM.nextInt(domains.length)];
        }

        // 5. Генерация валидного СНИЛС с контрольной суммой
        private static String generateValidSnils() {
            // Генерируем первые 9 цифр (от 001-001-999 до 999-999-999 для корректного расчета КС)
            int firstNine = 100200 + RANDOM.nextInt(999999999 - 100200);
            String base = String.format("%09d", firstNine);

            // Считаем контрольную сумму
            int sum = 0;
            for (int i = 0; i < 9; i++) {
                sum += (base.charAt(i) - '0') * (9 - i);
            }

            int control = sum % 101;
            if (control == 100 || control == 101) {
                control = 0;
            }

            // Форматируем по маске: XXX-XXX-XXX XX
            return String.format("%s-%s-%s %02d",
                    base.substring(0, 3),
                    base.substring(3, 6),
                    base.substring(6, 9),
                    control);
        }
    }


