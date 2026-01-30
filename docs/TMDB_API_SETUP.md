# TMDB API セットアップガイド

## 概要
このドキュメントは、The Movie Database (TMDB) APIのセットアップ手順を説明します。

## 1. TMDBアカウント作成

1. [TMDB公式サイト](https://www.themoviedb.org/)にアクセス
2. 右上の「Join TMDB」をクリックして新規アカウントを作成
3. メールアドレスを確認してアカウントを有効化

## 2. API Key取得

1. TMDBにログイン後、アカウント設定にアクセス
2. サイドバーから「API」を選択
3. 「API Key」セクションで「Request an API Key」をクリック
4. 用途を選択（通常は「Developer」を選択）
5. 必要な情報を入力：
   - Application Name: Movie Recommendation System
   - Application URL: http://localhost:8080 (開発環境)
   - Application Summary: A mood-based movie recommendation system
6. API Keyが発行されます（v3 API Keyを使用）

## 3. API動作確認

### Postmanでのテスト手順

#### 3.1 ジャンル別映画検索API

**エンドポイント:**
```
GET https://api.themoviedb.org/3/discover/movie
```

**必須パラメータ:**
- `api_key`: 取得したAPI Key
- `with_genres`: ジャンルID（例: 18=Drama, 35=Comedy）
- `language`: ja-JP（日本語）

**サンプルリクエスト:**
```
GET https://api.themoviedb.org/3/discover/movie?api_key=YOUR_API_KEY&with_genres=18&language=ja-JP
```

**期待されるレスポンス:**
```json
{
  "page": 1,
  "results": [
    {
      "id": 550,
      "title": "ファイト・クラブ",
      "poster_path": "/pB8BM7pdSp6B6Ih7QZ4DrQ3PmJK.jpg",
      "overview": "...",
      "genre_ids": [18]
    }
  ],
  "total_pages": 500,
  "total_results": 10000
}
```

#### 3.2 画像URL構成

ポスター画像のURLは以下の形式で構成されます：

```
https://image.tmdb.org/t/p/{size}{poster_path}
```

**利用可能なサイズ:**
- `w92` - 幅92px（サムネイル）
- `w154` - 幅154px（小）
- `w185` - 幅185px（中）
- `w342` - 幅342px（大）
- `w500` - 幅500px（特大）
- `w780` - 幅780px（HD）
- `original` - オリジナルサイズ

**例:**
```
https://image.tmdb.org/t/p/w500/pB8BM7pdSp6B6Ih7QZ4DrQ3PmJK.jpg
```

## 4. ジャンルID一覧

| ジャンル名（英語） | ジャンル名（日本語） | Genre ID |
|-------------------|---------------------|----------|
| Action            | アクション            | 28       |
| Animation         | アニメーション         | 16       |
| Comedy            | コメディ             | 35       |
| Drama             | ドラマ               | 18       |
| Horror            | ホラー               | 27       |
| Romance           | ロマンス             | 10749    |
| Thriller          | スリラー             | 53       |
| Science Fiction   | SF                  | 878      |

**本システムで使用するMood-Genre マッピング:**

| Mood（気分）    | ジャンル      | Genre ID |
|----------------|-------------|----------|
| cry（泣きたい）  | Drama       | 18       |
| laugh（笑いたい）| Comedy      | 35       |
| scared（怖い）  | Horror      | 27       |
| excited（興奮） | Action      | 28       |
| relax（癒やし） | Animation   | 16       |

## 5. レート制限

TMDB APIのレート制限：
- **40 requests per 10 seconds** per IP address
- 超過すると429 (Too Many Requests)エラーが返されます

**対策:**
- バックエンドでキャッシング機能を実装
- 必要に応じてリクエスト間隔を調整

## 6. 環境変数設定

取得したAPI Keyは環境変数として設定します：

```bash
export TMDB_API_KEY=${YOUR_API_KEY}
```

または `application.properties` ファイルに記載：
```
TMDB_API_KEY=${TMDB_API_KEY}
```

⚠️ **セキュリティ注意事項:**
- API Keyをソースコードにハードコーディングしないこと
- GitHubなどにpushする前に`.gitignore`で環境変数ファイルを除外すること
- フロントエンドから直接TMDB APIを呼ばないこと（バックエンド経由で呼び出す）

## 7. 参考リンク

- [TMDB API Documentation](https://developers.themoviedb.org/3)
- [TMDB API Getting Started](https://developers.themoviedb.org/3/getting-started/introduction)
- [TMDB Discover Movies Endpoint](https://developers.themoviedb.org/3/discover/movie-discover)
