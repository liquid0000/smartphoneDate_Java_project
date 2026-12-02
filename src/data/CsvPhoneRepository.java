package data;

import model.Phone;
import model.SpecItem;
import model.UpdateInfo;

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
 * 데이터 1 (smartphones_v4.csv)을 읽어 Phone 목록을 만들고,
 * 데이터 2(업데이트), 데이터 3(출시 연도)을 모델명 기준으로 합치는 클래스.
 */
public class CsvPhoneRepository implements PhoneRepository {
    private final List<Phone> phones = new ArrayList<Phone>();
    private final Map<Integer, Phone> byId = new HashMap<Integer, Phone>();

    // 데이터 정리 결과 (보고서와 검증에 쓰는 숫자)
    private int badNumberCount = 0;   // 숫자로 바꾸지 못해 "정보 없음" 처리한 칸 수
    private int yearMatched = 0;      // 출시 연도가 연결된 기기 수
    private int updateMatched = 0;    // 업데이트 데이터와 연결된 기기 수
    private int updateWithDate = 0;   // 그중 종료일(또는 보장일)이 있는 기기 수

    public CsvPhoneRepository(String specFile, ReleaseYearTable years, UpdateSupportTable updates)
            throws IOException {
        CsvReader csv = new CsvReader(specFile);
        int id = 1;
        for (String[] row : csv.getRows()) {
            Phone p = toPhone(id, csv, row);
            merge(p, years, updates);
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

    /** 다른 두 데이터에서 출시 연도와 업데이트 정보를 찾아 넣는다. */
    private void merge(Phone p, ReleaseYearTable years, UpdateSupportTable updates) {
        Integer year = years.find(p.getModel());
        if (year != null) {
            p.setReleaseYear(year);
            yearMatched++;
        }
        UpdateInfo info = updates.find(p.getModel());
        if (info != null) {
            p.setUpdateInfo(info);
            updateMatched++;
            if (info.hasEndDate()) {
                updateWithDate++;
            }
        }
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

    // ===== PhoneRepository 구현 =====

    @Override
    public List<Phone> findAll() {
        return phones;
    }

    @Override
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
