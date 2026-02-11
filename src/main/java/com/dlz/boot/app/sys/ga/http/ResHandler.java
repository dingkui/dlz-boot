package com.dlz.boot.app.sys.ga.http;

import com.dlz.boot.app.sys.ga.dto.HttpDto;
import com.dlz.comm.consts.Charsets;
import com.dlz.comm.exception.BussinessException;
import com.dlz.comm.exception.HttpException;
import com.dlz.comm.json.JSONMap;
import com.dlz.comm.util.ExceptionUtils;
import com.dlz.comm.util.web.HttpRequestParam;
import com.dlz.comm.util.web.handler.ResponseHandler;
import lombok.extern.slf4j.Slf4j;
import org.apache.http.Header;
import org.apache.http.HttpResponse;
import org.apache.http.HttpStatus;

import java.io.IOException;
import java.util.Arrays;

/**
 * HTTP请求结果处理
 *
 * @author dk
 */
@Slf4j
public class ResHandler extends ResponseHandler<HttpDto> {

	static ResponseDtoReader instance = ResponseDtoReader.getInstance();
	static {
		CLASS_READERS.put(HttpDto.class, instance);
	}

    /**
     * @return
     */
    public HttpDto handle(HttpRequestParam<HttpDto> param,
						  int statusCode,
						  HttpResponse response) {
		HttpDto result = new HttpDto();
		try {
			result = super.handle(param, statusCode, response);
		}catch (HttpException e){
			result.setStatus(e.getStatus());
			int status = e.getStatus();
			if(status== HttpStatus.SC_NOT_FOUND || status== HttpStatus.SC_UNAUTHORIZED ||  status==HttpStatus.SC_FORBIDDEN){
				try {
					result.setBody(instance.readInputStream(response.getEntity().getContent()));
				} catch (IOException ex) {
					log.error(ExceptionUtils.getStackTrace(ex));
				}
				log.info(param.getUrl()+" "+status);
			}else{
				result.setBody(e.getMsg().getBytes(Charsets.UTF_8));
			}
		}catch (BussinessException e){
			result.setStatus(500);
			result.setBody(e.getMsg().getBytes(Charsets.UTF_8));
		}

		Header[] allHeaders = response.getAllHeaders();
		JSONMap headers=new JSONMap();
		Arrays.stream(allHeaders).forEach(h -> headers.put(h.getName(), h.getValue()));
		result.setHeaders(headers);
		return result;
    }
}
