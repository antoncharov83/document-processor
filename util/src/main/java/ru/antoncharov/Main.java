package ru.antoncharov;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Objects;

public class Main {
    public static void main(String[] args) throws Exception {
        Path path = Path.of(Objects.requireNonNull(Main.class.getResource("/input.txt")).toURI());

        String content = Files.readString(path).trim();
        int number = Integer.parseInt(content);
        System.out.println("Прочитано число: " + number);

        try (var client = HttpClient.newHttpClient()) {
            for (int i = 0; i < number; i++) {
                var request = HttpRequest.newBuilder()
                        .uri(URI.create("http://localhost:8080/api/v1/documents"))
                        .header("Content-Type", "application/json")
                        .POST(HttpRequest.BodyPublishers.ofString("{\"author\": \"util\"," +
                                " \"title\": \"title_" + i + "\"}"))
                        .build();

                var response = client.send(request, HttpResponse.BodyHandlers.ofString());
                // 3. Вывод результата
                System.out.println("Статус ответа: " + response.statusCode());
                System.out.println("Тело ответа: " + response.body());
            }
        }
    }
}
