package bg.sofia.uni.fmi.mjt.parser;

import bg.sofia.uni.fmi.mjt.barcode.BarcodeDecoder;

import java.nio.file.Path;

public class InputParser {
    private static final int COMMAND = 0;
    private static final String BARCODE_COMMAND = "get-food-by-barcode";
    private static final String IMAGE_OPTION = "--img=";
    private static final String CODE_OPTION = "--code=";

    public static String getCommand(String input) {
        if (input == null) {
            return "";
        }

        String normalizedInput = normalize(input);
        String[] arguments = normalizedInput.split(" ");

        if (arguments[COMMAND].equals(BARCODE_COMMAND)) {
            return handleBarcode(arguments);
        }
        return normalizedInput;
    }

    private static String handleBarcode(String[] arguments) {
        Path image = null;
        String code = null;

        for (String argument : arguments) {
            if (argument.startsWith(CODE_OPTION)) {
                code = argument.substring(CODE_OPTION.length());
            } else if (argument.startsWith(IMAGE_OPTION)) {
                image = Path.of(argument.substring(IMAGE_OPTION.length()));
            }
        }

        return constructBarcodeRequest(image, code);
    }

    private static String constructBarcodeRequest(Path image, String code) {
        if (code != null) {
            return BARCODE_COMMAND + " " + code;
        }
        if (image == null) {
            return BARCODE_COMMAND;
        }
        return BARCODE_COMMAND + " " + BarcodeDecoder.decode(image);
    }

    private static String normalize(String input) {
        return input
            .strip()
            .replaceAll("\\s+", " ");
    }
}
