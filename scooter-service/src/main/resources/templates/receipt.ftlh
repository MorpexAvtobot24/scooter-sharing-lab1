<!DOCTYPE html>
<html lang="uk">
<head>
    <meta charset="UTF-8" />
    <title>Квитанція оренди</title>
    <style><#include "styles.css"></style>
</head>
<body>
<h1>Квитанція / попередній розрахунок оренди</h1>
<p>Номер документа: ${receipt.documentNumber}</p>
<p>Сформовано: ${receipt.issuedAt} (Europe/Kyiv)</p>
<p class="muted">Демонстраційний розрахунок тарифу; не є підтвердженням фактично здійсненої поїздки.</p>

<table>
    <thead>
    <tr>
        <th>Самокат</th>
        <th>Позиція</th>
        <th>Тривалість</th>
        <th>Тариф за хвилину</th>
        <th>Сума</th>
    </tr>
    </thead>
    <tbody>
    <tr>
        <td>${receipt.scooterSerialNumber} — ${receipt.scooterModel}</td>
        <td>${receipt.rentalDescription}</td>
        <td>${receipt.rentalMinutes} хв</td>
        <td>${receipt.pricePerMinute?string["0.00"]} грн</td>
        <td>${receipt.subtotal?string["0.00"]} грн</td>
    </tr>
    </tbody>
</table>

<table class="totals">
    <tbody>
    <tr><td>Проміжний підсумок</td><td>${receipt.subtotal?string["0.00"]} грн</td></tr>
    <tr><td>Знижка (${receipt.discountPercent?string["0.##"]}%)</td><td>−${receipt.discountAmount?string["0.00"]} грн</td></tr>
    <tr><td>До сплати</td><td><strong>${receipt.total?string["0.00"]} грн</strong></td></tr>
    </tbody>
</table>
</body>
</html>
