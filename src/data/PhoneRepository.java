package data;

import model.Phone;

import java.util.List;

/**
 * 스마트폰 데이터를 꺼내 쓰는 방법을 정해 둔 인터페이스 (교안 11장).
 * 지금은 CSV에서 읽는 CsvPhoneRepository가 구현하고,
 * 나중에 데이터 저장 방식이 바뀌어도 이 인터페이스를 쓰는 코드는 그대로 둘 수 있다.
 */
public interface PhoneRepository {

    /** 전체 스마트폰 목록 */
    List<Phone> findAll();

    /** 번호로 한 대 찾기. 없으면 null */
    Phone findById(int id);
}
