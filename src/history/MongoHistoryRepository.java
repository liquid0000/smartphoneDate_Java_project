package history;

import com.mongodb.MongoException;
import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import org.bson.Document;

import java.util.ArrayList;
import java.util.List;

/**
 * 비교 기록을 MongoDB Atlas에 저장하는 클래스.
 * 배포 서버(Render)는 다시 시작할 때마다 파일이 초기화되므로, 기록은 서버 밖의 DB에 둔다.
 *
 * 외부 라이브러리: MongoDB Java 드라이버 (mongodb-driver-sync, mongodb-driver-core, bson)
 * 이 프로젝트에서 외부 라이브러리를 쓰는 곳은 이 파일 하나뿐이다.
 *
 * 저장 구조
 *   데이터베이스: smartphone
 *   컬렉션     : compare_history
 *   도큐먼트   : { time: "2026-12-02 15:50:00", phone_a: "...", phone_b: "..." }  (CSV 한 줄과 같은 내용)
 */
public class MongoHistoryRepository extends AbstractHistoryRepository {
    static final String DATABASE_NAME = "smartphone";
    static final String COLLECTION_NAME = "compare_history";

    private final MongoClient client;
    private final MongoCollection<Document> collection;

    /**
     * 접속 주소(uri)로 Atlas에 연결한다.
     * 주소가 잘못됐거나 접속이 안 되면 MongoException(RuntimeException의 자식)이 발생한다.
     */
    public MongoHistoryRepository(String uri) {
        client = MongoClients.create(uri);
        MongoDatabase database = client.getDatabase(DATABASE_NAME);
        collection = database.getCollection(COLLECTION_NAME);

        // 연결 확인: 서버에 ping 명령을 보내 본다. 실패하면 여기서 바로 예외가 난다.
        try {
            database.runCommand(new Document("ping", 1));
        } catch (MongoException e) {
            client.close(); // 연결에 실패했으면 열어 둔 자원을 닫고 예외를 다시 던진다
            throw e;
        }
    }

    @Override
    public void add(String phoneA, String phoneB) {
        Document doc = new Document("time", now())
                .append("phone_a", phoneA)
                .append("phone_b", phoneB);
        try {
            collection.insertOne(doc);
        } catch (MongoException e) {
            // 기록 저장에 실패해도 비교 화면은 보여줘야 하므로 오류만 출력한다
            System.out.println("[경고] 비교 기록 저장 실패 (MongoDB): " + e.getMessage());
        }
    }

    /** 컬렉션의 도큐먼트를 모두 읽어 [시각, 기기A, 기기B] 배열로 바꾼다. */
    @Override
    protected List<String[]> readRows() {
        List<String[]> rows = new ArrayList<String[]>();
        try {
            for (Document doc : collection.find()) {
                String a = doc.getString("phone_a");
                String b = doc.getString("phone_b");
                if (a != null && b != null) { // 필드가 빠진 도큐먼트는 건너뛴다
                    rows.add(new String[] { doc.getString("time"), a, b });
                }
            }
        } catch (MongoException e) {
            System.out.println("[경고] 비교 기록 읽기 실패 (MongoDB): " + e.getMessage());
        }
        return rows;
    }
}
