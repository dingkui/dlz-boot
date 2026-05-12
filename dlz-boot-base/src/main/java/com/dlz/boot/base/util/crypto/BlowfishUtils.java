package com.dlz.boot.base.util.crypto;


import com.dlz.kit.exception.SystemException;
import com.dlz.kit.json.JSONMap;

import javax.crypto.Cipher;
import javax.crypto.spec.SecretKeySpec;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

/**
 * @author cfeng
 * @date 2021/4/29 14:32
 * @desc 描述
 */
public class BlowfishUtils {

    private static int[] key = {0xE8,0x76,0xCD,0xD8,0xBF,0xA8,0x98,0xE4,0xD6,0xA2,0xE4,0xD6,0xE5,0xD6,0xF8,0xEB};

    public static byte[] encode(byte[] input) {
		try {
			byte[] KeyData = getKey();
			SecretKeySpec skey = new SecretKeySpec(KeyData, "Blowfish");
			Cipher cipher = Cipher.getInstance("Blowfish");
			cipher.init(Cipher.ENCRYPT_MODE, skey);

			return cipher.doFinal(input);
		} catch (Exception e) {
			throw new SystemException(e.getMessage(),e);
		}
	}

    public static byte[] decode(byte[] input) throws Exception {

        byte[] KeyData = getKey();
        SecretKeySpec skey = new SecretKeySpec(KeyData, "Blowfish");
        Cipher cipher = Cipher.getInstance("Blowfish");
        cipher.init(Cipher.DECRYPT_MODE, skey);

        return cipher.doFinal(input);
    }

    private static byte[] getKey() {
        int len = key.length;
        byte[] out = new byte[len];
        for (int i = 0; i < len; i++) {
            out[i] = (byte) key[i];
        }

        return out;
    }

    public static void main(String[] args) {

        try {
            Map<String, Object> map = new HashMap<>();
            map.put("chan3d.exe", "md5(chan3d.exe)");
            map.put("timestamp", new Date().getTime());

            byte[] encryptString = encode(new JSONMap().toString().getBytes());
            System.out.println(encryptString);
            byte[] decryptString = decode(encryptString);
            System.out.println(new String(decryptString));
        } catch (Exception e) {
            e.printStackTrace();
        }

    }
}
