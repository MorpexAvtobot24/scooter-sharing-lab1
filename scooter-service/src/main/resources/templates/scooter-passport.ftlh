<!DOCTYPE html>
<html lang="uk">
<head>
    <meta charset="UTF-8" />
    <title>Технічний паспорт самоката</title>
    <style><#include "styles.css"></style>
</head>
<body>
<h1>Технічний паспорт електросамоката</h1>
<p>Номер документа: ${passport.documentNumber}</p>
<p>Сформовано: ${passport.issuedAt} (Europe/Kyiv)</p>
<table>
    <tbody>
    <tr><th>Серійний номер</th><td>${passport.serialNumber}</td></tr>
    <tr><th>Модель</th><td>${passport.model}</td></tr>
    <tr><th>Рівень заряду</th><td>${passport.batteryLevel}%</td></tr>
    <tr><th>Статус</th><td>${passport.status}</td></tr>
    </tbody>
</table>
<p class="muted">Цей документ сформовано системою обліку парку самокатів.</p>
</body>
</html>
