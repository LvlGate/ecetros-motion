# Ecetros Motion

LvlGate 的 Java 21 骨架動畫取樣庫。這是 [Epic Fight](https://github.com/Antikythera-Studios/epicfight) 動畫程式碼的獨立移植，來源固定在 [1.21.1-fabric 的 866a2a1e](https://github.com/Antikythera-Studios/epicfight/tree/866a2a1e4268d0d7897c6a5be4ef1e58e47d7443)。本專案由 LvlGate 維護，與上游團隊無隸屬關係。

目前提供關鍵影格、單關節曲線、共用時間軸和稀疏姿勢混合。宿主提供關節數值型別、補間方法與播放時鐘。此庫無需 Minecraft、Fabric 或 NeoForge，不能單獨放進 mods 資料夾使用。沒有移植上游的戰鬥規則、模型、動作檔、渲染器或網路協定。

## 使用

```java
import com.ecetros.motion.*;
import java.util.*;

var track = new TransformSheet<Float>(
    List.of(new Keyframe<>(0f, 0f), new Keyframe<>(1f, 90f)),
    (before, from, to, after, t) -> from + (to - from) * t);
var clip = new AnimationClip<>(1f, Map.of("joint", track));
float angle = clip.sample(0.5f).joints().get("joint"); // 45
```

時間單位為秒。`sample` 的負數從片段尾端回算，`sampleLocal` 直接取樣宿主計算出的時間。重複時間戳記在切點使用最後一個值。曲線與數值應保持不可變。時間索引超過一百萬個整數時，改用逐軌二分搜尋。

## 建置與測試

安裝 JDK 21 或更新版本及相容的 Gradle 8.5+，執行 `gradle --offline clean check jar`。沒有第三方依賴。輸出位於 `build/libs/`。可執行 `gradle --offline motionTest` 單獨執行測試。

## 來源、授權與發佈

- 原作者為 Epic Fight Team 與貢獻者，包括 Yesman、Gui、Asan、Wayfarer (squoshi)、Fori、Ellet、MikihinaSann。詳見 [上游專案](https://github.com/Antikythera-Studios/epicfight) 和 [來源與修改紀錄](NOTICE.md)。
- 程式碼依 [GNU GPL v3](LICENSE) 發佈。上游素材不在本倉庫，素材範圍見 [LICENSE-ASSETS](LICENSE-ASSETS)。專案僅發佈原始碼，未提供遊戲素材。未來如提供二進位檔，須同時提供對應版本的完整原始碼、建置腳本、授權與修改紀錄。
- 下載免費，贊助完全自願，不影響下載權限。此為本專案的發佈方式，不增訂 GPL 限制。

### Grant to the Epic Fight project

For the code modifications in this repository that LvlGate is authorized to license, LvlGate grants the Epic Fight project a non-exclusive, royalty-free, worldwide license to use, copy, modify and distribute those modifications, provided appropriate attribution is given to LvlGate. This grant does not cover independent artwork, third-party rights or separate private projects. No additional restriction is imposed on rights under the GPL.
