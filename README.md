# UML Editor（物件導向分析與設計 期中專案）

用 Java Swing 寫的簡易 UML／流程圖編輯器：在畫布上放置類別方塊、用三種 UML 關係線連接、框選、移動、縮放與群組。

> 課程：物件導向分析與設計（OOAD），2026 年 4 月。

## 功能

| 功能 | 操作 |
|---|---|
| 新增物件 | 左側工具列按住 **Rect** 或 **Oval**，拖到畫布上放開，就在該位置產生物件 |
| 連線 | 選 **Association／Generalization／Composition**，從一個物件的連接點拖到另一個物件；放開時自動吸附到最近的連接點 |
| 選取與移動 | **Select** 模式點選物件，或在空白處拖出選取框多選；拖曳可一起移動所有選取的物件；被點選的物件會移到最上層 |
| 縮放 | 選取物件後拖曳控制點（矩形 8 個方位、橢圓 4 個），最小 20×20 |
| 群組 | 選單 Edit → **Group**／**Ungroup**，群組可以整組移動，也可以巢狀 |
| 名稱與顏色 | Edit → **Change Object Name**／**Change Background Color** |

## 設計

- **Singleton**：`Canvas` 全程只有一個實例，工具列與選單都透過 `Canvas.getInstance()` 操作畫布。
- **Composite**：`GroupObject` 繼承 `BasicObject`，內含多個子物件；移動群組時遞迴移動子物件，群組可以再被群組。
- **Template Method**：`ConnectionLine` 負責畫主線與計算角度，三種關係線只覆寫 `drawArtifact()` 畫各自的端點符號（箭頭、空心三角形、實心菱形）。
- **列舉表示連接點**：`PortDirection`（上下左右與四個角）統一處理連接點位置、命中判定與縮放方向，`RectObject`、`OvalObject` 各自宣告支援哪些連接點。

```
src/
├── Main.java              進入點
├── UMLEditor.java         主視窗與 Edit 選單
├── Toolbar.java           左側模式按鈕
├── Canvas.java            畫布：滑鼠互動、選取、連線、縮放、群組
└── objects/
    ├── Object/            BasicObject、RectObject、OvalObject、GroupObject、PortDirection
    └── Line/              ConnectionLine 與三種關係線
```

## 執行

需要 JDK 17 以上。

```bash
cd UML_Editor
javac -d bin $(find src -name '*.java')
java -cp bin Main
```
