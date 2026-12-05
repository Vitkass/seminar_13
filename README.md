# seminar_13

Учебный публичный репозиторий для семинара 13: HTTP и GitHub REST API на Java.

## Запуск

Нужен JDK 17+ и доступ к интернету. Все команды выполняются из каталога
`seminar_13`. Gson 2.11.0 включён в `lib`, Maven и Gradle не нужны.

Информация о репозитории:

```sh
java -cp lib/gson-2.11.0.jar src/PublicApis.java github Vitkass/seminar_13
```

Клиент выводит HTTP-статус, остаток лимита запросов, `language`, `stars`
и `description`. Значения берутся из ответа API при каждом запуске.
`language` и `description` могут быть `null`: это допустимые необязательные
поля. После добавления Java-файла GitHub может определить язык с задержкой.

Две страницы тегов, по три элемента на странице:

```sh
java -cp lib/gson-2.11.0.jar src/PublicApis.java tags Vitkass/seminar_13
```

Для опыта созданы теги `lesson-01` … `lesson-06`, указывающие на один коммит.
Клиент делает два запроса с `per_page=3&page=1` и `per_page=3&page=2`,
показывает заголовок `Link`, номер страницы, число элементов и имена тегов.
При шести тегах каждая страница содержит три элемента.

Вместо `Vitkass/seminar_13` можно передать другой публичный GitHub-репозиторий,
например `openjdk/jdk`. Если имя не передано, используется `Vitkass/seminar_13`.
Токен для этих запросов не нужен; при исчерпании лимита GitHub вернёт ошибку,
которую клиент покажет вместе с HTTP-статусом.

`HttpExamples` из материалов занятия расположен на GitLab. Этот клиент
использует `api.github.com`: подстановка GitLab-репозитория требует изменения
адресов и разбора ответа.

## Зависимость

`com.google.code.gson:gson:2.11.0`, лицензия Apache License 2.0.
Лицензия находится в `lib/GSON-LICENSE.txt`, контрольная сумма — в
`lib/SHA256SUMS.txt`.
Источник: https://repo.maven.apache.org/maven2/com/google/code/gson/gson/2.11.0/
