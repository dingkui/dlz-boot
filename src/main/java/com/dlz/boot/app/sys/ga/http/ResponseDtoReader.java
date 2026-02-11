package com.dlz.boot.app.sys.ga.http;

import com.dlz.boot.app.sys.ga.dto.HttpDto;
import com.dlz.comm.util.ExceptionUtils;
import com.dlz.comm.util.web.reader.IResponseReader;
import lombok.extern.slf4j.Slf4j;

import java.io.BufferedInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;

/**
 * HTTP相关的操作
 *
 * @author dk
 */
@Slf4j
public class ResponseDtoReader implements IResponseReader<HttpDto> {
    private static ResponseDtoReader instance;
    public static ResponseDtoReader getInstance(){
        if(instance==null){
            instance = new ResponseDtoReader();
        }
        return instance;
    }

	protected static byte[] readInputStream(InputStream inputStream) throws IOException {
		// 1. 创建一个足够大（或可动态扩展）的ByteArrayOutputStream以存储读取的数据
		ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();

		// 2. 创建一个BufferedInputStream来提高读取效率
		BufferedInputStream bufferedInputStream = new BufferedInputStream(inputStream);

		// 3. 定义一个临时缓冲区，用于每次读取一部分数据
		byte[] buffer = new byte[1024];

		// 4. 循环读取输入流中的数据，直到没有更多数据可读
		int length;
		while ((length = bufferedInputStream.read(buffer)) != -1) {
			// 5. 将读取到的数据写入到ByteArrayOutputStream
			byteArrayOutputStream.write(buffer, 0, length);
		}

		// 6. 关闭输入流
		bufferedInputStream.close();

		// 7. 获取最终存储的数据并转换为byte数组
		return byteArrayOutputStream.toByteArray();
	}

    @Override
    public HttpDto read(InputStream inputStream, String charsetNamere) {
        try {
			//从InputStream中读取数据到Byte[]
			byte[] bytes = readInputStream(inputStream);
			HttpDto httpDto = new HttpDto();
			httpDto.setBody(bytes);
            return httpDto;
        } catch (IOException e) {
            log.error(ExceptionUtils.getStackTrace(e));
            return null;
        }
    }
}
