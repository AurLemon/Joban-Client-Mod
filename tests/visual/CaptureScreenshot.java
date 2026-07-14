import java.awt.Rectangle;
import java.awt.Robot;
import java.awt.Toolkit;
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;
import java.io.File;

public final class CaptureScreenshot {
    private CaptureScreenshot() {
    }

    public static void main(String[] args) throws Exception {
        long delayMillis = args.length == 0 ? 2000L : Long.parseLong(args[0]);
        long deadline = System.currentTimeMillis() + Math.max(delayMillis, 1000L) + 45000L;
        Robot robot = new Robot();
        Rectangle screen = new Rectangle(Toolkit.getDefaultToolkit().getScreenSize());
        File output = new File(args.length > 1 ? args[1] : "visual-smoke.png");

        Thread.sleep(delayMillis);
        while (System.currentTimeMillis() < deadline) {
            BufferedImage image = robot.createScreenCapture(screen);
            if (hasInGameFrame(image)) {
                ImageIO.write(image, "png", output);
                return;
            }
            Thread.sleep(1000L);
        }
        throw new IllegalStateException("The virtual screen stayed black while capturing the visual smoke test.");
    }

    private static boolean hasInGameFrame(BufferedImage image) {
        int center = image.getRGB(image.getWidth() / 2, image.getHeight() / 2) & 0x00FFFFFF;
        int red = (center >> 16) & 0xFF;
        int green = (center >> 8) & 0xFF;
        int blue = center & 0xFF;
        if (red > 150 && red > green * 1.35 && red > blue * 1.35) {
            return false;
        }

        int nonBlack = 0;
        int samples = 0;
        for (int y = 0; y < image.getHeight(); y += 8) {
            for (int x = 0; x < image.getWidth(); x += 8) {
                int rgb = image.getRGB(x, y) & 0x00FFFFFF;
                if (rgb > 0x00080808) {
                    nonBlack++;
                }
                samples++;
            }
        }
        return nonBlack >= samples / 100;
    }
}
