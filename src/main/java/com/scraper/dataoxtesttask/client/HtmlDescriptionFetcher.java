package com.scraper.dataoxtesttask.client;

import com.scraper.dataoxtesttask.config.RequestHeaders;
import lombok.extern.slf4j.Slf4j;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;
import org.springframework.stereotype.Component;
import java.io.IOException;

@Slf4j
@Component
public class HtmlDescriptionFetcher {
    private static final int TIMEOUT_MS = 20_000;
    private static final int MIN_DESCRIPTION_LENGTH = 100;
    private static final String[] DESCRIPTION_SELECTORS = {
            "div[data-testid=careerPage]",
            "[data-testid*=description]",
            "[class*=job-description]",
            "[class*=jobDescription]",
            "[class*=description-body]",
            "article.job-description",
            "section[class*=description]",
            "article"
    };

    public String fetchDescription(String pageUrl) {
        if (pageUrl == null || pageUrl.isBlank()) return "";
        try {
            Document document = Jsoup.connect(pageUrl)
                    .userAgent(RequestHeaders.USER_AGENT_VALUE)
                    .header(RequestHeaders.ACCEPT_LANGUAGE, RequestHeaders.ACCEPT_LANGUAGE_VALUE)
                    .header(RequestHeaders.REFERER, RequestHeaders.REFERER_VALUE)
                    .timeout(TIMEOUT_MS)
                    .get();
            return extractDescription(document);
        } catch (IOException e) {
            log.warn("Could not fetch description from {}: {}", pageUrl, e.getMessage());
            return "";
        }
    }

    private String extractDescription(Document document) {
        for (String selector : DESCRIPTION_SELECTORS) {
            Elements elements = document.select(selector);
            for (Element element : elements) {
                String html = element.html().trim();
                if (html.length() >= MIN_DESCRIPTION_LENGTH) return html;
            }
        }
        return "";
    }
}
