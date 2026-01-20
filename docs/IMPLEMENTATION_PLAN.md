# 実装計画書：Mood Movie Recommender

**作成日:** 2024/12/02  
**バージョン:** 1.0  
**対応設計書:** DESIGN.md v1.0

---

## 1. 実装の全体方針

### 1.1 実装順序の基本原則
- **バックエンド優先**: データベース → エンティティ → リポジトリ → サービス → コントローラの順で実装
- **段階的実装**: 機能ごとに単体テストを実施し、動作確認後に次へ進む
- **外部API連携**: TMDB APIの接続確認を早期に実施

### 1.2 開発環境
- Java 17以上
- Spring Boot 3.x
- Maven
- H2 Database (開発時) / PostgresSQL (本番環境想定)
- React 18 + Vite
- Node.js 18以上

---

## 2. フェーズ別実装計画

### Phase 1: 環境構築とプロジェクトセットアップ (1-2日)

#### 1.1 バックエンドプロジェクト初期化
- [] Spring Initializrで以下の依存関係を含むプロジェクト作成
  - Spring Web
  - Spring Security
  - Spring Data JPA
  - H2 Database
  - Lombok
  - Validation
- [ ] `application.properties`の基本設定
  - H2データベース設定
  - サーバーポート設定 (8080)
  - JPA設定（DDL auto）

#### 1.2 フロントエンドプロジェクト初期化
- [ ] Vite + Reactプロジェクト作成
- [ ] 必要なライブラリのインストール
  - axios (HTTP通信)
  - react-router-dom (ルーティング)
  - styled-components または Tailwind CSS (スタイリング)

#### 1.3 TMDB API準備
- [] TMDBアカウント作成
- [ ] API Key取得
- [ ] Postmanで動作確認
  - ジャンル別映画検索API (`/discover/movie`)
  - 画像URL構成の確認

---

### Phase 2: データベースとエンティティ層 (1日)

#### 2.1 エンティティクラス作成
- [ ] `User.java`
  - id, username, password
  - JPA アノテーション（@Entity, @Id, @GeneratedValue）
  - Lombok (@Data, @NoArgsConstructor)
  
- [ ] `WatchList.java`
  - id, userId, tmdbId, title, posterPath
  - @ManyToOne関係の設定（User）

#### 2.2 リポジトリ作成
- [ ] `UserRepository.java`
  - `Optional<User> findByUsername(String username)`
  
- [ ] `WatchListRepository.java`
  - `List<WatchList> findByUserId(Long userId)`
  - `Optional<WatchList> findByUserIdAndTmdbId(Long userId, Integer tmdbId)`

#### 2.3 データベーススキーマ確認
- [ ] H2コンソールで自動生成されたテーブル確認
- [ ] 必要に応じて`data.sql`にサンプルデータ投入

---

### Phase 3: 認証機能実装 (2-3日)

#### 3.1 セキュリティ設定
- [ ] `SecurityConfig.java`
  - BCryptPasswordEncoderのBean定義
  - 認証不要エンドポイントの設定（/api/auth/register）
  - Basic認証またはJWT認証の選択と実装

#### 3.2 ユーザー登録機能
- [ ] `RegisterRequest.java` DTO作成
  - username, password
  - Validation (@NotBlank, @Size)
  
- [ ] `AuthController.java`
  - `POST /api/auth/register`
  - パスワードの暗号化
  - ユーザー名重複チェック

#### 3.3 ログイン機能
- [ ] Spring Securityのデフォルト動作確認
- [ ] カスタムログインエンドポイント実装（必要に応じて）
- [ ] Postmanでログイン・登録のテスト

---

### Phase 4: 映画検索機能実装 (3-4日)

#### 4.1 Mood-Genre変換ロジック
- [ ] `MoodMapper.java` (またはEnum)
  - cry → 18 (Drama)
  - laugh → 35 (Comedy)
  - scared → 27 (Horror)
  - excited → 28 (Action)
  - relax → 16 (Animation)

#### 4.2 TMDB API連携サービス
- [ ] `MovieService.java`
  - RestTemplateまたはWebClientの設定
  - `List<MovieResponse> getMoviesByMood(String mood)`
  - TMDB APIへのリクエスト
    - URL: `https://api.themoviedb.org/3/discover/movie`
    - パラメータ: `api_key`, `with_genres`, `language=ja`
  - レスポンスのパース（JSON → MovieResponse）

#### 4.3 DTOクラス作成
- [ ] `MovieResponse.java`
  - tmdbId (Integer)
  - title (String)
  - posterPath (String)
  - overview (String)

#### 4.4 コントローラ実装
- [ ] `MovieController.java`
  - `GET /api/movies/recommend?mood=cry`
  - MoodMapperでジャンルID取得
  - MovieServiceを呼び出し
  - JSONレスポンス返却

#### 4.5 テスト
- [ ] PostmanでAPIテスト
- [ ] 各気分（cry, laugh, scared, excited, relax）で映画が返ることを確認

---

### Phase 5: Watch List機能実装 (2-3日)

#### 5.1 サービス層
- [ ] `WatchListService.java`
  - `List<WatchList> getUserWatchList(Long userId)`
  - `WatchList addToWatchList(Long userId, MovieRequest request)`
  - `void removeFromWatchList(Long id, Long userId)` (所有者チェック)

#### 5.2 DTO作成
- [ ] `WatchListRequest.java`
  - tmdbId, title, posterPath

#### 5.3 コントローラ実装
- [ ] `WatchListController.java`
  - `GET /api/watchlist` (認証必須)
  - `POST /api/watchlist` (認証必須)
  - `DELETE /api/watchlist/{id}` (認証必須)
  - Principalから現在のユーザー取得

#### 5.4 テスト
- [ ] 認証済みユーザーでリスト追加・取得・削除のテスト
- [ ] 他ユーザーのリスト削除が不可能であることを確認

---

### Phase 6: フロントエンド実装 (5-7日)

#### 6.1 ルーティング設定
- [ ] React Router設定
  - `/login` - ログイン画面
  - `/register` - 新規登録画面
  - `/home` - ホーム（気分選択）
  - `/search` - 検索結果
  - `/watchlist` - マイリスト

#### 6.2 認証画面
- [ ] `Login.jsx`
  - フォーム（username, password）
  - axios.post('/api/auth/login')
  - ログイン成功時にトークン保存（localStorage or Cookie）
  
- [ ] `Register.jsx`
  - フォーム（username, password, confirmPassword）
  - axios.post('/api/auth/register')

#### 6.3 ホーム画面
- [ ] `Home.jsx`
  - 気分ボタン5つ配置（泣きたい、笑いたい、怖い、興奮、癒やし）
  - クリック時に検索結果画面へ遷移

#### 6.4 検索結果画面
- [ ] `SearchResults.jsx`
  - axios.get(`/api/movies/recommend?mood=${mood}`)
  - 映画ポスターをグリッド表示
  - 各カードに「Watch Listに追加」ボタン
  - ボタンクリック時: axios.post('/api/watchlist', movieData)

#### 6.5 Watch List画面
- [ ] `WatchList.jsx`
  - axios.get('/api/watchlist')
  - 保存済み映画を表示
  - 削除ボタン: axios.delete(`/api/watchlist/${id}`)

#### 6.6 共通コンポーネント
- [ ] `MovieCard.jsx` - 映画カード表示
- [ ] `Header.jsx` - ナビゲーションバー（ログアウト、Watch Listリンク）
- [ ] `PrivateRoute.jsx` - 認証済みユーザーのみアクセス可能なルート

---

### Phase 7: CORS設定と統合テスト (1日)

#### 7.1 CORS設定
- [ ] `WebConfig.java`
  - React開発サーバー（http://localhost:5173）を許可
  - 本番環境のオリジン設定

#### 7.2 統合テスト
- [ ] フロントエンドとバックエンドを同時起動
- [ ] 全機能の動作確認
  - ユーザー登録 → ログイン → 気分検索 → Watch List追加 → Watch List閲覧・削除

---

### Phase 8: エラーハンドリングと改善 (2-3日)

#### 8.1 バックエンドのエラーハンドリング
- [ ] グローバル例外ハンドラ作成 (`@ControllerAdvice`)
- [ ] 適切なHTTPステータスコード返却
  - 400 Bad Request (バリデーションエラー)
  - 401 Unauthorized (認証失敗)
  - 404 Not Found (リソース未存在)
  - 409 Conflict (ユーザー名重複)

#### 8.2 フロントエンドのエラー表示
- [ ] APIエラー時のトースト通知
- [ ] ローディング状態の表示
- [ ] 空データ時のメッセージ表示

#### 8.3 バリデーション強化
- [ ] パスワード要件（最小文字数、複雑性）
- [ ] ユーザー名の形式チェック
- [ ] 重複登録防止

---

### Phase 9: UI/UX改善 (2-3日)

#### 9.1 デザイン調整
- [ ] レスポンシブデザイン対応
- [ ] カラーテーマ統一
- [ ] アニメーション追加（ホバー、トランジション）

#### 9.2 ユーザビリティ向上
- [ ] 検索結果のページネーション
- [ ] Watch List追加時の成功フィードバック
- [ ] 映画詳細モーダル表示

---

### Phase 10: テストとデプロイ準備 (2-3日)

#### 10.1 単体テスト
- [ ] JUnit5でサービス層のテスト
- [ ] MockMvcでコントローラのテスト

#### 10.2 本番環境設定
- [ ] H2からMySQLへの切り替え設定
- [ ] 環境変数での設定管理（TMDB API Key等）
- [ ] application-prod.propertiesの作成

#### 10.3 ドキュメント整備
- [ ] README.md作成
  - セットアップ手順
  - API仕様書
  - 使い方説明
- [ ] API仕様書（Swagger UI導入検討）

---

## 3. リスクと対策

| リスク | 影響度 | 対策 |
|--------|--------|------|
| TMDB APIのレート制限 | 高 | キャッシュ機能の実装、リクエスト間隔の調整 |
| 認証ロジックの複雑さ | 中 | Spring Securityのデフォルト機能を最大限活用 |
| フロントエンドの状態管理 | 中 | 必要に応じてContext API、Redux導入 |
| CORSエラー | 低 | 早期にCORS設定を実施 |

---

## 4. 開発スケジュール目安

| フェーズ | 期間 | 累計 |
|----------|------|------|
| Phase 1: 環境構築 | 1-2日 | 2日 |
| Phase 2: データベース | 1日 | 3日 |
| Phase 3: 認証機能 | 2-3日 | 6日 |
| Phase 4: 映画検索 | 3-4日 | 10日 |
| Phase 5: Watch List | 2-3日 | 13日 |
| Phase 6: フロントエンド | 5-7日 | 20日 |
| Phase 7: 統合テスト | 1日 | 21日 |
| Phase 8: エラーハンドリング | 2-3日 | 24日 |
| Phase 9: UI/UX改善 | 2-3日 | 27日 |
| Phase 10: テスト・デプロイ準備 | 2-3日 | 30日 |

**合計: 約4週間（30日）**

---

## 5. 次のステップ

1. Phase 1の環境構築から開始
2. 各フェーズ完了時にチェックリストを更新
3. 週次で進捗レビューを実施
4. 問題発生時は本計画書を更新

---

**本計画書は実装状況に応じて随時更新される。**
