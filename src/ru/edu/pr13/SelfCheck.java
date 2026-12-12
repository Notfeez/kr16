package ru.edu.pr13;

import java.util.ArrayList;
import java.util.List;

public class SelfCheck {
    private static int passed;
    private static int failed;

    public static void main(String[] args) {
        List<Document> documents = List.of(
                new Document("D1", 120, "PDF"),
                new Document("D2", 400, "DOCX"),
                new Document("D3", 50, "TXT"),
                new Document("D4", 800, "PDF")
        );
        BatchProcessor processor = new BatchProcessor(new DocumentProcessor());

        BatchResult first = processor.processAll(documents, 2);
        long expected = 0;
        for (Document document : documents) {
            expected += checksum(document);
        }
        check("all documents are processed", first.successCount() == 4);
        check("no errors for valid documents", first.errors().isEmpty());
        check("total checksum is aggregated", first.totalChecksum() == expected);

        BatchResult single = processor.processAll(documents, 1);
        check("pool of one works", single.successCount() == 4);
        check("pool of one gives same checksum", single.totalChecksum() == expected);

        BatchResult eight = processor.processAll(documents, 8);
        check("pool of eight works", eight.successCount() == 4);
        check("pool of eight gives same checksum", eight.totalChecksum() == expected);

        List<Document> withError = List.of(
                new Document("D1", 120, "PDF"),
                new Document("BAD", -1, "PDF"),
                new Document("D4", 800, "PDF")
        );
        BatchResult partial = processor.processAll(withError, 2);
        check("valid documents survive an error", partial.successCount() == 2);
        check("one error is registered", partial.errors().size() == 1);
        check("error belongs to document", partial.errors().containsKey("BAD"));
        check("error has reason", "size".equals(partial.errors().get("BAD")));
        check("failed document is not summed", partial.totalChecksum() == checksum(withError.get(0)) + checksum(withError.get(2)));

        BatchResult empty = processor.processAll(List.of(), 2);
        check("empty batch succeeds", empty.successCount() == 0 && empty.errors().isEmpty() && empty.totalChecksum() == 0);

        List<Document> many = new ArrayList<>();
        long manyChecksum = 0;
        for (int i = 0; i < 100; i++) {
            Document document = new Document("D" + i, i, "TXT");
            many.add(document);
            manyChecksum += checksum(document);
        }
        BatchResult concurrent = processor.processAll(many, 8);
        check("all concurrent tasks are counted", concurrent.successCount() == 100);
        check("concurrent checksum is safe", concurrent.totalChecksum() == manyChecksum);

        expect(IllegalArgumentException.class, () -> processor.processAll(documents, 0), "pool size below one");
        expect(IllegalArgumentException.class, () -> processor.processAll(documents, 9), "pool size above eight");
        expect(IllegalArgumentException.class, () -> processor.processAll(null, 2), "null document list");
        expect(IllegalArgumentException.class,
                () -> processor.processAll(List.of(new Document(null, 10, "TXT")), 2),
                "null document id");
        expect(IllegalArgumentException.class,
                () -> processor.processAll(java.util.Arrays.asList((Document) null), 2),
                "null document");

        System.out.println(passed + " passed, " + failed + " failed");
        System.out.println(failed == 0 ? "PASS" : "FAIL  complete TODO methods");
        System.exit(failed == 0 ? 0 : 1);
    }

    private static long checksum(Document document) {
        return (long) document.id().hashCode() * 31 + document.sizeKb();
    }

    private static void check(String name, boolean condition) {
        if (condition) {
            passed++;
        } else {
            failed++;
            System.out.println("FAIL " + name);
        }
    }

    private static void expect(Class<? extends Throwable> type, Runnable action, String name) {
        try {
            action.run();
            check(name, false);
        } catch (Throwable e) {
            check(name, type.isInstance(e));
        }
    }
}
