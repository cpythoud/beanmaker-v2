package org.beanmaker.v2.util;

import java.net.http.HttpResponse;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * The HttpConnections class provides utility methods for working with HTTP connections.
 */
public final class HttpConnections {

    private HttpConnections() { }

    /**
     * Gets the cookies from the Set-Cookie headers of the provided HTTP response. Only the name and value of each
     * cookie are kept (attributes such as Path or Expires are dropped); if a cookie is set several times, the last
     * value wins.
     *
     * @param response The HTTP response containing the cookies.
     * @return A map of cookies, where the key represents the cookie name
     *         and the value is a single-element list containing the cookie value.
     */
    public static Map<String, List<String>> getCookies(HttpResponse<String> response) {
        var headers = response.headers();
        var cookies = new HashMap<String, List<String>>();
        headers.map().forEach((key, value) -> {
            if(key.equalsIgnoreCase("Set-Cookie")) {
                for(String cookie : value) {
                    String[] singleCookie = cookie.split(";", 2)[0].split("=", 2);
                    if(singleCookie.length > 1) {
                        cookies.put(singleCookie[0], Collections.singletonList(singleCookie[1]));
                    }
                }
            }
        });
        return cookies;
    }

    /**
     * Joins a map of cookies into a single formatted cookie string, the value of a Cookie request header:
     * {@code name1=value1; name2=value2}.
     *
     * @param cookies A map of cookies, where the key represents the cookie name
     *                and the value represents a list of cookie values (normally one).
     * @return A formatted cookie string that can be used in HTTP requests.
     */
    public static String joinCookies(Map<String, List<String>> cookies) {
        var cookieStrings = new ArrayList<String>();
        for (var entry : cookies.entrySet())
            cookieStrings.add(entry.getKey() + "=" + String.join(", ", entry.getValue()));
        return String.join("; ", cookieStrings);
    }

}
