package com.dlz.boot.app.sys.ga.http;

import com.dlz.boot.app.sys.ga.dto.ApiDto;
import com.dlz.kit.util.id.TraceUtil;
import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletResponse;

import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import static org.assertj.core.api.Assertions.assertThat;

class GaForwarderTest {
    @Test
    void patchRetainsStatusQueryTraceAndAttachment() throws Exception {
        var server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext("/file", exchange -> {
            var request = exchange.getRequestMethod() + " " + exchange.getRequestURI() + " "
                    + exchange.getRequestHeaders().getFirst("trace_id") + " "
                    + new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
            byte[] bytes = request.getBytes(StandardCharsets.UTF_8);
            exchange.getResponseHeaders().add("Content-Disposition", "attachment");
            exchange.sendResponseHeaders(403, bytes.length);
            try (var out = exchange.getResponseBody()) { out.write(bytes); }
        });
        server.start();
        try {
            TraceUtil.setTraceId("test-trace");
            var api = new ApiDto();
            api.setI("/file?a=1");
            api.setM("patch");
            api.setP(Map.of("name", "x&y"));
            api.setB("{}");
            var upstream = new GaForwarder(new GaHttpExecutor()).forward(
                    "http://127.0.0.1:" + server.getAddress().getPort(), api, "127.0.0.1");
            var response = new MockHttpServletResponse();
            GaResponseWriter.write(response, upstream, "");
            assertThat(response.getStatus()).isEqualTo(403);
            assertThat(response.getHeader("Content-Disposition")).isEqualTo("attachment");
            assertThat(response.getContentAsString()).isEqualTo("PATCH /file?a=1&name=x%26y test-trace {}");
        } finally {
            TraceUtil.clearTraceId();
            server.stop(0);
        }
    }
}
