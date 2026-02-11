package com.dlz.boot.app.comm.base;

import com.dlz.boot.comm.api.R;
import com.dlz.boot.comm.utils.WebUtil;
import com.dlz.boot.core.file.DlzFileUtil;
import com.dlz.boot.core.file.LocalFile;
import com.dlz.boot.core.secure.TokenUser;
import com.dlz.boot.core.secure.utils.AuthUtil;
import com.dlz.comm.consts.Charsets;
import com.dlz.comm.consts.Str;
import com.dlz.comm.exception.SystemException;
import com.dlz.comm.util.StringUtils;
import com.dlz.comm.util.system.FieldReflections;
import com.dlz.framework.db.modal.DB;
import com.dlz.framework.db.modal.para.SqlKeyQuery;
import com.dlz.framework.db.modal.para.WrapperQuery;
import com.dlz.framework.db.modal.result.Page;
import com.dlz.framework.db.modal.result.ResultMap;
import com.dlz.framework.db.service.ICommService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.core.io.support.ResourceRegion;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.context.request.RequestAttributes;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.util.UriUtils;

import javax.servlet.http.HttpServletRequest;
import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.Map;

/**
 * Dlz控制器封装类
 *
 * @author dk
 */
public class BaseController {
    @Autowired
    protected ICommService commService;
    protected <T> Page<T> queryPage(WrapperQuery<T> queryWrapper) {
        return queryWrapper.queryBeanPage();
    }
    protected <T> Page<T> queryPage(WrapperQuery<T> queryWrapper, Query query) {
        return queryWrapper.page(query.toPage()).queryBeanPage();
    }
    protected <T> int insertOrUpdate(T obj) {
        final Object id = FieldReflections.getValue(obj, "id", true);
        if (StringUtils.isEmpty(id)) {
            return DB.insert(obj).excute();
        }
        return DB.updateById(obj);
    }

    protected <T> int updateById(T obj) {
        final Object id = FieldReflections.getValue(obj, "id", true);
        if (StringUtils.isEmpty(id)) {
            throw new SystemException("id不能为空");
        }
        return DB.updateById(obj);
    }

    protected SqlKeyQuery mkQueryMap(String sqlKey, Query query) {
        return DB.sqlSelect(sqlKey).page(query.toPage());
    }

    protected <T> WrapperQuery<T> mkQuery(Class<T> tClass, Query query, Map<String, Object> para) {
        final WrapperQuery<T> query1 = DB.query(tClass);
        if (para != null) {
            query1.auto(para);
        }
        if (query != null) {
            query1.page(query.toPage());
        }
        return query1;
    }

    protected <T> Page<T> queryPage(Class<T> tClass, Query query, Map<String, Object> para) {
        return mkQuery(tClass, query, para).queryBeanPage();
    }

    protected <T> WrapperQuery<T> mkQuery(T t, Query query) {
        return DB.query(t).page(query.toPage());
    }

    protected <T> Page<T> queryPage(T t, Query query) {
        return DB.query(t).page(query.toPage()).queryBeanPage();
    }

    protected Page<ResultMap> getPage(Page<ResultMap> page) {
        return page;
    }

    /**
     * 获取request
     */
    public HttpServletRequest getRequest() {
        RequestAttributes requestAttributes = RequestContextHolder.getRequestAttributes();
        if (requestAttributes instanceof ServletRequestAttributes) {
            return ((ServletRequestAttributes) requestAttributes).getRequest();
        }
        return null;
    }

    /**
     * 获取当前用户
     *
     * @return
     */
    public TokenUser getUser() {
        return AuthUtil.getAuthedUser();
    }

    /** ============================     API_RESULT    =================================================  */

    /**
     * 返回ApiResult
     *
     * @param data
     * @return R
     */
    public <T> R<T> data(T data) {
        return R.data(data);
    }

    /**
     * 返回ApiResult
     *
     * @param data
     * @param message
     * @return R
     */
    public <T> R<T> data(T data, String message) {
        return R.success(data, message);
    }

    /**
     * 返回ApiResult
     *
     * @param data
     * @param message
     * @param code
     * @return R
     */
    public <T> R<T> data(T data, String message, int code) {
        return R.mk(code, data, message);
    }

    /**
     * 返回ApiResult
     *
     * @param message
     * @return R
     */
    public R success(String message) {
        return R.success(message);
    }

    /**
     * 返回ApiResult
     *
     * @param message
     * @return R
     */
    public R fail(String message) {
        return R.fail(message);
    }

    /**
     * 返回ApiResult
     *
     * @param flag
     * @return R
     */
    public R status(boolean flag) {
        return R.status(flag);
    }


    /**============================     FILE    =================================================  */

    /**
     * 获取DlzFile封装类
     *
     * @param file
     * @return
     */
    public LocalFile getFile(MultipartFile file) {
        return DlzFileUtil.getFile(file);
    }

    /**
     * 获取DlzFile封装类
     *
     * @param file
     * @param dir
     * @return
     */
    public LocalFile getFile(MultipartFile file, String dir) {
        return DlzFileUtil.getFile(file, dir);
    }

    /**
     * 获取DlzFile封装类
     *
     * @param file
     * @param dir
     * @param path
     * @param virtualPath
     * @return
     */
    public LocalFile getFile(MultipartFile file, String dir, String path, String virtualPath) {
        return DlzFileUtil.getFile(file, dir, path, virtualPath);
    }

    /**
     * 获取DlzFile封装类
     *
     * @param files
     * @return
     */
    public List<LocalFile> getFiles(List<MultipartFile> files) {
        return DlzFileUtil.getFiles(files);
    }

    /**
     * 获取DlzFile封装类
     *
     * @param files
     * @param dir
     * @return
     */
    public List<LocalFile> getFiles(List<MultipartFile> files, String dir) {
        return DlzFileUtil.getFiles(files, dir);
    }

    /**
     * 获取DlzFile封装类
     *
     * @param files
     * @param path
     * @param virtualPath
     * @return
     */
    public List<LocalFile> getFiles(List<MultipartFile> files, String dir, String path, String virtualPath) {
        return DlzFileUtil.getFiles(files, dir, path, virtualPath);
    }

    /**
     * 下载文件
     *
     * @param file 文件
     * @return {ResponseEntity}
     * @throws IOException io异常
     */
    protected ResponseEntity<ResourceRegion> download(File file) throws IOException {
        String fileName = file.getName();
        return download(file, fileName);
    }

    /**
     * 下载
     *
     * @param file     文件
     * @param fileName 生成的文件名
     * @return {ResponseEntity}
     * @throws IOException io异常
     */
    protected ResponseEntity<ResourceRegion> download(File file, String fileName) throws IOException {
        Resource resource = new FileSystemResource(file);
        return download(resource, fileName);
    }

    /**
     * 下载
     *
     * @param resource 资源
     * @param fileName 生成的文件名
     * @return {ResponseEntity}
     * @throws IOException io异常
     */
    protected ResponseEntity<ResourceRegion> download(Resource resource, String fileName) throws IOException {
        HttpServletRequest request = WebUtil.getRequest();
        String header = request.getHeader(HttpHeaders.USER_AGENT);
        // 避免空指针
        header = header == null ? Str.EMPTY : header.toUpperCase();
        HttpStatus status;
        String msie = "MSIE";
        String trident = "TRIDENT";
        String edge = "EDGE";
        if (header.contains(msie) || header.contains(trident) || header.contains(edge)) {
            status = HttpStatus.OK;
        } else {
            status = HttpStatus.CREATED;
        }
        // 断点续传
        long position = 0;
        long count = resource.contentLength();
        String range = request.getHeader(HttpHeaders.RANGE);
        if (null != range) {
            status = HttpStatus.PARTIAL_CONTENT;
            String[] rangeRange = range.replace("bytes=", Str.EMPTY).split(Str.DASH);
            position = Long.parseLong(rangeRange[0]);
            if (rangeRange.length > 1) {
                long end = Long.parseLong(rangeRange[1]);
                count = end - position + 1;
            }
        }
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);
        String encodeFileName = UriUtils.encode(fileName, Charsets.UTF_8);
        // 兼容各种浏览器下载：
        // https://blog.robotshell.org/2012/deal-with-http-header-encoding-for-file-download/
        String disposition = "attachment;" +
                "filename=\"" + encodeFileName + "\";" +
                "filename*=utf-8''" + encodeFileName;
        headers.set(HttpHeaders.CONTENT_DISPOSITION, disposition);
        return new ResponseEntity<>(new ResourceRegion(resource, position, count), headers, status);
    }

}
