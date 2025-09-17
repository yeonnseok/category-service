# Commerce Category Service

무신사 커머스 카테고리 조회 서비스

## 기술 스택

- Kotlin 1.9.25
- Spring Boot 3.5.5
- Spring Data JPA
- H2 Database (개발 환경)
- MySQL (프로덕션 환경)
- Gradle

## 프로젝트 구조

```
commerce/
├── src/main/kotlin/com/musinsa/commerce/
│   ├── controller/      # REST API 컨트롤러
│   ├── service/         # 비즈니스 로직 서비스
│   ├── repository/      # JPA 리포지토리
│   ├── domain/          # 엔티티 클래스
│   ├── dto/             # 데이터 전송 객체
│   └── exception/       # 예외 클래스
└── src/main/resources/
    ├── application.yml  # 애플리케이션 설정
    └── data.sql        # 샘플 데이터 초기화 스크립트
```

## 실행 방법

### 애플리케이션 실행
```bash
./gradlew bootRun
```

### 빌드
```bash
./gradlew clean build
```

### H2 콘솔 접속
- URL: http://localhost:8080/h2-console
- JDBC URL: `jdbc:h2:mem:devdb`
- Username: `sa`
- Password: (빈 값)

## API 명세

### Base URL
```
http://localhost:8080
```

### 1. 전체 카테고리 조회

최상위 카테고리부터 모든 하위 카테고리를 트리 구조로 조회합니다.

**Endpoint**: `GET /api/categories`

**Response** (200 OK):
```json
[
  {
    "id": 1,
    "name": "상의",
    "level": 1,
    "children": [
      {
        "id": 10,
        "name": "티셔츠",
        "level": 2,
        "children": [
          {
            "id": 100,
            "name": "반팔 티셔츠",
            "level": 3,
            "children": []
          },
          {
            "id": 101,
            "name": "긴팔 티셔츠",
            "level": 3,
            "children": []
          },
          {
            "id": 102,
            "name": "나시",
            "level": 3,
            "children": []
          }
        ]
      },
      {
        "id": 11,
        "name": "셔츠",
        "level": 2,
        "children": []
      },
      {
        "id": 12,
        "name": "니트",
        "level": 2,
        "children": []
      },
      {
        "id": 13,
        "name": "후드",
        "level": 2,
        "children": []
      },
      {
        "id": 14,
        "name": "맨투맨",
        "level": 2,
        "children": []
      }
    ]
  },
  {
    "id": 2,
    "name": "하의",
    "level": 1,
    "children": [...]
  },
  {
    "id": 3,
    "name": "아우터",
    "level": 1,
    "children": [...]
  },
  {
    "id": 4,
    "name": "신발",
    "level": 1,
    "children": [...]
  },
  {
    "id": 5,
    "name": "가방",
    "level": 1,
    "children": [...]
  },
  {
    "id": 6,
    "name": "악세서리",
    "level": 1,
    "children": [...]
  }
]
```

### 2. 특정 카테고리 조회

특정 카테고리와 하위 카테고리를 트리 구조로 조회합니다.

**Endpoint**: `GET /api/categories/{id}`

**Parameters**:
| Parameter | Type | Required | Description |
|-----------|------|----------|-------------|
| id | Long | Yes | 카테고리 ID |

**Response** (200 OK):
```json
{
  "id": 1,
  "name": "상의",
  "level": 1,
  "children": [
    {
      "id": 10,
      "name": "티셔츠",
      "level": 2,
      "children": [
        {
          "id": 100,
          "name": "반팔 티셔츠",
          "level": 3,
          "children": []
        },
        {
          "id": 101,
          "name": "긴팔 티셔츠",
          "level": 3,
          "children": []
        },
        {
          "id": 102,
          "name": "나시",
          "level": 3,
          "children": []
        }
      ]
    },
    {
      "id": 11,
      "name": "셔츠",
      "level": 2,
      "children": []
    }
  ]
}
```

**Error Response** (404 Not Found):
```json
{
  "timestamp": "2024-01-01T12:00:00",
  "status": 404,
  "error": "Not Found",
  "message": "Category not found with id: {id}"
}
```

## Response DTO

### CategoryTreeResponse
| Field | Type | Description |
|-------|------|-------------|
| id | Long | 카테고리 ID |
| name | String | 카테고리 이름 |
| level | Integer | 카테고리 레벨 (1: 대분류, 2: 중분류, 3: 소분류) |
| children | List<CategoryTreeResponse> | 하위 카테고리 목록 |

## Database 명세

### 테이블: categories

| 컬럼명 | 타입 | 제약조건 | 설명 |
|--------|------|----------|------|
| id | BIGINT | PRIMARY KEY, AUTO_INCREMENT | 카테고리 ID |
| name | VARCHAR(100) | NOT NULL | 카테고리명 |
| parent_id | BIGINT | FOREIGN KEY | 부모 카테고리 ID |
| level | INT | NOT NULL | 카테고리 계층 레벨 |
| is_active | BOOLEAN | NOT NULL DEFAULT TRUE | 활성화 상태 |

## 샘플 데이터

애플리케이션 실행 시 `data.sql` 파일을 통해 다음과 같은 샘플 데이터가 자동으로 생성됩니다:

### 최상위 카테고리 (Level 1)
- 상의
- 하의
- 아우터
- 신발
- 가방
- 악세서리

### 중분류 카테고리 (Level 2)
- **상의**: 티셔츠, 셔츠, 니트, 후드, 맨투맨
- **하의**: 청바지, 슬랙스, 면바지, 반바지, 트레이닝
- **아우터**: 코트, 자켓, 패딩, 가디건, 블레이저
- **신발**: 운동화, 구두, 샌들, 부츠, 슬리퍼
- **가방**: 백팩, 크로스백, 토트백, 클러치, 지갑
- **악세서리**: 모자, 시계, 벨트, 안경, 쥬얼리

### 소분류 카테고리 (Level 3)
- **티셔츠**: 반팔 티셔츠, 긴팔 티셔츠, 나시
- **청바지**: 스키니진, 와이드진, 스트레이트진
- **운동화**: 런닝화, 농구화, 스니커즈

## 환경별 설정

### 개발 환경 (dev)
- H2 In-Memory Database 사용
- DDL 자동 생성 (create)
- SQL 로그 출력
- 샘플 데이터 자동 로드

### QA 환경 (qa)
- MySQL Database 사용
- DDL 검증 모드 (validate)

### 프로덕션 환경 (prod)
- MySQL Database 사용
- DDL 검증 모드 (validate)
- SQL 로그 비활성화

## 에러 처리

### CategoryNotFoundException
카테고리를 찾을 수 없을 때 발생합니다.
- HTTP Status: 404 Not Found
- Message: "Category not found with id: {id}"

## 테스트

### API 테스트 예제

```bash
# 전체 카테고리 조회
curl http://localhost:8080/api/categories

# 특정 카테고리 조회 (상의)
curl http://localhost:8080/api/categories/1

# 특정 카테고리 조회 (티셔츠)
curl http://localhost:8080/api/categories/10

# JSON 포맷팅하여 출력
curl -s http://localhost:8080/api/categories | python3 -m json.tool
```

## 주요 특징

1. **계층적 카테고리 구조**: 3단계 깊이의 트리 구조 지원
2. **트리 구조 응답**: 카테고리 조회 시 계층 구조를 트리 형태로 반환
3. **논리적 삭제**: is_active 필드를 통한 소프트 삭제 지원
4. **읽기 전용 API**: 카테고리 조회만 지원 (CUD 작업은 내부 관리용)
5. **샘플 데이터 제공**: 개발 환경에서 자동으로 테스트 데이터 생성
