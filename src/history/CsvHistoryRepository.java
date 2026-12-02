package history;

import data.CsvReader;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/**
 * 비교 기록을 CSV 파일(compare_history.csv)에 한 줄씩 추가 저장하는 클래스 (결과 파일 2).
 * MONGODB_URI 환경 변수가 없을 때(내 컴퓨터에서 실행할 때) 사용한다.
 * 순위 계산은 부모 클래스(AbstractHistoryRepository)가 한다.
 */
public class CsvHistoryRepository extends AbstractHistoryRepository {
    private final String fileName;

    public CsvHistoryRepository(String fileName) throws IOException {
        this.fileName = fileName;
        File file = new File(fileName);
        if (!file.exists()) {
            writeLine("\"time\",\"phone_a\",\"phone_b\"", false); // 처음이면 헤더부터 쓴다
        }
    }

    /**
     * synchronized: 두 사람이 동시에 비교해도 파일에 한 줄씩 차례대로 쓰이게 한다.
     */
    @Override
    public synchronized void add(String phoneA, String phoneB) {
        try {
            writeLine(quote(now()) + "," + quote(phoneA) + "," + quote(phoneB), true);
        } catch (IOException e) {
            // 기록 저장에 실패해도 비교 화면은 보여줘야 하므로 오류만 출력한다
            System.out.println("[경고] 비교 기록 저장 실패: " + e.getMessage());
        }
    }

    /** 파일의 기록을 읽는다. 칸이 3개가 아닌 줄은 잘못된 줄로 보고 건너뛴다. */
    @Override
    protected synchronized List<String[]> readRows() {
        List<String[]> valid = new ArrayList<String[]>();
        try {
            CsvReader csv = new CsvReader(fileName);
            for (String[] row : csv.getRows()) {
                if (row.length == 3) {
                    valid.add(row);
                }
            }
        } catch (IOException e) {
            System.out.println("[경고] 비교 기록 읽기 실패: " + e.getMessage());
        }
        return valid;
    }

    /** append가 true면 파일 끝에 덧붙이고, false면 새로 쓴다. */
    private void writeLine(String line, boolean append) throws IOException {
        try (BufferedWriter bw = new BufferedWriter(new OutputStreamWriter(
                new FileOutputStream(fileName, append), StandardCharsets.UTF_8))) {
            bw.write(line);
            bw.newLine();
        }
    }

    private String quote(String s) {
        return "\"" + s.replace("\"", "\"\"") + "\"";
    }
}
