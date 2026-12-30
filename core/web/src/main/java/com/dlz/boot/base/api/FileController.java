package com.dlz.boot.base.api;

import com.dlz.boot.base.file.LocalFile;
import com.dlz.boot.base.file.util.DlzFileUtil;
import com.dlz.boot.base.util.net.WebUtil;
import java.nio.charset.StandardCharsets;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.core.io.support.ResourceRegion;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.util.UriUtils;

import jakarta.servlet.http.HttpServletRequest;
import java.io.File;
import java.io.IOException;
import java.util.List;

/**
 * Dlz控制器封装类
 *
 * @author dk
 */
public class FileController extends BaseController {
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
        header = header == null ? "" : header.toUpperCase();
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
            String[] rangeRange = range.replace("bytes=", "").split("-");
            position = Long.parseLong(rangeRange[0]);
            if (rangeRange.length > 1) {
                long end = Long.parseLong(rangeRange[1]);
                count = end - position + 1;
            }
        }
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);
        String encodeFileName = UriUtils.encode(fileName, StandardCharsets.UTF_8);
        // 兼容各种浏览器下载：
        // https://blog.robotshell.org/2012/deal-with-http-header-encoding-for-file-download/
        String disposition = "attachment;" +
                "filename=\"" + encodeFileName + "\";" +
                "filename*=utf-8''" + encodeFileName;
        headers.set(HttpHeaders.CONTENT_DISPOSITION, disposition);
        return new ResponseEntity<>(new ResourceRegion(resource, position, count), headers, status);
    }

}
