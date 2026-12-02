package model;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.time.temporal.ChronoUnit;

/**
 * 기기 한 대의 소프트웨어 업데이트 지원 정보 (데이터 2: update_support.csv).
 */
public class UpdateInfo {
    private final String endDate;   // 예: "2032-02-07" (없으면 null)
    private final String basis;     // "종료일" 또는 "최소 보장일"
    private final boolean monthOnly; // 원본이 "월 단위"까지만 확인된 날짜인지

    public UpdateInfo(String endDate, String basis, boolean monthOnly) {
        this.endDate = endDate;
        this.basis = basis;
        this.monthOnly = monthOnly;
    }

    /** 화면 표시용 날짜. 월 단위 자료면 "2033-06"처럼 일을 빼고 보여준다. */
    public String getDisplayDate() {
        if (endDate == null) {
            return null;
        }
        return monthOnly ? endDate.substring(0, 7) : endDate;
    }

    public String getEndDate() {
        return endDate;
    }

    public String getBasis() {
        return basis;
    }

    public boolean hasEndDate() {
        return endDate != null;
    }

    /** 오늘 기준 남은 지원 기간을 "약 5년 2개월" 같은 문장으로 만든다. */
    public String remainingText(LocalDate today) {
        if (endDate == null) {
            return null;
        }
        try {
            LocalDate end = LocalDate.parse(endDate);          // "2032-02-07" -> 날짜
            long months = ChronoUnit.MONTHS.between(today, end); // 두 날짜 사이 개월 수
            if (months < 0) {
                return "지원 종료";
            }
            long years = months / 12;
            long rest = months % 12;
            if (years == 0) {
                return "약 " + rest + "개월";
            }
            return rest == 0 ? "약 " + years + "년" : "약 " + years + "년 " + rest + "개월";
        } catch (DateTimeParseException e) {
            return null; // 날짜 형식이 아니면 남은 기간은 표시하지 않는다
        }
    }
}
