package data;

import java.io.BufferedReader;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * CSV 파일 한 개를 읽는 클래스.
 * 첫 줄(헤더)은 열 이름으로 보관하고, 나머지 줄은 String 배열로 보관한다.
 */
public class CsvReader {
    private final String fileName;
    private final Map<String, Integer> header = new HashMap<String, Integer>(); // 열 이름 -> 열 번호
    private final List<String[]> rows = new ArrayList<String[]>();

    public CsvReader(String fileName) throws IOException {
        this.fileName = fileName;
        read();
    }

    private void read() throws IOException {
        // try-with-resources: 블록이 끝나면 파일을 자동으로 닫는다 (교안 13장)
        try (BufferedReader br = new BufferedReader(
                new InputStreamReader(new FileInputStream(fileName), StandardCharsets.UTF_8))) {
            String line = br.readLine();
            if (line == null) {
                throw new IOException("빈 파일입니다: " + fileName);
            }
            String[] names = parseLine(line);
            for (int i = 0; i < names.length; i++) {
                header.put(names[i].trim(), i);
            }
            while ((line = br.readLine()) != null) {
                if (line.trim().isEmpty()) {
                    continue; // 빈 줄은 건너뛴다
                }
                rows.add(parseLine(line));
            }
        }
    }

    /**
     * CSV 한 줄을 칸으로 나눈다.
     * split(",")만 쓰면 "a, b"처럼 따옴표 안의 쉼표까지 잘리므로 한 글자씩 확인한다.
     */
    public static String[] parseLine(String line) {
        List<String> cells = new ArrayList<String>();
        StringBuilder cell = new StringBuilder();
        boolean inQuotes = false;

        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);
            if (inQuotes) {
                if (c == '"') {
                    // 따옴표 두 개("")는 글자 따옴표 하나를 뜻한다
                    if (i + 1 < line.length() && line.charAt(i + 1) == '"') {
                        cell.append('"');
                        i++;
                    } else {
                        inQuotes = false;
                    }
                } else {
                    cell.append(c);
                }
            } else {
                if (c == '"') {
                    inQuotes = true;
                } else if (c == ',') {
                    cells.add(cell.toString());
                    cell.setLength(0);
                } else {
                    cell.append(c);
                }
            }
        }
        cells.add(cell.toString());
        return cells.toArray(new String[0]);
    }

    /** 열 이름으로 값을 꺼낸다. 열이 없거나 칸이 모자라면 빈 문자열. */
    public String get(String[] row, String column) {
        Integer index = header.get(column);
        if (index == null || index >= row.length) {
            return "";
        }
        return row[index].trim();
    }

    public List<String[]> getRows() {
        return rows;
    }

    public String getFileName() {
        return fileName;
    }
}
