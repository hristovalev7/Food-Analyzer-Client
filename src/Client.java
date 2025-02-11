import bg.sofia.uni.fmi.mjt.parser.InputParser;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.util.Scanner;

public class Client {
    private static final int SERVER_PORT = 7777;
    private static final String SERVER_HOST = "localhost";

    public static void main(String[] args) {
        try (Socket socket = new Socket(SERVER_HOST, SERVER_PORT);
             PrintWriter writer = new PrintWriter(socket.getOutputStream(), true);
             BufferedReader reader = new BufferedReader(new InputStreamReader(socket.getInputStream()));
             Scanner scanner = new Scanner(System.in)) {

            while (true) {
                System.out.print("Enter message: ");
                String input = InputParser.getCommand(scanner.nextLine());

                if ("quit".equals(input)) {
                    break;
                }

                System.out.println("Sending message <" + input + "> to the server...");

                writer.println(input);

                String reply = reader.readLine();
                System.out.println("The server replied <" + reply + ">");
            }

        } catch (IOException e) {
            //TODO: custom  runtime exception
            throw new RuntimeException("There is a problem with the network communication", e);
        }
    }
}
