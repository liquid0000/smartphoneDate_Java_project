package model;

/**
 * 스마트폰 한 대의 정보 (데이터 1: smartphones_v4.csv 한 행).
 * 값이 비어 있거나 숫자로 바꿀 수 없는 항목은 null로 둔다 (화면에는 "정보 없음").
 */
public class Phone {
    private final int id;              // 프로그램 안에서 쓰는 번호 (CSV 행 순서)
    private final String brand;
    private final String model;
    private final Integer price;       // 인도 루피
    private final String os;
    private final String osVersion;

    private final String processor;
    private final Integer cores;
    private final Double cpuSpeed;     // GHz
    private final Double ram;          // GB
    private final Double storage;      // GB
    private final Boolean extendable;  // 메모리 카드 확장 가능
    private final Double extendUpto;   // GB

    private final Integer battery;     // mAh
    private final Boolean fastCharging;
    private final Double chargePower;  // W

    private final Double screenSize;   // 인치
    private final String resolution;
    private final Integer refreshRate; // Hz
    private final String screenSpec;

    private final Double rearCamera;   // MP
    private final Integer rearCount;
    private final Double frontCamera;  // MP
    private final Integer frontCount;

    private final Boolean has5G;
    private final Boolean nfc;
    private final Boolean eSim;
    private final Boolean dualSim;
    private final Boolean irBlaster;

    // 다른 데이터에서 합쳐 넣는 값 (나중에 채워지므로 final이 아님)
    private Integer releaseYear;       // 데이터 3: 출시 연도
    private UpdateInfo updateInfo;     // 데이터 2: 업데이트 지원 정보

    public Phone(int id, String brand, String model, Integer price, String os, String osVersion,
                 String processor, Integer cores, Double cpuSpeed, Double ram, Double storage,
                 Boolean extendable, Double extendUpto, Integer battery, Boolean fastCharging,
                 Double chargePower, Double screenSize, String resolution, Integer refreshRate,
                 String screenSpec, Double rearCamera, Integer rearCount, Double frontCamera,
                 Integer frontCount, Boolean has5G, Boolean nfc, Boolean eSim, Boolean dualSim,
                 Boolean irBlaster) {
        this.id = id;
        this.brand = brand;
        this.model = model;
        this.price = price;
        this.os = os;
        this.osVersion = osVersion;
        this.processor = processor;
        this.cores = cores;
        this.cpuSpeed = cpuSpeed;
        this.ram = ram;
        this.storage = storage;
        this.extendable = extendable;
        this.extendUpto = extendUpto;
        this.battery = battery;
        this.fastCharging = fastCharging;
        this.chargePower = chargePower;
        this.screenSize = screenSize;
        this.resolution = resolution;
        this.refreshRate = refreshRate;
        this.screenSpec = screenSpec;
        this.rearCamera = rearCamera;
        this.rearCount = rearCount;
        this.frontCamera = frontCamera;
        this.frontCount = frontCount;
        this.has5G = has5G;
        this.nfc = nfc;
        this.eSim = eSim;
        this.dualSim = dualSim;
        this.irBlaster = irBlaster;
    }

    /** 화면에 보여줄 제조사 이름. "samsung" -> "Samsung", 일부는 공식 표기로 바꾼다. */
    public String getBrandName() {
        switch (brand) {
            case "iqoo":    return "iQOO";
            case "poco":    return "POCO";
            case "oneplus": return "OnePlus";
            case "oppo":    return "OPPO";
            case "hmd":     return "HMD";
            case "ai+":     return "Ai+";
            default:
                if (brand.isEmpty()) {
                    return brand;
                }
                return brand.substring(0, 1).toUpperCase() + brand.substring(1);
        }
    }

    public boolean isIos() {
        return "iOS".equalsIgnoreCase(os);
    }

    // ===== Getter =====
    public int getId() { return id; }
    public String getBrand() { return brand; }
    public String getModel() { return model; }
    public Integer getPrice() { return price; }
    public String getOs() { return os; }
    public String getOsVersion() { return osVersion; }
    public String getProcessor() { return processor; }
    public Integer getCores() { return cores; }
    public Double getCpuSpeed() { return cpuSpeed; }
    public Double getRam() { return ram; }
    public Double getStorage() { return storage; }
    public Boolean getExtendable() { return extendable; }
    public Double getExtendUpto() { return extendUpto; }
    public Integer getBattery() { return battery; }
    public Boolean getFastCharging() { return fastCharging; }
    public Double getChargePower() { return chargePower; }
    public Double getScreenSize() { return screenSize; }
    public String getResolution() { return resolution; }
    public Integer getRefreshRate() { return refreshRate; }
    public String getScreenSpec() { return screenSpec; }
    public Double getRearCamera() { return rearCamera; }
    public Integer getRearCount() { return rearCount; }
    public Double getFrontCamera() { return frontCamera; }
    public Integer getFrontCount() { return frontCount; }
    public Boolean getHas5G() { return has5G; }
    public Boolean getNfc() { return nfc; }
    public Boolean getESim() { return eSim; }
    public Boolean getDualSim() { return dualSim; }
    public Boolean getIrBlaster() { return irBlaster; }
    public Integer getReleaseYear() { return releaseYear; }
    public UpdateInfo getUpdateInfo() { return updateInfo; }

    // ===== Setter (병합할 때만 사용) =====
    public void setReleaseYear(Integer releaseYear) { this.releaseYear = releaseYear; }
    public void setUpdateInfo(UpdateInfo updateInfo) { this.updateInfo = updateInfo; }

    @Override
    public String toString() {
        return model;
    }
}
