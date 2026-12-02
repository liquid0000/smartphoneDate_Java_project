package web;

import java.io.BufferedReader;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

/**
 * web 폴더의 style.css(디자인)와 app.js(선택창 연결)를 그대로 보내 주는 처리 클래스.
 */
public class StaticHandler extends BaseHandler {
    private final String folder;

    public StaticHandler(String folder) {
        this.folder = folder;
    }

    @Override
    protected Response process(String path, Params params) throws IOException {
        String type;
        if (path.equals("/style.css")) {
            type = "text/css; charset=UTF-8";
        } else if (path.equals("/app.js")) {
            type = "application/javascript; charset=UTF-8";
        } else {
            throw new IllegalArgumentException("없는 파일입니다: " + path);
        }
        return new Response(200, type, readText(folder + path));
    }

    /** 텍스트 파일 전체를 문자열로 읽는다 (교안 14장 파일 입출력) */
    private String readText(String fileName) throws IOException {
        StringBuilder sb = new StringBuilder();
        try (BufferedReader br = new BufferedReader(
                new InputStreamReader(new FileInputStream(fileName), StandardCharsets.UTF_8))) {
            String line;
            while ((line = br.readLine()) != null) {
                sb.append(line).append('\n');
            }
        } catch (FileNotFoundException e) {
            throw new IllegalArgumentException("파일이 없습니다: " + fileName);
        }
        return sb.toString();
    }
}
