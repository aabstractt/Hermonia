package it.bitrule.hermonia.components;

import cn.nukkit.Player;
import cn.nukkit.Server;
import cn.nukkit.entity.data.Skin;
import cn.nukkit.network.protocol.PlayerSkinPacket;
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

@RequiredArgsConstructor
public final class SkinProcessor {

    public final static @NonNull String TMP_DIR = "/home/temp/";

    /**
     * The cosmetic to apply
     */
    private final @NonNull String texture;
    /**
     * The skin to apply
     */
    private final @NonNull Player player;
    /**
     * The skin path
     */
    private final @NonNull File selfSkinPath;

    /**
     * Creates a new skin processor
     * @param player the player
     * @param texture the textures to apply
     * @return the skin processor
     */
    public static @NonNull SkinProcessor create(@NonNull Player player, @NonNull String texture) {
        return new SkinProcessor(
                texture,
                player,
                new File(TMP_DIR + "skins/" + player.getLoginChainData().getXUID() + ".png")
        );
    }

    public void beforeInit(byte[] skinData) throws IOException {
        if (this.selfSkinPath.exists()) {
            Skin tempSkin = new Skin();

            tempSkin.setSkinData(ImageIO.read(this.selfSkinPath));

            if (tempSkin.getSkinData().data.length == skinData.length) return;
        }

        this.createSkinPath(
                this.selfSkinPath,
                skinData
        );
    }

    /**
     * Performs the skin processing
     * @param merge whether to merge the skin with the cosmetic
     * @throws IOException if an error occurs while processing the skin
     */
    public void perform0(boolean merge) throws IOException {
        /*File texturePath = new File(TMP_DIR + "textures/" + this.cosmeticName.toLowerCase() + "/img.png");
        if (!texturePath.exists()) {
            throw new RuntimeException("Unable to find the texture path");
        }

        BufferedImage upper = ImageIO.read(texturePath);
        if (upper == null) {
            throw new RuntimeException("Failed to load skin image");
        }

        BufferedImage finalImage;
        if (merge) {
            // Carga las imágenes de la skin y la textura
            BufferedImage down = ImageIO.read(this.selfSkinPath);

            // Configura transparencia en la textura
            Graphics2D g2d = down.createGraphics();
            g2d.setComposite(AlphaComposite.SrcOver);

            g2d.drawImage(upper, 0, 0, null);

            g2d.dispose();

            // Guarda la imagen combinada en un archivo temporal
            File tempFile = new File(TMP_DIR + "temp.png");
            ImageIO.write(down, "png", tempFile);

            finalImage = ImageIO.read(tempFile);
        } else {
            finalImage = upper;
        }*/
    }

    public void perform(boolean merge) throws IOException {
        File texturePath = new File(TMP_DIR + "textures/" + texture.toLowerCase() + "/img.png");
        if (!texturePath.exists()) {
            throw new RuntimeException("Unable to find the texture path");
        }

        if (!this.selfSkinPath.exists()) {
            throw new RuntimeException("Unable to find the skin path");
        }

        BufferedImage upper = ImageIO.read(texturePath);
        if (upper == null) {
            throw new RuntimeException("Failed to load skin image");
        }

        File tempFile = new File(TMP_DIR + "temp" + this.player.getName() + ".png");

        BufferedImage last;
        if (merge) {
            // Carga las imágenes de la skin y la textura
            BufferedImage down = ImageIO.read(this.selfSkinPath);

            // Configura transparencia en la textura
            Graphics2D g2d = down.createGraphics();
            g2d.setComposite(AlphaComposite.SrcOver);
            g2d.drawImage(upper, 0, 0, null);

            g2d.dispose();

            // Guarda la imagen combinada en un archivo temporal
            ImageIO.write(down, "png", tempFile);

            last = ImageIO.read(tempFile);
            if (tempFile.exists() && !tempFile.delete()) {
                throw new IOException("Failed to delete temporary file: " + tempFile.getAbsolutePath());
            }
        } else {
            last = upper;
        }

        // Establece el resultado como los datos de la skin procesada
        Skin skin = new Skin();
        skin.setSkinData(last);
        skin.setSkinId(UUID.randomUUID().toString());
        skin.setCapeData(player.getSkin().getCapeData());
        skin.setGeometryName("geometry.humanoid.custom");
        skin.setGeometryData(readGeometry(this.texture));

        this.player.setSkin(skin);

        PlayerSkinPacket skinPacket = new PlayerSkinPacket();
        skinPacket.uuid = this.player.getUniqueId();
        skinPacket.skin = skin;
        skinPacket.newSkinName = skin.getSkinId();
        skinPacket.oldSkinName = "";
        Server.broadcastPacket(Server.getInstance().getOnlinePlayers().values(), skinPacket);
    }

    private void createSkinPath(@NonNull File destination, byte[] originalSkinData) throws IOException {
        int size = originalSkinData.length;
        int skinPos = 0;

        int width = (size == 64 * 32 * 4) ? 64 : (size == 64 * 64 * 4) ? 64 : 128;
        int height = (size == 64 * 32 * 4) ? 32 : (size == 64 * 64 * 4) ? 64 : 128;

        BufferedImage image = new BufferedImage(128, 128, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2d = image.createGraphics();
        g2d.setComposite(AlphaComposite.Clear);
        g2d.fillRect(0, 0, 128, 128);
        g2d.dispose();

        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                int r = originalSkinData[skinPos++] & 0xFF;
                int g = originalSkinData[skinPos++] & 0xFF;
                int b = originalSkinData[skinPos++] & 0xFF;
                int a = (originalSkinData[skinPos++] & 0xFF);

                int color = (a << 24) | (r << 16) | (g << 8) | b;

                if (width == 128) {
                    image.setRGB(x, y, color);
                } else {
                    image.setRGB(x * 2, y * 2, color);
                    image.setRGB(x * 2 + 1, y * 2, color);
                    image.setRGB(x * 2, y * 2 + 1, color);
                    image.setRGB(x * 2 + 1, y * 2 + 1, color);
                }
            }
        }

        ImageIO.write(image, "png", destination);
    }

    public static @NonNull String readGeometry(String cosmeticName) throws IOException {
        Path filePath = Paths.get(TMP_DIR, "textures", cosmeticName.toLowerCase(), "geometry.json");
        if (!filePath.toFile().exists()) {
            throw new IllegalArgumentException("Cosmetic file not found");
        }

        String fileContents = new String(Files.readAllBytes(filePath));
        if (fileContents.isEmpty()) {
            throw new IllegalArgumentException("Invalid cosmetic file");
        }

        return fileContents;
    }
}