# Commerce Category Service

무신사 커머스 카테고리 관리 서비스


## 프로젝트 구조

```
commerce/
├── src/main/kotlin/com/musinsa/commerce/
│   ├── controller/
│   │   └── dto/        # Request/Response DTOs
│   ├── service/        # 비즈니스 로직 + 캐싱
│   ├── repository/     # JPA 리포지토리
│   ├── domain/         # 엔티티 클래스
│   └── exception/      # 커스텀 예외
└── src/main/resources/
    ├── application.yml
    └── data.sql        # 초기 데이터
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

## Category Entity 데이터 구조

### Entity 클래스
```kotlin
@Entity
@Table(name = "categories")
data class Category(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long? = null,

    @Column(nullable = false, length = 100)
    val name: String,

    @Column(name = "parent_id")
    val parentId: Long? = null,

    @Column(nullable = false)
    val level: Int
)
```

### 데이터 구조 특징
- **id**: 자동 생성 Primary Key (null 가능 - 새 엔티티)
- **name**: 카테고리명 (필수, 최대 100자)
- **parentId**: 부모 카테고리 참조 (null = 루트 카테고리)
- **level**: 계층 레벨 (1부터 시작, parentId 기반 자동 계산)

### 계층 구조 예시
```
상의 (id:1, parentId:null, level:1)
├── 티셔츠 (id:10, parentId:1, level:2)
│   ├── 반팔 티셔츠 (id:100, parentId:10, level:3)
│   └── 긴팔 티셔츠 (id:101, parentId:10, level:3)
└── 셔츠 (id:11, parentId:1, level:2)
```

## API 명세

### Base URL
```
http://localhost:8080
```

### 1. 카테고리 생성 (CREATE)

**Endpoint**: `POST /api/categories`

**Request Body**:
```json
{
  "id": 999,           
  "name": "새카테고리",  
  "parentId": 1       
}
```

**Response** (201 Created):
```json
{
  "id": 999,
  "name": "새카테고리",
  "parentId": 1,
  "level": 2,         
  "children": []
}
```

**Error Cases**:
- 400 Bad Request: name이 비어있는 경우
- 404 Not Found: parentId가 존재하지 않는 경우
- 400 Bad Request: id가 이미 존재하는 경우

### 2. 카테고리 조회 (READ)

#### 2.1 전체 트리 조회
**Endpoint**: `GET /api/categories/tree`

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
    "children": []
  },
  {
    "id": 3,
    "name": "아우터",
    "level": 1,
    "children": []
  },
  {
    "id": 4,
    "name": "신발",
    "level": 1,
    "children": []
  },
  {
    "id": 5,
    "name": "가방",
    "level": 1,
    "children": []
  },
  {
    "id": 6,
    "name": "악세서리",
    "level": 1,
    "children": []
  }
]
```

#### 2.2 특정 카테고리 조회
**Endpoint**: `GET /api/categories/{id}`

**Query Parameters**:
| Parameter | Type | Required | Default | Description |
|-----------|------|----------|---------|-------------|
| withHierarchy | Boolean | No | true | 하위 카테고리 포함 여부 |

**Response** (200 OK) - withHierarchy=true:
```json
{
  "id": 10,
  "name": "티셔츠",
  "parentId": 1,
  "level": 2,
  "children": [
    {
      "id": 100,
      "name": "반팔 티셔츠",
      "parentId": 10,
      "level": 3,
      "children": []
    },
    {
      "id": 101,
      "name": "긴팔 티셔츠",
      "parentId": 10,
      "level": 3,
      "children": []
    }
  ]
}
```

**Response** (200 OK) - withHierarchy=false:
```json
{
  "id": 10,
  "name": "티셔츠",
  "parentId": 1,
  "level": 2,
  "children": []
}
```

**Error Response** (404 Not Found):
```json
{
  "timestamp": "2024-01-01T12:00:00",
  "status": 404,
  "error": "Not Found",
  "message": "Category not found with id: 10"
}
```

### 3. 카테고리 수정 (UPDATE)

**Endpoint**: `PUT /api/categories/{id}`

**Request Body**:
```json
{
  "name": "수정된 카테고리명", 
  "parentId": 2           
}
```

**Response** (200 OK):
```json
{
  "id": 10,
  "name": "수정된 카테고리명",
  "parentId": 2,
  "level": 2,          
  "children": []    
}
```

**Error Cases**:
- 400 Bad Request: name이 비어있는 경우
- 404 Not Found: id 또는 parentId가 존재하지 않는 경우
- 400 Bad Request: 순환 참조가 발생하는 경우 (자손을 부모로 설정)

**특별 동작**:
- parentId 변경 시 해당 카테고리와 모든 자손의 level이 자동으로 재계산됨
- 자식 카테고리들은 부모와 함께 이동 (서브트리 전체 이동)

### 4. 카테고리 삭제 (DELETE)

**Endpoint**: `DELETE /api/categories/{id}`

**Response** (204 No Content): 성공

**Error Cases**:
- 404 Not Found: 카테고리가 존재하지 않는 경우
- 400 Bad Request: 자식 카테고리가 있는 경우 (삭제 불가)

**제약사항**:
- 자식이 있는 카테고리는 삭제 불가
- 먼저 모든 자식을 삭제하거나 다른 부모로 이동시켜야 함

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

## API 테스트 예제 (CRUD)

```bash
# 1. CREATE - 새 카테고리 생성
curl -X POST http://localhost:8080/api/categories \
  -H "Content-Type: application/json" \
  -d '{"name": "새카테고리", "parentId": 1}'

# 2. READ - 전체 트리 조회
curl http://localhost:8080/api/categories/tree

# 3. READ - 특정 카테고리 조회 (계층 포함)
curl http://localhost:8080/api/categories/10

# 4. READ - 특정 카테고리만 조회 (계층 미포함)
curl "http://localhost:8080/api/categories/10?withHierarchy=false"

# 5. UPDATE - 카테고리 수정
curl -X PUT http://localhost:8080/api/categories/10 \
  -H "Content-Type: application/json" \
  -d '{"name": "수정된 티셔츠", "parentId": 2}'

# 6. DELETE - 카테고리 삭제
curl -X DELETE http://localhost:8080/api/categories/100
```
