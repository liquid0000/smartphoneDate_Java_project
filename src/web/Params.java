package web;

import java.io.UnsupportedEncodingException;
import java.net.URLDecoder;
import java.util.HashMap;
import java.util.Map;

/**
 * 주소 뒤에 붙은 값(쿼리)을 읽는 클래스.
 * 예) /compare?a=15&b=71  ->  a=15, b=71
 */
public class Params {
    private final Map<String, String> values = new HashMap<String, String>();

    public Params(String rawQuery) {
        if (rawQuery == null || rawQuery.isEmpty()) {
            return;
        }
        for (String pair : rawQuery.split("&")) {
            int eq = pair.indexOf('=');
            if (eq < 0) {
                continue;
            }
            String name = decode(pair.substring(0, eq));
            String value = decode(pair.substring(eq + 1));
            values.put(name, value.trim());
        }
    }

    /** 주소에서는 공백이 "+" 또는 "%20", 한글이 "%EA%B0%..."처럼 바뀌어 오므로 원래 글자로 되돌린다. */
    private String decode(String s) {
        try {
            return URLDecoder.decode(s, "UTF-8");
        } catch (UnsupportedEncodingException e) {
            return s; // UTF-8은 모든 자바에 있으므로 실제로는 일어나지 않는다
        }
    }

    /** 값이 없으면 빈 문자열 */
    public String get(String name) {
        String v = values.get(name);
        return v == null ? "" : v;
    }

    /** 정수로 읽는다. 없거나 숫자가 아니면 IllegalArgumentException */
    public int getInt(String name, String whatForMessage) {
        String v = get(name);
        if (v.isEmpty()) {
            throw new IllegalArgumentException(whatForMessage + "을(를) 선택하세요.");
        }
        try {
            return Integer.parseInt(v);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(whatForMessage + " 값이 올바르지 않습니다: " + v);
        }
    }
}
