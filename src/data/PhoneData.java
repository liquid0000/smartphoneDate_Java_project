package data;

import model.Phone;
import model.SpecItem;

import java.io.BufferedWriter;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * CSV 3개를 읽어 하나로 합치고, 스마트폰 목록을 보관하는 클래스.
 *
 *   1) 출시 연도 파일   (global_phones_2026.csv)  -> "모델명 -> 출시 연도" 표
 *   2) 업데이트 파일    (update_support.csv)      -> "모델명 -> 업데이트 정보" 표
 *   3) 스펙 파일 (기준) (smartphones_v4.csv)      -> 한 줄마다 Phone 객체를 만들고, 위 두 표에서 정보를 찾아 채운다
 *
 * 파일마다 모델명 표기가 달라서, 모델명을 같은 형식의 "키"로 바꿔서 연결한다 (makeKey).
 */
public class PhoneData {
    private final List<Phone> phones = new ArrayList<Phone>();
    private final Map<Integer, Phone> byId = new HashMap<Integer, Phone>();

    // 연결용 표: 전체 이름으로 만든 키 / 첫 단어(제조사)를 뗀 이름으로 만든 키
    private final Map<String, Integer> yearByFull = new HashMap<String, Integer>();
    private final Map<String, Integer> yearByShort = new HashMap<String, Integer>();
    private final Map<String, String[]> updateByFull = new HashMap<String, String[]>();   // {종료일, 기준, 정밀도}
    private final Map<String, String[]> updateByShort = new HashMap<String, String[]>();

    // 데이터 정리 결과 (보고서와 검증에 쓰는 숫자)
    private int badNumberCount = 0;   // 숫자로 바꾸지 못해 "정보 없음" 처리한 칸 수
    private int yearMatched = 0;      // 출시 연도가 연결된 기기 수
    private int updateMatched = 0;    // 업데이트 데이터와 연결된 기기 수
    private int updateWithDate = 0;   // 그중 종료일(또는 보장일)이 있는 기기 수

    public PhoneData(String specFile, String yearFile, String updateFile) throws IOException {
        loadYears(yearFile);
        loadUpdates(updateFile);
        loadPhones(specFile);
    }

    // ===== 1. 출시 연도 표 =====

    private void loadYears(String fileName) throws IOException {
        CsvReader csv = new CsvReader(fileName);
        for (String[] row : csv.getRows()) {
            String name = csv.get(row, "Name");
            Integer year = findYear(csv.get(row, "Released")); // 예: "2025, September 19" -> 2025
            if (!name.isEmpty() && year != null) {
                put(yearByFull, yearByShort, name, year);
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

    // ===== 2. 업데이트 표 =====

    private void loadUpdates(String fileName) throws IOException {
        CsvReader csv = new CsvReader(fileName);
        for (String[] row : csv.getRows()) {
            String brand = csv.get(row, "brand");
            String device = csv.get(row, "device_name");
            // "Galaxy S25" 처럼 제조사가 빠진 이름이면 앞에 붙인다
            String name = device.toLowerCase().startsWith(brand.toLowerCase())
                    ? device : brand + " " + device;

            String[] info = makeUpdateInfo(csv, row);
            String key = makeKey(name);
            String[] old = updateByFull.get(key);
            // 같은 모델이 여러 행이면 종료일이 있는 행을 우선한다
            if (old != null && old[0] == null && info[0] != null) {
                updateByFull.remove(key);
                updateByShort.remove(makeKey(withoutFirstWord(name)));
            }
            put(updateByFull, updateByShort, name, info);
        }
    }

    /** {날짜, 기준, 정밀도}. 실제 종료일을 먼저 쓰고, 없으면 제조사가 약속한 최소 보장일을 쓴다. */
    private String[] makeUpdateInfo(CsvReader csv, String[] row) {
        String end = csv.get(row, "security_update_end");
        if (!end.isEmpty()) {
            return new String[] { end, "종료일", csv.get(row, "security_update_end_precision") };
        }
        String minimum = csv.get(row, "minimum_security_support_until");
        if (!minimum.isEmpty()) {
            return new String[] { minimum, "최소 보장일", csv.get(row, "minimum_support_precision") };
        }
        return new String[] { null, null, "" };
    }

    // ===== 3. 스펙 파일 -> Phone 목록 =====

    private void loadPhones(String fileName) throws IOException {
        CsvReader csv = new CsvReader(fileName);
        int id = 1;
        for (String[] row : csv.getRows()) {
            Phone p = toPhone(id, csv, row);
            merge(p);
            phones.add(p);
            byId.put(id, p);
            id++;
        }
    }

    /** CSV 한 행을 Phone 객체로 바꾼다. */
    private Phone toPhone(int id, CsvReader csv, String[] r) {
        return new Phone(
                id,
                csv.get(r, "brand").toLowerCase(),
                csv.get(r, "model"),
                toInt(csv.get(r, "price")),
                emptyToNull(csv.get(r, "os")),
                versionText(csv.get(r, "os_version")),
                emptyToNull(csv.get(r, "processor_name")),
                toInt(csv.get(r, "core")),
                toDouble(csv.get(r, "processor_speed")),
                toDouble(csv.get(r, "ram_size")),
                toDouble(csv.get(r, "internal_memory")),
                toBool(csv.get(r, "extended_memory_available")),
                toDouble(csv.get(r, "extend_upto")),
                toInt(csv.get(r, "battery_capacity")),
                toBool(csv.get(r, "fast_charging")),
                toDouble(csv.get(r, "max_chrg_pwr")),
                toDouble(csv.get(r, "screen_size")),
                emptyToNull(csv.get(r, "resolution")),
                toInt(csv.get(r, "refresh_rate")),
                emptyToNull(csv.get(r, "screen_spec")),
                toDouble(csv.get(r, "back_camera")),
                toInt(csv.get(r, "no_of_rear")),
                toDouble(csv.get(r, "front_camera")),
                toInt(csv.get(r, "no_of_front")),
                toBool(csv.get(r, "is_5G")),
                toBool(csv.get(r, "is_nfc")),
                toBool(csv.get(r, "is_eSim")),
                toBool(csv.get(r, "is_dual_sim")),
                toBool(csv.get(r, "is_irBlaster")));
    }

    /** 두 표에서 출시 연도와 업데이트 정보를 찾아 Phone에 넣는다. */
    private void merge(Phone p) {
        Integer year = find(yearByFull, yearByShort, p.getModel());
        if (year != null) {
            p.setReleaseYear(year);
            yearMatched++;
        }
        String[] info = find(updateByFull, updateByShort, p.getModel());
        if (info != null) {
            p.setUpdate(info[0], info[1], "MONTH".equals(info[2]));
            updateMatched++;
            if (info[0] != null) {
                updateWithDate++;
            }
        }
    }

    // ===== 모델명 연결 규칙 =====

    /**
     * 모델명을 같은 형식의 키로 바꾼다.
     * 예) "Samsung Galaxy S25 Ultra 5G (12GB RAM + 512GB)" -> "samsunggalaxys25ultra"
     *     "Samsung Galaxy S25 Ultra"                        -> "samsunggalaxys25ultra"
     */
    static String makeKey(String modelName) {
        String s = modelName.toLowerCase();
        s = s.replace("+", " plus ");
        s = removeVariantBrackets(s);              // "(12gb ram plus 512gb)", "(snapdragon)" 제거
        s = s.replace("(", " ").replace(")", " "); // "phone (3a)" -> "phone 3a"
        s = (" " + s + " ").replace(" 5g ", " ").replace(" 4g ", " ");

        // 영문 소문자와 숫자만 남긴다 (공백, 하이픈 등 제거)
        StringBuilder key = new StringBuilder();
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if ((c >= 'a' && c <= 'z') || (c >= '0' && c <= '9')) {
                key.append(c);
            }
        }
        return key.toString();
    }

    /** 괄호 안에 용량(gb, tb, ram)이나 칩셋 이름이 있으면 같은 기기의 변형 표기로 보고 괄호째 지운다. */
    private static String removeVariantBrackets(String s) {
        int open = s.indexOf('(');
        while (open >= 0) {
            int close = s.indexOf(')', open);
            if (close < 0) {
                break;
            }
            String inside = s.substring(open + 1, close);
            if (inside.contains("gb") || inside.contains("tb") || inside.contains("ram")
                    || inside.contains("snapdragon") || inside.contains("exynos")) {
                s = s.substring(0, open) + " " + s.substring(close + 1);
                open = s.indexOf('(', open);
            } else {
                open = s.indexOf('(', close);
            }
        }
        return s;
    }

    /** 첫 단어(보통 제조사)를 뗀 이름. "Motorola Moto G96" -> "Moto G96" */
    static String withoutFirstWord(String name) {
        int space = name.trim().indexOf(' ');
        return space < 0 ? name : name.trim().substring(space + 1);
    }

    /**
     * 표 두 개(전체 키, 짧은 키)에 값을 넣는다. 이미 같은 키가 있으면 덮어쓰지 않는다.
     * <V>는 제네릭 메서드: 연도 표(Integer)와 업데이트 표(String[])에 같은 코드를 쓴다.
     */
    private <V> void put(Map<String, V> byFull, Map<String, V> byShort, String name, V value) {
        String full = makeKey(name);
        if (!byFull.containsKey(full)) {
            byFull.put(full, value);
        }
        String shortKey = makeKey(withoutFirstWord(name));
        if (!byShort.containsKey(shortKey)) {
            byShort.put(shortKey, value);
        }
    }

    /**
     * 스펙 데이터의 모델명으로 값을 찾는다. 세 단계로 시도한다.
     * 1) 전체 이름끼리  2) 표 쪽 제조사를 뗀 이름  3) 양쪽 모두 제조사를 뗀 이름
     */
    private <V> V find(Map<String, V> byFull, Map<String, V> byShort, String modelName) {
        String full = makeKey(modelName);
        if (byFull.containsKey(full)) {
            return byFull.get(full);
        }
        if (byShort.containsKey(full)) {
            return byShort.get(full);
        }
        return byShort.get(makeKey(withoutFirstWord(modelName))); // 없으면 null
    }

    // ===== 문자열 -> 숫자 변환 (실패하면 null, 교안 2장 형변환 + 13장 예외처리) =====

    private Integer toInt(String s) {
        Double d = toDouble(s);
        return d == null ? null : (int) Math.round(d); // "5000.0" 같은 값도 정수로
    }

    private Double toDouble(String s) {
        if (s.isEmpty()) {
            return null;
        }
        try {
            return Double.parseDouble(s);
        } catch (NumberFormatException e) {
            badNumberCount++;
            return null;
        }
    }

    private Boolean toBool(String s) {
        if (s.equalsIgnoreCase("true")) return true;
        if (s.equalsIgnoreCase("false")) return false;
        return null;
    }

    private String emptyToNull(String s) {
        return s.isEmpty() ? null : s;
    }

    /** "26.0" -> "26", "8.1" -> "8.1" */
    private String versionText(String s) {
        if (s.isEmpty()) {
            return null;
        }
        return s.endsWith(".0") ? s.substring(0, s.length() - 2) : s;
    }

    // ===== 꺼내 쓰기 =====

    /** 전체 스마트폰 목록 */
    public List<Phone> findAll() {
        return phones;
    }

    /** 번호로 한 대 찾기. 없으면 null */
    public Phone findById(int id) {
        return byId.get(id);
    }

    /**
     * 세 데이터를 합친 결과를 CSV 파일로 저장한다 (결과 파일 1).
     * 값에 쉼표가 들어 있을 수 있으므로 모든 칸을 따옴표로 감싼다.
     */
    public void saveMerged(String fileName) throws IOException {
        try (BufferedWriter bw = new BufferedWriter(
                new OutputStreamWriter(new FileOutputStream(fileName), StandardCharsets.UTF_8))) {
            // 헤더: 번호, 제조사, 모델명, 그리고 비교 항목 전체
            StringBuilder head = new StringBuilder("\"id\",\"brand\",\"model\"");
            for (SpecItem item : SpecItem.values()) {
                if (item == SpecItem.UPDATE_REMAIN) {
                    continue; // 오늘 날짜에 따라 바뀌는 값이라 파일에는 저장하지 않는다
                }
                head.append(",\"").append(item.getLabel()).append("\"");
            }
            bw.write(head.toString());
            bw.newLine();

            for (Phone p : phones) {
                StringBuilder line = new StringBuilder();
                line.append(quote(String.valueOf(p.getId()))).append(',')
                    .append(quote(p.getBrandName())).append(',')
                    .append(quote(p.getModel()));
                for (SpecItem item : SpecItem.values()) {
                    if (item == SpecItem.UPDATE_REMAIN) {
                        continue;
                    }
                    String t = item.text(p);
                    line.append(',').append(quote(t == null ? "" : t));
                }
                bw.write(line.toString());
                bw.newLine();
            }
        }
    }

    private String quote(String s) {
        return "\"" + s.replace("\"", "\"\"") + "\"";
    }

    // ===== 데이터 정리 결과 =====
    public int getBadNumberCount() { return badNumberCount; }
    public int getYearMatched() { return yearMatched; }
    public int getUpdateMatched() { return updateMatched; }
    public int getUpdateWithDate() { return updateWithDate; }
}
