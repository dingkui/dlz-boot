package com.dlz.boot.app.sys.ga.http;

import com.dlz.kit.http.HttpException;
import com.dlz.kit.http.HttpExecutor;
import com.dlz.kit.http.HttpRequest;
import com.dlz.kit.http.HttpResponse;

import java.io.IOException;
import java.net.http.HttpClient;
import java.net.http.HttpRequest.BodyPublishers;
import java.net.http.HttpResponse.BodyHandlers;
import java.time.Duration;

/** Reuse the JDK 17 connection pool and support PATCH for gateway requests. */
public final class GaHttpExecutor implements HttpExecutor {
    private final HttpClient client = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(10)).followRedirects(HttpClient.Redirect.NEVER).build();

    @Override
    public HttpResponse execute(HttpRequest request) {
        byte[] body = request.getBody();
        var builder = java.net.http.HttpRequest.newBuilder(request.getUri())
                .timeout(Duration.ofMillis(request.getTimeout()))
                .method(request.getMethod().name(), body == null ? BodyPublishers.noBody() : BodyPublishers.ofByteArray(body));
        request.getHeaders().forEach(builder::header);
        try {
            var response = client.send(builder.build(), BodyHandlers.ofByteArray());
            return new HttpResponse(response.statusCode(), response.headers().map(), response.body());
        } catch (InterruptedException interrupted) {
            Thread.currentThread().interrupt();
            throw new HttpException("Gateway interrupted", interrupted);
        } catch (IOException failure) {
            throw new HttpException("Gateway transport failure", failure);
        }
    }
}
