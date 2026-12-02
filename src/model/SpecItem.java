package model;

import java.text.DecimalFormat;
import java.time.LocalDate;

/**
 * 비교 표에 나오는 항목 목록 (열거형, 교안 10장).
 * 항목마다 "화면에 보여줄 값을 만드는 방법"이 달라서,
 * 추상 메서드 text()를 두고 상수마다 따로 구현한다.
 */
public enum SpecItem {
    // ----- 기본 -----
    PRICE("기본", "가격 (인도 루피)") {
        public String text(Phone p) {
            if (p.getPrice() == null) return null;
            return "₹" + new DecimalFormat("#,###").format(p.getPrice());
        }
    },
    RELEASE_YEAR("기본", "출시 연도") {
        public String text(Phone p) {
            return p.getReleaseYear() == null ? "출시년도 확인 불가" : p.getReleaseYear() + "년";
        }
    },
    OS("기본", "운영체제") {
        public String text(Phone p) {
            if (p.getOs() == null) return null;
            return p.getOsVersion() == null ? p.getOs() : p.getOs() + " " + p.getOsVersion();
        }
    },

    // ----- 성능 -----
    PROCESSOR("성능", "칩셋") {
        public String text(Phone p) { return p.getProcessor(); }
    },
    CORES("성능", "CPU 코어 수") {
        public String text(Phone p) { return p.getCores() == null ? null : p.getCores() + "개"; }
    },
    CPU_SPEED("성능", "CPU 최고 클럭") {
        public String text(Phone p) { return unit(p.getCpuSpeed(), "GHz"); }
    },
    RAM("성능", "RAM") {
        public String text(Phone p) { return unit(p.getRam(), "GB"); }
    },
    STORAGE("성능", "저장공간") {
        public String text(Phone p) { return capacity(p.getStorage()); }
    },
    EXTEND("성능", "메모리 카드 확장") {
        public String text(Phone p) {
            if (p.getExtendable() == null) return null;
            if (!p.getExtendable()) return "불가";
            return p.getExtendUpto() == null ? "가능" : "가능 (최대 " + capacity(p.getExtendUpto()) + ")";
        }
    },

    // ----- 배터리 -----
    BATTERY("배터리", "배터리 용량") {
        public String text(Phone p) { return p.getBattery() == null ? null : p.getBattery() + " mAh"; }
    },
    FAST_CHARGING("배터리", "고속 충전") {
        public String text(Phone p) { return yesNo(p.getFastCharging()); }
    },
    CHARGE_POWER("배터리", "최대 충전 속도") {
        public String text(Phone p) { return unit(p.getChargePower(), "W"); }
    },

    // ----- 화면 -----
    SCREEN_SIZE("화면", "화면 크기") {
        public String text(Phone p) { return unit(p.getScreenSize(), "인치"); }
    },
    RESOLUTION("화면", "해상도") {
        public String text(Phone p) { return p.getResolution(); }
    },
    REFRESH_RATE("화면", "주사율") {
        public String text(Phone p) { return p.getRefreshRate() == null ? null : p.getRefreshRate() + " Hz"; }
    },
    SCREEN_SPEC("화면", "전면 카메라 자리 형태") {
        public String text(Phone p) { return p.getScreenSpec(); }
    },

    // ----- 카메라 -----
    REAR_CAMERA("카메라", "후면 메인 카메라") {
        public String text(Phone p) { return unit(p.getRearCamera(), "MP"); }
    },
    REAR_COUNT("카메라", "후면 카메라 개수") {
        public String text(Phone p) { return p.getRearCount() == null ? null : p.getRearCount() + "개"; }
    },
    FRONT_CAMERA("카메라", "전면 카메라") {
        public String text(Phone p) { return unit(p.getFrontCamera(), "MP"); }
    },
    FRONT_COUNT("카메라", "전면 카메라 개수") {
        public String text(Phone p) { return p.getFrontCount() == null ? null : p.getFrontCount() + "개"; }
    },

    // ----- 기능 -----
    FIVE_G("기능", "5G") {
        public String text(Phone p) { return yesNo(p.getHas5G()); }
    },
    NFC("기능", "NFC") {
        public String text(Phone p) { return yesNo(p.getNfc()); }
    },
    ESIM("기능", "eSIM") {
        public String text(Phone p) { return yesNo(p.getESim()); }
    },
    DUAL_SIM("기능", "듀얼 SIM") {
        public String text(Phone p) { return yesNo(p.getDualSim()); }
    },
    IR_BLASTER("기능", "적외선 리모컨") {
        public String text(Phone p) { return yesNo(p.getIrBlaster()); }
    },

    // ----- 업데이트 (데이터 2) -----
    UPDATE_END("업데이트", "보안 업데이트 지원") {
        public String text(Phone p) {
            UpdateInfo u = p.getUpdateInfo();
            if (u == null || !u.hasEndDate()) return null;
            return u.getDisplayDate() + "까지 (" + u.getBasis() + ")";
        }
    },
    UPDATE_REMAIN("업데이트", "남은 지원 기간") {
        public String text(Phone p) {
            UpdateInfo u = p.getUpdateInfo();
            return u == null ? null : u.remainingText(LocalDate.now());
        }
    };

    /** 값이 없을 때 화면에 보여줄 문구 */
    public static final String NO_INFO = "정보 없음";

    private final String category;
    private final String label;

    SpecItem(String category, String label) {
        this.category = category;
        this.label = label;
    }

    /** 이 항목의 값을 화면용 문자열로 만든다. 값이 없으면 null. */
    public abstract String text(Phone p);

    /** text()가 null이면 "정보 없음"으로 바꿔서 돌려준다. */
    public String display(Phone p) {
        String t = text(p);
        return (t == null || t.isEmpty()) ? NO_INFO : t;
    }

    public String getCategory() { return category; }
    public String getLabel() { return label; }

    // ===== 여러 항목이 같이 쓰는 도우미 메서드 =====

    /** 12.0 -> "12", 6.7 -> "6.7" 처럼 필요 없는 소수점을 뺀다 */
    static String number(double v) {
        if (v == (long) v) {
            return String.valueOf((long) v);
        }
        return new DecimalFormat("0.##").format(v);
    }

    static String unit(Double v, String unit) {
        return v == null ? null : number(v) + " " + unit;
    }

    /** 저장공간: 1024GB 이상은 TB로 표시 */
    static String capacity(Double gb) {
        if (gb == null) return null;
        if (gb >= 1024) return number(gb / 1024) + " TB";
        if (gb < 1) return number(gb * 1024) + " MB";
        return number(gb) + " GB";
    }

    static String yesNo(Boolean b) {
        if (b == null) return null;
        return b ? "지원" : "미지원";
    }
}
