package com.scraper.dataoxtesttask.config;

public final class RequestHeaders {
    private RequestHeaders() {}
    public static final String USER_AGENT_VALUE =
            "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 " +
                    "(KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36";
    public static final String ACCEPT            = "Accept";
    public static final String ACCEPT_VALUE      = "application/json";
    public static final String CONTENT_TYPE      = "Content-Type";
    public static final String CONTENT_TYPE_JSON = "application/json";
    public static final String ACCEPT_LANGUAGE   = "Accept-Language";
    public static final String ACCEPT_LANGUAGE_VALUE = "en-US,en;q=0.9";
    public static final String ORIGIN            = "Origin";
    public static final String ORIGIN_VALUE      = "https://jobs.techstars.com";
    public static final String REFERER           = "Referer";
    public static final String REFERER_VALUE     = "https://jobs.techstars.com/";
    public static final String USER_AGENT        = "User-Agent";
    public static final String SEC_FETCH_DEST    = "Sec-Fetch-Dest";
    public static final String SEC_FETCH_DEST_VALUE = "empty";
    public static final String SEC_FETCH_MODE    = "Sec-Fetch-Mode";
    public static final String SEC_FETCH_MODE_VALUE = "cors";
    public static final String SEC_FETCH_SITE    = "Sec-Fetch-Site";
    public static final String SEC_FETCH_SITE_VALUE = "cross-site";
}