package com.dlz.boot.app.sys.ga.controller;

import com.dlz.boot.app.sys.ga.Ga;
import com.dlz.boot.app.sys.ga.config.GaProperties;
import com.dlz.boot.comm.api.R;
import com.dlz.boot.comm.util.FileUploadUtils;
import com.dlz.boot.core.secure.utils.AuthUtil;
import com.dlz.comm.exception.SystemException;
import com.dlz.comm.json.JSONMap;
import com.dlz.comm.util.DateUtil;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

@Controller
@RequestMapping("/ga")
@Slf4j
@ConditionalOnProperty(value = "dlz.boot.ga.enable", havingValue = "true")
@EnableConfigurationProperties({GaProperties.class})
public class GAController {
	private final GaProperties gaProperties;
	private final Ga ga;

	public GAController(GaProperties gaProperties) {
		this.gaProperties = gaProperties;
		ga=new Ga();
	}

	@RequestMapping(method = RequestMethod.POST)
	public void req(HttpServletResponse response, HttpServletRequest request, @RequestBody String bodyStr) throws IOException {
		ga.req(request, response, bodyStr, gaProperties);
	}


	/**
	 * 上传文件并保存至附件表
	 * @param file 文件
	 * @return ObjectStat
	 */
	@PostMapping("/upload")
	@ApiOperation(value = "上传附件")
	@ResponseBody
	public R<JSONMap> upload(@RequestParam MultipartFile file, String id, String action, String fileDate) {
		try {
			JSONMap jsonMap = new JSONMap();
			jsonMap.put("isPic",file.getContentType().indexOf("image")>-1?1:0);
			jsonMap.put("name",file.getOriginalFilename());
			jsonMap.put("size",file.getSize());
			jsonMap.put("creator", AuthUtil.getUser().getName());
			jsonMap.put("time", DateUtil.getDateTimeStr());

			String path = "/"+id+"/"+action;
			String url = FileUploadUtils.upload(file, path);
			jsonMap.put("url",url);
			return R.data(jsonMap);
		} catch (Exception e) {
			log.error(e.getMessage(),e);
			throw new SystemException("文件上传失败");
		}
	}
}
