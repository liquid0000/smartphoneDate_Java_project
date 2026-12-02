package app;

import com.sun.net.httpserver.HttpServer;
import data.CsvPhoneRepository;
import data.ReleaseYearTable;
import data.UpdateSupportTable;
import history.CsvHistoryRepository;
import history.HistoryRepository;
import history.MongoHistoryRepository;
import service.PhoneService;
import web.CompareHandler;
import web.HomeHandler;
import web.OptionsHandler;
import web.StaticHandler;

import java.io.File;
import java.io.IOException;
import java.net.InetSocketAddress;

/**
 * 프로그램 시작점.
 * 1) CSV 3개를 읽어 합치고  2) 결과 파일을 저장한 뒤  3) 웹 서버를 시작한다.
 * 실행 후 브라우저에서 http://localhost:8080 으로 접속한다.
 */
public class Main {
    // 파일 위치 (프로젝트 폴더 기준 상대 경로)
    static final String SPEC_FILE = "data/smartphones_v4.csv";
    static final String UPDATE_FILE = "data/update_support.csv";
    static final String YEAR_FILE = "data/global_phones_2026.csv";
    static final String RESULT_FOLDER = "results";
    static final String MERGED_FILE = RESULT_FOLDER + "/phones_merged.csv";
    static final String HISTORY_FILE = RESULT_FOLDER + "/compare_history.csv";
    static final String WEB_FOLDER = "web";
    static final int DEFAULT_PORT = 8080;

    public static void main(String[] args) {
        try {
            // ----- 1. 데이터 읽기와 병합 -----
            System.out.println("데이터를 읽는 중...");
            ReleaseYearTable years = new ReleaseYearTable();
            years.load(YEAR_FILE);
            UpdateSupportTable updates = new UpdateSupportTable();
            updates.load(UPDATE_FILE);
            CsvPhoneRepository repository = new CsvPhoneRepository(SPEC_FILE, years, updates);

            int total = repository.findAll().size();
            System.out.println("스마트폰 " + total + "대를 읽었습니다.");
            System.out.println(" - 출시 연도 연결: " + repository.getYearMatched() + "대");
            System.out.println(" - 업데이트 정보 연결: " + repository.getUpdateMatched() + "대 (그중 지원 종료일 있음: "
                    + repository.getUpdateWithDate() + "대)");
            System.out.println(" - 숫자 변환 실패로 정보 없음 처리: " + repository.getBadNumberCount() + "칸");

            // ----- 2. 결과 파일 저장 -----
            new File(RESULT_FOLDER).mkdirs();
            repository.saveMerged(MERGED_FILE);
            System.out.println("합친 데이터를 저장했습니다: " + MERGED_FILE);
            HistoryRepository history = createHistory();

            // ----- 3. 웹 서버 시작 -----
            PhoneService service = new PhoneService(repository);
            int port = readPort();
            HttpServer server = HttpServer.create(new InetSocketAddress(port), 0);
            server.createContext("/", new HomeHandler(service, history));
            server.createContext("/api/", new OptionsHandler(service));
            server.createContext("/compare", new CompareHandler(service, history));
            StaticHandler files = new StaticHandler(WEB_FOLDER);
            server.createContext("/style.css", files);
            server.createContext("/app.js", files);
            server.start();
            System.out.println("서버가 시작되었습니다: http://localhost:" + port);

        } catch (IOException e) {
            // 데이터 파일이 없거나 읽을 수 없으면 서버를 시작하지 않는다
            System.out.println("[오류] 파일을 읽을 수 없습니다: " + e.getMessage());
            System.out.println("프로젝트 폴더의 data 폴더에 CSV 파일 3개가 있는지 확인하세요.");
        }
    }

    /**
     * 비교 기록 저장소를 고른다.
     * MONGODB_URI 환경 변수가 있으면 MongoDB Atlas, 없거나 연결에 실패하면 CSV 파일을 쓴다.
     * 어느 쪽이든 HistoryRepository 타입으로 돌려주므로 나머지 코드는 차이를 모른다 (다형성).
     * 접속 주소에는 비밀번호가 들어 있으므로 코드에 직접 적지 않고, 화면에 출력하지도 않는다.
     */
    private static HistoryRepository createHistory() throws IOException {
        String uri = System.getenv("MONGODB_URI");
        if (uri == null || uri.trim().isEmpty()) {
            System.out.println("비교 기록 저장: CSV 파일 (" + HISTORY_FILE + ")");
            return new CsvHistoryRepository(HISTORY_FILE);
        }
        try {
            System.out.println("MongoDB Atlas에 연결하는 중...");
            HistoryRepository mongo = new MongoHistoryRepository(uri.trim());
            System.out.println("비교 기록 저장: MongoDB Atlas");
            return mongo;
        } catch (RuntimeException e) {
            // 주소 형식 오류(IllegalArgumentException), 접속 실패(MongoException) 등
            System.out.println("[경고] MongoDB 연결 실패, CSV 파일로 대신 저장합니다: " + e.getMessage());
            return new CsvHistoryRepository(HISTORY_FILE);
        }
    }

    /** 배포 환경(Render 등)은 PORT 환경 변수로 포트를 알려준다. 없으면 8080. */
    private static int readPort() {
        String env = System.getenv("PORT");
        if (env == null || env.isEmpty()) {
            return DEFAULT_PORT;
        }
        try {
            return Integer.parseInt(env);
        } catch (NumberFormatException e) {
            return DEFAULT_PORT;
        }
    }
}
