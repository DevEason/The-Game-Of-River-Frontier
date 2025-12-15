在 HTML 里有几种常用的居中方式，你这段是放在 `JLabel` 的 `html` 文本里，用内联样式最稳妥：

1. **整段文字水平居中**

```html
<html><div style="text-align:center;">你的文字<br>第二行</div></html>
```

2. **只让某一行居中**

```html
<html>第一行<br><span style="display:block; text-align:center;">中间这一行</span><br>第三行</html>
```

3. **在 Swing `JLabel` 里使用（与你当前代码风格接近）**

```java
"<html><div style=\"text-align:center;\">"
+ Data.getGameNum(GameMode.playWithAI)
+ "<br>" + Data.data.accountInfo.winAI
+ "/" + Data.data.accountInfo.drawAI
+ "/" + Data.data.accountInfo.loseAI
+ "/" + Data.data.accountInfo.notOverAI
+ "</div></html>"
```