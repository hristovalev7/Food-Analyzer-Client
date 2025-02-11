package bg.sofia.uni.fmi.mjt.barcode;

import bg.sofia.uni.fmi.mjt.exception.BarcodeDecodeException;
import bg.sofia.uni.fmi.mjt.logger.Logger;
import com.google.zxing.BinaryBitmap;
import com.google.zxing.LuminanceSource;
import com.google.zxing.MultiFormatReader;
import com.google.zxing.NotFoundException;
import com.google.zxing.Result;
import com.google.zxing.client.j2se.BufferedImageLuminanceSource;
import com.google.zxing.common.HybridBinarizer;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.nio.file.Path;

public class BarcodeDecoder {
    private final Logger logger;

    public BarcodeDecoder(Logger logger) {
        this.logger = logger;
    }

    public String decode(Path path) throws BarcodeDecodeException {
        Result result;
        try {
            BufferedImage barcodeImage = ImageIO.read(new File(path.toAbsolutePath().toString()));
            LuminanceSource source = new BufferedImageLuminanceSource(barcodeImage);
            BinaryBitmap bitmap = new BinaryBitmap(new HybridBinarizer(source));
            result = new MultiFormatReader().decode(bitmap);
        } catch (IOException | NotFoundException e) {
            logger.log(e);
            throw new BarcodeDecodeException("There was a problem decoding the barcode", e);
        }
        return result.getText();
    }
}
