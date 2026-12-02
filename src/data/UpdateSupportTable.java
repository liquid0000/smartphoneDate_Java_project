package data;

import model.UpdateInfo;

import java.io.IOException;

/**
 * 데이터 2 (update_support.csv)에서 "모델명 -> 업데이트 지원 정보"를 읽는 표.
 */
public class UpdateSupportTable extends LookupTable<UpdateInfo> {

    @Override
    public void load(String fileName) throws IOException {
        CsvReader csv = new CsvReader(fileName);
        for (String[] row : csv.getRows()) {
            String brand = csv.get(row, "brand");
            String device = csv.get(row, "device_name");
            // "Galaxy S25" 처럼 제조사가 빠진 이름이면 앞에 붙인다
            String name = device.toLowerCase().startsWith(brand.toLowerCase())
                    ? device : brand + " " + device;

            UpdateInfo info = makeInfo(csv, row);
            String key = ModelKey.of(name);
            UpdateInfo old = byFullName.get(key);
            // 같은 모델이 여러 행이면 종료일이 있는 행을 우선한다
            if (old != null && !old.hasEndDate() && info.hasEndDate()) {
                byFullName.remove(key);
                byShortName.remove(ModelKey.of(ModelKey.withoutFirstWord(name)));
            }
            put(name, info);
        }
    }

    /** 실제 종료일을 먼저 쓰고, 없으면 제조사가 약속한 최소 보장일을 쓴다. */
    private UpdateInfo makeInfo(CsvReader csv, String[] row) {
        String end = csv.get(row, "security_update_end");
        if (!end.isEmpty()) {
            boolean monthOnly = "MONTH".equals(csv.get(row, "security_update_end_precision"));
            return new UpdateInfo(end, "종료일", monthOnly);
        }
        String minimum = csv.get(row, "minimum_security_support_until");
        if (!minimum.isEmpty()) {
            boolean monthOnly = "MONTH".equals(csv.get(row, "minimum_support_precision"));
            return new UpdateInfo(minimum, "최소 보장일", monthOnly);
        }
        return new UpdateInfo(null, null, false);
    }
}
