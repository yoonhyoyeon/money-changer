# 동전 교환기 (Money Changer)

Java Swing 기반 GUI 애플리케이션으로, 입력한 금액을 오만원권부터 1원까지 **가장 큰 액수 순서(그리디)** 로 분할하여 권종별 개수를 계산해 주는 프로그램입니다.

> AI·SW 심화설계 역량강화 교과목 / Java 프로그래밍 11장 실습문제를 기반으로, 기본 요구사항을 넘어서 **재고 제한 모드·실시간 계산·입력 검증** 등을 추가 설계한 심화 프로젝트입니다.

## 데모 개요

금액을 입력하면 아래와 같이 권종별 개수·소계 금액·합계가 자동으로 계산됩니다.

```
금액  [ 1,234,560 ]   [계산] [초기화]   □ 재고 제한

오만원   24 개      1,200,000원
  만원    3 개         30,000원
  천원    4 개          4,000원
 500원    1 개            500원
 100원    0 개
  50원    1 개             50원
  10원    1 개             10원
   1원    0 개

총 1,234,560원 = 지폐 31장 + 동전 3개
```

## 주요 기능

- **그리디 분할 계산**: 50000 / 10000 / 1000 / 500 / 100 / 50 / 10 / 1원 단위로 큰 권종부터 최대한 많이 교환
- **실시간 계산**: 금액을 타이핑하는 즉시 결과가 갱신 (`DocumentListener`)
- **입력 검증**: `DocumentFilter` 로 숫자(및 콤마)만 입력 가능하여 잘못된 입력을 원천 차단
- **천 단위 콤마 정렬**: [계산] 버튼 또는 Enter 입력 시 금액을 `1,234,560` 형태로 자동 포맷
- **재고 제한 모드**: 체크박스로 켜면 권종별 보유 재고 한도 내에서만 교환하며, 모두 거슬러 주지 못할 경우 부족 금액을 안내
- **재고 실시간 수정**: 재고 칸을 수정하면 즉시 재계산
- **범위 보정**: 최대 10억 원까지 계산하며, 초과 입력 시 자동 보정 후 안내
- **시각적 강조**: 개수가 1개 이상인 권종만 파란색으로 강조, 지폐/동전 합계 표시

## 설계 포인트

| 요소 | 구현 |
| --- | --- |
| 분할 알고리즘 | 큰 권종부터 `give = remain / unit[i]`, `remain -= give * unit[i]` 의 그리디 방식 |
| 재고 제약 | 재고 제한 모드에서 `give`를 보유 재고로 상한 처리 후 잔액 재계산 |
| 입력 안정성 | `DocumentFilter`(허용 문자 제한) + `Long.parseLong` 예외/오버플로 방어 + `MAX_MONEY` 클램핑 |
| 이벤트 설계 | 버튼/Enter(`ActionListener`), 실시간 입력(`DocumentListener`), 모드 전환(`ItemListener`) 분리 |

## 실행 방법

### 요구 사항
- JDK 8 이상

### 컴파일 & 실행
```bash
# 컴파일
javac -d out src/moneychanger/MoneyChangerFrame.java

# 실행
java -cp out moneychanger.MoneyChangerFrame
```

## 프로젝트 구조

```
money-changer/
├── README.md
├── LICENSE
└── src/
    └── moneychanger/
        └── MoneyChangerFrame.java   # 프레임 + 패널 + 입력 필터 전체 구현
```

## 사용 기술

- Java SE (Swing / AWT)
- `JFrame`, `JPanel`, `JTextField`, `JLabel`, `JButton`, `JCheckBox`
- `DocumentFilter`, `DocumentListener`, `ActionListener`, `ItemListener`

## 작성자

윤효연 (21011189)
