package util;

import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import javax.imageio.ImageIO;
import javax.swing.ImageIcon;

/** Helper foto profil: perkecil gambar sebelum disimpan & buat icon preview. */
public final class ImageUtil {

    public static final long MAX_FILE_BYTES = 5L * 1024 * 1024; // 5 MB

    private ImageUtil() {
    }

    /** Baca file gambar, perkecil (maks. sisi terpanjang = maxSide), hasil PNG. */
    public static byte[] resizeToPng(File file, int maxSide) throws IOException {
        if (file.length() > MAX_FILE_BYTES) {
            throw new IOException("Ukuran foto maksimal 5 MB.");
        }
        BufferedImage src = ImageIO.read(file);
        if (src == null) {
            throw new IOException("File yang dipilih bukan gambar yang valid.");
        }
        return toPng(scale(src, maxSide));
    }

    /** Ubah byte[] menjadi ImageIcon yang muat di kotak box x box. */
    public static ImageIcon toIcon(byte[] data, int box) {
        if (data == null || data.length == 0) {
            return null;
        }
        try {
            BufferedImage img = ImageIO.read(new ByteArrayInputStream(data));
            return img == null ? null : new ImageIcon(scale(img, box));
        } catch (IOException ex) {
            return null;
        }
    }

    private static BufferedImage scale(BufferedImage src, int maxSide) {
        int w = src.getWidth();
        int h = src.getHeight();
        double ratio = Math.min(1.0, (double) maxSide / Math.max(w, h));
        int nw = Math.max(1, (int) Math.round(w * ratio));
        int nh = Math.max(1, (int) Math.round(h * ratio));
        BufferedImage out = new BufferedImage(nw, nh, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = out.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
                RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g.setRenderingHint(RenderingHints.KEY_RENDERING,
                RenderingHints.VALUE_RENDER_QUALITY);
        g.drawImage(src, 0, 0, nw, nh, null);
        g.dispose();
        return out;
    }

    private static byte[] toPng(BufferedImage img) throws IOException {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        ImageIO.write(img, "png", baos);
        return baos.toByteArray();
    }
}
