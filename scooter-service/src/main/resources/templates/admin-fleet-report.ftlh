<!DOCTYPE html>
<html lang="uk">
<head>
    <meta charset="UTF-8" />
    <title>Адміністративний звіт автопарку</title>
    <style><#include "styles.css"></style>
</head>
<body>
<h1>Звіт автопарку самокатів</h1>
<p>Сформовано: ${generatedAt} (Europe/Kyiv)</p>
<p>Кількість записів: ${scooters?size}</p>
<table>
    <thead>
    <tr>
        <th>ID</th>
        <th>Серійний номер</th>
        <th>Модель</th>
        <th>Заряд</th>
        <th>Тариф за хвилину</th>
        <th>Статус</th>
    </tr>
    </thead>
    <tbody>
    <#list scooters as scooter>
    <tr>
        <td>${scooter.id}</td>
        <td>${scooter.serialNumber}</td>
        <td>${scooter.model}</td>
        <td>${scooter.batteryLevel}%</td>
        <td>${scooter.pricePerMinute?string["0.00"]} грн</td>
        <td>${scooter.status}</td>
    </tr>
    </#list>
    </tbody>
</table>
</body>
</html>
