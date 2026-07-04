# 技術スタック・プロジェクト構造

## 技術スタック

| 役割 | 技術 |
|---|---|
| フレームワーク | Spring Boot 4.1.0 (Java 19) |
| ビルド | Gradle (Kotlin DSL) |
| DB | PostgreSQL (本番) / H2 (テスト) |
| ORM | Spring Data JPA / Hibernate |
| 認証 | Spring Security + JWT |
| BDD | Cucumber 7.x + JUnit 5 |
| モック | Mockito |
| コンテナ | Testcontainers (統合テスト) |
| API仕様 | OpenAPI 3 (springdoc-openapi) |
| フロントエンド | Next.js 16 (App Router) + TypeScript |
| APIクライアント生成 | orval（`openapi.yaml` → TanStack Query hooks） |

## プロジェクト構造

```
src/
├── main/
│   ├── java/com/example/matching/
│   │   ├── domain/          # エンティティ・値オブジェクト
│   │   ├── application/     # ユースケース（サービス層）
│   │   ├── infrastructure/  # Repository実装・外部連携
│   │   └── presentation/    # Controller・DTO
│   └── resources/
│       ├── application.properties
│       └── openapi/openapi.yaml  # API仕様（バックエンド・フロントエンド共通のソース）
└── test/
    ├── java/com/example/matching/
    │   ├── bdd/
    │   │   ├── steps/       # Cucumber ステップ定義
    │   │   ├── config/      # CucumberSpringConfiguration
    │   │   └── runner/      # CucumberRunner (JUnit5)
    │   └── unit/            # ユニットテスト
    └── resources/
        └── features/        # Gherkin フィーチャーファイル
            ├── auth/
            ├── profile/
            ├── matching/
            └── message/

frontend/                     # Next.js アプリ（同一リポジトリ内）
├── orval.config.ts           # openapi.yaml からのクライアント生成設定
├── src/
│   ├── app/                  # App Router（ページ・レイアウト）
│   └── lib/api/
│       ├── generated/        # orval生成物（gitignore対象、要`npm run generate:api`）
│       └── mutator/custom-fetch.ts  # fetch実行・認証ヘッダー付与
└── package.json
```

### フロントエンド・バックエンド連携

- API仕様は `src/main/resources/openapi/openapi.yaml` を単一のソースとし、バックエンド（spring generator）・フロントエンド（orval）の両方がここから生成する
- フロントエンドのクライアントは `frontend/` で `npm run generate:api` を実行して生成する（`predev`/`prebuild` で自動実行）。生成物はコミットしない
- ローカル開発時、Next.js dev server (`http://localhost:3000`) から Spring Boot (`http://localhost:8080`) への CORS は `SecurityConfig` の `app.cors.allowed-origins` で許可している

## ドメインモデル

```
User（ユーザー）
  └── Profile（プロフィール）
  └── Like（いいね）
  └── Match（マッチ） ← 相互いいねで成立
  └── Message（メッセージ） ← マッチ成立後に送受信可能
```

### 主要ユースケース

1. **認証**: 登録 / ログイン / JWT発行
2. **プロフィール**: 作成 / 更新 / 閲覧
3. **マッチング**: いいね送信 / マッチ確認 / 候補一覧取得
4. **メッセージ**: 送信 / 一覧取得

## アーキテクチャ方針

### 現在: レイヤードアーキテクチャ

```
presentation  ← HTTPの詳細（Controller, DTO, ExceptionHandler）
    ↓
application   ← ユースケース（Service）
    ↓
domain        ← 業務ルール（Entity, Exception）
    ↑
infrastructure ← DB・外部連携（Repository, JWT, Security）
```

- `application` 層は `infrastructure` の実装クラス（Repository）を直接参照する
- 例外はドメイン層に定義し、HTTP ステータスへのマッピングは `presentation` 層に閉じ込める

### 将来: クリーンアーキテクチャへの移行を検討

複雑性が増した場合は以下を検討する:
- `domain` 層に Repository インターフェースを定義
- `infrastructure` 層がそのインターフェースを実装（依存関係の逆転）
- `application` 層はインターフェースにのみ依存する

**移行の判断基準**: ユースケースが増えて `application` 層のテストで DB を切り離したくなったとき。
