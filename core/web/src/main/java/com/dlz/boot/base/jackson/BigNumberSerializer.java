package com.dlz.boot.base.jackson;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.SerializerProvider;
import com.fasterxml.jackson.databind.annotation.JacksonStdImpl;
import com.fasterxml.jackson.databind.ser.std.NumberSerializer;

import java.io.IOException;

/**
 * 大数值序列化，避免超过js的精度，造成精度丢失
 *
 * @author dk
 */
@JacksonStdImpl
public class BigNumberSerializer extends NumberSerializer {

    private static final long MAX_SAFE_INTEGER = (1L << 53) - 1;

    static boolean exceedsSafeInteger(Number value) {
        if (value instanceof java.math.BigInteger integer) {
            return integer.abs().bitLength() > 53;
        }
        long number = value.longValue();
        return number < -MAX_SAFE_INTEGER || number > MAX_SAFE_INTEGER;
    }

	/**
	 * Static instance that is only to be used for {@link Number}.
	 */
	public final static BigNumberSerializer instance = new BigNumberSerializer(Number.class);

	public BigNumberSerializer(Class<? extends Number> rawType) {
		super(rawType);
	}

	@Override
	public void serialize(Number value, JsonGenerator gen, SerializerProvider provider) throws IOException {
		if (exceedsSafeInteger(value)) {
			gen.writeString(value.toString());
		} else {
			super.serialize(value, gen, provider);
		}
	}
}
