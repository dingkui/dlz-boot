package com.dlz.boot.base.util.crypto;

import com.dlz.kit.util.ExceptionUtils;
import java.util.Base64;
import lombok.extern.slf4j.Slf4j;

import java.security.KeyFactory;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.security.Signature;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;

@Slf4j
public enum RSASignEnum {
    SHA1("SHA1WithRSA"),
    SHA256("SHA256WithRSA");
    private String algorithm;

    RSASignEnum(String algorithm) {
        this.algorithm = algorithm;
    }

    public String sign(byte[] data, byte[] privateKey) {
        try {
            PrivateKey priKey = KeyFactory.getInstance("RSA").generatePrivate(new PKCS8EncodedKeySpec(privateKey));
            Signature signature = Signature.getInstance(this.algorithm);
            signature.initSign(priKey);
            signature.update(data);
            byte[] signed = signature.sign();
            return Base64.getEncoder().encodeToString(signed);
        } catch (Exception e) {
			log.error(ExceptionUtils.getStackTrace(e));
        }
        return null;
    }

    public boolean check(byte[] data, byte[] publicKey, String sign) {
        try {
            PublicKey pubKey = KeyFactory.getInstance("RSA").generatePublic(new X509EncodedKeySpec(publicKey));
            Signature signature = Signature.getInstance(this.algorithm);
            signature.initVerify(pubKey);
            signature.update(data);
            return signature.verify(Base64.getDecoder().decode(sign));
        } catch (Exception e) {
			log.error(ExceptionUtils.getStackTrace(e));
        }
        return false;
    }
	private byte[] getKey(String keyStr){
		return Base64.getDecoder().decode(keyStr
			.replaceAll("-----[^-]+-----", "")
			.replaceAll("\\s+", ""));
	}

    public String sign(String content, String privateKey) {
        return sign(content.getBytes(), getKey(privateKey));
    }

    public String sign(String content, byte[] privateKey) {
        return sign(content.getBytes(), privateKey);
    }

    public boolean check(String content, byte[] publicKey, String sign) {
        return check(content.getBytes(), publicKey, sign);
    }

    public boolean check(String content, String publicKey, String sign) {
        return check(content.getBytes(), getKey(publicKey), sign);
    }

    public static void main(String[] args) {
        System.out.println(SHA256.sign("wx8888888888888888\n1414561699\n5K8264ILTKCH16CQ2502SI8ZNMTM67VS\nprepay_id=wx201410272009395522657a690389285100\n",
                "MIIEwAIBADANBgkqhkiG9w0BAQEFAASCBKowggSmAgEAAoIBAQDNw7HoJOPgkIsl\n" +
                "pGeylIJ2qVMz+WcRv0cQf6HkbfgfRZPMsbRD6+oKUhM8K9B50yCG0j3yLykMyr0r\n" +
                "3EmRV//7NTi5HA0mwp7uzton4/wF73zRv7do9dXaDlcw4fFMpUesNCsi9AMLL3FY\n" +
                "Dtc+j48UeOBTHidyihI5zyjeGFhXjs38/AOvQYb4IeObOxrNjKcYuvY7GLRRQgcR\n" +
                "EEOR2vi1+Xfs7GFzfrlDNqeP4o5h9Zz29f6pcvnezzSqbd22BV0TAce0f5PeLdyY\n" +
                "VgfXZ5QcnGZ879uhZVVyGJtVavELpWG8eZCMXINlumEWovnW0Zkrt2Xo3N3yfhzZ\n" +
                "UjYr+qXdAgMBAAECggEBAI5cqldiRqOVfiBiGjjtFULCLkXUdaJKxAE/PSRNjZEd\n" +
                "U4AZJw6jR78yQAquicPv9h4xkhhg1rb6Al45QFEmIH6OuRshtFuv5cR2K2vUCgeV\n" +
                "RbfdPCmLhRUkPOEeQhP0ep1DTuEVEJIJlhMF2Zh4PNc+Nn5ra4GM08VZdf4Lu/t/\n" +
                "HRfXfDGRsmej/Mt/FwrHc5jtWFJq4SijiFt6qHjqbY9oI7Tc73KsC17robDiKxrU\n" +
                "oyzAlDc7bV4Kdl+9Upu93qexna80CqVuKb2b7qKSeAr3Qp7gtHDB6acrrT6aomqC\n" +
                "6dQQDYys1EKo/JXfPjwBJTE4o2pFVxS3hMoiGFOMWGUCgYEA8zvxOnTJVIIUSNIN\n" +
                "rRMbqaHeNNxm85sfM3WVX7I0GYVHrc7Up5mvw7I4osBv0bykfK0fIru2nj+M0KwN\n" +
                "I9fIX2FHUeN5ID78lKpAl6h+t4meeYilHLUnrAk7Peeap/wC4UQCqvYW575SmDX4\n" +
                "PvFhL6DLMtKN0+spMHI/m8cwlwsCgYEA2JBQrQbsaVqYWs3l5fOtHzlw/0W7nlS3\n" +
                "81koeOMYrDKh+Y9Fgad5DTp1Tn3SOx/MrhOEKhi5rxxA/mU2kQUeWURPZsEfVACc\n" +
                "4PNupaE0JrlxsMerwyp3rR5U+FUrjmFLaC6mtUbmfK2RvNX2nYrDuK21LVcVxAC2\n" +
                "Hp/dbvk0J7cCgYEAmmfL66Llh5sHy25ktiDyJ44U5BOh2zT26pDTISub/TNpXEF3\n" +
                "J2nddOp3H4HvugH5nRe9Myxccjq/ZlxB/yXlEf9L6gTwCHNTngAx/tQ8lMBs9JO0\n" +
                "1PN+2qwFiney6r6FCYFF/Ec6JSThg7SHAVXzrutw8rNMy2F2BUYRcQ9Snh8CgYEA\n" +
                "jIS3lE3VwFaEXQcUkSyXvJbs9vYsUwPth/zmAep46+K+rsuD8ijUpvyzeQazDqIH\n" +
                "kTwgmaAJe9H9ahQKX/bORmXIj4fn5/2tzVinBtmemTHizy4ACVbY6H+x6qB47p26\n" +
                "7BK5IQ6sJ2IIGltK9dZAQOiVkqHbAZ7kjOJ2L7eLW+kCgYEAjehsYQXgzF7Wz3Ka\n" +
                "mgwsYIMAx5fAzCn+XaqhTrkvEwh+UFsi5hnykeoDStGQ1SjLCRSzXxfNyaCqZzWb\n" +
                "XsMvznricNb/SQhLKWgIyHOUsqtWMB9c1bW8eLjtdLEJIyLhrNCwxHMUVAxlwYVx\n" +
                "Mrc4mGqRGXNY58AWqq4kgarGKcQ="));
    }

}
