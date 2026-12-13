package web;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import service.PhoneNotFoundException;

import java.io.IOException;
import java.io.OutputStream;
import java.io.UnsupportedEncodingException;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

/**
 * 모든 화면 처리 클래스의 부모 (추상 클래스, 교안 11장).
 *
 * HttpHandler 인터페이스의 handle()을 여기서 한 번만 구현해 두고,
 * 자식 클래스는 "어떤 내용을 돌려줄지"만 process()에 작성한다.
 * 이 클래스가 맡는 공통 작업:
 *   1) 주소 뒤의 값(?a=15&b=71) 꺼내기
 *   2) 응답을 UTF-8로 보내기
 *   3) 오류를 400/404/500 안내 화면으로 바꾸기
 *   4) HTML 만들기 도구 (escape, page, option, errorPage)
 */
public abstract class BaseHandler implements HttpHandler {

    /** 응답 한 개 (상태 코드, 종류, 내용) */
    public static class Response {
        final int status;
        final String contentType;
        final String body;

        public Response(int status, String contentType, String body) {
            this.status = status;
            this.contentType = contentType;
            this.body = body;
        }

        public static Response html(String body) {
            return new Response(200, "text/html; charset=UTF-8", body);
        }
    }

    /** 자식 클래스가 구현: 요청 주소와 값을 받아 응답을 만든다 */
    protected abstract Response process(String path, Map<String, String> params) throws IOException;

    /** 브라우저 요청이 들어올 때마다 서버가 자동으로 호출하는 메서드 */
    @Override
    public void handle(HttpExchange exchange) throws IOException {
        Response response;
        try {
            String path = exchange.getRequestURI().getPath();
            Map<String, String> params = readParams(exchange.getRequestURI().getRawQuery());
            response = process(path, params);
        } catch (PhoneNotFoundException e) {
            response = new Response(404, "text/html; charset=UTF-8", errorPage(e.getMessage()));
        } catch (IllegalArgumentException e) {
            response = new Response(400, "text/html; charset=UTF-8", errorPage(e.getMessage()));
        } catch (Exception e) {
            e.printStackTrace();
            response = new Response(500, "text/html; charset=UTF-8",
                    errorPage("서버 내부 오류가 발생했습니다."));
        }
        send(exchange, response);
    }

    /** 문자열을 UTF-8 바이트로 바꿔 브라우저에 보낸다 */
    private void send(HttpExchange exchange, Response response) throws IOException {
        byte[] bytes = response.body.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", response.contentType);
        exchange.sendResponseHeaders(response.status, bytes.length);
        try (OutputStream os = exchange.getResponseBody()) {
            os.write(bytes);
        }
    }

    // ===== 1. 주소 뒤의 값 읽기 =====

    /** "a=15&b=71" -> {a=15, b=71} */
    private Map<String, String> readParams(String rawQuery) {
        Map<String, String> values = new HashMap<String, String>();
        if (rawQuery == null || rawQuery.isEmpty()) {
            return values;
        }
        for (String pair : rawQuery.split("&")) {
            int eq = pair.indexOf('=');
            if (eq < 0) {
                continue;
            }
            values.put(decode(pair.substring(0, eq)), decode(pair.substring(eq + 1)).trim());
        }
        return values;
    }

    /** 주소에서는 공백이 "+" 또는 "%20", 한글이 "%EA%B0%..."처럼 바뀌어 오므로 원래 글자로 되돌린다. */
    private String decode(String s) {
        try {
            return URLDecoder.decode(s, "UTF-8");
        } catch (UnsupportedEncodingException e) {
            return s; // UTF-8은 모든 자바에 있으므로 실제로는 일어나지 않는다
        }
    }

    /** 값 하나 꺼내기. 없으면 빈 문자열 */
    protected static String param(Map<String, String> params, String name) {
        String v = params.get(name);
        return v == null ? "" : v;
    }

    /** 정수로 꺼내기. 없거나 숫자가 아니면 IllegalArgumentException (-> 400 화면) */
    protected static int paramInt(Map<String, String> params, String name, String whatForMessage) {
        String v = param(params, name);
        if (v.isEmpty()) {
            throw new IllegalArgumentException(whatForMessage + "을(를) 선택하세요.");
        }
        try {
            return Integer.parseInt(v);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(whatForMessage + " 값이 올바르지 않습니다: " + v);
        }
    }

    // ===== 2. HTML 만들기 도구 =====

    /**
     * 화면에 글자로 보여줄 값 안의 특수문자를 바꾼다.
     * 모델명에 "<"나 "&"가 있으면 HTML 태그로 잘못 읽히는 것을 막는다.
     */
    protected static String escape(String s) {
        if (s == null) {
            return "";
        }
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            switch (c) {
                case '<':  sb.append("&lt;");   break;
                case '>':  sb.append("&gt;");   break;
                case '&':  sb.append("&amp;");  break;
                case '"':  sb.append("&quot;"); break;
                case '\'': sb.append("&#39;");  break;
                default:   sb.append(c);
            }
        }
        return sb.toString();
    }

    /** 페이지 전체 틀. 휴대폰 화면 폭에 맞추는 viewport 설정을 넣는다. */
    protected static String page(String title, String body) {
        return "<!DOCTYPE html>\n<html lang=\"ko\">\n<head>\n"
                + "<meta charset=\"UTF-8\">\n"
                + "<meta name=\"viewport\" content=\"width=device-width, initial-scale=1\">\n"
                + "<title>" + escape(title) + "</title>\n"
                + "<link rel=\"stylesheet\" href=\"/style.css\">\n"
                + "</head>\n<body>\n<main>\n"
                + body
                + "\n</main>\n<script src=\"/app.js\"></script>\n</body>\n</html>";
    }

    /** <option> 한 개 */
    protected static String option(String value, String text) {
        return "<option value=\"" + escape(value) + "\">" + escape(text) + "</option>";
    }

    /** 오류 안내 페이지 */
    protected static String errorPage(String message) {
        return page("오류", "<h1>스마트폰 스펙 비교</h1>"
                + "<section class=\"card error\"><h2>요청을 처리할 수 없습니다</h2>"
                + "<p>" + escape(message) + "</p>"
                + "<p><a class=\"button\" href=\"/\">처음 화면으로</a></p></section>");
    }
}
