package com.quizplatform.util;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

/**
 * JsonUtil — central Gson instance with HTML escaping disabled.
 * Safe for embedding JSON directly in <script> tags in JSP.
 * (Gson by default escapes < > & which breaks JS parsing)
 */
public class JsonUtil {

    public static final Gson GSON = new GsonBuilder()
            .disableHtmlEscaping()
            .create();

    private JsonUtil() {}
}
