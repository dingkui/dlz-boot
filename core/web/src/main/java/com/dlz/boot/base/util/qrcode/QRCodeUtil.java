package com.dlz.boot.base.util.qrcode;

import java.nio.charset.StandardCharsets;
import com.dlz.kit.util.ValUtil;
import com.swetake.util.Qrcode;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.io.OutputStream;
import java.util.Random;

/**
 * 二维码工具类
 *
 */
public class QRCodeUtil {
    static Qrcode qrcodeHandler = new Qrcode();
    static{
        qrcodeHandler.setQrcodeErrorCorrect('Q');
        qrcodeHandler.setQrcodeEncodeMode('B');
        //qrcodeHandler.setQrcodeVersion(4);
    }
    private static BufferedImage getQrCode(byte[] contentBytes ){
//		if (contentBytes.length > 0 && contentBytes.length < 120) {
        if (contentBytes.length > 0) {
            boolean[][] s = qrcodeHandler.calQrcode(contentBytes);
            int size = s.length;
            BufferedImage bi = new BufferedImage(size, size,BufferedImage.TYPE_BYTE_BINARY);
            Graphics2D g = bi.createGraphics();
            g.setBackground(Color.WHITE);
            g.clearRect(0, 0, size, size);
            g.setColor(Color.BLACK);
            int mulriple=1;
            for (int i = 0; i < size; i++) {
                for (int j = 0; j < size; j++) {
                    if (s[j][i]) {
                        g.fillRect(j * mulriple, i * mulriple, mulriple, mulriple);
                    }
                }
            }
            g.dispose();
            bi.flush();
            return bi;
        }
        return null;
    }

    private static final String FORMAT_NAME = "jpg";
    // 二维码尺寸
    private static final int QRCODE_SIZE = 220;

    private static BufferedImage createImage(String content,int size, String logoPath) throws IOException {
        if(size<=0){
            size=QRCODE_SIZE;
        }
        if(size>1024){
            size=1024;
        }
        BufferedImage bi = new BufferedImage(size, size, BufferedImage.TYPE_INT_RGB);

        // 获取图形上下文
//		Graphics gs = bi.getGraphics();
        Graphics2D gs = bi.createGraphics();

        BufferedImage image = getQrCode(content.getBytes(StandardCharsets.UTF_8));
        gs.drawImage(image,0,0,size,size,null);

        if(logoPath!=null){
            int logoSize = ValUtil.toInt(size*0.25);
            int logoSpace = ValUtil.toInt(logoSize*0.04);
            Image src = ImageIO.read(new File(logoPath));
            int p = (size - logoSize) / 2;

            gs.setColor(Color.white);
            gs.fillRect(p, p, logoSize, logoSize);
            gs.drawImage(src, p+logoSpace, p+logoSpace, logoSize-logoSpace*2, logoSize-logoSpace*2, null);

//			int shapeSize = ValUtil.toInt(logoSize*0.1);
//			Shape shape2 = new RoundRectangle2D.Float(p, p, logoSize, logoSize, shapeSize, shapeSize);
//			gs.setStroke(new BasicStroke(logoSpace));
//			gs.draw(shape2);
        }

        gs.dispose();
        // 插入图片
        return bi;
    }

    /**
     * 生成二维码(内嵌LOGO)
     *
     * @param content 内容
     * @param logoPath LOGO地址
     * @param destPath 存放目录
     * @throws Exception
     */
    public static String encodeToFile(String content, int size, String logoPath, String destPath) throws IOException {
        BufferedImage image = createImage(content,size, logoPath);
        File file = new File(destPath);
        boolean isFolder = file.isDirectory();
        if (!file.exists()) {
            file.mkdirs();
        }
        if(file.getParentFile() !=null && !file.getParentFile().exists()){
            file.getParentFile().mkdirs();
        }
        if(isFolder){
            destPath += File.separator+new Random().nextInt(99999999) + ".jpg";
        }
        ImageIO.write(image, FORMAT_NAME, new File(destPath));
        return destPath;
    }
    /**
     * 生成二维码(无LOGO)
     * @param content 内容
     * @param destPath 存放目录
     * @throws Exception
     */
    public static String encodeToFile(String content, int size, String destPath) throws IOException {
        return encodeToFile(content,size,null,destPath);
    }

    /**
     * 生成二维码(无LOGO)
     * @param content 内容
     * @param destPath 存放目录
     * @throws Exception
     */
    public static String encodeToFile(String content, String logoPath, String destPath) throws IOException {
        return encodeToFile(content,0,logoPath,destPath);
    }
    /**
     * 生成二维码(无LOGO)
     * @param content 内容
     * @param destPath 存放目录
     * @throws Exception
     */
    public static String encodeToFile(String content, String destPath) throws IOException {
        return encodeToFile(content,0,null,destPath);
    }

    /**
     * 生成二维码(内嵌LOGO)
     */
    public static void encode(String content, int size, String logoPath, OutputStream output)
            throws IOException {
        BufferedImage image = createImage(content,size, logoPath);
        ImageIO.write(image, FORMAT_NAME, output);
    }

    public static void encode(String content, int size, OutputStream output) throws IOException {
        encode(content, size,null, output);
    }
    public static void encode(String content, String logoPath, OutputStream output) throws IOException {
        encode(content, 0,logoPath, output);
    }
    public static void encode(String content,  OutputStream output) throws IOException {
        encode(content, 0,null, output);
    }

//    public static void main(String[] args) throws IOException {
//        encodeToFile("https://www.chan3d.com",
//                220,
//                "D:\\test\\logo.png",
//                "d:\\test");
//
//    }
}
