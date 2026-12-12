# Практическая работа №16

Параллельное выполнение задач и безопасная агрегация результатов

Исходный проект намеренно неполный. TODO обозначают места, которые необходимо завершить. До начала работы прочитайте задание и диаграммы. Не исправляйте код случайным подбором до прохождения SelfCheck.

Сборка без Maven

```bash
mkdir -p out
javac -encoding UTF-8 -d out $(find src -name "*.java")
java -cp out ru.edu.pr13.SelfCheck
```

Для практической работы 11 дополнительно предусмотрена структура Maven и JUnit.

## Результат

Все TODO реализованы, добавлен агрегат `totalChecksum`. Проверка:
`run_selfcheck.bat` или

```bash
javac -encoding UTF-8 -d out $(find src -name "*.java")
java -cp out ru.edu.pr13.SelfCheck
```

Итоговые диаграммы: `../activity_final.dot`, `../class_final.dot`.
Решения и ответы: `../DECISIONS.md`, `../ANSWERS.md`.
