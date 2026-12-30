package com.dlz.example.app.demo.controller;

import com.dlz.boot.base.api.R;
import com.dlz.boot.base.auth.annotation.PreAuth;
import com.dlz.db.DB;
import com.dlz.example.app.demo.entity.DemoTask;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

/** 团队待办。只读角色可以查看，新增、编辑和删除分别检查按钮权限。 */
@RestController
@RequestMapping("/demo/tasks")
@Tag(name = "待办事项")
public class TaskController {
    /** 接口使用布尔值，SQLite 使用 0 和 1。 */
    public record Task(Long id, String title, Boolean done) {
        static Task from(DemoTask row) {
            return new Task(row.getId(), row.getTitle(), Integer.valueOf(1).equals(row.getDone()));
        }

        DemoTask toRow() {
            DemoTask row = new DemoTask();
            row.setId(id);
            row.setTitle(title.strip());
            row.setDone(Boolean.TRUE.equals(done) ? 1 : 0);
            return row;
        }

        boolean validTitle() {
            return StringUtils.hasText(title) && title.strip().length() <= 100;
        }
    }

    @Operation(summary = "分页查询待办")
    @GetMapping({"", "/list"})
    @PreAuth("hasPermission('task_view')")
    public R<?> list(@RequestParam(name = "current", defaultValue = "1") int current,
                     @RequestParam(name = "size", defaultValue = "10") int size,
                     @RequestParam(name = "_like_title", required = false) String title,
                     @RequestParam(name = "done", required = false) Boolean done) {
        if (current < 1 || size < 1 || size > 100 || (long) current * size > Integer.MAX_VALUE) {
            return R.fail("页码或每页条数无效");
        }
        return R.data(DB.pojo.selectWrapper(DemoTask.class)
                .like(StringUtils.hasText(title), DemoTask::getTitle, title)
                .eq(done != null, DemoTask::getDone, Boolean.TRUE.equals(done) ? 1 : 0)
                .orderByDesc(DemoTask::getId).page(current, size).queryBeanPage().cover(Task::from));
    }

    @Operation(summary = "查看待办详情")
    @GetMapping("/detail")
    @PreAuth("hasPermission('task_view')")
    public R<?> detail(@RequestParam("id") long id) {
        DemoTask task = DB.pojo.selectById(DemoTask.class, id);
        return task == null ? R.fail("待办不存在") : R.data(Task.from(task));
    }

    @Operation(summary = "新增待办")
    @PostMapping("/save")
    @PreAuth("hasPermission('task_add')")
    public R<?> save(@RequestBody Task task) {
        if (!task.validTitle()) return R.fail("请填写 100 字以内的标题");
        DemoTask row = task.toRow();
        row.setId(null);
        return R.data(Task.from(DB.pojo.insert(row)));
    }

    @Operation(summary = "修改待办")
    @PostMapping("/update")
    @PreAuth("hasPermission('task_edit')")
    public R<?> update(@RequestBody Task task) {
        if (task.id() == null || task.id() <= 0) return R.fail("请选择待办");
        if (!task.validTitle()) return R.fail("请填写 100 字以内的标题");
        if (task.done() == null) return R.fail("请选择完成状态");
        DemoTask row = task.toRow();
        return DB.pojo.updateById(row) == 1 ? R.data(Task.from(row)) : R.fail("待办不存在");
    }

    @Operation(summary = "删除待办")
    @PostMapping("/remove")
    @PreAuth("hasPermission('task_delete')")
    public R<?> remove(@RequestParam("ids") long id) {
        return id > 0 && DB.pojo.deleteById(DemoTask.class, id) == 1
                ? R.success("待办已删除") : R.fail("待办不存在");
    }
}
