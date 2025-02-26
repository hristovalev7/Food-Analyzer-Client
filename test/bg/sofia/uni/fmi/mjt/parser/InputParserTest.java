package bg.sofia.uni.fmi.mjt.parser;

import bg.sofia.uni.fmi.mjt.client.Client;
import bg.sofia.uni.fmi.mjt.exception.BarcodeDecodeException;
import bg.sofia.uni.fmi.mjt.logger.Logger;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

public class InputParserTest {
    private final Client client = Mockito.mock();
    private final InputParser inputParser = new InputParser(client);

    @Test
    void testNullCommand() {
        String expected = "";
        String actual = inputParser.getCommand(null);
        assertEquals(expected, actual, "When the input is null an empty string should be returned");
    }

    @Test
    void testGetByBarcodeCommandCodeOption() {
        String command = "get-food-by-barcode --code=1234";
        String expected = "get-food-by-barcode 1234";
        String actual = inputParser.getCommand(command);
        assertEquals(expected, actual,
            "The output of the get-food-by-barcode command should be get-food-by-barcode <barcode>");
    }

    @Test
    void testGetByBarcodeCommandCodeOptionExtraWhitespace() {
        String command = "get-food-by-barcode          --code=1234";
        String expected = "get-food-by-barcode 1234";
        String actual = inputParser.getCommand(command);
        assertEquals(expected, actual,
            "Extra whitespaces should be ignored");
    }

    @Test
    void testGetByBarcodeIgnoresImageWhenCodeIsGiven() {
        String command = "get-food-by-barcode --code=1234 --img=PATH";
        String expected = "get-food-by-barcode 1234";
        String actual = inputParser.getCommand(command);
        assertEquals(expected, actual, "The --img option should be ignored when --code is given");
    }

    @Test
    void testStopCommand() {
        String command = "quit";
        String expected = "";
        doNothing().when(client).stop();
        String actual = inputParser.getCommand(command);
        verify(client).stop();
        assertEquals(expected, actual, "Stop needs to be called and the output should be an empty string");
    }

    @Test
    void testGetFoodCommand() {
        String command = "get-food some food";
        String expected = "get-food some food";
        String actual = inputParser.getCommand(command);
        assertEquals(expected, actual, "Commands that are not get-food-by-barcode shouldn't be modified");
    }

    @Test
    void testGetFoodByBarcodeImageOption() {
        String command = "get-food-by-barcode --img=upc-barcode.gif";
        String expected = "get-food-by-barcode 009800146130";
        String actual = inputParser.getCommand(command);
        assertEquals(expected, actual,
            "When the --img option is given without the --code option the barcode from the image should be decoded and returned");
    }

    @Test
    void testGetFoodByBarcodeImageOptionNoBarcode() {
        String command = "get-food-by-barcode --img=upc-barcode.jpg";
        String expected = "";
        Logger logger = Mockito.mock();
        when(client.getLogger()).thenReturn(logger);
        doNothing().when(logger).log(any(BarcodeDecodeException.class));
        String actual = inputParser.getCommand(command);
        verify(logger).log(any(BarcodeDecodeException.class));
        assertEquals(expected, actual, "When there is no barcode in the image an empty string should be returned");
    }
}