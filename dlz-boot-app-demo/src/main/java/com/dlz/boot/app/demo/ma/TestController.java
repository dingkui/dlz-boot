package com.dlz.boot.app.demo.ma;

import com.dlz.boot.base.api.BaseController;
import com.dlz.boot.base.api.R;
import com.dlz.kit.cache.CacheHolder;
import com.dlz.kit.json.JSONMap;
import com.github.xiaoymin.knife4j.annotations.ApiSort;
import io.swagger.annotations.Api;
import org.springframework.web.bind.annotation.*;

/**
 * 控制器
 *
 * @author dk
 */
@RestController
@RequestMapping("/test")
@ApiSort(2)
@Api(tags = "测试")
public class TestController extends BaseController {
//	@PostConstruct
//	public void init() {
////		System.out.println("ValUtil.toStr(DictCache.SEX.getList())");
////		System.out.println(ValUtil.toStr(DictCache.SEX.getList()));
//		System.out.println(ValUtil.toStr(DictCache.SEX.getValue("1")));
////		System.out.println(ValUtil.toStr(DictCache.SEX.getKey("男")));
////		System.out.println(ValUtil.toStr(DictCache.SEX.getIntKey("位置",9)));
//	}
	/**
	 * 详情
	 */
	@GetMapping("/t")
	public R<String> detail() {
		return R.data("xxx");
	}
	/**
	 * 详情
	 */
	@GetMapping("/t3")
	public R<String> clearCache() {
		CacheHolder.clearAll();
		return R.data("");
	}

    /**
     * 详情
     */
    @PostMapping("/t4")
    public R<String> clearCache(@RequestBody JSONMap  param) {
        System.out.println( param);
        return R.data("");
    }


    /**
	 * 详情
	 */
	@GetMapping("/t2")
	public R<String> t2() {
//		System.out.println("ValUtil.toStr(DictCache.SEX.getList())");
//		System.out.println(ValUtil.toStr(DictCache.SEX.getList()));
//		System.out.println(ValUtil.toStr(DictCache.SEX.getValue("1")));
//		System.out.println(ValUtil.toStr(DictCache.SEX.getKey("男")));
//		System.out.println(ValUtil.toStr(DictCache.SEX.getIntKey("位置",9)));
		return R.data("");
	}
}
