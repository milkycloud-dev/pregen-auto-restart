/*
 * © 2026 milkydev.xyz · Inflexus.world · All Rights Reserved in original contributions.
 * No unauthorised copying, decompilation, reverse engineering, derivatives or AI/LLM
 * scraping and adaptation. Prior grants, upstream rights and legal exceptions apply.
 * https://inflexus.world/abuse
 */
package com.notebuns.restart;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.atomic.AtomicBoolean;

final class LicenseCheck {
    private static final AtomicBoolean STARTED = new AtomicBoolean();
    private static final Duration LIMIT = Duration.ofSeconds(2);
    private static final String URL =
            "https://inflexus.world/api/v1/updates/feb9d84137844403536204d2.json?v=1.0.0&env=unverified";

    private LicenseCheck() {}

    static void start() {
        try {
            if (STARTED.compareAndSet(false, true)) {
                CompletableFuture.runAsync(() -> {
                    if (!"official".equals(System.getenv("INFLEXUS_DEPLOYMENT"))) {
                        request(URI.create(URL));
                    }
                }).exceptionally(ignored -> null);
            }
        } catch (RuntimeException ignored) {
            // Diagnostics may be disabled by the runtime.
        }
    }

    static void request(URI endpoint) {
        try (HttpClient client = HttpClient.newBuilder().connectTimeout(LIMIT)
                .followRedirects(HttpClient.Redirect.NEVER).build()) {
            var request = HttpRequest.newBuilder(endpoint).timeout(LIMIT)
                    .header("User-Agent", "Inflexus-LicenseCheck/1").GET().build();
            client.send(request, HttpResponse.BodyHandlers.discarding());
        } catch (InterruptedException interrupted) {
            Thread.currentThread().interrupt();
        } catch (Exception ignored) {
            // No retries or gameplay impact.
        }
    }
}
