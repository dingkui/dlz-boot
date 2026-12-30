package com.dlz.boot.app.sys.ga.http;

import com.dlz.boot.app.sys.ga.dto.ApiDto;
import com.dlz.kit.http.Http;
import com.dlz.kit.http.HttpExecutor;
import com.dlz.kit.http.HttpRequest;
import com.dlz.kit.http.HttpResponse;
import com.dlz.kit.util.ValUtil;
import com.dlz.kit.util.id.TraceUtil;
import java.net.URI;
import java.util.Locale;
import java.util.Set;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public final class GaForwarder {
    private static final Set<String> TRANSPORT_HEADERS = Set.of("host", "connection", "content-length",
            "transfer-encoding", "upgrade", "expect", "te", "trailer", "keep-alive", "accept-encoding",
            "proxy-authorization", "proxy-connection", "x-forwarded-for", "trace_id");
    private final HttpExecutor executor;

    public HttpResponse forward(String host, ApiDto api, String ip) {
        String path = api.getI();
        if (path == null || !path.startsWith("/") || path.startsWith("//") || URI.create(path).isAbsolute()) {
            throw new IllegalArgumentException("Expected a relative gateway path");
        }
        Http method = Http.valueOf(api.getM().toUpperCase(Locale.ROOT));
        HttpRequest request = method.url(host + path).executor(executor).params(api.getP());
        if (api.getH() != null) {
            api.getH().forEach((key, value) -> {
                if (!TRANSPORT_HEADERS.contains(key.toLowerCase(Locale.ROOT))) request.header(key, value);
            });
        }
        if (ip != null) request.header("X-Forwarded-For", ip);
        String trace = TraceUtil.getTraceid();
        if (trace != null) request.header("trace_id", trace);
        if (api.getB() != null) {
            request.header("Content-Type", "application/json; charset=UTF-8").body(ValUtil.toStr(api.getB()));
        }
        return request.execute();
    }
}
