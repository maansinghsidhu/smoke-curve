# プライバシーポリシー — SmokeCurve

**発効日:** 2026年12月27日  
**提供者:** Northfield Software LTD (89 Queens Head Road, Birmingham, UK)  
**サポート窓口:** maanindersinghsidhu@gmail.com  
**オンラインポリシーURL:** https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#smoke-curve

## 1. ローカルファーストのコアアーキテクチャ
SmokeCurveはデフォルトでオフラインで動作します。クック計画、プローブチェックポイント、キュアバッチ、スモーカープロファイルは、Android RoomおよびDataStoreプレフェレンスを使用してデバイス上にローカルに保存されます。BBQタイムライン、サーマル曲線、ウッドペアリング、キュア計算の各コア機能を利用するために、アカウントやインターネット接続は必要ありません。

## 2. オプションのクラウド同期と認証 (Pro)
設定でGoogleにサインインしてProマルチデバイス同期を有効にする場合：
- 認証にはGoogle Credential Managerおよびテナント分離型のFirebase認証インスタンス (`smoke-curve-ainer`) を使用します。
- 同期されたクックログ、キュアバッチ、スモーカープロファイルは、プライベートなユーザーID (`/users/{uid}/...`) の下のCloud Firestore (`smoke-curve`) に保存され、他のユーザーが読み取ることはできません。
- いつでもサインアウトするか、公開されているアカウント/データ削除ページ (`https://maansinghsidhu.github.io/northfield-software-ltd/delete-account.html`) から削除をリクエストできます。

## 3. オプションのAIバーク＆ストール分析 (Pro)
**「ストールとバークを分析」**を明示的にタップすると、SmokeCurveは、クックの推奨事項を返す目的でのみ、入力された温度/時間テレメトリーおよびAndroidフォトピッカーで手動選択した写真を、Firebase AI Logicを通じてGoogle Gemini (`gemini-2.5-flash`) に送信します。写真はバックグラウンドでスキャンされることはありません。

## 4. 権限と課金
- `POST_NOTIFICATIONS`: 永続的なライブクックステージ通知を有効にした場合にのみリクエストされます。
- `INTERNET`: オプションのGoogle Play Billing、オプションのクラウド同期、オプションのAIバーク分析にのみ使用されます。
- 支払い物はGoogle Play Billingによって安全に処理されます。Northfield Software LTDがクレジットカード番号を受信または保存することはありません。

## 5. お問い合わせ
ご質問やデータ削除のご要望：**maanindersinghsidhu@gmail.com**