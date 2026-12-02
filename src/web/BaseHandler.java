package web;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import service.PhoneNotFoundException;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;

/**
 * 모든 화면 처리 클래스의 부모 (추상 클래스, 교안 11장).
 *
 * HttpHandler 인터페이스의 handle()을 여기서 한 번만 구현해 두고,
 * 자식 클래스는 "어떤 내용을 돌려줄지"만 process()에 작성한다.
 * 응답 보내기, 한글 처리, 오류 처리 같은 공통 작업은 이 클래스가 맡는다.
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
    protected abstract Response process(String path, Params params) throws IOException;

    /** 브라우저 요청이 들어올 때마다 서버가 자동으로 호출하는 메서드 */
    @Override
    public void handle(HttpExchange exchange) throws IOException {
        Response response;
        try {
            String path = exchange.getRequestURI().getPath();
            Params params = new Params(exchange.getRequestURI().getRawQuery());
            response = process(path, params);
        } catch (PhoneNotFoundException e) {
            response = new Response(404, "text/html; charset=UTF-8", Html.errorPage(e.getMessage()));
        } catch (IllegalArgumentException e) {
            response = new Response(400, "text/html; charset=UTF-8", Html.errorPage(e.getMessage()));
        } catch (Exception e) {
            e.printStackTrace();
            response = new Response(500, "text/html; charset=UTF-8",
                    Html.errorPage("서버 내부 오류가 발생했습니다."));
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
}
