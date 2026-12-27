# Study

Spring Boot

- 勉強記録アプリ
- 時間軸で記録するアプリが多い中、1日で何をしたのかに着目して、日数を軸に履歴が追えるようにする

### 使用技術： 
- Java 17、Spring Boot、Spring Security、Spring Data JPA、Hibernate、Thymeleaf、MySQL、HTML、CSS、JavaScript、Bootstrap、Maven

## 主な機能

- ユーザー認証
- ログイン機能

ユーザーごとのデータ管理
- 学習記録
- 学習日やメモの登録
- 記録の編集・削除

ラベル管理
- ラベルの追加・削除
- 学習記録へのラベル付け
- ラベルを利用した記録の分類

学習の振り返り
- 学習内容の振り返りを記録
- 過去の振り返り履歴の確認
- ラベルを利用した履歴の検索

## 大切
1. MVCを意識したクラス設計
- Controller、Service、Repositoryの役割を分け、処理をわかりやすく

2. データベース設計
- JPAを利用し、エンティティ間の関連や複合主キーを意識しながらデータを管理

3. ユーザーごとのデータ管理
- Spring Securityを利用した認証を実装し、ログインユーザーに紐づくデータを取得・管理する
