package com.dlz.boot.app.sys.ga.controller;

import com.dlz.boot.app.comm.util.FileUploadUtils;
import com.dlz.boot.app.sys.ga.Ga;
import com.dlz.boot.app.sys.ga.config.GaProperties;
import com.dlz.boot.base.api.R;
import com.dlz.boot.base.auth.util.AuthUtil;
import com.dlz.kit.exception.SystemException;
import com.dlz.kit.json.JSONMap;
import com.dlz.kit.util.DateUtil;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

@Controller
@RequestMapping("/ga")
@Slf4j
@ConditionalOnProperty(value = "dlz.boot.ga.enable", havingValue = "true")
@EnableConfigurationProperties({GaProperties.class})
public class GAController {
	private final GaProperties gaProperties;
	private final Ga ga;

	public GAController(GaProperties gaProperties, Ga ga) {
		this.gaProperties = gaProperties;
		this.ga = ga;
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
