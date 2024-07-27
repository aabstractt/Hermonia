package it.bitrule.hermonia.task;

import cn.nukkit.Player;
import cn.nukkit.entity.data.Skin;
import it.bitrule.hermonia.Hermonia;
import lombok.Data;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;

@RequiredArgsConstructor @Data
public final class UpdatePlayerSkinAsyncTask implements Runnable {

    public final static @NonNull String MAIN_DIRECTORY = "/home/temp";

    private final @NonNull Player player;
    private final @NonNull String cosmeticName;

    private final @NonNull Skin originalSkin;

    /**
     * When an object implementing interface {@code Runnable} is used
     * to create a thread, starting the thread causes the object's
     * {@code run} method to be called in that separately executing
     * thread.
     * <p>
     * The general contract of the method {@code run} is that it may
     * take any action whatsoever.
     *
     * @see Thread#run()
     */
    @Override
    public void run() {
        File skinFile = new File(MAIN_DIRECTORY + "/skins/" + this.player.getLoginChainData().getXUID() + ".png");
        if (!skinFile.exists() || readSkinDataFromPNG(skinFile).length != this.originalSkin.getSkinData().data.length){
            this.createSkinPath(skinFile, this.originalSkin.getSkinData().data.length);
        }

        try {
            // Load the "down" image
            BufferedImage down = ImageIO.read(skinFile);
            // Load the "upper" image
            BufferedImage upper = ImageIO.read(new File(MAIN_DIRECTORY + "/textures/" + this.cosmeticName.toLowerCase() + "/img.png"));

            // Prepare the "upper" image with transparency
            Graphics2D gUpper = upper.createGraphics();
            gUpper.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1.0f));
            gUpper.drawImage(upper, 0, 0, null);
            gUpper.dispose();

            // Prepare the "down" image to receive the "upper" image
            Graphics2D gDown = down.createGraphics();
            gDown.setComposite(AlphaComposite.getInstance(AlphaComposite.DST_OVER, 1.0f));
            gDown.drawImage(upper, 0, 0, 128, 128, null);
            gDown.dispose();

            // Save the merged image
            File output = new File(MAIN_DIRECTORY + "/temp.png");
            ImageIO.write(down, "PNG", output);

            Skin skin = new Skin();
            skin.setSkinData(readSkinDataFromPNG(output));
            skin.setSkinId(UUID.randomUUID().toString());
            skin.setCapeData(player.getSkin().getCapeData());
            skin.setGeometryName("geometry.humanoid.custom");
            skin.setGeometryData(readCosmeticFile(this.cosmeticName));

            player.setSkin(skin);
        } catch (IOException e) {
            e.printStackTrace(System.err);
        }
    }

    public byte[] readSkinDataFromPNG(@NonNull File file) {
        try {
            BufferedImage img = ImageIO.read(file);
            if (img == null) {
                throw new RuntimeException("Failed to load skin image");
            }

            int width = img.getWidth();
            int height = img.getHeight();

            if (width <= 0 || height <= 0) {
                throw new RuntimeException("Invalid image size");
            }

            byte[] bytes = new byte[width * height * 4];
            int bytePos = 0;

            for (int y = 0; y < height; y++) {
                for (int x = 0; x < width; x++) {
                    int rgba = img.getRGB(x, y);
                    bytes[bytePos++] = (byte) ((rgba >> 16) & 0xFF); // Red
                    bytes[bytePos++] = (byte) ((rgba >> 8) & 0xFF);  // Green
                    bytes[bytePos++] = (byte) (rgba & 0xFF);         // Blue
                    bytes[bytePos++] = (byte) (((~(rgba >> 24)) << 1) & 0xFF); // Alpha
                }
            }

            return bytes;
        } catch (IOException e) {
            throw new RuntimeException("Failed to read skin image", e);
        }
    }

    public static String readCosmeticFile(String cosmeticName) throws IOException {
        Path filePath = Paths.get(MAIN_DIRECTORY, "textures", cosmeticName.toLowerCase(), "geometry.json");
        if (!filePath.toFile().exists()) {
            throw new IllegalArgumentException("Cosmetic file not found");
        }

        String fileContents = new String(Files.readAllBytes(filePath));
        if (fileContents.isEmpty()) {
            throw new IllegalArgumentException("Invalid cosmetic file");
        }

        return fileContents;
    }

    private void createSkinPath(@NonNull File skinFile, int size) {
        int skinPos = 0;
        int width = switch (size) {
            case 64 * 32 * 4, 64 * 64 * 4 -> 64;
            case 128 * 128 * 4 -> 128;
            default -> throw new IllegalArgumentException("Unexpected skin data size");
        };
        int height = switch (size) {
            case 64 * 32 * 4 -> 32;
            case 64 * 64 * 4 -> 64;
            case 128 * 128 * 4 -> 128;
            default -> throw new IllegalArgumentException("Unexpected skin data size");
        };

// Ajustar el tamaño de la imagen según las dimensiones calculadas
        BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB_PRE);
        Graphics2D g2d = image.createGraphics();

// Limpiar el fondo para asegurar transparencia total
        g2d.setComposite(AlphaComposite.Clear);
        g2d.fillRect(0, 0, width, height);

// Preparar para dibujar sobre el fondo transparente
        g2d.setComposite(AlphaComposite.Src);

        System.out.println("Skin size: " + size);
        System.out.println("Width: " + width);
        System.out.println("Height: " + height);

        byte[] originalSkinData = this.originalSkin.getSkinData().data;
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                int r = originalSkinData[skinPos++] & 0xFF;
                int g = originalSkinData[skinPos++] & 0xFF;
                int b = originalSkinData[skinPos++] & 0xFF;
                // Asegúrate de que el cálculo de alpha sea correcto para tus datos
                int a = 255 - ((originalSkinData[skinPos++] & 0xFF) / 2); // Ejemplo de ajuste
                int col = (a << 24) | (r << 16) | (g << 8) | b;
                image.setRGB(x, y, col);
            }
        }

        g2d.dispose();

// Guardar la imagen
        try {
            ImageIO.write(image, "PNG", skinFile);
        } catch (Exception e) {
            Hermonia.getInstance().getLogger().error("Failed to save the skin for " + this.player.getName(), e);
        }
    }
}