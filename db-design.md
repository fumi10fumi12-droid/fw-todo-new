# DB設計書

## 1. 文書の目的

本書は `handout_app_spec.md` と `requirements.md` をもとに、やること管理アプリが使うデータベースを定義します。DB（データベース）は、アプリのデータを保存する場所です。

## 2. DBの概要

| 項目 | 内容 |
|---|---|
| DBMS | MySQL（データベース管理ソフト） |
| テーブル数 | 1 |
| テーブル名 | `todos` |
| 用途 | やることの登録、表示、編集、削除 |

1件のやることを `todos` テーブルの1行として保存します。

## 3. テーブル定義

### 3.1 `todos`

| カラム名 | 型 | NULL | 初期値・採番 | 説明 |
|---|---|---:|---|---|
| `id` | `BIGINT` | 不可 | 自動採番 | やることを識別する番号。主キー（行を一意に識別する列）です。 |
| `title` | `VARCHAR(255)` | 不可 | なし | やることの名前。最大255文字です。 |
| `detail` | `VARCHAR(255)` | 可 | なし | メモ。最大255文字です。 |
| `category` | `VARCHAR(255)` | 不可 | なし | ジャンル。使用できる値は「デザイン」「マーケティング」「プログラミング」「資格」「就職活動」です。 |
| `priority` | `INT` | 不可 | `2` | 優先度。`1`＝高、`2`＝中、`3`＝低です。 |
| `due_date` | `DATE` | 可 | なし | 期限。 |
| `completed` | `BOOLEAN` | 不可 | `FALSE` | 完了状態。`FALSE`＝未完了、`TRUE`＝完了です。 |
| `created_at` | `DATETIME` | 不可 | 登録時の現在日時 | 登録日時。MySQLが自動で設定します。 |
| `updated_at` | `DATETIME` | 不可 | 登録時・更新時の現在日時 | 最終更新日時。MySQLが登録時と更新時に自動で設定します。 |

### 3.2 制約と入力規則

- `id` は主キーで、自動的に1ずつ増やします。
- `title` と `detail` は最大255文字です。`title` は必須、`detail` は任意です。
- `category` は必須です。登録・編集時に、仕様で定めた5つのジャンルから選ばせます。
- `priority` は必須で、値は `1`、`2`、`3` のいずれかを使います。省略時の初期値は `2` です。
- `due_date` は任意です。
- `completed` は必須で、初期値は未完了（`FALSE`）です。
- `created_at` と `updated_at` は必須で、MySQLが自動設定します。
- 必須入力、空白だけの入力、文字数、ジャンルと優先度の選択チェックは、アプリ側で行います。

## 4. 要件とカラムの対応

| 要件（参照元） | 対応カラム | DB上の扱い |
|---|---|---|
| やることの登録・表示・編集・削除（要件定義書 3.1） | 全カラム | 1行を1件のやることとして扱います。 |
| やることの名前による部分一致検索（要件定義書 3.1、仕様書 5-4） | `title` | 入力語句を含む行を検索します。 |
| ジャンルによる一致検索（要件定義書 3.1、仕様書 5-4） | `category` | 選択されたジャンルと一致する行を検索します。 |
| 期限順の並び替え（要件定義書 3.1、仕様書 5-4） | `due_date` | 期限の昇順または降順で並べ替えます。初期表示は昇順です。 |
| 必須項目と任意項目（要件定義書 3.3） | `title`, `detail`, `category`, `priority`, `due_date`, `completed` | 必須・任意は上記テーブル定義のとおりです。 |
| 優先度の表示変換（要件定義書 3.3、仕様書 4） | `priority` | `1`／`2`／`3` を「高」／「中」／「低」として表示します。 |
| 完了状態の表示変換（要件定義書 3.3、仕様書 4） | `completed` | `TRUE`／`FALSE` を「完了」／「未完了」として表示します。 |
| 自動採番（要件定義書 4、仕様書 2） | `id` | 登録時にMySQLが番号を割り当てます。 |
| 登録日時・更新日時の自動設定（要件定義書 4、仕様書 2） | `created_at`, `updated_at` | MySQLが日時を設定します。 |
| 操作記録には操作種別と対象番号を残し、名前・メモは残さない（要件定義書 3.6、仕様書 5-5） | `id` | `todos` には操作ログを保存しません。運用上の記録先は本仕様で定義されていないため、別途決定が必要です。 |

## 5. DDL（テーブル作成SQL）

```sql
CREATE TABLE todos (
    id BIGINT NOT NULL AUTO_INCREMENT,
    title VARCHAR(255) NOT NULL,
    detail VARCHAR(255) NULL,
    category VARCHAR(255) NOT NULL,
    priority INT NOT NULL DEFAULT 2,
    due_date DATE NULL,
    completed BOOLEAN NOT NULL DEFAULT FALSE,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id)
);
```

このSQLは `todos` テーブルを作る定義です。ここではSQLを記載しただけで、実行はしていません。

## 6. 操作と保存の対応

- 登録：入力された項目を `todos` に1行追加します。`id` と日時はMySQLが設定します。
- 編集：対象の `id` の行を更新します。`updated_at` はMySQLが更新します。
- 削除：対象の `id` の行を削除します。
- 一覧、検索、並び替え：`todos` の行を読み取り、`title`、`category`、`due_date` を条件に使います。

## 7. 仕様上の確認事項

仕様はDBテーブルを `todos` の1つに限定しています。一方、登録・編集・削除の操作記録も求めていますが、その保存先は定められていません。本設計では追加テーブルを作らず、記録先を決める必要がある事項として残します。
