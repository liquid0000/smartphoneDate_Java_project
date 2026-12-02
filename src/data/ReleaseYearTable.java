package data;

import java.io.IOException;

/**
 * 데이터 3 (global_phones_2026.csv)에서 "모델명 -> 출시 연도"를 읽는 표.
 * 이 파일은 열이 168개지만 Name(모델명)과 Released(출시일) 두 열만 쓴다.
 */
public class ReleaseYearTable extends LookupTable<Integer> {

    @Override
    public void load(String fileName) throws IOException {
        CsvReader csv = new CsvReader(fileName);
        for (String[] row : csv.getRows()) {
            String name = csv.get(row, "Name");
            Integer year = findYear(csv.get(row, "Released")); // 예: "2025, September 19"
            if (!name.isEmpty() && year != null) {
                put(name, year);
            }
        }
    }

    /** 문자열 안에서 "20"으로 시작하는 네 자리 숫자를 찾아 연도로 돌려준다. */
    static Integer findYear(String text) {
        for (int i = 0; i + 4 <= text.length(); i++) {
            String part = text.substring(i, i + 4);
            if (part.startsWith("20")) {
                try {
                    return Integer.parseInt(part);
                } catch (NumberFormatException e) {
                    // "20ab" 같은 경우는 다음 위치에서 다시 찾는다
                }
            }
        }
        return null;
    }
}
