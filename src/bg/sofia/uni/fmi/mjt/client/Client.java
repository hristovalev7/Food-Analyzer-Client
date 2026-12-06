package bg.sofia.uni.fmi.mjt.client;

import bg.sofia.uni.fmi.mjt.food.Food;
import bg.sofia.uni.fmi.mjt.food.Nutrient;
import bg.sofia.uni.fmi.mjt.food.NutrientId;
import bg.sofia.uni.fmi.mjt.logger.Logger;
import bg.sofia.uni.fmi.mjt.parser.InputParser;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.lang.reflect.Type;
import java.net.Socket;
import java.util.List;
import java.util.Scanner;
import java.util.Set;

public class Client {
    private static final int SERVER_PORT = 7777;
    private static final String SERVER_HOST = "localhost";
    private static final String EMPTY_RESPONSE = "[]";
    private static final Set<Integer> NUTRIENTS =
        Set.of(NutrientId.PROTEIN, NutrientId.FAT, NutrientId.ENERGY, NutrientId.CARBOHYDRATE, NutrientId.FIBER);
    private static final Type LIST_TYPE = new TypeToken<List<Food>>() {
    }.getType();

    private final Gson gson;
    private final Logger logger;

    private boolean running;

    public Client() {
        this.running = false;
        this.gson = new Gson();
        this.logger = new Logger();
    }

    public Logger getLogger() {
        return logger;
    }

    public void start() {
        running = true;
        run();
    }

    public void stop() {
        running = false;
        logger.log("Client stopped");
    }

    private void run() {
        try (Socket socket = new Socket(SERVER_HOST, SERVER_PORT);
             PrintWriter writer = new PrintWriter(socket.getOutputStream(), true);
             BufferedReader reader = new BufferedReader(new InputStreamReader(socket.getInputStream()));
             Scanner scanner = new Scanner(System.in)) {
            logger.log("Client started");
            while (running) {
                System.out.print("Request: ");
                InputParser parser = new InputParser(this);
                String input = parser.getCommand(scanner.nextLine());
                if (input.isEmpty()) {
                    continue;
                }

                writer.println(input + "\0");
                logger.log("Sent: " + input + " to the server");
                String response = reader.readLine();
                handleResponse(response);
                logger.log("Received a response from the server");
            }

        } catch (IOException e) {
            logger.log(e);
            System.out.println("There was an error connecting to the server. Logs are available in" +
                Logger.LOG_DIRECTORY.toAbsolutePath());
        } finally {
            logger.close();
        }
    }

    private void handleResponse(String response) {
        if (response.equals(EMPTY_RESPONSE)) {
            System.out.println("The server returned an empty response.");
            return;
        }
        List<Food> foods = gson.fromJson(response, LIST_TYPE);
        printFoods(foods);
    }

    private void printFoods(List<Food> foods) {
        if (foods == null) {
            return;
        }

        for (Food food : foods) {
            System.out.println("Name: " + food.description());
            System.out.println("Barcode: " + food.gtinUpc());
            System.out.println("FDC ID: " + food.fdcId());
            System.out.println("Ingredients: " + food.ingredients());
            List<Nutrient> nutrients = food.foodNutrients()
                .stream()
                .filter(nutrient -> NUTRIENTS.contains(nutrient.nutrientId()))
                .toList();

            printNutrients(nutrients);
            System.out.println();
        }
    }

    private void printNutrients(List<Nutrient> nutrients) {
        for (Nutrient nutrient : nutrients) {
            System.out.println(nutrient.name() + ": " + nutrient.amount() + " " + nutrient.unitName());
        }
    }
}
