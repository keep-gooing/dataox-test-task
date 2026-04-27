package com.scraper.dataoxtesttask.client;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.scraper.dataoxtesttask.config.RequestHeaders;
import com.scraper.dataoxtesttask.config.ScraperProperties;
import com.scraper.dataoxtesttask.dto.external.ApiJobFunctionsResponse;
import com.scraper.dataoxtesttask.dto.external.ApiJobsResponse;
import com.scraper.dataoxtesttask.exception.ApiRequestException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;
import org.springframework.stereotype.Component;
import java.io.IOException;

@Slf4j
@Component
@RequiredArgsConstructor
public class TechstarsApiClient {
    private static final MediaType JSON = MediaType.get("application/json; charset=utf-8");

    private final OkHttpClient httpClient;
    private final ObjectMapper objectMapper;
    private final ScraperProperties scraperProperties;

    public ApiJobsResponse fetchJobsPage(int page, int hitsPerPage, String query) {
        String url = scraperProperties.getBaseUrl() + scraperProperties.getJobsEndpoint();
        String body = buildJobsRequestBody(page, hitsPerPage, query);
        return executeRequest(buildPostRequest(url, body), ApiJobsResponse.class, "fetch jobs page " + page);
    }

    public ApiJobFunctionsResponse fetchJobFunctions() {
        String url = scraperProperties.getBaseUrl() + scraperProperties.getJobFunctionsEndpoint();
        return executeRequest(buildGetRequest(url), ApiJobFunctionsResponse.class, "fetch job functions");
    }

    private String buildJobsRequestBody(int page, int hitsPerPage, String query) {
        return String.format("""
                {
                  "hitsPerPage": %d,
                  "page": %d,
                  "filters": {},
                  "query": "%s"
                }
                """, hitsPerPage, page, query == null ? "" : query);
    }

    private Request buildPostRequest(String url, String body) {
        return new Request.Builder()
                .url(url)
                .post(RequestBody.create(body, JSON))
                .addHeader(RequestHeaders.ACCEPT,          RequestHeaders.ACCEPT_VALUE)
                .addHeader(RequestHeaders.CONTENT_TYPE,    RequestHeaders.CONTENT_TYPE_JSON)
                .addHeader(RequestHeaders.ACCEPT_LANGUAGE, RequestHeaders.ACCEPT_LANGUAGE_VALUE)
                .addHeader(RequestHeaders.ORIGIN,          RequestHeaders.ORIGIN_VALUE)
                .addHeader(RequestHeaders.REFERER,         RequestHeaders.REFERER_VALUE)
                .addHeader(RequestHeaders.USER_AGENT,      RequestHeaders.USER_AGENT_VALUE)
                .addHeader(RequestHeaders.SEC_FETCH_DEST,  RequestHeaders.SEC_FETCH_DEST_VALUE)
                .addHeader(RequestHeaders.SEC_FETCH_MODE,  RequestHeaders.SEC_FETCH_MODE_VALUE)
                .addHeader(RequestHeaders.SEC_FETCH_SITE,  RequestHeaders.SEC_FETCH_SITE_VALUE)
                .build();
    }

    private Request buildGetRequest(String url) {
        return new Request.Builder()
                .url(url)
                .get()
                .addHeader(RequestHeaders.ACCEPT,          RequestHeaders.ACCEPT_VALUE)
                .addHeader(RequestHeaders.ACCEPT_LANGUAGE, RequestHeaders.ACCEPT_LANGUAGE_VALUE)
                .addHeader(RequestHeaders.ORIGIN,          RequestHeaders.ORIGIN_VALUE)
                .addHeader(RequestHeaders.REFERER,         RequestHeaders.REFERER_VALUE)
                .addHeader(RequestHeaders.USER_AGENT,      RequestHeaders.USER_AGENT_VALUE)
                .build();
    }

    private <T> T executeRequest(Request request, Class<T> responseType, String context) {
        try (Response response = httpClient.newCall(request).execute()) {
            if (!response.isSuccessful() || response.body() == null) {
                throw new ApiRequestException(
                        "Failed to " + context + ": HTTP " + response.code() + " " + response.message());
            }
            try {
                return objectMapper.readValue(response.body().string(), responseType);
            } catch (IOException e) {
                throw new ApiRequestException("Failed to parse response for '" + context + "': " + e.getMessage(), e);
            }
        } catch (IOException e) {
            throw new ApiRequestException("HTTP request failed for '" + context + "': " + e.getMessage(), e);
        }
    }
}
