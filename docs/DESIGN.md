# 基本設計書：Mood Movie Recommender

**作成日:** 2024/12/02
**作成者:** [あなたの名前]
**バージョン:** 1.0

## 1\. システム概要

### 1.1 背景・目的

本システムは、ユーザーの「現在の気分」に基づいて映画を推薦するWebアプリケーションである。
「何を見ればいいかわからない」という課題に対し、感情を入力値として映画をフィルタリングし、気になった作品を個人のリスト（Watch List）に保存する機能を提供する。

### 1.2 技術スタック

| カテゴリ | 技術要素 | 備考 |
| :--- | :--- | :--- |
| **Frontend** | React, Vite | SPA (Single Page Application) |
| **Backend** | Java 17, Spring Boot 3 | REST APIサーバー |
| **Database** | PostgreSQL | ユーザー・リスト情報保存 |
| **Authentication**| Spring Security | Basic認証 / パスワード暗号化 |
| **External API** | TMDB API | 映画データの取得 |

-----

## 2\. 機能要件

### 2.1 ユーザー機能

1.  **ユーザー登録 (Sign Up):** ユーザー名とパスワードでアカウントを作成する。
2.  **ログイン (Login):** 登録した情報で認証を行い、システムへのアクセス権を得る。
3.  **気分検索 (Search by Mood):** 用意された「気分ボタン（泣きたい、笑いたい等）」を選択し、おすすめ映画一覧を表示する。
4.  **Watch List追加:** 検索結果から気になった映画を自分のリストに保存する。
5.  **Watch List閲覧:** 保存した映画の一覧を確認する。
6.  **Watch List削除:** リストから不要な映画を削除する。

### 2.2 システム機能

1.  **ジャンル変換:** ユーザーの「気分」をTMDBの「ジャンルID」に変換する（バックエンド処理）。
2.  **APIキー隠蔽:** TMDB APIへのアクセスはサーバー側で行い、APIキーをクライアントに露出させない。
3.  **パスワード保護:** パスワードはBCrypt等のハッシュ関数を用いて暗号化しDBに保存する。

-----

## 3\. 画面遷移図 (UI Flow)

1.  **ログイン画面:** 初期表示。登録へのリンクあり。
2.  **ホーム画面:** ログイン後に遷移。「気分」を選択するメイン画面。
3.  **検索結果画面:** 映画ポスターがグリッド表示される。各カードに「❤️追加」ボタン。
4.  **Watch List画面:** 自分が保存した映画のみが表示される。

-----

## 4\. データベース設計 (ER図・テーブル定義)

### 4.1 ER図イメージ

`Users (1) ---- (N) WatchList`

### 4.2 テーブル定義

**1. users テーブル**
ユーザーの認証情報を管理する。

| カラム名 | データ型 | 制約 | 説明 |
| :--- | :--- | :--- | :--- |
| `id` | BIGINT | PK, Auto Inc | ユーザーID |
| `username` | VARCHAR(50) | Unique, Not Null | ログインID |
| `password` | VARCHAR(255)| Not Null | 暗号化済みパスワード |

**2. watch\_list テーブル**
ユーザーごとの保存映画リスト。

| カラム名 | データ型 | 制約 | 説明 |
| :--- | :--- | :--- | :--- |
| `id` | BIGINT | PK, Auto Inc | リストID |
| `user_id` | BIGINT | FK, Not Null | 所有ユーザーID (`users.id`) |
| `tmdb_id` | INT | Not Null | TMDB上の映画ID |
| `title` | VARCHAR(255)| Not Null | 映画タイトル |
| `poster_path`| VARCHAR(255)| | ポスター画像のパス |

-----

## 5\. 内部ロジック設計 (Mood Logic)

ユーザーの「気分 (Mood)」をTMDBの「Genre ID」へマッピングするロジック。
*サーバーサイド（Java）で実装する。*

| 気分 (Mood) | TMDB Genre | Genre ID |
| :--- | :--- | :--- |
| **cry** (泣きたい) | Drama | 18 |
| **laugh** (笑いたい) | Comedy | 35 |
| **scared** (怖い) | Horror | 27 |
| **excited** (興奮) | Action | 28 |
| **relax** (癒やし) | Animation | 16 |

-----

## 6\. API インターフェース定義

フロントエンド(React)とバックエンド(Spring Boot)間の通信仕様。

### 6.1 認証系 (Auth)

**新規登録**

* **URL:** `POST /api/auth/register`
* **Body:** `{ "username": "taro", "password": "password123" }`
* **Response:** `200 OK` (登録成功)

### 6.2 検索系 (Search)

**気分で検索**

* **URL:** `GET /api/movies/recommend`
* **Query:** `?mood=cry`
* **Response (JSON):**
  ```json
  [
    {
      "tmdbId": 550,
      "title": "Fight Club",
      "posterPath": "/pB8BM7pdSp6B6Ih7QZ4DrQ3PmJK.jpg",
      "overview": "..."
    },
    ...
  ]
  ```

### 6.3 Watch List系

**リスト取得**

* **URL:** `GET /api/watchlist`
* **Header:** Authorization (Basic/Bearer)
* **Response:** 登録済み映画のJSONリスト

**リスト追加**

* **URL:** `POST /api/watchlist`
* **Body:**
  ```json
  {
    "tmdbId": 550,
    "title": "Fight Club",
    "posterPath": "/image.jpg"
  }
  ```
* **Note:** `user_id` はログイン情報からサーバー側で自動判別する。

**リスト削除**

* **URL:** `DELETE /api/watchlist/{id}`
* **Note:** リストのIDを指定して削除する。

-----

## 7\. ディレクトリ構成案 (Spring Boot)

クラスの責務を明確にするため、以下のパッケージ構成を採用する。

```text
com.example.movieapp
├── config
│   ├── SecurityConfig.java       // セキュリティ設定(認証ルール)
│   └── WebConfig.java            // CORS設定(React許可)
├── controller
│   ├── AuthController.java       // 登録API
│   ├── MovieController.java      // 検索API
│   └── WatchListController.java  // リスト操作API
├── entity
│   ├── User.java                 // DBテーブル対応
│   └── WatchList.java
├── repository
│   ├── UserRepository.java       // SQL実行
│   └── WatchListRepository.java
├── service
│   ├── MovieService.java         // TMDB通信ロジック
│   └── WatchListService.java     // リスト管理ロジック
└── dto
    ├── MovieResponse.java        // API返却用データ型
    └── RegisterRequest.java      // 登録受付用データ型
```

-----
