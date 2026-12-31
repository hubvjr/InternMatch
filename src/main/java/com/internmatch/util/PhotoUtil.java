package com.internmatch.util;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;

/** Turns an uploaded photo into a 400 x 400 PNG with rounded corners for the resume. */
public class PhotoUtil {

    private static final int SIZE = 400;
    private static final int RADIUS = 70;

    public static byte[] toResumePhoto(InputStream in) throws IOException {
        BufferedImage src = ImageIO.read(in);
        if (src == null) throw new IOException("The file is not a readable JPG or PNG image.");

        // Square crop from the centre. For portrait photos, keep more of the top so the face is not cut.
        int w = src.getWidth(), h = src.getHeight(), s = Math.min(w, h);
        int x = (w - s) / 2;
        int y = (h > w) ? (h - s) / 5 : (h - s) / 2;
        BufferedImage square = src.getSubimage(x, y, s, s);

        BufferedImage out = new BufferedImage(SIZE, SIZE, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = out.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        g.setColor(Color.WHITE);
        g.fill(new RoundRectangle2D.Float(0, 0, SIZE, SIZE, RADIUS, RADIUS));   // rounded shape
        g.setComposite(AlphaComposite.SrcIn);                                  // draw the photo only inside it
        g.drawImage(square, 0, 0, SIZE, SIZE, null);
        g.dispose();

        ByteArrayOutputStream bos = new ByteArrayOutputStream();
        ImageIO.write(out, "png", bos);
        return bos.toByteArray();
    }
}
