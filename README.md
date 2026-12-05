# FunctionForge
function や execute コマンドを使ったゲーム開発のできることを拡張するプラグイン

## 前提
- Paper 1.21.11 + NMS
- Java 21

## 機能
### 以前のバージョン
Minecraft 1.15 や 1.19 向けに開発した従来のプラグイン

**統合済み**
- ConsoleOutputCommand
  - ログコマンド
    - `/ff log [info] <message>`
    - `/ff log warn <message>`
    - `/ff log error <message>`
    - `/ff log debug <message>`
- MobTarget - モブの敵対ターゲット制御
  - ターゲット確認 (ターゲットしている数を返す)
    - `/ff target get (entities)`
  - ターゲット確認 (`targets` をターゲットしている数を返す)
    - `/ff target get (entities) [targets]`
  - ターゲット設定 (既存のターゲットがない場合のみ成功)
    - `/ff target set (entities) (targets)`
  - ターゲット設定 (既存のターゲットを上書き)
    - `/ff target force (entities) (targets)`
  - ターゲットを全て解除
    - `/ff target remove (entities)`
  - `targets` をターゲットしている Mob のみ解除
    - `/ff target remove (entities) [targets]`
- PlayerMotionNBT - エンティティの速度制御
  - 速度を設定
    - `/ff motion set (entities) (x) (y) (z)` 
    - `/ff motion set (entities) x (x)`
    - `/ff motion set (entities) y (y)`
    - `/ff motion set (entities) z (y)`
  - 速度を加算
    - `/ff motion add (entities) (x) (y) (z)` 
  - 速度を乗算
    - `/ff motion mul (entities) (x) (y) (z)`
- SimpleProjectileKnockback - 飛び道具によるノックバック制御
  - ノックバックを起こせる対象を設定 (対象: 雪玉、卵、エンダーパール、釣り竿)
    - `/ff knockback projectile (players) <true/false>`
- [CEFriendlyFire](https://github.com/Necnion8/CEFriendlyFire) - グループ内ダメージ無効化制御
  - グループ化 (既存のグループから脱退)
    - `/ff friendlyfire group (entities)`
  - グループ解除
    - `/ff friendlyfire remove (entities)`
- [CERespawnScreen](https://github.com/Necnion8/CERespawnScreen) - 疑似リスポーン画面機能
  - リスポーン設定
    - `/ff respawn set (players) (respawnSeconds) [timerFunction]`
  - リスポーン設定の削除 (実行中のリスポーンタイマーは持続します)
    - `/ff respawn remove (players)`
  - リスポーン画面の開始 (パラメータで以前の設定を更新できます)
    - `/ff respawn start (players) [respawnSeconds] [timerFunction]`
  - リスポーン画面の停止 (ネイティブのリスポーン画面も終了します)
    - `/ff respawn stop (players) [timerFunction]`
  - スコアボード `ff_respawn_remaining` に残り時間(秒)が設定されます
- [CommandExtensionLib](https://github.com/Necnion8/CommandExtensionLib) - コマンド拡張プラグインの前提
  - API [FFUtil](src/main/java/com/gmail/necnionch/myplugin/functionforge/bukkit/util/FFUtil.java) Tellraw JSON の文字列から Component へ変換または値を解決する機能
  - API [FFUtil](src/main/java/com/gmail/necnionch/myplugin/functionforge/bukkit/util/FFUtil.java) function の実行
  - API [FunctionForgeFeatures](src/main/java/com/gmail/necnionch/myplugin/functionforge/bukkit/FunctionForgeFeatures.java)によるコマンドの拡張

**統合予定**
- [AsyncFunctionReload](https://github.com/Necnion8/AsyncFunctionReload) - データパック .mcfunction の高速リロード
  - .mcfunction の非同期リロード

**統合せず独立** (または廃止)
- [FFSideboard](https://github.com/Necnion8/FFSideboard) - Tellraw JSON 形式でのスコアボード作成＆表示 (旧 SideboardPerPlayer)
- [FFStagegen](https://github.com/Necnion8/FFStagegen) - ゲームステージの生成＆制御 (旧 CEStageGenerator)
- [CEGUIPanel](https://github.com/Necnion8/CEGUIPanel) - コマンド機能を統合したGUI作成
- ~~[CETeamSetPrefix](https://github.com/Necnion8/CETeamSetPrefix) - チーム接頭辞/接尾辞の設定補助~~ (MC 1.21.5 以上で不要)
- ~~[CELevelSystem](https://github.com/Necnion8/CELevelSystem) - レベル称号の表示設定~~ ([ConditionalPlaceholders](https://github.com/Wertik/ConditionalPlaceholders)で代用)

