package bg.sofia.uni.fmi.mjt.parser;

import bg.sofia.uni.fmi.mjt.barcode.BarcodeDecoder;
import bg.sofia.uni.fmi.mjt.client.Client;
import bg.sofia.uni.fmi.mjt.exception.BarcodeDecodeException;

import java.nio.file.InvalidPathException;
import java.nio.file.Path;

public class InputParser {
    private static final int COMMAND = 0;
    private static final String EMPTY_QUERY = "";
    private static final String BARCODE_COMMAND = "get-food-by-barcode";
    private static final String IMAGE_OPTION = "--img=";
    private static final String CODE_OPTION = "--code=";
    private static final String QUIT_COMMAND = "quit";

    private final Client client;

    public InputParser(Client client) {
        this.client = client;
    }

    public String getCommand(String input) {
        if (input == null) {
            return EMPTY_QUERY;
        }

        String normalizedInput = normalize(input);
        String[] arguments = normalizedInput.split(" ");

        if (arguments[COMMAND].equals(BARCODE_COMMAND)) {
            return handleBarcode(arguments);
        } else if (arguments[COMMAND].equals(QUIT_COMMAND)) {
            client.stop();
            return EMPTY_QUERY;
        }

        return normalizedInput;
    }

    private String normalize(String input) {
        return input
            .strip()
            .replaceAll("\\s+", " ");
    }

    private String handleBarcode(String[] arguments) {
        Path image = null;
        String code = null;

        for (String argument : arguments) {
            if (argument.startsWith(CODE_OPTION)) {
                code = argument.substring(CODE_OPTION.length());
            } else if (argument.startsWith(IMAGE_OPTION)) {
                image = createPath(argument);
//                String filename = argument.substring(IMAGE_OPTION.length());
//                image = Path.of(filename.replaceAll("\"", ""));
            }
        }

        return constructBarcodeRequest(image, code);
    }

    private Path createPath(String argument) {
        String filePath = argument.substring(IMAGE_OPTION.length());
        Path path;
        try {
            path = Path.of(filePath.replaceAll("\"", ""));
        } catch (InvalidPathException e) {
            System.out.println("Invalid path: " + filePath);
            client.getLogger().log("Invalid path: " + filePath);
            return null;
        }
        return path;
    }

    private String constructBarcodeRequest(Path image, String code) {
        if (code != null) {
            return BARCODE_COMMAND + " " + code;
        }
        if (image == null) {
            return EMPTY_QUERY;
        }

        return decodeImage(image);
    }

    private String decodeImage(Path image) {
        String barcode;
        try {
            barcode = BarcodeDecoder.decode(image);
        } catch (BarcodeDecodeException e) {
            System.out.println("There was a problem decoding the barcode");
            client.getLogger().log(e);
            return EMPTY_QUERY;
        }
        return BARCODE_COMMAND + " " + barcode;
    }
}
