package com.dlz.example.app.demo.crud;

import com.dlz.boot.base.api.R;
import com.dlz.boot.base.auth.annotation.PreAuth;
import com.dlz.db.DB;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Profile;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/** Disposable SQLite sample. Never register anonymous CRUD against a business datasource. */
@RestController
@Profile("crud-demo")
@ConditionalOnProperty(name = "spring.datasource.url", havingValue = "jdbc:sqlite::memory:")
@RequestMapping("/demo/crud")
@PreAuth("permitAll()")
public class CrudDemoController {
    private static final String ROOT = "00";

    // Same parameter and response shape as sys RegionController.select.
    @GetMapping("/region/select")
    public R<List<DemoRegion>> regions(@RequestParam(name = "code", defaultValue = ROOT) String code) {
        return R.data(DB.pojo.selectWrapper(DemoRegion.class)
                .eq(DemoRegion::getParentCode, code).orderByAsc(DemoRegion::getCode).queryBeanList());
    }

    @GetMapping("/address/list")
    public R<?> addresses(@RequestParam(name = "current", defaultValue = "1") int current,
                          @RequestParam(name = "size", defaultValue = "10") int size,
                          @RequestParam(name = "_like_name", required = false) String name,
                          @RequestParam(name = "provinceCode", required = false) String province,
                          @RequestParam(name = "cityCode", required = false) String city,
                          @RequestParam(name = "districtCode", required = false) String district) {
        if (current < 1 || size < 1 || size > 100 || (long) current * size > Integer.MAX_VALUE) {
            return R.fail("页码或每页条数无效");
        }
        return R.data(DB.pojo.selectWrapper(DemoAddress.class)
                .like(StringUtils.hasText(name), DemoAddress::getName, name)
                .eq(StringUtils.hasText(province), DemoAddress::getProvinceCode, province)
                .eq(StringUtils.hasText(city), DemoAddress::getCityCode, city)
                .eq(StringUtils.hasText(district), DemoAddress::getDistrictCode, district)
                .orderByDesc(DemoAddress::getId).page(current, size).queryBeanPage());
    }

    @GetMapping("/address/detail")
    public R<?> detail(@RequestParam("id") long id) {
        DemoAddress row = DB.pojo.selectById(DemoAddress.class, id);
        return row == null ? R.fail("地址不存在") : R.data(row);
    }

    @PostMapping("/address/save")
    public R<?> save(@RequestBody DemoAddress row) {
        row.setId(null);
        String error = validate(row);
        return error == null ? R.data(DB.pojo.insert(row)) : R.fail(error);
    }

    @PostMapping("/address/update")
    public R<?> update(@RequestBody DemoAddress row) {
        if (row.getId() == null || row.getId() <= 0) return R.fail("请选择需要修改的地址");
        String error = validate(row);
        if (error != null) return R.fail(error);
        return DB.pojo.updateById(row) == 1 ? R.data(row) : R.fail("地址不存在");
    }

    @PostMapping("/address/remove")
    public R<?> remove(@RequestParam("ids") long id) {
        return id > 0 && DB.pojo.deleteById(DemoAddress.class, id) == 1
                ? R.success("地址已删除") : R.fail("地址不存在");
    }

    private static String validate(DemoAddress row) {
        if (!StringUtils.hasText(row.getName()) || row.getName().length() > 40) return "请填写 40 字以内的收件人";
        if (!StringUtils.hasText(row.getStreet()) || row.getStreet().length() > 160) return "请填写 160 字以内的详细地址";
        if (!childOf(row.getProvinceCode(), ROOT) || !childOf(row.getCityCode(), row.getProvinceCode())
                || !childOf(row.getDistrictCode(), row.getCityCode())) return "省、市、区的归属关系不正确";
        row.setName(row.getName().trim());
        row.setStreet(row.getStreet().trim());
        return null;
    }

    private static boolean childOf(String code, String parent) {
        if (!StringUtils.hasText(code)) return false;
        DemoRegion region = DB.pojo.selectById(DemoRegion.class, code);
        return region != null && parent.equals(region.getParentCode());
    }
}
