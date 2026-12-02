package web;

/**
 * HTML 문자열을 만들 때 쓰는 도구 모음.
 */
public class Html {

    private Html() {
    }

    /**
     * 화면에 글자로 보여줄 값 안의 특수문자를 바꾼다.
     * 모델명에 "<"나 "&"가 있으면 HTML 태그로 잘못 읽히는 것을 막는다.
     */
    public static String escape(String s) {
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
    public static String page(String title, String body) {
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
    public static String option(String value, String text) {
        return "<option value=\"" + escape(value) + "\">" + escape(text) + "</option>";
    }

    /** 오류 안내 페이지 */
    public static String errorPage(String message) {
        return page("오류", "<h1>스마트폰 스펙 비교</h1>"
                + "<section class=\"card error\"><h2>요청을 처리할 수 없습니다</h2>"
                + "<p>" + escape(message) + "</p>"
                + "<p><a class=\"button\" href=\"/\">처음 화면으로</a></p></section>");
    }
}
