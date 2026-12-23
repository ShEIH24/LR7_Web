<!DOCTYPE html>
<html lang="ru">
<head>
    <meta charset="UTF-8">
    <title>Пользователи</title>
</head>
<body>
    <h1>Список пользователей</h1>
    <ul>
        <#list users as user>
        <li>${user}</li>
        </#list>
    </ul>
</body>
</html>
