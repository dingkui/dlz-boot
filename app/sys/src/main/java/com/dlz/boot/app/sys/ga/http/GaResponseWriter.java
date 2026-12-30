package com.dlz.boot.app.sys.ga.http;

import com.dlz.boot.app.sys.ga.EncryptDlz;
import com.dlz.kit.http.HttpResponse;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

public final class GaResponseWriter {
    private GaResponseWriter() {}

    public static void write(HttpServletResponse response, HttpResponse upstream, String password) throws IOException {
        response.setStatus(upstream.getStatus());
        String contentType = upstream.header("Content-Type");
        if (contentType != null) response.setContentType(contentType);
        byte[] body = upstream.getBody();
        String attachment = upstream.header("Content-Disposition");
        if (attachment != null) {
            response.setHeader("Content-Disposition", attachment);
            response.getOutputStream().write(body);
        } else if (body.length > 0) {
            response.getWriter().write(EncryptDlz.encry(body, password, body.length / 10240 + 2));
        }
    }
}
